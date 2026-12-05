# TVI.ir Native Android App (`ir.tvi.app`)

Official native Android client for [TVI.ir](https://tvi.ir), built with **Kotlin + Jetpack Compose + Material 3** and backed by the FastAPI backend (`https://api.tvi.ir/api/v1/`).

## Architecture
- **UI:** Jetpack Compose + Material 3 (`ExploreScreen`, `WatchlistScreen`, `ProfileScreen`, `TitleDetailScreen`) with full RTL/Persian support.
- **Networking:** Retrofit + OkHttp + Kotlinx Serialization (`TviApiService`).
- **Session:** AndroidX DataStore (`SessionStore`).
- **CI/CD:** Every push to `main` runs unit tests and builds `app-debug.apk` on GitHub Actions (no local build required).

## Google Sign-In Note
The backend `/api/v1/auth/google` verifies `id_token` against the configured Web Client ID (`aud`).
When adding Android Credential Manager Google Sign-In, pass that **same Web Client ID** as `serverClientId` (and register `ir.tvi.app` + SHA-1 in Google Cloud Console).
