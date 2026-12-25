# Google Play Store Release & Compliance Checklist — Imam Mahdi Civilizition

## 1. Store Listing Metadata (Play Policy Compliant)
- **App Title** (23 / 30 chars): `Imam Mahdi Civilizition`
- **Package Name (`applicationId`)**: `com.aistudio.mahdisanctuary.qmrkzt`
- **Version**: `2.0.0` (`versionCode = 2`)
- **Target / Compile SDK**: Android 16 (`API 36`), `minSdk = 26`
- **Short Description** (78 / 80 chars):
  `Qur'an, 10 Hadith books, 5-school Fiqh, prayer times, Qibla & scholarly AI.`
- **Full Description**:
  Imam Mahdi Civilizition ("The World First Muslim United Civilizition.") brings together authentic Islamic primary sources in a calm Midnight Emerald sanctuary:
  - Complete 114-Surah Noble Qur'an with Arabic (Amiri), Urdu (Nastaliq), English translations, Word-by-Word breakdown, Khatam tracker, study notes, and audio recitation.
  - Real-time astronomical Prayer Chronometer & Qibla Compass supporting Hanafi (Karachi 2x), Ja'fari (Leva Qum), and Shafi'i/Maliki/Hanbali (Umm al-Qura) methodologies, plus regional Hijri moon-sighting offset and Digital Tasbih.
  - 5-School Comparative Fiqh navigator alongside an Islamic Zakah (2.5%) & Khums (20%) calculator.
  - Bayt al-Hikma Library: 10 Sunni & Shia canonical Hadith compendiums, Nahj al-Balagha, and Sahifa Sajjadiyya.
  - Interactive Historical Battlefield Atlas (Badr, Uhud, Khaybar, Karbala) with multi-phase tactical stages.
  - Free Scholarly AI Assistant (Al-Muhaqqiq al-Dhaki) with zero sign-in or daily quotas.

## 2. Data Safety & Permissions Summary
- **Permissions**: Only `INTERNET` and `ACCESS_NETWORK_STATE`. Zero storage permissions (`READ_EXTERNAL_STORAGE` / `READ_MEDIA_*`), zero background location, zero contacts/SMS/call permissions.
- **File Exports**: Uses zero-permission Android Storage Access Framework (`CreateDocument`).
- **Data Collection**: Zero user accounts, zero ads, zero third-party tracking SDKs. Preferences, bookmarks, and notes stay on-device in Android DataStore; AI research questions are transmitted securely over HTTPS using Firebase App Check.
- **Target Audience**: General Islamic education & reference (`Everyone`).

## 3. Building the Signed Release App Bundle (`.aab`)
Run from the project root after configuring your Play App Signing upload keystore in Play Console / local CI:
```bash
./gradlew :app:bundleRelease
```
Output AAB: `app/build/outputs/bundle/release/app-release.aab` (R8 minification & resource shrinking enabled).
