# Security notes — ANIVERS ANIME

This document records what is actually enforced in the repository and what
still has to be enforced by infrastructure/backend owners. Frontend validation
is never presented as a security boundary.

## Implemented in this repo

### Authorization & data access (Firestore)
- `firestore.rules` scopes every collection to `request.auth.uid == userId`.
- Admin role is derived from the **signed ID-token email** (`penyoy11@gmail.com`),
  not from a client-writable flag. Only an admin may write `role: 'admin'`;
  the UI treats that account as premium, while other users are regular users.
- All anime activity (detail open, bookmark add/remove, search, genre open,
  episode start, unlock, keys earned, premium purchase) is written to
  `users/{uid}/activities`; watch events also go to `history` and
  `watchProgress`. Every write is validated by the rules and wrapped in
  `try/catch` client-side so an offline device or denied rule cannot crash the
  app while watching or bookmarking.
- Bookmarks, history, watch progress, keys, unlocked anime and premium writes
  are validated (required keys, string/number/bool types, length limits,
  allowlisted key counters and unlock sources).
- Profile documents use a key allowlist to block mass-assignment of arbitrary
  fields from the client.
- Everything else is denied by default.
- **Action required:** deploy the rules (`firebase deploy --only firestore:rules`).
  Rules in the repository do not take effect until deployed.

### Authentication
- Firebase Auth tokens are verified by Firebase/Firestore rules, not by client
  state. `FirebaseAuth.currentUser != null` in Kotlin is UX gating only.
- Logout clears the local premium cache; server-side premium state stays in
  `users/{uid}` and remains protected by owner rules.
- Google Sign-In still requires the correct SHA-1 fingerprints in Firebase
  (see `FIREBASE_SHA1_SETUP.md`); otherwise sign-in fails with error 10.

### API proxy (`proxy/src/index.js`)
- Fixed upstream hosts from environment variables only — the client cannot
  supply a host, which prevents SSRF through this endpoint.
- Endpoint allowlist, per-endpoint query-key allowlist, page bounds (1–1000),
  keyword length (2–80), slug charset/length, body-schema checks with rejection
  of unexpected fields, and a 64 KB body limit.
- Explicit CORS origin allowlist (`ALLOWED_ORIGINS`), plus `nosniff`,
  `X-Frame-Options: DENY`, `Referrer-Policy` and a restrictive CSP.
- Per-IP in-process rate limit (general endpoints and stricter search limit).
- Generic error responses; internal URLs/stack traces are never returned.
  Cloudflare challenge pages are detected and upstream fallback is attempted.

### Android client
- Search and comment inputs are trimmed, stripped of control characters and
  length-capped before requests; pagination and genre slugs are bounded.
- Search requests are debounced (320 ms) and duplicate preview queries skipped.
- UI renders API text with Compose `Text` (no HTML/DOM injection, no WebView).
- Images and streams use only URLs returned by the API; no fabricated links.

## Known limitations / still required

1. **HTTPS & edge protection:** deploy the proxy behind HTTPS and a WAF/CDN.
   The in-process rate limiter is per instance; use Redis or edge rate limiting
   for multi-instance deployments.
2. **Rules deployment & monitoring:** Firestore rules must be deployed and
   reviewed. Enable Firebase Authentication provider settings and monitor
   auth/rules denials.
3. **Premium gateway is a placeholder:** `Constants.GATEWAY_BASE` points to
   `https://api.anivers.placeholder/`. Real purchase verification must be done
   server-side by the payment gateway; do not grant premium based on a client
   boolean. Firestore `premiumUntil` is the source of truth for now.
4. **Upstream API token:** `Constants.EPISODE_TOKEN` is hardcoded because the
   upstream episode endpoint requires it in the request body. It ships in the
   APK by design of that API — treat it as a public upstream credential, rotate
   it upstream if it leaks, and move the app to the proxy if upstream ever
   allows server-side injection.
5. `app/google-services.json` contains a real Firebase project config. Firebase
   API keys are public identifiers, but the file should ideally be injected in
   CI from `GOOGLE_SERVICES_JSON` and removed from version control.
6. Debug/proxy logs contain URLs and error messages. Keep `HttpLoggingInterceptor`
   at `BASIC` in release builds (already conditional on `BuildConfig.DEBUG`) and
   avoid shipping verbose `ANIVERS_*` logs in production.
7. Comments use `comments.php`, which is not part of `animeloversv3-api.txt`.
   Its call sites are currently commented out in the UI; if re-enabled, put it
   behind the proxy with the same validation/rate limits.
8. Third-party artwork and mp4 links are remote content from the upstream API.
   Do not render them as HTML; keep `Content-Security-Policy` on any web surface.

Performing a client-side check alone is **not** a security control. The
enforcement points are `firestore.rules`, the proxy, and the future payment
gateway.
