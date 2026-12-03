public struct AnalyticsConfig: Sendable {
    public let enabled: Bool

    public init(enabled: Bool = false) {
        self.enabled = enabled
    }
}

public typealias AnalyticsParameters = [String: any Sendable]

@MainActor
public protocol AnalyticsService {
    func log(event: String, parameters: AnalyticsParameters)
    func setUserProperty(name: String, value: String?)
    func logScreen(name: String, screenClass: String?)
}

@MainActor
package protocol AnalyticsProvider: AnalyticsService {
    func setAnalyticsConsent(granted: Bool) throws
}

public enum GameAnalyticsEvents {
    public static let gameStart = "game_start"
    public static let gameEnd = "game_end"
    public static let levelStart = "level_start"
    public static let levelComplete = "level_complete"
    public static let levelFailed = "level_failed"
    public static let challengeStart = "challenge_start"
    public static let challengeComplete = "challenge_complete"
    public static let challengeFailed = "challenge_failed"
    public static let gameplayDuration = "gameplay_duration"
}
