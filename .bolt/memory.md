# Project memory

## Product intent & audience

- **SanaMessut** by Zehradgnozby Ux — vocabulary/word-learning app (earlier name "Sanasto9" is outdated), Vite + React via Bolt/StackBlitz.
- App includes game list, playable sessions, settings, listening settings, signup, word lists ("Tüm Kelimeler", "Favoriler"), onboarding/repair flow.
- Backend: remote Supabase (URL + anon key embedded in `src/lib/supabase.ts`, synced with `.env`).
- User communicates in Turkish; assistant responds in Turkish.
- User transfers project Bolt → GitHub → new Bolt accounts; cross-account portability is a core requirement.
- **FunEasyLearn-like offline Android app goal: completed.** Capacitor + Android platform installed, app id `com.sanamessut.app`.
- User consistently demands scoped changes: nothing outside requested edits may be altered or broken.

## Brand personality & voice

- User values non-breaking fixes, root-cause explanations, simple-language Turkish reports, and avoiding wasted tokens on repeat debugging.
- User requires honest test reporting: untested features must not be reported as working.
- If a response is cut off, user asks to resume from where it stopped — continue without restarting.

## Visual design & UX direction

- App shell: **top header bar** + **bottom navigation**; both hidden during active game sessions, restored on completion/exit.
- **Bottom nav:** blue default; selected tab darker tone + light-blue background highlight.
- **Back buttons:** app-wide unified translucent light-blue background with thin blue border.
- "Listeler ve kelimeler" cards: icons left of title, reduced height matching other cards.
- Listening settings button on game screen: small, thin, less prominent; selected word-lists box uses light-blue background.
- Login screen has a **"Bağlantıyı test et"** self-diagnosis button.
- **Repair button** appears only when a service worker controls the page.
- Writing games show blue/green feedback flashes that auto-fade.

## Decisions, constraints & rationale

- Stack: **Vite + React**, Tailwind CSS, Lucide React icons, JSX, `@/` alias → `src/`. No extra UI packages (per `.bolt/prompt`).
- **"Failed to fetch" root cause (resolved twice):** embedded Supabase URL/key in `src/lib/supabase.ts` go stale on account transfers while `.env` holds current values. Fix: overwrite embedded constants from `.env`, verify old URL gone from bundle, rebuild. New account = new DB project, old data doesn't auto-transfer.
- **New-account DB schema (latest transfer):** fresh Supabase project was missing tables; `categories`, `subcategories`, `words` plus required columns were created via migrations. `public.words` error resolved.
- **Speech speed persistence (fixed):** local device settings always take priority; remote used only when no local record; auto voice selection never touches speed.
- **Voice selection:** dropdowns show all device voices unfiltered, language in parentheses; Android TTS kept as device default.
- **Offline architecture (implemented):**
  - `public/sw.js`: caches app shell, JS/CSS, fonts, word images; **never caches Supabase data requests**.
  - `index.html`: startup script registers own SW, cleans old/foreign workers, reloads once only if a foreign worker was removed.
  - `src/lib/offlineStore.ts`: key-value device storage (Capacitor-compatible) for snapshots + pending progress queue.
  - `LibraryContext.tsx`: opens with last cached data when offline; results auto-synced when online.
- Offline-capable: open, all pages, games, tests, favoriting, progress, seen images, TTS (with offline voice pack). Online-only: signup/login, word CRUD, AI image generation, cloud sync.
- **First-open requirement:** one online session for initial caching/login; thereafter fully offline.
- **Two APK paths (explained to user):**
  - **PWA Builder APK:** wraps the live Bolt site; opens browser-like with address bar — not a true native app. This was the cause of the user's "opens in browser" complaint; "Tekrar deneyin" flicker traced to the wrapped-site behavior.
  - **Capacitor APK (native):** embeds web `dist` in APK, opens full-screen without browser UI. Signed `SanaMessut.apk` (~3.4 MB), debug APK, and unsigned `SanaMessut.aab` exist from the earlier phase; signing key generated in project, user must use own key for Play release.
- **Pending:** Capacitor APK needs a rebuild after the new Supabase project/link so it points at the current DB.
- Builds verified after changes; hard refresh (Ctrl+Shift+R) for cache issues. Known pre-existing lint: 3 errors in service worker file, unrelated.
- Play Store publishing left to user: Play Console account, listing, privacy policy, own signing key (Play App Signing recommended).

## Open questions & assumptions

- Real-device offline/APK behavior unverified; user advised to test: app opens with internet off, cached images visible, TTS works.
- User hasn't yet rebuilt/reinstalled the native Capacitor APK after the new Supabase project — must confirm the new APK connects and the `public.words` error is gone on device.
- SW coexistence with repair button and Capacitor WebView context untested.
- Sync conflict handling is basic (queue + replay); multi-device conflict edge cases unconfirmed.
- Assumption: transfer guide fix pattern holds on fresh accounts (succeeded twice); schema setup now also part of account-transfer procedure.
- Assumption: unified back-button styling and speed-priority fix match expectations; confirmation pending.
- Next possible steps: rebuild Capacitor APK with new Supabase URL/key, Play Store publishing support, real-device debugging.