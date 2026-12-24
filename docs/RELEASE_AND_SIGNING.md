# Release Build & Secure Signing Guide

This project **never** stores private signing keys, `.jks` keystores, or passwords in Git. Release APKs are signed securely inside GitHub Actions using Repository Secrets.

## 1. Generate Your Upload Keystore (Run Once Locally)

Keep the generated keystore **outside** the repository and back it up safely (e.g., encrypted password manager / secure offline backup). Losing it prevents installing future updates over existing user installations.

```bash
keytool -genkeypair -v \
  -keystore not-excuse-upload-key.jks \
  -storetype JKS \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -alias upload
```

> **Important:** The key alias **must** be `upload`, matching `app/build.gradle.kts`.

## 2. Convert Keystore to Base64

On macOS / Linux:

```bash
base64 -w 0 not-excuse-upload-key.jks > keystore.b64
```

(On macOS if `-w` is unavailable: `base64 -i not-excuse-upload-key.jks | tr -d '\n' > keystore.b64`.)

Delete `keystore.b64` after pasting it into GitHub Secrets.

## 3. Add GitHub Actions Secrets

In your GitHub repository, navigate to:  
**Settings → Secrets and variables → Actions → New repository secret**

Add these 3 secrets:

| Secret Name | Value |
| --- | --- |
| `KEYSTORE_BASE64` | Base64 string of `not-excuse-upload-key.jks` |
| `STORE_PASSWORD` | Your keystore password |
| `KEY_PASSWORD` | Your `upload` key password |

## 4. Publish a Public Release

1. Update `versionCode` (increment by 1 for every release!) and `versionName` (e.g. `"1.0.1"`) in `app/build.gradle.kts`.
2. Commit and push to `main`.
3. Create and push a matching version tag:

```bash
git tag v1.0.0
git push origin v1.0.0
```

The `.github/workflows/android-release.yml` workflow will automatically:
1. Validate required GitHub Secrets.
2. Decode the upload keystore into `$RUNNER_TEMP` (never inside the repo).
3. Run `./gradlew :app:testDebugUnitTest`.
4. Build the signed release APK (`./gradlew :app:assembleRelease`).
5. Rename it to `NOT-EXCUSE-v1.0.0.apk` and generate `NOT-EXCUSE-v1.0.0.apk.sha256`.
6. Verify the signature with `apksigner verify --verbose --print-certs`.
7. Upload the APK + checksum as workflow artifacts.
8. Publish the GitHub Release with installation instructions, Play Protect notice, and downloadable assets.
9. Remove the temporary keystore in an `if: always()` cleanup step.

## 5. Manual Release Check Without a Tag

Open **Actions → Release NOT EXCUSE APK → Run workflow**, enter a version tag (e.g. `v1.0.0`), and download the signed APK artifact once the run completes.

## 6. Compatibility Checklist for Updates

- Keep `applicationId` fixed as `com.notexcuse.app`.
- Always sign with the exact same `not-excuse-upload-key.jks` (`alias = upload`).
- Always increment `versionCode` strictly (`1 → 2 → 3 ...`).
- Keep Room database migrations backward-compatible so user limits and history remain intact across updates.
