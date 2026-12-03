import KitMobileCore

@MainActor
final class FullScreenCoordinator {
    private struct Registration {
        let id: Int
        let listener: any FullScreenContentListener
    }

    private var registrations: [Registration] = []
    private var nextID = 0
    private var active: Presentation?

    var isBusy: Bool { active != nil }

    func addListener(_ listener: any FullScreenContentListener) -> Subscription {
        let id = nextID
        nextID += 1
        registrations.append(Registration(id: id, listener: listener))
        return Subscription { [weak self] in self?.registrations.removeAll { $0.id == id } }
    }

    func reserve(_ content: FullScreenContent) -> Presentation? {
        guard !isBusy else { return nil }
        let presentation = Presentation(owner: self, content: content)
        active = presentation
        return presentation
    }

    @MainActor
    final class Presentation {
        private weak var owner: FullScreenCoordinator?
        private let content: FullScreenContent
        private var done = false
        private var notifyingStart = false
        private var pendingCompletion: (() -> Void)?
        private var notified: [Int] = []
        private(set) var wasPresented = false

        init(owner: FullScreenCoordinator, content: FullScreenContent) {
            self.owner = owner
            self.content = content
        }

        func presented() {
            guard !done, !wasPresented, let owner else { return }
            wasPresented = true
            notifyingStart = true
            for registration in owner.registrations {
                guard owner.registrations.contains(where: { $0.id == registration.id }) else { continue }
                notified.append(registration.id)
                registration.listener.onFullScreenContentStarted(content)
            }
            notifyingStart = false
            if let completion = pendingCompletion {
                pendingCompletion = nil
                finish(completion)
            }
        }

        func complete(_ onComplete: @escaping () -> Void) {
            guard !done else { return }
            done = true
            if notifyingStart {
                pendingCompletion = onComplete
            } else {
                finish(onComplete)
            }
        }

        private func finish(_ onComplete: () -> Void) {
            if let owner {
                for id in notified {
                    owner.registrations.first { $0.id == id }?.listener.onFullScreenContentFinished(content)
                }
                owner.active = nil
            }
            notified.removeAll()
            onComplete()
        }
    }
}
