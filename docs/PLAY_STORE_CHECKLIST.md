# Google Play Store Release Checklist — SF Current Affairs

- **App Title**: `SF Current Affairs` (18 chars, <= 30 char limit, no emojis or promotional buzzwords).
- **Unique Application ID**: `com.aistudio.sfcurrentaffairs.qrxvmp` configured in `app/build.gradle.kts`.
- **Custom Adaptive Launcher Icon**: Configured across all `mipmap-*` densities + `ic_launcher.xml`.
- **Target & Min SDK**: `minSdk = 24`, `targetSdk = 36`, edge-to-edge enabled (`enableEdgeToEdge()`).
- **Least-Privilege Permissions**:
  - Uses `INTERNET`, `ACCESS_NETWORK_STATE`, and `POST_NOTIFICATIONS` (requested at runtime on Android 13+ when enabled).
  - Zero broad media/storage permissions (`READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES` omitted); PDF exports use `FileProvider` inside app-private files directory.
- **No Hardcoded API Secrets**: Gemini access on Android uses Firebase AI Logic + App Check (`recaptcha_site_key` / debug provider); backend secrets use `.env` templates.
- **Data Safety & Privacy**: Disclose optional anonymous analytics/preferences and link your privacy policy URL in Play Console before submission.
