# moi-google-ads

**0.4.0** for moi 2.0.0-beta.1 · [API reference](https://moi-meta.github.io/moi/v2.0.0-beta.1/#moi-google-ads@0.4.0) · [Registry](https://moi-meta.github.io/moi-registry/?package=moi-google-ads@0.4.0) · [For moi 1.1](https://github.com/moi-meta/moi-google-ads/tree/v0.3.0)

AdMob banners with Google UMP consent and privacy options for moi Android apps.

The [sample app](example/main.moi) on `main` uses [moi 2.0.0-beta.1 syntax](https://github.com/moi-meta/moi/blob/v2.0.0-beta.1/docs/language.md). For older SDKs, use the matching package tag.

[Install 0.4.0](https://github.com/moi-meta/moi-google-ads/releases/tag/v0.4.0) with moi 2.0.0-beta.1. Targets Android arm64-v8a and x86_64. This is an independent community adapter using moi’s experimental [native view host](https://github.com/moi-meta/moi/blob/v0.60.1/docs/native-views.md).

The [editor metadata](moi-editor.json) ships with this version. Run `moi deps .` in your project to load it in VS Code and Zed.

## Try the [sample](example/main.moi)

Copy [example](example/) into a writable directory and run the commands below there. The sample uses Google’s public [demo banner unit](https://developers.google.com/admob/android/test-ads) and demo app ID. Keep these for tests. For production replace the flavor’s `admobAppId` and the unit passed to `ads/dock` with the IDs for your app. Configure messages in AdMob. Public settings are visible in the APK. Never put signing keys, service credentials or server secrets in the manifest.

```sh
moi add moi-google-ads@0.4.0 --flavor play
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

For the host checks, use [moi 2.0.0-beta.1](https://github.com/moi-meta/moi/blob/v2.0.0-beta.1/docs/testing.md#testing-an-app). Run `scheme --libdirs "path/to/moi/scheme;src" --script tests/check.ss` with Chez on Windows. Use a colon between directories on Unix. This checks request construction and validation. Test lifecycle and error paths on Android. Use test inventory only. Verify dismissal, remounting and a failed load.

## Public API

Select a call for its parameters, return value, examples and source. For local help use `moi api list moi-google-ads`.

### `moi-google-ads`

`(import moi-google-ads:google-ads)`

| Call | Purpose |
| --- | --- |
| [`(google-ads/banner key unit action)`](https://moi-meta.github.io/moi/v2.0.0-beta.1/#moi-google-ads@0.4.0/banner) | Place a 320 × 50 dp Android banner inline. Supply a stable key, vendor unit or zone ID and #f or a numbered request. |
| [`(google-ads/dock key unit action)`](https://moi-meta.github.io/moi/v2.0.0-beta.1/#moi-google-ads@0.4.0/dock) | Place a banner at the bottom of the root stack. Pass a stable key, unit or zone ID and #f or a request. |
| [`(google-ads/privacy serial)`](https://moi-meta.github.io/moi/v2.0.0-beta.1/#moi-google-ads@0.4.0/privacy) | Request the UMP privacy options form from a user action. Show the control when the privacy event reports required. |
| [`(google-ads/retry serial)`](https://moi-meta.github.io/moi/v2.0.0-beta.1/#moi-google-ads@0.4.0/retry) | Request a fresh banner after failure. Increase the positive serial on each user retry. |
