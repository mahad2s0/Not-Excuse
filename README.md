# NOT EXCUSE

**Tagline:** No Excuses. Take Control.  
**Core Philosophy:** *"Set Your Limits Once. Follow Them Every Day. No Excuses."*

NOT EXCUSE is a native Android application (Kotlin + Jetpack Compose) built for disciplined daily app usage limits, Friday-only adjustments, and persistent one-time-per-day emergency access (5–15 minutes).

---

## Download Latest Release

1. Go to the **Releases** page on this GitHub repository.
2. Under the latest version (e.g. **v1.0.0**), download **`NOT-EXCUSE-v1.0.0.apk`**.
3. Optional: verify integrity using the attached `.sha256` checksum file.

### Android Installation Instructions

1. Tap the downloaded `.apk` file to begin installation.
2. On first-time installation, Android will ask you to allow **Install unknown apps** for your browser or file manager—grant that permission only for the trusted app you used to download the file.
3. Open **NOT EXCUSE**, review the **Security** tab, and grant:
   - **Usage Access**
   - **Accessibility Service** (read the in-app disclosure first)
   - **Notifications** (Android 13+)
   - **Battery Optimization Exemption** (Unrestricted)
4. **Android 13/14/15+ Restricted Settings:** If Android shows *"Restricted setting"* when turning on Accessibility for a sideloaded APK, go to **Settings → Apps → NOT EXCUSE → ⋮ (top-right) → Allow restricted settings**, confirm with your PIN/biometrics, then enable Accessibility inside **Security**.

### Updating From an Earlier Version

- Future updates signed with the **same official release upload key** install directly over the previous release without losing your saved limits, usage history, or language choice.
- If you previously installed a **debug** APK, you must uninstall the debug build once before installing the official signed release APK.

### Google Play Protect Notice

Apps installed directly from GitHub Releases may trigger a Google Play Protect scan or unfamiliar-developer notice. **Never disable Google Play Protect or device security.** Only download from the official GitHub Releases page and compare the `.sha256` checksum if unsure.

---

## Key Features

- Independent permanent daily usage limits per installed app.
- Automatic midnight usage reset without deleting saved limits.
- Optional once-per-app daily limit change **only on Fridays**.
- Fixed emergency duration (5–15 minutes) chosen once permanently per app.
- One emergency session per app per day after the normal daily limit is exhausted.
- Persistent emergency countdown across app close, process death, and device reboot.
- 5-minute warning (`"Your emergency time is almost over."`) **only** when the selected emergency duration is longer than 5 minutes.
- Complete **searchable Help Center** in **বাংলা (Bengali, default)** and **English**.
- Elegant dashboard motivational message card (Bengali & English) using bundled **Noto Sans Bengali**.
- Persistent language selector, About/Version screen, Privacy Policy, Open Source Licenses, and Developer Support (WhatsApp `01971681720`).

---

## Android Limitations & Privacy

- All data is stored **100% locally** via Room and DataStore. Cloud backup is disabled for local enforcement data.
- `AccessibilityService` runs with `canRetrieveWindowContent="false"` and only detects foreground package changes—it never reads screen text, messages, passwords, or keystrokes.
- Standard Android permissions cannot provide impossible-to-bypass blocking. Users can force-stop the app or disable Accessibility in System Settings unless explicitly provisioned as Device Owner via ADB.

---

## Release & Signing Documentation

See [`docs/RELEASE_AND_SIGNING.md`](docs/RELEASE_AND_SIGNING.md) for secure upload keystore setup, GitHub Actions Secrets, APK verification, and tag-based release publishing.
