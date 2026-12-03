import KitMobileAdvertising
import KitMobileCore
import KitMobilePrivacy

@MainActor
final class AdvertisingController: AdvertisingService {
    private let currentHost: () -> PresentationHost?
    private let fullScreen: FullScreenCoordinator
    private let logger: KitMobileLogger?
    private let eligibility: () -> AdRequestEligibility
    private let providerFor: (AdFormat) -> (any AdProvider)?

    init(
        currentHost: @escaping () -> PresentationHost?,
        fullScreen: FullScreenCoordinator,
        logger: KitMobileLogger?,
        eligibility: @escaping () -> AdRequestEligibility,
        providerFor: @escaping (AdFormat) -> (any AdProvider)?
    ) {
        self.currentHost = currentHost
        self.fullScreen = fullScreen
        self.logger = logger
        self.eligibility = eligibility
        self.providerFor = providerFor
    }

    func showInterstitial(placement: String, onComplete: @escaping (AdResult) -> Void) {
        show(.interstitial, placement: placement) { onComplete($0.result) }
    }

    func showRewarded(placement: String, onComplete: @escaping (RewardedAdResult) -> Void) {
        show(.rewarded, placement: placement, onComplete: onComplete)
    }

    func isInterstitialAvailable(placement: String) -> Bool { isAvailable(.interstitial) }
    func isRewardedAvailable(placement: String) -> Bool { isAvailable(.rewarded) }
    func registerAction() {}

    private func isAvailable(_ format: AdFormat) -> Bool {
        guard !fullScreen.isBusy, currentHost() != nil, let provider = providerFor(format) else { return false }
        return restriction(provider, format) == nil && provider.isReady(format)
    }

    private func restriction(_ provider: any AdProvider, _ format: AdFormat) -> AdResult? {
        switch provider.kind {
        case .crossPromotion:
            return format == .rewarded ? .unavailable : nil
        case .commercial:
            return eligibility() == .allowed ? nil : .consentRestricted
        }
    }

    private func show(_ format: AdFormat, placement: String, onComplete: @escaping (RewardedAdResult) -> Void) {
        func stop(_ result: AdResult) { onComplete(RewardedAdResult(result: result)) }
        guard !fullScreen.isBusy else { return stop(.alreadyShowing) }
        guard let provider = providerFor(format) else { return stop(.unavailable) }
        guard let host = currentHost() else { return stop(.noForeground) }
        if let restriction = restriction(provider, format) { return stop(restriction) }
        guard provider.isReady(format) else { return stop(.unavailable) }
        guard let presentation = fullScreen.reserve(format == .interstitial ? .interstitial : .rewarded) else {
            return stop(.alreadyShowing)
        }

        let finish: @MainActor (AdResult, AdReward?) -> Void = { result, reward in
            presentation.complete {
                let status = result == .displayed && !presentation.wasPresented ? .failed : result
                let earned = format == .rewarded && presentation.wasPresented ? reward : nil
                onComplete(RewardedAdResult(result: status, reward: earned))
            }
        }
        do {
            try provider.present(
                from: host, format: format, placement: placement, onPresented: presentation.presented, onComplete: finish
            )
        } catch {
            logger?(.warning, "Ad presentation failed")
            finish(.failed, nil)
        }
    }
}
