# KitMobile

KitMobile is an open-source mobile services toolkit for Android and iOS. Its Version 1 API brings privacy, analytics, advertising, and cross-promotion together behind one native entry point. KitMobile is independent of Kit2D and works with native applications and games.

## Project status

Phase 1 provides native Kotlin and Swift APIs, lifecycle tracking, provider interfaces and fake-provider tests. The Android example builds without SDK credentials and demonstrates startup and unavailable-result handling.

Cross-promotion is part of Version 1. Its catalog, caching and native screen begin in Phase 2. Google integrations, advertising selection and frequency management follow in later phases. See the [API and implementation review](docs/version-1-review.md).

## Android development

Use JDK 17 or a compatible newer JDK, and install Android SDK Platform 36 and Build Tools 36.0.0. The libraries target devices running Android 6.0 (API 23) or later. Set `ANDROID_HOME` to your SDK path or open `android/` in Android Studio and let it configure the SDK.

```sh
cd android
./gradlew testDebugUnitTest :example:assembleDebug
```

Include the `:mobile-services` project as a dependency when developing against the Android source. Initialize KitMobile in your `Application.onCreate()` before the first activity resumes.

```kotlin
import android.app.Application
import io.github.deianvn.kitmobile.KitMobile
import io.github.deianvn.kitmobile.KitMobileConfig

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        KitMobile.initialize(this, KitMobileConfig())
    }
}
```

Declare your Application subclass in the host manifest. Request an ad at a point chosen by the host, and continue from the completion callback whether an ad displayed or was unavailable.

```kotlin
KitMobile.ads.showInterstitial(placement = "level_complete") { result ->
    // Resume gameplay or advance the UI.
}
```

## Android releases

The `0.1-alpha.1` preview contains the Phase 1 API and lifecycle foundation. To install its release AARs and dependency metadata in Maven Local, run from the `android/` directory.

```sh
./gradlew publishToMavenLocal
```

In the consuming build, enable `mavenLocal()` for local testing. Once the release is available on Maven Central, resolve it through `mavenCentral()`. Add the facade to the app module. Gradle also resolves the five supporting KitMobile libraries.

```kotlin
dependencies {
    implementation("io.github.deianvn:kitmobile:0.1-alpha.1")
}
```

Publishers can build the Maven Central bundle using a configured GPG key or an in-memory key supplied through the Gradle properties `signingKey` and `signingPassword`. Set these through a secret manager or the `ORG_GRADLE_PROJECT_` environment variable prefix.

```sh
./gradlew -PcentralRelease=true centralBundle
```

Upload `android/build/distributions/kitmobile-0.1-alpha.1-central.zip` in the verified `io.github.deianvn` namespace. [Maven Central upload guide](https://central.sonatype.org/publish/publish-portal-upload/)

## iOS

Add the local Swift package in `ios/` to a UIKit application targeting iOS 15 or later. Run the package tests on macOS with `swift test --package-path ios`. See the [iOS integration guide](ios/README.md).

## License

[Apache License 2.0](LICENSE).
