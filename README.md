# moi-google-ads

Use [moi-google-ads 0.2.0](https://github.com/moi-meta/moi-google-ads/tree/v0.2.0) with [moi 0.85](https://github.com/moi-meta/moi/blob/v0.85.0/docs/sdk-upgrades.md). The catalog also admits 1.0.0-rc.1, 1.0.0-rc.2 and stable 1.0.x. For an older SDK, keep [0.1.2](https://github.com/moi-meta/moi-google-ads/tree/v0.1.2) and its original pins.

AdMob banners with Google UMP consent and privacy options for moi Android apps.

The [sample app](example/main.moi) on `main` uses [moi 0.85.0 syntax](https://github.com/moi-meta/moi/blob/v0.85.0/docs/language.md). For older SDKs, use the matching package tag.

[Install 0.2.0](https://github.com/moi-meta/moi-google-ads/releases/tag/v0.2.0) with moi 0.85.0 to 1.0.x. Targets Android arm64-v8a and x86_64. This is an independent community adapter using moi’s experimental [native view host](https://github.com/moi-meta/moi/blob/v0.60.1/docs/native-views.md).

The [editor metadata](moi-editor.json) ships with this version. Run `moi deps .` in your project to load it in VS Code and Zed. For an older SDK, keep the [previous release](https://github.com/moi-meta/moi-google-ads/releases/tag/v0.1.1).

## Try the [sample](example/main.moi)

Copy [example](example/) into a writable directory and run the commands below there. The sample uses Google’s public [demo banner unit](https://developers.google.com/admob/android/test-ads) and demo app ID. Keep these for tests. For production replace the flavor’s `admobAppId` and the unit passed to `ads/dock` with the IDs for your app. Configure messages in AdMob. Public settings are visible in the APK. Never put signing keys, service credentials or server secrets in the manifest.

```sh
moi add moi-google-ads@0.2.0 --flavor play
moi build . --flavor play --target arm64-v8a --release --write-lock
# Review the resolved dependencies and SHA-256 values before packaging.
moi build . --flavor play --target arm64-v8a --release --offline
```

Use `x86_64` for the emulator. Commit the project pins and Maven locks per mode and ABI. [Sign the release](https://github.com/moi-meta/moi/blob/v0.60.1/docs/distribution.md) before installation. Keep Android imports inside Android targets. Importing the library activates its native dependencies. Install the matching pair in one flavor if desired and keep the two stores in separate flavors.

```scheme
(import moi-google-ads:ads)

(ads/dock :banner "ca-app-pub-3940256099942544/6300978111" #f)
```

## API

Use `(ads/banner key unit request)` for a 320 × 50 dp inline element. Allow enough space to show the full creative. `(ads/dock key unit request)` reserves a measured bottom strip after loading. Mount a single dock in the root stack. The unit is an AdMob fixed-size banner ID.

Start with `#f`. Store `(ads/retry 1)` in your model for a user-requested reload. Increase the number for each command. A redraw with the same request does nothing. Removing the key destroys the banner. Mount one banner at a time. UMP updates consent before the first ad request. Initialization waits for permission to request ads. The `privacy` event carries `required` or `not-required`. When required, provide a visible privacy action that sends `(ads/privacy 2)`. Keep the provider mounted for that action. A consent or load error leaves the dock collapsed. See [Google’s UMP guide](https://developers.google.com/admob/android/privacy).

Handle `(native-view key kind data width height)` in the reducer. Kinds are strings. `loaded`, `impression` and `clicked` report the banner lifecycle. `error` carries a reason. The host can also send `size` in dp. Do not retry in a tight loop or trigger ad interactions from code.

## Dependencies and checks

This package pins only its direct SDK dependencies. Gradle selects transitive versions for the app. After an upgrade, regenerate and review the locks for each affected build mode, flavor and ABI before committing them. Check both classpaths and the artifact digests. Normal builds verify the existing locks.

Google Mobile Ads 24.9.0 and UMP 4.0.0. The plugin declares network access, the AdMob application ID and delayed measurement. Review the merged advertising ID and network permissions.
Check the merged manifest and [exact Maven pins](moi-package.json). Review vendor terms and data disclosures before distributing. The wrapper is MIT licensed. Third-party SDKs retain their own terms.

For the host checks, use [moi 0.61.0 or later](https://github.com/moi-meta/moi/blob/main/docs/testing.md#testing-an-app). Run `scheme --libdirs "path/to/moi/scheme;src" --script tests/check.ss` with Chez on Windows. Use a colon between directories on Unix. This checks request construction and validation. Test lifecycle and error paths on Android. Use test inventory only. Verify dismissal, remounting and a failed load.
