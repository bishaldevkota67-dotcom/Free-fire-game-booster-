# FF Turbo Booster — Google Play Store Release Guide

**Developer & Creator:** Bishal Devkota  
**App Name:** FF Turbo Booster  
**Target Device:** Tecno Spark 8 (KG6K), Android 11+ (supports API 24–37)  
**Package / Application ID:** `com.aistudio.ffturbobooster.bdktvn`

---

## 1. Signed Release Keystore Preparation

Generate a private upload keystore (never commit `.jks` or passwords to Git):

```bash
keytool -genkeypair -v \
  -keystore my-upload-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias upload
```

Provide signing credentials via environment variables during release builds:
- `KEYSTORE_PATH`: path to `my-upload-key.jks`
- `STORE_PASSWORD`: keystore password
- `KEY_PASSWORD`: key password

Enable **Play App Signing** in Google Play Console when uploading your first bundle.

## 2. Building the Android App Bundle (AAB)

From Android Studio:
1. Open **Build → Generate Signed Bundle / APK…**
2. Select **Android App Bundle**
3. Choose your upload keystore and `release` build variant
4. Upload the generated `app/build/outputs/bundle/release/app-release.aab`

From command line:
```bash
./gradlew :app:bundleRelease
```

## 3. Privacy Policy Requirements (Mandatory for Play Store)

Host a publicly accessible HTTPS privacy policy URL and enter it in **Play Console → Policy → App content → Privacy policy**. Your policy should state:
- All hardware telemetry (RAM, battery, temperature, storage, CPU info), preferences, and gaming session history stay strictly **on-device**.
- No personal data is collected, sold, or sent to external servers.
- Optional permissions explained clearly:
  - `INTERNET` / `ACCESS_NETWORK_STATE`: live network type and optional TCP ping check to public DNS edge endpoints.
  - `ACCESS_NOTIFICATION_POLICY`: optional Do Not Disturb focus mode toggle.
  - `POST_NOTIFICATIONS`: optional session timer status notification (Android 13+).
  - `<queries>`: strictly `com.dts.freefireth` and `com.dts.freefiremax` (no `QUERY_ALL_PACKAGES`).

## 4. Play Store Compliance Checklist

- [x] Title ≤ 30 chars, no emojis, no ALL CAPS, no buzzwords (`FF Turbo Booster`)
- [x] Adaptive launcher icon (`res/mipmap-anydpi-v26/`) + legacy round/square PNGs
- [x] Animated dark splash screen (`SplashScreen.kt`)
- [x] No root requirement
- [x] No game-file modification, GFX/sensitivity hacks, or anti-cheat bypass
- [x] No fake performance statistics — real Android SDK APIs only
- [x] Bilingual support (English & नेपाली)
- [x] Dark, Light, and System themes
- [ ] Add feature graphic (1024×500) & phone screenshots before submitting
- [ ] Complete Play Console **Data safety** & **Content rating** questionnaires
- [ ] Test release AAB on Tecno Spark 8 (KG6K, Android 11) via Play Internal Testing track
