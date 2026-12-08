# Title Chase: Boxing Legacy — Build Log

## Phase 1 — Prove the build route (Kotlin + Jetpack Compose via GitHub Actions)

**Status: MILESTONE 3 PUSHED, CI UNVERIFIED — all 8 M3 files are on GitHub at head ab2d03fc (version 0.4.0); awaiting CI result on that commit before M3 can be called verified. `dev` prerelease still holds the M2 APK (9,609,414 bytes = 9.16 MiB) until a green M3 build replaces it.**

### 7 Dec 2026 ~13:32 WAT — Milestone 3 pushed (fights)
- M3 built: arrange fight, weigh-in (Bad Blood + 4 choices), round strategy (coach advice + 10 strategies), round-by-round simulation engine (commentary, knockdowns, corner decisions, judges with hometown bias, split decisions, Hard-only robbery telegraphed on the weigh-in screen), live fight screen (speed controls, stamina bars), victory/defeat screen (Compubox, purse split, ranking climb, highlight-reel hook, rivalry heat preview, fan reactions), post-fight interview (5 mic choices with real consequences, rank-gated call-outs).
- Files: model/Fight.kt, sim/FightSim.kt, ui/FightScreens.kt, ui/LiveFightScreen.kt, ui/FightResultScreen.kt, state/GameViewModel.kt (fight flow), MainActivity.kt (fight navigation), app/build.gradle.kts (version 0.4.0). Commits fa9fcd49 → ab2d03fc.
- DELIVERY CHANGE (owner, 13:32 WAT): the GitHub connector asks for fresh approval on every write call and there is no always-allow, so one-by-one pushes stop. From M4 on, each milestone goes as ONE snapshot push (`github push-files`, one approval per milestone). The 8 M3 files were already pushed one-by-one before this instruction arrived, so they could not be converted to a snapshot; re-pushing them would only add a duplicate commit and another approval. Sync record established at `~/workspace/cryptoearn-gives/title-chase-boxing-legacy.muse-github-snapshot-sync.json` (8 M3 paths at head ab2d03fc) so future snapshot pushes can do the sync-base check. Exception to the rule: a single-file fix is allowed only to unblock a red CI build.
- CI check for M3 is pending: the connector has no workflow-run tool, so the run for head ab2d03fc must be checked in the browser at https://github.com/Alamutu1/title-chase-boxing-legacy/actions. Do NOT start M4 until M3 is verified green with the APK under 10 MB.

### 7 Dec 2026 — what was done

- Read the research report (`~/workspace/cryptoearn-gives/game-clone-research/sim-heavyweight-boxing-research.md`).
- Confirmed GitHub connected as **Alamutu1** (`get_me`, id 72828348).
- Confirmed the GitHub App installation works: read access to existing repos
  verified (`get_file_contents` on `Alamutu1/football-manager-game/README.md`
  succeeded).
- Scaffolding complete and ready to push — full hello-world Kotlin +
  Jetpack Compose project in this directory:
  - `README.md`, `.gitignore`
  - `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`
  - `app/build.gradle.kts` (AGP 8.5.2, Kotlin 2.0.20, Compose BOM 2024.09.00,
    compileSdk/targetSdk 34, minSdk 24, package `com.titlechase.boxinglegacy`)
  - `app/proguard-rules.pro`
  - `app/src/main/AndroidManifest.xml`
  - `app/src/main/java/com/titlechase/boxinglegacy/MainActivity.kt`
    (hello-world screen: "Title Chase: Boxing Legacy / Hello, World! Build
    route verified.")
  - `.github/workflows/android.yml` (JDK 17 Temurin, Gradle 8.7 via
    setup-gradle, Android SDK via setup-android, `gradle assembleDebug`,
    uploads the APK as an artifact AND publishes it to a rolling `dev`
    prerelease so it can be downloaded without a login)

### The blocker

- `create_repository` for `title-chase-boxing-legacy` (public) failed:
  `POST https://api.github.com/user/repos: 403 Resource not accessible by
  integration`.
- Cause: GitHub Apps cannot create repositories under a personal user
  account through the API — that call needs a user token, and the connector
  uses an installation (App) token. This is a platform restriction, not a
  wrong parameter.
- Workarounds ruled out: `gh` CLI is not logged in and starting a separate
  auth flow (device login / PAT / token in git) is forbidden by the connector
  rules; a subagent has no live browser; pushing to an unrelated existing
  repo would pollute another project.

### 7 Dec 2026 ~10:55 WAT — repo created, push BLOCKED on App installation

- Owner created the empty public repo on the GitHub website (no README,
  no .gitignore, no licence). Confirmed empty via API: `list_commits`
  returned `409 Git Repository is empty`.
- Push attempt via `github push-files` (11 files, branch `main`) FAILED:
  `POST .../repos/Alamutu1/title-chase-boxing-legacy/git/trees: 403
  Resource not accessible by integration`.
- Cause: the new repo is not in the Muse GitHub App installation's
  repository selection, so the App has no write access to it. Same class
  of 403 as the repo-creation failure, different step.
- Fix (owner, one minute, on his phone): open
  https://github.com/apps/meta-muse-ai/installations/new and add
  `title-chase-boxing-legacy` to the installation's repository selection
  (or select "All repositories"). Then tell Merlin — the push is retried
  immediately and the Actions build runs automatically.
- No APK built yet. APK size NOT measured — do not guess it.

### Exact unblock step (owner, one minute, on his phone)

1. On github.com or in the GitHub mobile app, create a new **public**
   repository named exactly `title-chase-boxing-legacy`, with NO README,
   NO .gitignore and NO licence (the push supplies all files).
2. Tell Merlin it exists. The scaffold is pushed immediately and the
   Actions build runs automatically; the APK size is then measured and
   reported.
3. Possible second step only if the push then fails with access denied:
   open the Muse GitHub App installation and add the new repo to its
   repository selection.

### Phase 2 — gated

No game code until Phase 1 passes (a verification APK builds cleanly in
GitHub Actions). Planned milestones once unblocked:
1. Create-a-boxer screen (12 attributes) + Advance Month loop
2. Arrange fight, rankings, earnings, energy, followers
3. Amateur career with Olympics
4. Gym/stable management mode
5. Dynasty/family continuation
6. Simple 2D fight view
7. File-based saves, multiple slots

### 7 Dec 2026 ~11:05 WAT — push retry FAILED again (same 403)

- Owner completed GitHub verification; parent reported the Meta Muse AI
  installation page shows "All repositories" already selected.
- Re-verified before pushing: repo exists, branch `main` exists, head is
  `3c7dcfe2eed94800ad02868744fc5bed37c40a0e` ("Initial commit",
  2026-12-07T09:55:25Z, by Alamutu1). Root listing shows exactly one file:
  an EMPTY README.md (0 bytes) — GitHub initialized the repo with it
  despite the no-README creation. All other scaffold paths confirmed
  absent remotely.
- Push attempt via `github push-files` (12 UTF-8 files: the 11-file
  scaffold plus GAME-DESIGN.md; the 6 binary reference screenshots
  excluded — push_files accepts UTF-8 only) FAILED at tree creation:
  `failed to create tree: POST https://api.github.com/repos/Alamutu1/
  title-chase-boxing-legacy/git/trees: 403 Resource not accessible by
  integration`. Approval was granted; the 403 came from GitHub itself.
- Read access works (list_commits, get_file_contents succeed); write
  fails. The installation change has apparently not taken effect for the
  App token the connector uses, or the "All repositories" selection the
  owner saw is not the installation this connector uses.
- No commit created, no sync record advanced, no Actions build run.
  APK size still NOT measured — do not guess it.
- Next steps are the parent's: re-check the installation at
  github.com/settings/installations (meta-muse-ai, repository access),
  consider re-saving/re-granting the installation or waiting and
  retrying, then retry the push. No auth flow attempted by the agent.

### 7 Dec 2026 ~11:11 WAT — push retry FAILED again (same 403), despite diagnostic clearing the installation

- Diagnostic (parent's browser read of
  https://github.com/settings/installations/176576512, nothing changed)
  proved the installation itself is fine: app is "Meta Muse AI",
  repository access is "All repositories" (selected), permissions include
  "Read and write access to code, issues, and pull requests". The 403 is
  NOT explained by the settings page. Hypothesis was token caching /
  staleness on the connector side; ~20 minutes had passed since the last
  403.
- Retry, 2026-12-07T10:11:22Z: re-verified before pushing — repo exists,
  branch `main` head still `3c7dcfe2eed94800ad02868744fc5bed37c40a0e`
  ("Initial commit"); root listing at that head shows only the empty
  README.md (0 bytes); all 11 selected files verified UTF-8/ASCII
  (15,608 bytes total). No sync record exists (no prior successful push).
- First push attempt was interrupted by a service restart mid-call
  (outcome unknown); head check afterwards confirmed no commit was
  created, so the attempt was retried. The restart also wiped /tmp,
  including the manifest — it was recreated and the push retried.
- Second (completed) attempt FAILED at tree creation, exact error:
  `failed to create tree: POST https://api.github.com/repos/Alamutu1/
  title-chase-boxing-legacy/git/trees: 403 Resource not accessible by
  integration`. Head re-verified after the failure: still
  `3c7dcfe2eed94800ad02868744fc5bed37c40a0e` — no partial write.
- Conclusion: the connector's App token still has no write access to
  this repo even though the installation page shows "All repositories"
  with read/write code access. Either the installation the owner viewed
  is not the installation this connector's token belongs to, or the
  token was issued before the selection and has not been refreshed.
  Per instructions: no further retries, no auth flow attempted.
- No commit created, no Actions build run. APK size still NOT measured
  — do not guess it. Phase 2 has not started, correctly gated.

### 7 Dec 2026 ~11:19 WAT — files landed via GitHub WEBSITE (web UI), build running

- The connector App route failed 3 times with the same 403 even though the
  installation page shows "All repositories" + read/write code access.
  Per the standing rule ("always look for another means"), the files were
  put in through the GitHub website with the owner's own signed-in
  session: "Add file > Create new file", full paths typed in, exact
  contents pasted, one commit per file ("Add <path>"). README.md was
  EDITED in place (it already existed empty).
- All 10 files verified in the repo tree (commits 9e100b8, f8dd882,
  370b735, e0d6a12, edbd514, b14f9f5, 4521bc7, c5f7818, f256cf3,
  eaeba68). Repo now has 11 commits total.
- README.md was fixed before upload: it said "100% fictional, no real
  names" — that contradicted the owner's 11:02 WAT "Use real name"
  decision. It now says real historical boxers and trainers.
- Android CI started: 10 runs, one per push. Runs #1-9 failed quickly
  (13-33s each) — expected, the project was still incomplete on those
  pushes. Run #10 ("Add settings.gradle.kts", commit eaeba68, 11:19 WAT)
  was IN PROGRESS with the build job running when checked — this is the
  first run on the complete project.
- APK size still NOT measured — waiting on run #10 to finish.

### 7 Dec 2026 ~11:42 WAT — run #10 FAILED in ~20s. No APK, no release.

- Run #10 (Android CI, commit eaeba68 "Add settings.gradle.kts",
  2026-12-07T10:19:14Z, run id 47798943189,
  https://github.com/Alamutu1/title-chase-boxing-legacy/actions/runs/47798943189)
  is the first run on the complete 10-file project — and it FAILED.
- Evidence it finished, fast: the workflow runs list showed its duration
  frozen at "20s" in crawls at both 10:20 UTC and 10:41 UTC; a run still
  in progress would have shown growing elapsed time. Cache-save
  annotations (a post-job step) were already present in the 10:20 UTC
  crawl, so the job had ended within about a minute of starting.
- No `dev` prerelease exists: `get_release_by_tag` (tag `dev`) returned
  404 at 11:21, 11:26, 11:31 and 11:42 WAT, and `list_releases` returned
  `[]` — zero releases in the repo. The workflow never reached the
  release step, so no APK was built or published.
- Failing step NOT determined: the GitHub MCP connector exposes no
  workflow-run or job-log tool, and the crawled run page text only
  contains the Annotations section — the job log itself is not reachable
  from here. The only visible anomalies are the 6 warnings on the run:
  GitHub's cache service was erroring ("Our services aren't available
  right now", "Cache service responded with 400") on the Gradle cache
  restore/save and Gradle 8.7 distribution restore/save, plus
  "setup-java v4 is deprecated, migrate to actions/setup-java@v5".
  A 20s failure on a complete project points at an early setup step
  (checkout / setup-java / setup-gradle / setup-android), not the Gradle
  build itself — the build could not even have started in that time.
  The cache-service outage is the leading suspect, NOT proven as the
  cause. Do not claim a specific failing step without the job log.
- No APK downloaded, no file saved. APK size still NOT measured — do not
  guess it. Phase 2 still gated.
- Next step (parent's): read the job log in the browser (or re-run the
  workflow from the Actions tab — `workflow_dispatch` is enabled — since
  a transient cache-service outage would clear on retry). Consider
  bumping setup-java v4 to v5 in the workflow at the same time. Do NOT
  start a new build or push from this watch task.

### 7 Dec 2026 ~11:50 WAT — run #10 AND run #11 both FAILED at "Set up Android SDK"

- Diagnosis (browser read of the job log): failing step is "Set up
  Android SDK" (android-actions/setup-android@v3), 5s. Exact error:
  `Warning: Failed to find package 'tools'` then `Error: The process
  '/usr/local/lib/android/sdk/cmdline-tools/16.0/bin/sdkmanager' failed
  with exit code 1`. The Gradle build never started (later steps 0s).
- Manual retry run #11 (workflow_dispatch) failed identically in 14s
  at the same step. Reproducible, NOT transient, NOT the project code.
- Cause: setup-android@v3 tries to install the obsolete `tools`
  package, which no longer exists in the SDK repositories. The
  ubuntu-latest runner ALREADY has the Android SDK preinstalled
  (/usr/local/lib/android/sdk), so that step is both broken and
  unnecessary.
- Fix: remove the "Set up Android SDK" step entirely; keep the
  "Install SDK packages" step (sdkmanager platforms;android-34 +
  build-tools;34.0.0). Also bump actions/setup-java v4 -> v5 (v4
  deprecated warning). Local workflow file updated; the same edit
  must be applied to the repo file via the GitHub website (connector
  push still 403). The edit triggers a new run automatically.
- APK size still NOT measured — waiting on the fixed workflow run.

### 7 Dec 2026 ~12:21 WAT — run #12 FAILED in 2m 13s. No APK, no release.

- Run #12 (Android CI, commit c5e8a46 "Fix Android SDK setup step",
  triggered 2026-12-07T10:51Z, run id 47804206895,
  https://github.com/Alamutu1/title-chase-boxing-legacy/actions/runs/47804206895)
  is the first run on the FIXED workflow (broken "Set up Android SDK"
  step removed, setup-java v4 -> v5).
- Evidence it finished: a fresh crawl of the runs list at 11:21 UTC
  shows run #12 with a final duration of "2m 13s". A run still in
  progress would show growing elapsed time. (The individual run page
  crawl stayed stale at 10:51 UTC throughout, so its "In progress"
  text is outdated and is not evidence.)
- No `dev` prerelease exists: `get_release_by_tag` (tag `dev`) returned
  404 at ~11:21 UTC and `list_releases` returned `[]` — zero releases
  in the repo. The workflow never reached the release step, so no APK
  was built or published.
- 2m 13s is too fast for a successful first Gradle build with a cold
  cache (setup-java + setup-gradle + sdkmanager install +
  assembleDebug), so the run failed at an early step, before the build
  completed.
- Failing step NOT determined: the GitHub MCP connector exposes no
  workflow-run or job-log tool, and the crawled run page text only
  contains the Annotations section — the job log itself is not
  reachable from here. Do not claim a specific failing step without
  the job log.
- No APK downloaded, no file saved. APK size still NOT measured — do
  not guess it. Phase 2 still gated.
- Next step (parent's): read the job log in the browser to name the
  failing step, as was done for runs #10/#11.

### 7 Dec 2026 ~12:22 WAT — run #12: BUILD SUCCEEDED, only the release step failed

- Diagnosis (browser read of the job log): the Android build itself
  PASSED. Steps: checkout, JDK 17, Gradle 8.7, Install SDK packages,
  Build debug APK (1m 44s, "Gradle build outcome ✅ assembleDebug"),
  Upload APK artifact (2s) — all green. Run summary confirms an
  **8.61 MB debug APK artifact** was produced.
- Failing step: "Publish dev prerelease" (softprops/action-gh-release
  @v2, 1s). Exact error: `Error: Resource not accessible by
  integration` — HTTP 403 creating the GitHub release. The workflow
  token lacks permission to create releases.
- Cause: permissions, not code. Fix: add `permissions: contents:
  write` to the build job in the workflow, and check the repo's
  Settings > Actions > General > Workflow permissions (flip to
  read/write if it is read-only). Then re-run; the edit triggers a
  new run automatically.
- APK size: 8.61 MB per the run summary (debug APK artifact) — UNDER
  the 10 MB target. Exact byte count to be verified from the
  downloaded artifact; do not treat 8.61 MB as the final measured
  size until verified.

### 7 Dec 2026 ~12:29 WAT — APK VERIFIED: 9,445,016 bytes (9.01 MiB), under the 10 MB target

- CORRECTION: the "8.61 MB" from the run summary was the size of the
  compressed artifact ZIP (9,031,543 bytes), NOT the APK. The APK
  itself, extracted from the run #12 artifact and saved as
  title-chase-debug-apk-v0.1.0.apk, measures 9,445,016 bytes =
  9.01 MiB (9.45 MB decimal). Still under the 10 MB target. Do not
  quote 8.61 MB as the APK size.
- Permission fix applied: workflow commit add2c33 ("Grant release
  permission to workflow") added `permissions: contents: write` to
  the build job; repo Settings > Actions > General > Workflow
  permissions was read-only and was flipped to read and write
  (GitHub confirmed "Default workflow permissions settings saved").
- Run #13 triggered by that commit; in progress at 12:29 WAT.
  Monitor spawned to confirm the `dev` prerelease publishes and
  bring back the download link.

### 7 Dec 2026 ~12:29 WAT — run #13 SUCCEEDED. `dev` prerelease LIVE. PHASE 1 VERIFIED.

- Run #13 (Android CI, commit add2c33 "Grant release permission to
  workflow") SUCCEEDED. The `dev` prerelease now exists, confirmed via
  the GitHub API (`list_releases` + `get_release_by_tag`, 12:29 WAT):
  release id 472196228, tag `dev`, name "Dev build", prerelease,
  created 2026-12-07T11:23:45Z, published 2026-12-07T11:25:35Z
  (12:25 WAT), author github-actions[bot].
- Asset: `app-debug.apk`, size **9,445,016 bytes** — byte-identical to
  the APK verified on disk from run #12. SHA-256:
  cf98dea93eb208311df67426faaed9f4ecf1b11a08e6399ffe14ad710ea07fdd.
  Download count 0 at check time.
- Release page:
  https://github.com/Alamutu1/title-chase-boxing-legacy/releases/tag/dev
- Direct APK download:
  https://github.com/Alamutu1/title-chase-boxing-legacy/releases/download/dev/app-debug.apk
- Note: the crawled Actions runs list was stale (11:21 UTC, showing
  only up to run #12), so run #13's status was confirmed from the
  release itself — the release could only have been created by the
  post-fix run, and no release existed before 12:23 WAT.
- PHASE 1 IS NOW COMPLETE: Kotlin + Jetpack Compose builds cleanly in
  GitHub Actions and the APK publishes to a public download link, at
  9.01 MiB — under the 10 MB target. Phase 2 (game code) is unblocked
  whenever the parent starts it. No new build or push started by this
  monitor.

## Phase 2 — Milestone 1: Core + boxer creation + dashboard

### 7 Dec 2026 ~12:38 WAT — M1 pushed as one snapshot commit c973756

- Owner said "Go" at 12:31 WAT, then corrected the playtest rule at
  12:33 WAT: NO owner playtesting between milestones. The coordinator
  verifies each milestone itself (CI green, APK under 10 MB, flows
  checked as far as possible without a human tester) and keeps going
  milestone to milestone. Only genuinely owner-owned decisions come
  back to him.
- M1 code written by three parallel subagents against a fixed API
  contract, then reconciled by the coordinator (7 compile breaks
  fixed in CreationScreen: Pair field access, limitLbs, missing
  Stance/Difficulty descriptions, Attributes operator get, Fighter
  constructor shape; dashboard unified to theme colours and
  displayNames, trainer/manager read from the model).
- Files (one snapshot commit, `push_files`, 9 files, 45,497 bytes):
  model/Models.kt (12 attributes, Ability, Origin, Trait, Difficulty,
  WeightDivision, Style, Stance, Record, Fighter, Rivalry stub,
  CareerState, newCareer), data/CreationData.kt (40 countries,
  flagEmoji, rollAttributes, talentLabel, weight/height),
  state/GameViewModel.kt (StateFlow<CareerState?>, create/abandon),
  ui/theme/Theme.kt (navy/gold theme + GoldButton, AttributeBar,
  StatTile, SectionTitle, MenuButton, SelectableCard),
  ui/CreationScreen.kt (name, nickname, country, age 18-32, division,
  style, stance, ability, origin with bonuses, traits pick-up-to-2,
  difficulty, live attribute preview, START CAREER),
  ui/DashboardScreen.kt (header, 12 attribute bars, 4 stat tiles,
  10 menu buttons), ui/PlaceholderScreen.kt (later-milestone stub),
  MainActivity.kt (creation -> dashboard -> placeholder navigation),
  app/build.gradle.kts (versionCode 2, versionName 0.2.0,
  + lifecycle-viewmodel-compose 2.8.5).
- Pre-push checks: remote head was 7a9bf86; remote MainActivity.kt
  and app/build.gradle.kts confirmed as the Phase 1 versions (no
  divergence); the 7 new paths confirmed absent remotely.
  BUILD-LOG.md is local-only (not in the repo).
- CI run for commit c973756 in progress at push time. APK size NOT
  measured yet — waiting on the run.

### 7 Dec 2026 ~12:50 WAT — Milestone 1 VERIFIED: CI SUCCEEDED, `dev` prerelease updated

- Run for commit c973756 ("Milestone 1: core model, boxer creation,
  dashboard") SUCCEEDED. Evidence: the commit checks page showed the
  build job started 2026-12-07T11:44:25Z, and the `dev` prerelease
  asset was replaced — `get_release_by_tag` (tag `dev`, 12:48 WAT)
  shows asset `app-debug.apk` size **9,543,819 bytes**, created
  2026-12-07T11:47:02Z, updated 2026-12-07T11:47:03Z (12:47 WAT).
  Release id 472196228, published_at unchanged (2026-12-07T11:25:35Z).
  The GitHub MCP connector exposes no workflow-run tool, and the
  crawled Actions runs list was stale (11:21 UTC), so the run number
  and per-step status were not directly observed — the updated release
  asset is the proof the build + publish steps completed.
- APK downloaded and saved as
  title-chase-debug-apk-v0.2.0.apk, verified on disk: **9,543,819
  bytes = 9.10 MiB (9.54 MB decimal)**, byte-identical to the release
  asset size. SHA-256:
  e2d56da4d74bd7772e5a90f4ee996561f88fc51438c9f70694e5bd95bc262b38.
  `file` confirms a valid Android package (APK).
- UNDER the 10 MB target (10,485,760 bytes) with 941,941 bytes
  headroom. Growth vs Phase 1 hello-world APK: +98,803 bytes
  (+1.0%). Download:
  https://github.com/Alamutu1/title-chase-boxing-legacy/releases/download/dev/app-debug.apk
- MILESTONE 1 IS NOW COMPLETE: core model, boxer creation screen and
  dashboard build cleanly in GitHub Actions and publish to the public
  download link. No new build or push started by this monitor.

### 7 Dec 2026 ~13:00 WAT — M2 pushed as one snapshot commit 5ec637d

- M2: Advance Month + rankings + news. Three parallel subagents
  (roster/sim, screens, Advance Month wiring), reconciled by the
  coordinator.
- Files (one snapshot commit, `push_files`, 10 files, 86,113 bytes):
  model/World.kt (RosterFighter, NewsKind, NewsItem, WorldState,
  MonthSummary), data/Roster.kt (300 real historical heavyweights:
  60 with real confidently-known records, 240 with deterministic
  generated records clearly marked as simulation data, not
  historical fact; belts computed in code — top 4 hold WBC/WBA/IBF/
  WBO, others regional by country; retired = peak ended before
  1960; HOF = the 20 legends), sim/WorldSim.kt (generateWorld Jan
  1960 + 3 seeded news items; advanceWorld simulates 8 bouts/month,
  rating moves, 2-4 result news items, newest 30 kept),
  ui/RankingsScreen.kt (tabs Rankings/Retired/HOF/Records/Lineage,
  org filters incl. RING top-10, rank ranges, pinned YOU card),
  ui/CareerScreen.kt (Fights/Boxrec/Rivals tabs, auto-written bio),
  ui/NewsScreens.kt (Personal News + Boxing News),
  ui/MonthSummaryScreen.kt, state/GameViewModel.kt (world StateFlow
  + advanceMonth: ageing, +10 condition, -$200 living expenses,
  followers drift, world sim), MainActivity.kt (menu wiring for the
  5 new destinations), app/build.gradle.kts (versionCode 3, 0.3.0).
- Reconciliation: the wiring agent assumed WorldState.news was
  List<String> and wrote takeLast(3); the world agent's news is
  List<NewsItem>, newest-first. Fixed to take(3).map { headline }.
  Roster verified by count: 300 entries (60 k + 240 r), no duplicate
  names. All screen API references grep-checked against the model.
- Pre-push check: remote head matched the M1 sync record (c973756).
- CI run for commit 5ec637d in progress at push time. APK size NOT
  measured yet — waiting on the run.

### 7 Dec 2026 ~13:07 WAT — Milestone 2 RUN #17 FAILED. No M2 APK, no release update.

- Run #17 (Android CI, commit 5ec637d "Milestone 2: Advance Month,
  rankings, news", run id 47815727840,
  https://github.com/Alamutu1/title-chase-boxing-legacy/actions/runs/47815727840)
  FAILED. Checks page: "build failed Dec 7, 2026 in 2m 18s" (runs list
  shows 2m 22s total). 1 error and 11 warnings.
- The single error annotation is only "Process completed with exit
  code 1" on the build job — no compile error text is visible in the
  annotations. The 11 warnings are all GitHub cache-service errors
  ("Our services aren't available right now", "Cache service responded
  with 400") on Gradle cache restore/save and Gradle 8.7 distribution
  restore/save — the same cache-service warnings seen on failed run
  #10. Those are warnings, not the recorded error, and this run lasted
  2m 18s (vs 20s for run #10), so the build itself ran before failing.
- Failing step NOT determined: the job log is not reachable from here
  (the crawled run page only contains the Annotations section; a fetch
  of the job page failed with a network error). Do not claim a specific
  failing step without the job log.
- `dev` prerelease UNCHANGED: `get_release_by_tag` (tag `dev`, ~13:05
  WAT) still shows the M1 asset `app-debug.apk`, size 9,543,819 bytes,
  created 2026-12-07T11:47:02Z. The workflow never reached the release
  step, so no M2 APK was built or published.
- No APK downloaded, no file saved. APK size NOT measured — do not
  guess it. Milestone 2 is NOT verified.
- Next step (parent's): read the job log in the browser to name the
  failing step (as was done for runs #10/#11/#12), fix the cause, and
  push a fix — the fix commit triggers a new run automatically. Do NOT
  start a new build or push from this watch task.

### 7 Dec 2026 ~13:20 WAT — Milestone 2 VERIFIED: fix commit 937cc409, CI green, APK 9,609,414 bytes

- Diagnosis (browser read of the run #17 job log): single Kotlin compile
  error, failing step "Build debug APK":
  `MonthSummaryScreen.kt:64:37 Operator '==' cannot be applied to
  'kotlin.Long' and 'kotlin.Int'` — `summary.moneyChange` is Long
  (World.kt:62) compared with `== -200`. The `>= 0` on line 67 is fine
  (literal adapts to Long for compareTo); only `==` fails because it
  maps to `equals(Any?)`.
- Fix (commit 937cc409, "Fix M2 compile error: compare Long moneyChange
  to -200L", pushed via the GitHub connector, blob SHA confirmed before
  push): line 64 `== -200` -> `== -200L`. Repo path confirmed as
  `app/src/main/java/com/titlechase/boxinglegacy/ui/MonthSummaryScreen.kt`
  (the log's `boxing/legacy` rendering was an artifact).
- Grep of ALL M2 files for the same error class: Long fields are cash,
  netWorth, moneyChange, startingCash. Only line 64 used `==`/`!=`
  against a Long. `conditionChange` is Int, so `== 0` is fine. No other
  fix needed.
- Verification: the `dev` prerelease asset updated 2026-12-07T12:14:19Z
  (after the 12:12:18Z fix commit) to **9,609,414 bytes**. APK
  downloaded as title-chase-debug-apk-m2.apk and verified on disk:
  **9,609,414 bytes = 9.16 MiB (9.61 MB decimal)**, SHA-256
  a006be5d29fc4ff90491d4e054f728d1f3ef90419f0669718cef871b1a579b31.
  UNDER the 10 MB target with 876,346 bytes headroom. Growth vs M1:
  +65,595 bytes (+0.7%). Download:
  https://github.com/Alamutu1/title-chase-boxing-legacy/releases/download/dev/app-debug.apk
- MILESTONE 2 IS NOW COMPLETE: Advance Month loop, 500-fighter living
  division rankings, Personal + Boxing News, Career Statistics. Next:
  Milestone 3 (fights).

### 7 Dec 2026 ~13:32 WAT — Milestone 3 pushed (fights), CI run #26 RED

- M3's 8 files pushed one-by-one (head ab2d03fc, "Milestone 3: version
  0.4.0"): model/Fight.kt, sim/FightSim.kt, ui/FightScreens.kt,
  ui/LiveFightScreen.kt, ui/FightResultScreen.kt, state/GameViewModel.kt
  (fight flow), MainActivity.kt (fight navigation), app/build.gradle.kts
  (version 0.4.0).
- CI run #26 RED: `compileDebugKotlin FAILED` in FightResultScreen.kt
  lines 230 and 235 — local function `compuRow` called Row and Text
  without a @Composable annotation.

### 7 Dec 2026 — Milestone 3 fix VERIFIED (commit 33bdeb18)

- Fix: added @Composable before `fun compuRow(` in FightResultScreen.kt.
  Grep of all M3 files for the same error class found no other instance
  (`coachAdvice` in FightScreens.kt:442 is a pure String function).
- Single-file push (the one allowed exception to the snapshot rule for
  unblocking a red build), commit 33bdeb18.
- Verification: the fix commit's CI check is `build | completed | success`;
  dev APK downloaded and measured at **9,724,102 bytes (9.27 MiB)**,
  SHA-256 a8e287b5fb34d227aace6ad30f31a1ecf281fa71992e2558e9e29c4f766f0e46,
  UNDER the 10 MB target. Download:
  https://github.com/Alamutu1/title-chase-boxing-legacy/releases/download/dev/app-debug.apk
- Style work (owner: fighters' stats and skills must matter in the ring):
  FightSim now reads Style — Slugger +damage/-evasion, Out-Boxer
  +accuracy/+evasion/-damage, Counter-Puncher +counter chance,
  Boxer-Puncher balanced — plus style commentary lines and styles shown
  on the live fight screen. Roster check (300 fighters): zero duplicate
  full 12-attribute profiles; attribute spread widened 6 to 9 and style
  mods strengthened in Fight.kt toOpponent. No origin-based stat shaping
  (no fair basis). Style changes ride with the M4 snapshot push.

### 7 Dec 2026 — Milestone 4 built (camps, finance, rivalries + owner additions)

- New: model/Training.kt (camp focuses/lengths/incidents, trainer tiers,
  corner staff, injuries), model/Media.kt (impromptu interviews, press
  conferences, fan buzz), model/Finance.kt (sponsors, gym levels),
  sim/CampSim.kt, ui/CampScreens.kt, ui/FinanceScreens.kt,
  ui/InterviewScreens.kt, ui/RivalriesScreen.kt.
- Changed: model/Models.kt (trainer/cutman/doctor/sponsors/gym/injury/
  streak fields), model/World.kt (MonthSummary interview + notes),
  model/Fight.kt (FightSession cut/hype/pressDone), sim/FightSim.kt
  (cuts: +10% damage while cut, doctor stoppage unless Elite cutman),
  state/GameViewModel.kt (advanceMonth money/staff/sponsors/injury/
  ageing/trainer-leaving/impromptu roll; camps, hiring, press, buzz,
  sponsors, retire), ui/FightScreens.kt (trainer corner lines, doctor
  advice), ui/CareerScreen.kt (retire button, real win streak),
  ui/DashboardScreen.kt (BUY renamed to Training Camp),
  ui/MonthSummaryScreen.kt (money breakdown, notes, interview hint),
  MainActivity.kt (new screens + press-conference routing),
  app/build.gradle.kts (version 0.5.0).
- Delivered as ONE snapshot push per the new delivery rule.

### 7 Dec 2026 — Milestone 4 fix VERIFIED (commit ae1b134)

- CI run #28 RED: `compileDebugKotlin FAILED` in sim/FightSim.kt —
  `playerStyle` (line 252) and `oppStyle` (line 255) used before they were
  declared (lines 281-282). Fix: moved both declarations above the style
  commentary block (now lines 249-250). Grep of all M3/M4 files for the
  same error class found no other instance (16 scan candidates were all
  false positives: named arguments, loop variables, property access,
  sibling-scope shadows).
- Single-file push (the one allowed exception to the snapshot rule for
  unblocking a red build), commit ae1b134.
- Verification: the fix commit's CI run completed and the dev prerelease
  asset refreshed at 13:39:21 GMT with a new size — the workflow publishes
  the asset only after the build job succeeds. Dev APK downloaded and
  measured at **9,806,022 bytes (9.35 MiB)**, SHA-256
  66e3af9683f9e88d5bd49184f39b53068baa1cc13fdf619df1433c34597a4cdf,
  UNDER the 10 MB target with 679,738 bytes headroom. Download:
  https://github.com/Alamutu1/title-chase-boxing-legacy/releases/download/dev/app-debug.apk
- MILESTONE 4 IS NOW COMPLETE: training camps, finance, rivalries,
  trainers (Rookie-Legendary), corner team (cutman/doctor), impromptu
  interviews, press conferences, fan buzz, injuries/ageing/retirement,
  plus style effects in the fight sim. Next: Milestone 5.

### 7 Dec 2026 — Milestone 5 pushed (version 0.6.0), CI run #30 RED — diagnosis pending

- New: model/Competitions.kt (belts, tournament/cup/Nations states,
  promoter pool, judges pool, legacy score, stable, dynasty, amateur),
  sim/CompetitionSim.kt (simBout, initialBelts, topFighters,
  bestFromCountry), state/SaveManager.kt (3 file-based JSON save slots),
  ui/FightView2D.kt (2D fight view + HighlightReel2D),
  ui/Milestone5Screens.kt (Competitions, Dynasty & Legacy, Save/Load,
  Amateur Career, Ring Walk, My Stable, Promoter).
- Changed: model/Models.kt (Attributes.highestKey), model/World.kt
  (WorldState.belts), model/Fight.kt (FightSession moraleBoost/judges,
  FightOutcome judgeNames/judgeScores), sim/FightSim.kt (ring-walk
  morale in round 1, per-judge lean in scoring, judge names/scores in
  outcome), sim/WorldSim.kt (belts assigned from day one),
  state/GameViewModel.kt (competition calendar in advanceMonth, belt
  transfers in finishFight, promoter cuts, entrance morale, amateur
  bouts + Olympics, dynasty retirement, stable, rematch demands,
  retired trainer/promoter mode, save/load), ui/FightResultScreen.kt
  (HighlightReel2D wired in), ui/LiveFightScreen.kt (FightView2D wired
  in), ui/DashboardScreen.kt (6 new menu entries), MainActivity.kt
  (7 new screens wired; Career retire now opens Dynasty),
  app/build.gradle.kts (version 0.6.0, versionCode 6).
- Delivered as ONE snapshot push per the delivery rule: 35 files,
  commit a95df613f1de505e291d625ccf36286fa5b66d20.
  Sync record updated (3rd entry).
- Pre-push checks: branch head verified ae1b134; all 5 new M5 files
  confirmed absent remotely; local FightSim.kt diffed against head —
  only M5 changes (moraleBoost/judges); other paths' sync base aafee4c,
  head changed only FightSim.kt since. No divergence.
- CI run #30 RED: https://github.com/Alamutu1/title-chase-boxing-legacy/actions/runs/47838047009
  — "Process completed with exit code 1", 1 error + 10 warnings. The
  warnings are GitHub cache-service failures ("Our services aren't
  available right now", cache 400s) — infra noise. The actual error is
  in the job log, which could NOT be read from this session: no
  connector tool exposes workflow logs, and the GitHub API jobs
  endpoint returned 403. Static audit of all M5 changes found no
  compile error (constructors, enum entries, imports, same-package
  sim helpers all checked). Next step: read the job log via a live
  browser task and fix the exact error, or re-run — the cache outage
  at 14:07-14:11 UTC may itself have broken the build.
- MILESTONE 5 IS NOT VERIFIED YET: no green CI, no APK measured.

### 7 Dec 2026 ~15:26 WAT — Milestone 5 fix VERIFIED (commit cf1207e9)

- Diagnosis (browser read of the run #30 job log, commit a95df61):
  four Kotlin compile errors, failing step "Build debug APK":
  `MainActivity.kt:164:25` — `List<SaveManager.SaveInfo?>` passed
  where `List<SaveManager.SaveInfo>` was expected; `FightSim.kt:38:18`
  Unresolved reference 'Judge'; `FightSim.kt:38:27` Cannot infer type
  (consequence of the missing Judge); `FightSim.kt:698:43` Unresolved
  reference 'JUDGE_POOL'. Real code errors, not infra (11 warnings
  were cache-service/Node.js noise only).
- Root cause: FightSim.kt used `Judge` and `JUDGE_POOL` (both defined
  in model/Competitions.kt, package
  `com.titlechase.boxinglegacy.model`) without importing them — the
  M5 author imported the other model types but missed these two.
  GameViewModel.listSaves declared a nullable return type
  `List<SaveManager.SaveInfo?>` while SaveManager.listSaves returns
  non-null `List<SaveInfo>` (it filters empty slots internally), and
  the doc comment wrongly claimed nulls.
- Fix (single-file push, the allowed red-build exception, commit
  cf1207e92b47447a0e0231c7968b07004b3fc4d2, 2 files): added
  `import com.titlechase.boxinglegacy.model.JUDGE_POOL` and
  `import com.titlechase.boxinglegacy.model.Judge` to FightSim.kt;
  changed GameViewModel.listSaves return type to
  `List<SaveManager.SaveInfo>` and fixed its comment. No duplicate
  Judge/JUDGE_POOL invented. Pre-push checks: branch head verified
  a95df61; both remote files' blob SHAs matched the local pre-fix
  content exactly (FightSim b8595c37, GameViewModel 908c1c2b) — no
  divergence. Sync record updated (4th entry).
- Grep of all M5 files for the same error class: every other use of a
  Competitions.kt type (BeltOrg, CompetitionState, DynastyState,
  Promoter, StableFighter, AmateurBoutResult) is properly imported in
  its file; the only other `List<...?>` is a legitimate nullable
  `mutableStateOf` in Milestone5Screens.kt. No further fix needed.
- Verification: the `dev` prerelease asset refreshed at 14:22:08Z
  (after the ~14:19Z fix push) to **9,904,326 bytes** — the workflow
  publishes the asset only after the build job succeeds. APK
  downloaded as title-chase-debug-apk-v0.6.0.apk and verified on disk:
  **9,904,326 bytes = 9.45 MiB (9.90 MB decimal)**, SHA-256
  c3c4c9c370ee76349a65d132276b7c860f408536175701070677ed334d278e02,
  `file` confirms a valid Android package. UNDER the 10 MB target
  with 581,434 bytes headroom. Growth vs M4: +98,304 bytes (+1.0%).
  Download:
  https://github.com/Alamutu1/title-chase-boxing-legacy/releases/download/dev/app-debug.apk
- MILESTONE 5 IS NOW COMPLETE: competitions (belts, Champions
  Tournament, Knockout Cup, Nations Cup with the staggered calendar),
  dynasty (son inherits, trainer/promoter post-career), 3 file-based
  save slots, gym/stable, promoter, judges with per-judge lean,
  legacy score/Hall of Fame, ring walk, amateur career + Olympics,
  2D fight view. All Phase 2 milestones (M1-M5) are now verified
  green with APKs under 10 MB.

### 7 Dec 2026 ~15:40 WAT — APK rename + launcher icon + app label: STAGED LOCALLY, pushes BLOCKED (connector 403)

- Owner feedback (screenshot of his Downloads): the downloaded file shows
  "app-debug.apk" instead of the game name, and the install dialog shows
  the default Android robot icon because no launcher icon was ever set.
  Owner also asked for "Boxing" in the app name shown on the phone.
- RENAME (ready, not pushed): app/build.gradle.kts gains an
  `applicationVariants` block setting
  `outputFileName = "Title-Chase-Boxing-Legacy.apk"` (version stays
  0.6.0 / versionCode 6); .github/workflows/android.yml gains the new
  path in BOTH the "Upload APK artifact" and "Publish dev prerelease"
  steps. Pre-push checks: remote head still cf1207e9; workflow remote
  content verified by blob SHA (ca16bf85) — local file was rebuilt from
  the remote base so the push diff is exactly the two path lines
  (the local copy had 7 extra blank lines, removed). build.gradle.kts
  remote is still 0.5.0 — the M5 snapshot push never actually included
  it (its 34 paths omit build.gradle.kts despite the M5 log entry
  claiming 0.6.0), so this push also carries the intended 0.6.0 bump;
  verified by blob SHA (remote 0.5.0 content hashes exactly to
  aa70c6d8). No divergence beyond that intended bump.
- ICON (ready, not pushed): artwork
  icon-work/media-generation-title-chase-icon-0-8e8b8834-b8f7-46e0-9689-ef3ef329748a.webp
  (1600x1600, gold belt + red gloves on navy) converted to PNG.
  The artwork's own corners are WHITE (rounded-square on white) — flood-filled
  from the corners with the artwork's own navy #06173A before scaling,
  verified by eye (xxxhdpi icon checked: gold belt, red gloves, navy,
  no white corners). Created: mipmap-mdpi/hdpi/xhdpi/xxhdpi/xxxhdpi
  ic_launcher.png (48/72/96/144/192), ic_launcher_round.png (circular
  crop, transparent corners), ic_launcher_foreground.png (108/162/216/
  324/432, artwork at 72% centred on transparent, inside the 66dp safe
  zone); mipmap-anydpi-v26 ic_launcher.xml + ic_launcher_round.xml
  (adaptive icon, background @color/ic_launcher_background);
  values/ic_launcher_background.xml (#06173A). Manifest gains
  android:icon="@mipmap/ic_launcher" and
  android:roundIcon="@mipmap/ic_launcher_round".
- LABEL (ready, not pushed): AndroidManifest.xml android:label
  "Title Chase" -> "Title Chase Boxing". File name, package name and
  README/repo title unchanged.
- BLOCKED — connector 403, four attempts: `github push-files` for the
  rename (2 files) failed at tree creation every time —
  `failed to create tree: POST .../git/trees: 403 Resource not
  accessible by integration` — at ~15:30, ~15:32, ~15:37 and ~15:40 WAT.
  Same failure class as 11:05/11:11 WAT today; the connector route
  worked as recently as the M5 fix push (~14:19Z). NOTHING was pushed:
  remote head is still cf1207e9, no CI run triggered, no release
  changed. The sync record was correctly NOT advanced.
- SECOND BLOCKER — binary files: `push_files` accepts UTF-8 only, so
  the 15 icon PNGs can NEVER go through the connector. They need the
  GitHub website upload route (browser task in the owner's signed-in
  session, "Add file > Upload files", as used for the scaffold at
  11:19 WAT), or another means. The text files (manifest, adaptive
  XMLs, color XML, the 2 rename files) can go via the connector once
  its write access recovers — but the manifest + adaptive XMLs must
  NOT be pushed before the PNGs exist remotely, or the build goes red
  on missing resources.
- NEXT: when the connector recovers, push the 2 rename files first,
  verify CI green + new download link, then upload the icon PNGs via
  the website and push the manifest/XML text files, verify CI green +
  APK under 10 MB + icon/label present in the APK. Until then the live
  download is still the old link:
  https://github.com/Alamutu1/title-chase-boxing-legacy/releases/download/dev/app-debug.apk
  (M5 APK, 9,904,326 bytes, 9.45 MiB).

## v2 (0.7.0) — owner playtest feedback build, 7 Dec 2026

Owner go-ahead 7 Dec ~16:44 WAT ("You can go ahead and make the v2
now."). All 21 feedback items + the knockdown/count/bell briefs +
the 6 approved unique features, in one snapshot push. Version bump:
0.6.0/versionCode 6 -> 0.7.0/versionCode 7.

### 1. Continue / Load bug — cause and fix
- CAUSE (diagnosed in code, not guessed): `GameViewModel._career`
  starts null on every launch, and `MainActivity.TitleChaseApp`
  sent `career == null` straight to `CreationScreen`. Nothing on
  launch ever called `listSaves()` / `loadGame()`, and the Saves
  screen was only reachable from the dashboard menu, which needs a
  career in memory. The save files themselves were sound
  (`openFileOutput`, internal files dir, persists across quit).
  So a returning player with a valid save was forced to create a
  new career. The owner's save file was never deleted or
  overwritten by anything in this build.
- FIX (`MainActivity.kt` rewritten): launch flow is Splash ->
  Story intro (first launch ever) or Start Choices (later launches
  with saves) -> creation/dashboard. `StartChoicesScreen` offers
  CONTINUE (most recently played career, by `savedAt`, manual
  slots + autosave) and LOAD GAME (the 3 slots) whenever ANY save
  exists; creating a new career is never the only option. The
  Saves screen is reachable with no career in memory, and its Back
  returns to the choices. Trace verified in code: save -> quit ->
  relaunch -> splash (tap) -> Continue appears -> `loadGame(slot)`
  restores boxer, money, month, rankings from the saved JSON.

### 2. Autosave + save hardening
- `SaveManager.kt`: `AUTOSAVE_SLOT = 0` (never listed among manual
  slots); atomic `save()` (temp file + rename, fallback direct
  write, returns Boolean); `CURRENT_VERSION = 1` with a version
  guard on load; `listSaves()` through `readSaveInfo()` with
  `optLong("savedAt")`; `loadAutosaveInfo()`; `importRaw()`
  (validates v <= 1 + career + world, lands in the autosave slot);
  `readRaw()` for export. `careerFromJson` reads every field with
  `opt*` defaults, so old saves load.
- `GameViewModel.autosave()` writes slot 0 and sets "✓ Autosaved".
  Hooks: after every fight result (`finishFight`), after every
  Advance Month, and on `onPause`/`onStop` in `MainActivity`.
  Manual slots untouched. `FileProvider`
  (`com.titlechase.boxinglegacy.fileprovider`, `res/xml/file_paths.xml`,
  cache-path) added to the manifest for Settings export; import
  validates before landing in the autosave slot.
- `FightRecord` JSON extended with `rounds` and `purse`.

### 3. Splash + intro
- `ui/IntroScreen.kt`: `SplashScreen` on EVERY launch — full
  screen navy, gold trim frame, soft gold glow, belt art 180dp,
  "TITLE CHASE" 44sp Oswald Bold gold + "BOXING LEGACY" 24sp,
  one rotating hype line (5 lines, `GameSettings`
  `splash_line_index`), pulsing "TAP TO CONTINUE". NO timer, NO
  auto-advance (owner correction 16:36 WAT): it stays until the
  player taps; the tap handler covers the whole screen with a
  `done` guard; music keeps playing through the tap.
  `StoryIntroScreen` (first launch only): 4 story lines +
  TAP TO START. `StartChoicesScreen` (later launches): CONTINUE /
  LOAD GAME / NEW CAREER + music toggle. `intro_seen` flag in
  SharedPreferences.

### 4. Music + toggle + bell
- Original loop `res/raw/title_chase_theme.ogg` (92,222 bytes,
  50 s, 22050 Hz mono OGG Vorbis, Am7-Fmaj7-Cmaj7-G pads + bell
  melody + soft bass + feedback-delay reverb, crossfaded seam,
  composed in code by `tools-compose-music.py`, no licensed music).
  `MusicManager` (MediaPlayer loop, base volume 0.35 x user %,
  swell from 0.35 to 1.0 in ~2 s on the splash, every call
  guarded). Plays on intro/menu/dashboard, quietly under fights.
- Toggle: clear speaker button on the splash, story intro,
  start choices, dashboard AND Settings; persisted
  (`music_enabled`, default ON); off stops immediately, on
  resumes immediately, no restart (`MainActivity` holds the
  state and passes `toggleMusic` down). Verified by code trace.
- Bell: original `res/raw/bell.ogg` (7,922 bytes, 2.0 s, sine
  partials 660 Hz + 1.51x/2.51x/3.76x/5.40x, 5 ms fade-in,
  `tools-compose-bell.py`). `SoundEffects.playBell` at 0.9 x
  Sound Volume — louder than music, independent of the music
  toggle (rings with music off). Rings on `FightAction.BELL`
  lines: opening bell ("DING! The opening bell rings — the
  fight is on!", first line of round 1), every round start, every
  round end ("The bell ends round N — back to the corners!"),
  final bell ("The final bell! The fight goes to the judges!").
  No bell on a mid-round stoppage. Sound Volume slider in
  Settings (`sound_volume_pct`, default 100), distinct from music.

### 5. Fight scene — auto-scroll, matching visuals, knockdowns, count
- `LiveFightScreen`: `LazyColumn` + `LazyListState`, reveals one
  line at a time at the persisted Commentary Speed (Normal
  1400 ms), auto-scrolls to the newest line, pause/resume
  button, six speed pills. Header "🔔 ROUND X OF N" + big round
  clock (time of the newest line, never its own timer) + "Plan:
  {strategy}". Stamina tiles side by side with % + bar +
  stamina word + health status (STUNNED when health <= 30,
  TIRING when stamina < 40).
- One event stream: `FightSim` tags every line with a
  `FightAction`; `FightView2D` draws exactly that action (jab /
  cross / hook / uppercut / body shot / combination / counter =
  attacking glove extends; block = both gloves up; dodge = lean
  back; clinch = fighters converge; knockdown/KO/TKO = flat on
  the canvas + star; cut = red drop). Code-trace verified: a jab
  event shows a jab, a knockdown shows a fall.
- KNOCKDOWN TUNING (`sim/FightSim.kt`): old hard rule (big punch
  + health <= 35 -> KD, -12 health) replaced by a per-landed-punch
  chance: base 0.045 big / 0.006 normal x (0.6 + power/100) x
  (1.6 - victimChin/100) x (1.0 + (100 - victimHealth)/100) x
  punch multiplier (UPPERCUT 1.4, HOOK 1.2, COMBINATION 1.1,
  CROSS/COUNTER 1.0, JAB 0.6, BODY_SHOT 0.5) x
  (1 + (killer-50)*0.004), Glass Jaw x1.5, Iron Chin x0.5
  (opponent traits read off chin: >= 88 x0.5, <= 45 x1.5),
  clamped 0.002..0.20. Fall costs -8 health. 3 KDs in a round =
  TKO (wave-off after a beaten 3rd count).
- CUTS + SWELLING, both sides now (old: player cut only,
  opponent never): big punch on a worn-down fighter (health <
  80), 3% chance, +10% damage while cut, doctor stoppage at
  health < 30 + 25% roll (Elite cutman blocks it for the player
  only). Swelling: big punch on a hurt fighter (health < 50),
  4% chance, -0.03 hit chance for the rest of the fight.
- REFEREE COUNT: `FightAction.COUNT` added. Every knockdown
  generates, in the same lines stream: "Down he goes!" /
  "Down you go!", then one COUNT line per number reached
  ("The referee counts... 1...", "2...", ...), then "HE BEATS
  THE COUNT AT {n}!" (HURT, big) + wobbly line, or "HE'S NOT
  GETTING UP — 10! KNOCKOUT!" (KNOCKOUT, big, endReason
  "knockout"). Beat chance = 0.62 + (chin-60)*0.006 +
  (heart-60)*0.006 + (recovery-60)*0.003 + health*0.003 -
  0.20 per extra KD this round, clamped 0.10..0.95. Rise-at =
  10 - round(beatChance*6) +/- 1, clamped 3..9. Beating it
  costs -5 health, -10 stamina. Badly hurt after rising
  (health < 25): corner/doctor check shown either way — player
  + Elite cutman steadies him, else 35% corner stops it; opponent
  35% towel, else "His corner lets him go on — but the doctor
  is watching closely." Big-number overlay in `LiveFightScreen`
  (digit parsed from the same revealed line, 64sp + count*6sp
  Oswald, "THE COUNT" label, big-moment colour) + referee
  figure drawn beside the downed man in `FightView2D`.
  Count-out KO fixed in `playRound`: `playerWon` now also checks
  `updated.countOut || updated.oppStopped` (a count-out or a
  referee/doctor/corner stoppage ends with opp health > 0; the
  old formula would have recorded those wins as losses).
  Recovery between rounds is skipped when the fight ended (a
  KO'd man no longer regains health to 5). `FightOutcome` /
  `FightSession` gained player/opp knockdowns, cuts, swelling,
  `countOut`, `playerCountOut`, `oppStopped`, `lastRiseAt`,
  `lingeringInjury`. `FightResultScreen` gained "The Fight Story"
  (KD/count/injury lines from the outcome's real numbers only).
  `finishFight` computes the lingering injury (player cut ->
  25%, swelling only -> 15%, always CUT_EYE 1 month, only if no
  injury already) and extends the Boxing News result body with
  the fight story ("dropped twice, beaten at the count of 9",
  "counted out at 10", "cut over the left eye").
- HURT ESCALATION / CORNER / CROWD / REFEREE STOPPAGE (Round 2
  screenshot, own wording throughout): health crossing 50 then
  30 fires a hurt line once per threshold per fighter per fight;
  corner shouts (25% on a big punch landing on a hurt man);
  crowd lines (30% on big punches, new CROWD_LINES); referee
  stoppage when a big punch leaves a previously-knocked-down
  fighter at health 1-10 ("The referee steps in — he cannot
  defend himself any more!", TKO).
- BALANCE CHECK — headless sim `tools/fight-sim.py` (500 fights
  each, NORMAL, 10 rounds, NATURAL), before vs after:
  - slugger-vs-weak-chin: OLD 52.8% fights w/ KD, 0.77 KD/fight
    (0.60 on opp); NEW 68.8%, 1.03/fight (0.64 on opp),
    count-outs 22.0% of fights, beat-the-count 78.6%,
    injuries 22.4%, lingering 2.2%.
  - average-vs-average: OLD 32.0%, 0.48/fight; NEW 66.4%,
    1.03/fight, count-outs 12.0%, beat 88.3%, injuries 21.6%.
  - featherfist-vs-iron-chin: OLD 12.8%, 0.19/fight (0.06 on
    opp); NEW 46.2%, 0.62/fight but only 0.18 KD on the
    iron-chinned opp per fight, count-outs 5.6%, beat 91.0%.
  - slugger-vs-iron-chin: OLD 18.6%, 0.27/fight (0.00 on opp);
    NEW 50.8%, 0.69/fight (0.20 on opp), count-outs 8.8%.
  A slugger fight usually has a knockdown; a feather-fist almost
  never drops an iron chin; injuries stay a small minority
  (~1 in 5 fights shows a cut or swelling; ~1 in 50 leaves the
  player with a lingering cut eye).

### 6. Distinct section graphics + colourful rule
- `SectionId` enum + `SectionHeader` + `SectionCard` +
  `ScreenScaffold` in `ui/theme/Theme.kt`: one shared dark navy
  base, per-section accent / onAccent / tinted background /
  2-letter glyph / tagline / header style (BANNER/STRIP/PLATE).
  Every major screen wrapped in `ScreenScaffold` (scrollable
  content + FIXED gold "← BACK" button at the bottom, outside
  the scroll area) + its `SectionHeader`. No-Back screens, by
  design: LiveFight (a round in progress), Corner (between
  rounds), Interview/PressConference/MonthSummary/FightResult
  (forward-only flow screens with CONTINUE/answer buttons),
  WeighIn Back = Cancel (same action). CreationScreen wired to
  CREATION (gold) + section background.
- Colours: Dashboard gold #F2C230; Training orange #FF8A3D;
  Fight red #FF5252; Rankings sky #4FC3F7; Finance emerald
  #2ECC71; News magenta #EC407A; Competitions purple #AB47BC;
  Dynasty silver #CFD8DC; Saves teal #26A69A; Amateur lime
  #9CCC65; Stable tan #BCAAA4; Promoter cyan #00E5FF; Ring Walk
  rose #F48FB1; Creation gold; Feed indigo #5C6BC0; Posters deep
  orange #FF7043; Timeline deep purple #7E57C2; Goals green
  #43A047. Training vs Finance are unmistakably different:
  Training is orange on a warm dark-brown tint with camp cards
  and diary; Finance is emerald on a dark-green tint with a
  money-grade plate and 12 functional tabs. Gold titles, green
  money, red danger/retire, gold selected tabs/filters, medal
  gold/silver/bronze in records, player row highlighted.
- Dashboard rewritten: full name "TITLE CHASE" + "BOXING LEGACY"
  in gold Oswald (26sp + 13sp letterspaced) with month/year,
  music toggle + Settings gear in the title row; save-notice
  line (auto-clears 4s); Next-step banner from real state;
  fighter card (nickname + name, record, age/style/stance/
  division, belts, talent, trainer + REAL camp bonus +
  specialty, manager); 12 attributes in 2 columns
  (`AttributeBarCompact`, colour by value tier); 4 stat tiles
  (Net Worth compact, Condition, Rank, Followers); grouped menu
  (FIGHT NIGHT / YOUR CAREER / THE WORLD / GAME) with big 64dp
  buttons in each destination's section colour + glyph.
- Settings screen (new `ui/SettingsScreen.kt`): Commentary
  Speed (6 options), Font Size (5 options), Music toggle +
  volume slider, Sound Volume slider (bell/crowd, distinct from
  music), Career (START A NEW FIGHTER / SHARE MY SAVE FILE /
  LOAD A SAVE FILE), "Title Chase v0.7.0 (build 7)", autosave
  note. Every control real.
- Fonts: Oswald Bold + SemiBold (Google Fonts, OFL, from
  github.com/google/fonts, instanced + subset to U+0020-007E,
  U+00A0-00FF, U+2000-206F), `oswald_bold.ttf` 23,276 bytes +
  `oswald_semibold.ttf` 23,340 bytes = 46,616 bytes total.
  `OswaldFamily` + `TitleChaseTypography` in Theme.kt: Oswald
  for display/headline/title/label (headings, buttons, big
  numbers app-wide), system sans for body. Main title gold
  with shadow via `titleTextStyle()`.

### 7. Personal News / Boxing News / Awards
- Personal News rewritten (`ui/NewsScreens.kt`, 1,190 lines):
  identity card, WHERE YOU STAND (dynamic prose from real
  state), RANKINGS card, NEXT FIGHT (or where to book one),
  WORD FROM YOUR CORNER (real trainer quote + Trainer Journey
  bond line), RIVALRIES card (top rival, SETTLED badge),
  THIS MONTH life events (real events only), LAST FIGHT (from
  fightHistory: result, "TKO R2/10", month/year, purse),
  FINANCES (net worth — total career earnings is NOT tracked
  separately, so net worth is shown honestly), WHAT THE PRESS
  SAYS (state-derived variants, own wording), REPUTATION
  slider (computed 0-100 from sponsors, Bad Blood, family,
  win streak, social goodwill; Crowd Enemy / The Heel / The
  Contender / Crowd Favourite / The People's Champion;
  😈 Booed / 😇 Cheered ends), Rivalries count card, CONDITION
  bar. Boxing News ("The Fight Paper"): monthly newspaper,
  newest month first, articles from real `world.news` (short
  templates, no invented venues/knockdown counts), gold AWARDS
  button. Awards ("The Year in Boxing"): only the 3 computable
  categories (Fighter of the Year, Young Fighter, KO of the
  Year) — Fight of the Year, Upset, Comeback, Olympic Champions,
  World Amateur stay hidden (no data).

### 8. Finance — 12 upgraded tabs
- `ui/FinanceScreens.kt` rewritten (1,867 lines), horizontally
  scrollable tab row: Overview, Sponsors, Markets, Business,
  Property, Luxury, Family, Friends, Home, Trainer, Bank, News.
  Upgrades: Sponsors — real offers with trade-offs (big money
  that costs fan goodwill vs smaller money that boosts buzz),
  loyalty months +%, manager-deal badge; Markets — 6 assets
  with visible price/return/volatility, MONEY SENSE grade reacts
  (holdings down > 20% = -10, loans hurt, businesses/savings
  help); Business — 4 businesses paying monthly income, buy /
  upgrade (max 3) / sell (half back); Property — 3 homes, buy /
  sell (70% back), recovery bonus; Luxury — 4 buys raising fans
  and reputation for real money, sell (half back, fans stay);
  Family — family time once/month (+8 morale, +5 condition),
  send money home ($100/$250/$500); Friends — 4 friends, hang
  out once/month each (+closeness, morale, condition);
  Home — home base recovery/upkeep + home gym levels; Trainer —
  Trainer's Corner with state-derived advice + corner team
  (cutman/doctor); Bank — savings 1%/mo, loans to `maxLoan(rank)`
  at 2%/mo, overdraft warning when cash < monthly bills; News —
  MONEY news from `financeMonth` market moves (tabs connect).
  `financeMonth()` runs every Advance Month (sponsor loyalty,
  business income, home upkeep, savings/loan interest, market
  moves + news, morale drift, friend gifts). No tab hidden: all
  12 are functional. `FightRecord` purses feed career earnings.

### 9. Career / Rankings / Records / Rivalries
- Career screen: record tiles (WINS green / LOSSES red / DRAWS
  grey), stats grid, org rankings, tabs FIGHTS / BOXREC /
  RIVALS. BOXREC = the player's full record book from
  `fightHistory` (opponent, W/L/D, method "TKO R2/10", date,
  round, purse) + bio from real data. Retire buttons fixed at
  the bottom (RETIRE, RETIRE & NEW FIGHTER -> son career).
- Rankings: tabs Rankings/Retired/HOF/Records/Lineage, org
  filters (empty orgs dimmed/disabled), rank ranges built from
  the REAL roster size (300 fighters: 1-100/101-200/201-300
  only — 301+ ranges never shown), pinned YOU card, rich rows
  (rank Oswald gold, flag, nickname + name, 👑 for belt
  holders, age, style, rating, record green right, org chips).
  RECORDS tab: 7 real categories, top 5 each (Most Wins, Most
  KOs, Highest KO% min 10W, Most Fights, Best Win% min 15F,
  Retired Fewest Defeats min 30F 25W, Oldest Active Boxer).
  Hidden (no data): longest reigns, title-fight counts, fastest
  stoppage, career earnings, longest win streak.
- Rivalries: gold-outlined "👑 CHALLENGE A CHAMPION" button
  (rank gate enforced in Arrange Fight), "One challenge a
  month. Bad blood fattens the purse — finish it under the
  lights.", "🏁 Grudges closed: N", rival cards with flag/rank/
  record, SETTLED badge, "YOUR SERIES: W - L" from fightHistory,
  last result line, HEAT bar.

### 10. Six approved unique features (owner, 7 Dec ~17:09 WAT)
- LIVING SOCIAL FEED (`model/Social.kt`, `ui/SocialFeed.kt`,
  SectionId FEED indigo #5C6BC0): 6-8 posts generated from real
  state (top rival trash talk, fan praise/doubt, press hot
  takes, call-out when rank <= 50); replies RESPECTFUL /
  CONFIDENT / TRASH_TALK / SILENT move followers, goodwill and
  Bad Blood; one answer per post (`feedReplies`,
  `socialGoodwill` in CareerState + JSON; goodwill feeds the
  Personal News reputation score).
- FIGHT POSTERS (`ui/Posters.kt`, POSTERS #FF7043): big fights
  (title / rivalry / Bad Blood >= 30) get a gold-framed poster
  (names, records, date, invented venue, belts at stake,
  result stamped after the fight, UPCOMING before it); collection
  capped at 30, newest first. Kind "FINAL" is never produced —
  no tournament-final signal exists at schedule time.
- YOUR STORY TIMELINE (`ui/Timeline.kt`, TIMELINE #7E57C2):
  pure `careerTimeline()` from fightHistory + career state
  (Debut, First Win, First KO, First Loss, Comeback Win, 10th
  Win, Rivalry Settled, Champion Today dated at the current
  month/year and labelled as the present — no invented date,
  Undefeated Run at win streak >= 5); tapping a node expands
  its fight result (opponent, result, method, round, date,
  purse).
- REAL TRAINING DRILLS (`ui/Drills.kt`): Heavy Bag (marker
  sweep ~1.2 s, 5 taps on the sweet spot) and Speed Bag (beat
  every 700 ms, 8 taps in rhythm), each under 30 s, skippable
  ("skip drills, take the standard bonus"); result scales camp
  gains (null -> 1.0, >= 90 -> 1.15, >= 70 -> 1.0, >= 40 ->
  0.75, else 0.5, positive gains only) and shows in the camp
  diary. `runTrainingCamp(..., drillScore: Int? = null)`.
- CAREER GOALS (`model/Goals.kt`, `ui/Goals.kt`, GOALS #43A047):
  all four belts, retire undefeated (wins >= 10, losses 0,
  appears at wins >= 5), avenge a loss (one per real lost-to
  opponent, names them), beat a rival 3x, Fighter of the Year
  (Awards rule), earn $1M (`careerEarnings`, incremented by
  purseNet per fight). Completion shows "🏆 Goal complete:
  {title}! Legacy +10." via `checkGoals()` after fights and
  months; legacy display = goals completed x 10. Dashboard
  goals strip (top 3 incomplete + progress).
- TRAINER JOURNEY: the trainer is a former fighter who never
  won a belt; the bond only grows. REMOVED the old harsh rule
  in `advanceMonth` (trainer left after 3 straight losses,
  left when cash < fee, warned at 2 losses) — no other leave
  logic existed anywhere. `trainerBond` (hire = 10, fire = 0,
  +2 per camp, cap 100) adds +1 per 25 bond to camp gains;
  first title together shows "🏆 We did it — {trainer} finally
  has his champion!"; corner bond lines by tier in Personal
  News; Hall of Fame induction line when retired + Hall of
  Fame. Dream fights (#6) REJECTED by the owner — NOT built.

### 11. No-copy whole-game check (owner rule, 7 Dec ~16:52 WAT)
- All 19 `hbc-*` reference screenshots were read and the code
  was grepped for their exact phrasing. Rewritten in v2:
  `WeighInChoice` descriptions (all 4), WeighInScreen layout
  (own side-by-side weight tiles + navy choice cards, not their
  green-bordered card + 4 coloured buttons), StrategyScreen
  coach lines + camp cards + strategy rows (own vertical list,
  not their 2-col grid + gold button), Personal News labels
  and status/press/reputation wording, Boxing News paper name
  ("The Fight Paper") + Awards name ("The Year in Boxing") +
  winner write-ups, Finance labels ("MONEY SENSE", "Team
  shares", "YOUR TRAINER'S TAKE"), Rivalries labels/button,
  Settings/Career/FightResult/Milestone5/Theme/Dashboard/
  Rankings comments. Verified clean by grep afterwards (only
  generic terms kept deliberately: "Generational Talent",
  "BOXREC" per the owner's explicit instruction, record
  categories, strategy names, factual result displays like
  "TKO R2/10"). Layouts are Title Chase's own arrangement
  throughout. The six early `Screenshot_2026-12-07-10-5*`
  research files were not re-checked as v2 models.

### 12. Icons + size
- Icon PNGs optimised in place with PIL quantize (opaque
  MEDIANCUT, transparent FASTOCTREE, 256 colours,
  Floyd-Steinberg): 620,954 -> 160,139 bytes, saved 460,815
  bytes (74%). Dimensions unchanged, transparency counts
  byte-identical, mean RGB difference 1.4-3.0/channel,
  xxxhdpi eye-checked (gold belt, red gloves, navy, no white
  corners, no visible banding). Files are palette mode (P) now.
  NOTE: the optimised PNGs are local only — the connector
  cannot push binaries, so they still need the GitHub website
  upload route before the final size verification can pass.
- Added assets: music 92,222 + bell 7,922 + fonts 46,616 =
  146,760 bytes. Size math: live APK 10,530,301 - 460,815
  (icons) + 146,760 (new assets) + ~30-50 KB code ≈ 10.25M —
  under the 10,485,760 limit ONLY with the optimised icons in
  the repo.

### 13. Scoring fix + sim verification (item 30)
- Rounds are scored from what actually happened: damage, knockdowns,
  hurt states, stamina collapse, ring control. One net knockdown
  loses the round 10-8, two or more 10-7; then damage margin > 2,
  hurt, gassed, then ANY damage edge; only exactly-tied rounds go
  to a judge lean. The decision follows the rounds — a dominated
  fighter cannot win on points.
- Robbery decisions are 3%, close fights only, marked
  "CONTROVERSIAL DECISION" on the result screen, with press
  calling it a robbery, angry fans, and a clear rematch path.
  All three judges' cards are shown round by round.
- Headless sim (tools/fight-sim.py, 500 fights each, NORMAL,
  10 rounds): decision matches the damage-winner AND the
  rounds-winner — slugger-vs-weak-chin 98.5%, average 97.0%,
  featherfist-vs-iron-chin 96.8%, slugger-vs-iron-chin 98.8%
  (target ~95% MET); wrong winner 0.3-2.3%, draws 0.8-1.9%;
  knockdown violations 0 in all archetypes; robberies 0-1.1%
  of decisions. OLD model: clear-agree ~92-94%, knockdown
  violations 16-59.

### 14. Starting money + scheduling (items 31-32)
- Starting cash raised in Models.kt Difficulty: Easy $5,000 ->
  $7,500, Normal $2,000 -> $4,000, Hard $1,000 -> $2,000.
  Living expenses and camp costs unchanged.
- Arranged fights are scheduled ahead, never the same day:
  normal fight 1 month out (4 weeks), big fight (belt at stake
  or Bad Blood >= 30) 2 months (8 weeks). A second fight is
  always booked after the last booked one — no two fights in
  the same month. The date and venue show at once; the fight
  sits in a Scheduled Fights list with a countdown ("Fight in
  6 weeks", "Fight week!"). The gap is for preparation: the
  4/6/8-week camps map to it, sparring mimics the opponent,
  the press conference sits in the gap, the camp diary and
  coach's advice name the opponent. Weigh-in happens on fight
  week; the fight itself only happens when its date arrives
  (startDueFight). Dashboard shows the next fight with a
  countdown and a clear next step (Start camp / Press
  Conference / Weigh In). Career FIGHTS tab lists booked
  fights; availableOpponents excludes booked opponents.

### 15. Money system (item 33)
- SaveManager JSON for all money fields (including the new
  trainerBondCutUsed flag on CareerState). Monthly payment runs
  in order in advanceMonth: income first, then living $200,
  gym fee, trainer/cutman/doctor retainers; every step posts a
  ledger line via postMoney() + a MoneyLine; MonthSummary shows
  the money breakdown and moneyChange is the exact sum.
- Warning-then-leave: month 1 unpaid = warning + note + news;
  month 2 = that team member leaves, counter reset, cheaper
  tiers re-hireable. Trainer bond exception: bond >= 50 waits
  3 unpaid months instead of 2; bond >= 75 gives a one-time 5%
  purse cut instead of the tier %, tracked by
  trainerBondCutUsed, reset on hire/fire. Manager leaves after
  3 months with no purse (monthsWithoutPurse, reset in
  finishFight); free re-hire from the Finance Sponsors tab
  with fresh names. finishFight populates all FightOutcome
  purse fields (trainer cut by tier ROOKIE 3 / PRO 5 / ELITE 8
  / EPIC 10 / LEGENDARY 12; manager 15%, 5% with a promoter,
  0% with no manager). FightResultScreen shows the purse
  breakdown; Finance has a 13th tab, Ledger (newest-first,
  balance-after per line) + a broke banner; gym fee added to
  monthlyOut (was missing); dashboard broke priority in
  nextStepText; "Can't afford — $X" disabled labels on
  finance buttons.
- KNOWN GAP (honest): camps, gym/market/business/property/
  luxury buys, bank moves and family money still move cash
  WITHOUT a ledger line, and tournament prizes also add cash
  without one. Monthly money and purses are fully traced; the
  rest is a follow-up (one shared postMoney call per spend
  site). The trainer NEVER leaves over losses — non-payment
  is the only exception to the Trainer Journey rule.

### 16. Challenges + tournaments (items 34-35)
- New model/Challenge.kt (RIVALRY / CONTENDER / MANDATORY;
  challenger name/record/rank, kind, belt org, issued
  month/year, purse offer, warned, negotiated, wentPublic)
  + CareerState.challenges + SaveManager JSON (all fields
  optional on load). Generation runs monthly in advanceMonth:
  rivalry (Bad Blood >= 40, ~40%/month), contender (player
  holds a belt, 25% + 10% per extra belt, purse 2x base),
  mandatory (belt held 6 months without a defence, tracked by
  lastDefenceKey — which finishFight now updates on every belt
  win/defence; old saves holding belts start the clock from
  the current month, not instantly). Arrival: Boxing News item
  + social feed post + dashboard notice + "CHALLENGED YOU"
  badge on the Rivalries card.
- Answers: Accept (books per the scheduling rule; a
  renegotiated purse rides as hype 50 = +25% via the purse
  formula); Decline (-100 followers, +15 Bad Blood, -10
  goodwill, news item); Negotiate once (50% agree purse +25%,
  25% refuse +Bad Blood 5, 25% goes public +goodwill -5, press
  news + feed post). Mandatory: declining only earns the
  warning, the challenge stays open; warn at 2 months, STRIP
  the belt at 3 (news + dashboard + month-summary note; the
  belt becomes vacant — no "fight for the vacant belt" path
  yet, so a stripped belt cannot be won back until that is
  built). Unanswered rivalry challenges heat +5 Bad Blood a
  month; settled rivals reignite to at least 40; non-mandatory
  challenges expire after 3 months. Rematch demand in
  finishFight: a beaten rival with Bad Blood >= 30 demands a
  rematch ~50% of the time.
- Tournaments rebuilt as real fights: Champions Tournament
  invite in April if rank <= 8 (Accept/Decline on the
  Competitions screen; decline costs nothing; unanswered
  invites lapse in May); group bout 1 in May, group bout 2
  in June — win BOTH to reach the July final. Knockout Cup:
  "Enter the Knockout Cup" button in January, any rank;
  quarter-final Jan, semi-final Feb, final Mar; one loss (or
  draw) and out. Nations Cup: call-up in October, even years,
  if best-ranked from his country; semi-final Nov, final Dec;
  the team needs 2 wins out of 3 (player's bout + two
  countrymen's, simmed). Every player bout is booked as a
  real ScheduledFight with a tournamentTag and PLAYED round
  by round — never simulated (guard in both
  GameViewModel.canSimulateFight and FightDetailScreen).
  A tournament bout whose month passes unfought is forfeited.
  A plain fight booked in a tournament bout's month is bumped
  a month later (cascading), so two fights never share a
  month. Prizes: Cup $3,000, Champions $5,000, Nations
  $4,000 (+ followers). "Call off" on the Career FIGHTS tab
  cancels a booked fight; calling off a tournament bout is a
  forfeit. The old auto-sim tournament months (simBout
  deciding the player's cup/tournament/nations runs) are
  deleted.

### 17. Fighter profile + living world + 7 additions + tutorial (items 36, 39, 40)
- Fighter profile (new ui/FighterProfileScreen.kt): 12
  attribute bars with numbers, style + derived trait, stance,
  age, height, weight, country/flag, record + KO%, rank,
  belts, HOF/retired badges, rivalry card with head-to-head;
  the player's own profile uses his real traits, hometown,
  career earnings and fight history; "COMPARE WITH ME"
  side-by-side bars with the stronger value highlighted +
  scoreline; fixed gold BACK via ScreenScaffold. Every row
  is tappable: Rankings (all 300, pinned YOU card, 7 Records
  rows, Lineage cards), Rivalries cards, Career (VIEW MY FULL
  PROFILE button, scheduled opponents, FIGHTS recent rows,
  BOXREC rows, RIVALS cards), Boxing News name chips,
  Personal News links, social feed chips. 500 -> 300 fix:
  RAW_ROSTER is exactly 300; the tagline now reads "300
  fighters. One champion." Honest gaps: rank movement does
  not exist anywhere; career earnings do not exist for roster
  fighters; hometown is not in RosterFighter (country only);
  roster height/weight are toOpponent derivations; last-5
  comes from the living world's fightLog.
- Living world: advanceWorld rewritten — up to 24 AI bouts a
  month (was 8), greedy rank-proximate pairing within 30
  ranks, last month's pairings excluded, month-seeded random.
  Winner +1 win (+1 KO ~35%, round 1-12) +1 rating, loser
  +1 loss -1 rating (clamped 50-99); losing runs tracked.
  Ageing in January only (18-24 +1/yr, 33-35 -1/yr, 36+ -2/yr).
  Retirements: 42+ always, 38+ at 25%/yr, 35+ with 3+ straight
  losses at 50%/yr, 30+ past peakEnd at 100%; retired are
  flagged, never deleted. Debuts replace retirements each
  January (min 3 / max 8, +2/max 10 if active < 200), age
  18-21, 0-0, rating 58-68, names never reused. Belts
  preserved; a champion losing with his belt on the line
  loses it to the winner; vacant belts repaired to the best
  active fighter not holding a major belt. News: 2-4 bout
  items a month (title changes, defences, upsets, KOs,
  decisions) + January retirements/debuts, capped at 30.
  WorldState.fightLog (newest first, cap 200) feeds profiles,
  scouting and news.
- Quick Start: gold card atop CreationScreen, preset Marcus
  Hale "The Hammer" (USA, 20, Boxer-Puncher, Orthodox,
  Street Kid, traits Big Heart + Fast Hands, Normal
  difficulty), one tap through createCareer to ArrangeFight.
  No rename feature exists, so the UI does not promise one.
- First-fight coach tutorial: gold "COACH'S FIRST WORD"
  banner on the strategy and fight screens, once only,
  "Got it" dismiss, persisted flags.
- Pre-fight scouting report (new ui/ScoutingScreen.kt):
  strengths/weaknesses from real attributes, how to beat
  him, last 5 from the world fight log, style and trait;
  quoted in the coach's corner advice.
- Simulate small fights: new FightDetailScreen; ordinary
  fights only (no belts, Bad Blood < 30, fight week only),
  two-step confirm, resolves via startDueFight + playRound
  (NATURAL) + finishFight. Title, rivalry, tournament and
  mandatory fights are ALWAYS played, never simulated.
- Haptics (new state/Haptics.kt): heavy punch 60 ms,
  knockdown 180 ms, knockout 450 ms, bell 80 ms; try/catch
  guarded; respects the toggle, no-vibrator and the system
  vibrate setting. Toggle in Settings next to sound controls,
  persisted haptics_enabled, default ON.
- Release build: keystore keystore/title-chase-release.jks
  (alias title-chase, RSA 2048, PKCS12, validity 9125 days,
  7 Dec 2026 - 1 Dec 2051; SHA-256 fingerprint
  85:3B:38:8E:DD:66:39:44:B5:6A:29:5A:40:6E:6C:3F:3D:A6:AD:7D:
  BA:72:1D:45:65:88:4C:E8:E6:4E:37:D1); passwords ONLY in
  local.properties on this VM (gitignored) as
  release.keystore.* — never printed, never committed.
  app/build.gradle.kts release has isMinifyEnabled = true,
  isShrinkResources = true, conditional signing applied only
  when all four values exist; .github/workflows/android.yml
  builds the signed release when the 4 GitHub secrets exist,
  debug fallback otherwise, same dev-prerelease publish.
  Parent must add the 4 secrets: KEYSTORE_BASE64 (base64 of
  the keystore file), KEYSTORE_PASSWORD, KEY_ALIAS
  (= title-chase), KEY_PASSWORD (= same value as
  KEYSTORE_PASSWORD, because keytool warned PKCS12 ignores a
  distinct key password). CI never goes red for lack of
  secrets. Medical suspensions were DROPPED by the owner
  (7 Dec ~18:11 WAT) — no suspension/forced-rest/waiting
  mechanic anywhere in the game.
- Quick tutorial: 6 cards after splash + story intro, BEFORE
  boxer creation (dashboard, arrange a fight, train, fight,
  win and climb, mind your money), Skip visible on every
  card, last card "CREATE YOUR BOXER"; shown once via
  tutorial_seen; "Replay tutorial" in Settings.

### 18. Count stages + asset-tolerance fix (owner steer, 7 Dec ~18:06 WAT)
- During the referee count the downed fighter's state is
  visible and changes: counts 1-3 flat/dazed; counts 4-7 a
  high-Heart man (Heart >= 65, health > 0) visibly tries to
  rise ("He's stirring at 4 — he's trying to rise!", "He's up
  on one knee at 6…") while a badly hurt/low-Heart man barely
  moves ("He's barely moving at 5…"); counts 8-10 he either
  rises (wobbly, referee checking) or fails (a trier sinks
  back at 9, "his legs won't hold him", a non-trier stays
  flat). Trying depends on Heart, not on the outcome — a
  high-Heart man can try and still fail. Implemented: new
  FightAction.RISING and FightAction.BEAT_COUNT in
  model/Fight.kt; runRefereeCount in sim/FightSim.kt (count
  lines + trying lines + BEAT_COUNT beat line, all in the one
  event stream); ui/FightView2D.kt (half-raised rising pose —
  diagonal body, one knee, glove planted; referee beside the
  wobbly man on BEAT_COUNT, waving both arms on KNOCKOUT/TKO;
  neutral corner kept for a rising man); ui/LiveFightScreen.kt
  (big count number stays up through RISING lines, digit
  parsed from the line text).
- ASSET-TOLERANCE FIX (unblocks CI now): the v2 code push
  (commit e170ad13) FAILED in CI (run 47868730821) because
  the repo has NO res/raw and NO res/font (both 404 via the
  GitHub API), but the code referenced R.raw.title_chase_theme,
  R.raw.bell, R.font.oswald_bold, R.font.oswald_semibold —
  unresolvable symbols, so the build could not compile. CI
  logs cannot be read (API returns 403 "Must have admin rights
  to Repository"). Fix: music, bell and Oswald now resolve by
  NAME at runtime (resources.getIdentifier(...), id 0 =
  silent/system-sans fallback) instead of R.raw/R.font, so the
  build compiles without the binaries and the full experience
  activates on the next launch once the parent uploads them.
  Files: state/MusicManager.kt, state/SoundEffects.kt,
  ui/theme/Theme.kt (OswaldFamily is now a var defaulting to
  FontFamily.Default + initOswaldFamily(context);
  TitleChaseTypography built per composition),
  MainActivity.kt (calls initOswaldFamily(this) first in
  onCreate). Verified: zero remaining R.raw/R.font references
  in code (only comments). The 4 binary assets still need the
  GitHub website upload: res/raw/title_chase_theme.ogg
  (92,222 B), res/raw/bell.ogg (7,922 B),
  res/font/oswald_bold.ttf (23,276 B),
  res/font/oswald_semibold.ttf (23,340 B).

### Push + verification
- Verification (CI run, APK bytes, icon + "Title Chase Boxing"
  label inside the APK, renamed asset) to be recorded here
  after the push.

### STAGED FOR WEBSITE UPLOAD — connector push BLOCKED (7 Dec 2026 ~18:45 WAT)
- The v2 completion push was tried ONCE via the connector
  (`github push-files`, 61 files, 1,283,771 bytes) and FAILED
  the same way as the four 7 Dec ~15:30-15:40 failures:
  "failed to create tree: POST
  https://api.github.com/repos/Alamutu1/title-chase-boxing-legacy/git/trees:
  403 Resource not accessible by integration". No commit was
  created — remote head verified still e170ad13 afterwards.
  No retry was made, per the standing rule. The sync record
  was NOT advanced.
- STAGED LOCALLY — upload these 61 files via the GitHub
  website (same paths, from this folder), in one commit if
  the website allows, message: "v2 (0.7.0) completion:
  challenges + tournaments, fighter profiles, living world,
  money tracking, scoring fix, count stages, asset-tolerance
  fix, release build":
  .github/workflows/android.yml, .gitignore, BUILD-LOG.md,
  GAME-DESIGN.md, OWNER-FEEDBACK-2026-12-07.md,
  app/build.gradle.kts, app/proguard-rules.pro,
  app/src/main/AndroidManifest.xml,
  app/src/main/res/xml/file_paths.xml, tools/fight-sim.py,
  and ALL 51 Kotlin files under app/src/main/java/ (the full
  list is also saved at
  ~/workspace/cryptoearn-gives/title-chase-boxing-legacy-staged-files.txt).
- ALSO STILL NEEDING WEBSITE UPLOAD (binaries — the connector
  cannot push them): the 4 asset files
  (res/raw/title_chase_theme.ogg 92,222 B, res/raw/bell.ogg
  7,922 B, res/font/oswald_bold.ttf 23,276 B,
  res/font/oswald_semibold.ttf 23,340 B) and the 15 optimised
  icon PNGs under app/src/main/res/mipmap-*/ (160,139 B
  total). The build compiles without them (asset-tolerance
  fix, section 18), but the full music/bell/Oswald experience
  and the under-10-MiB size need them in the repo.
- AFTER the website upload: verify the new CI run is GREEN,
  download the dev APK, confirm bytes, confirm the icon files
  and the "Title Chase Boxing" label are inside, confirm the
  published asset is Title-Chase-Boxing-Legacy.apk, and record
  the result here. The release build needs the 4 GitHub
  secrets (section 17) or CI falls back to debug.

## 19. v2 website upload + CI fixes + verified delivery (7 Dec 2026 evening)
- WEBSITE UPLOAD DONE 19:19 WAT: all 80 v2 files up in 5
  chunks via the GitHub website (connector push kept 403ing).
  Heads: 26dfae4 (chunk 1) -> a982f9a (chunk 2) -> f1fd164
  (chunk 3) -> 81d014b (chunk 4) -> 2e59f24 (chunk 5, icons +
  workflow last). 66 commits total at that point.
- CI RUN #66 (head 2e59f24) RED: workflow file invalid —
  `secrets.*` used in `if:` expressions, GitHub rejects that.
  FIX: workflow now reads secrets through `env:` and tests
  them in shell. Head d6e191e.
- CI RUN #67 RED: app/build.gradle.kts line 15,
  `java.util.Properties()` unresolved reference. FIX: added
  `import java.util.Properties` and bare `Properties()`.
  Head 5a714d8.
- CI RUN #68 RED: Kotlin compile errors — the v2 code had
  never been compiled before. GameViewModel (TournamentState
  vs CompetitionState, missing CupState/NationsState/
  TournamentState/NewsKind imports, NewsItem missing kind),
  CareerScreen (OutlinedButton import), DashboardScreen
  (StaffLevel import), FinanceScreens (onClick Boolean/Unit,
  MoneyRow in `let`), Milestone5Screens (ColumnScope,
  SectionId, ScreenScaffold, SectionHeader imports),
  MonthSummaryScreen (Row import), NewsScreens (NewsKind
  import), SettingsScreen (`repeat` composable context).
  FIX: 8 files, head dae6543.
- CI RUN #70 GREEN (run #69 was the intermediate commit):
  assembleDebug, 2m 46s, artifact title-chase-debug-apk
  9.89 MB. No compile errors.
- APK VERIFIED by direct download 20:15 WAT:
  Title-Chase-Boxing-Legacy.apk, 10,805,590 bytes (10.3 MB),
  SHA-256
  1486e38a737c1db70173200ad0fb03389e708005882d9cea5c6a158222026124,
  label "Title Chase Boxing", version 0.7.0 (build 7),
  package com.titlechase.boxinglegacy, all 15 icon PNGs,
  title_chase_theme.ogg, bell.ogg, oswald fonts inside.
  Link sent to owner 20:16 WAT:
  https://github.com/Alamutu1/title-chase-boxing-legacy/releases/download/dev/Title-Chase-Boxing-Legacy.apk
- DELIVERED AS DEBUG BUILD. Signed release still pending:
  4 GitHub secrets not yet added (connector 403, gh CLI not
  logged in; browser route needs the key values typed into
  the site). Owner asked 20:41 WAT whether to add them via
  the website; no answer yet. Same dev link will serve the
  release asset when it lands. Lesson: never claim code is
  finished until CI has actually compiled it.

## 20. Release signing failures — runs #71, #73, #74 (7 Dec 2026 evening)

- Crash fix commit c37ce04 (IntroScreen.kt: painterResource ic_launcher -> ic_launcher_foreground) is in main.
- 4 signing secrets added via website ~20:46-20:47 WAT (KEYSTORE_BASE64, KEYSTORE_PASSWORD, KEY_ALIAS=title-chase, KEY_PASSWORD). Owner gave the authenticator code in chat ~21:06 WAT to save the corrected KEYSTORE_BASE64 (first paste had been truncated; replacement is the full 3,672-char value, verified locally: decodes to the identical file, SHA-256 d4c9dbbfa58c9717b6992356a4d0b14e6ef2fb47a3e96a09c13dfa2c19724205, 2,754 bytes).
- Run #71 (pre-fix commit dae6543): FAILED at signing, EOFException reading the keystore (truncated secret).
- Run #73 (c37ce04): FAILED at :app:packageRelease — KeytoolException "Failed to read key *** from store .../keystore-title-chase-release.jks: null", root cause java.io.EOFException at KeystoreHelper.getCertificateInfo(KeystoreHelper.java:230). No EOF in the top-level error; it sits at the bottom of the cause chain.
- Local verification with OpenSSL: alias inside the keystore is exactly "title-chase" (friendlyName on key bag and cert bag, same localKeyID), private key extracts fine with both store and key passwords (identical values), structure is a valid PKCS12 (PBES2/AES-256-CBC, MAC sha256). Alias and passwords are NOT the problem.
- Fix attempt: storeType = "pkcs12" added to the release signing config in app/build.gradle.kts (commit bfb435c). Run #74 FAILED identically, same error and same EOFException root cause. Store-type theory RULED OUT.
- Suspect now: the file as decoded inside CI is incomplete (the restored file is not the full 2,754 bytes). Next: diagnostic step in .github/workflows/android.yml logs the restored file's byte size, SHA-256 and base64 char count in the run log, to compare with local (2754 bytes / d4c9dbbf... / 3672 chars).
- Run #75 (diagnostic commit 36f335f) FOUND IT: stored KEYSTORE_BASE64 is 3,668 chars, 4 short of the complete 3,672, so the decoded keystore is 2,751 bytes (3 short) and unreadable — that is the EOFException. The stored value is a clean prefix; the last 4 chars were cut off in the paste (the browser's start/end check did not catch it). Fix: re-paste in two halves of 1,836 chars each from files in keystore-secret-parts/ (rejoined halves decode to the identical file, SHA-256 verified), then a manual run to verify 3,672 chars / 2,754 bytes / matching SHA-256. Updating the secret needs another GitHub sudo-mode authenticator code from the owner.
- Run #76 (manual, commit 36f335f) GREEN, 7 Dec 2026 ~21:47 WAT. Two-half paste worked (no sudo prompt this time). Diagnostic numbers all matched: keystore 2,754 bytes, SHA-256 d4c9dbbf..., base64 3,672 chars. Signed release APK published to the dev prerelease. Merlin verified by direct download: 1,769,201 bytes (1.69 MB), SHA-256 2c13a13b7dff12dcc335d61f9174c8b8f1f730ba0468f74d8fea271050b35bda, label "Title Chase Boxing", version 0.7.0 (both confirmed in the binary manifest), built from commit 36f335f (version-control-info in the APK), which includes crash fix c37ce04 and storeType fix bfb435c. Music (92,222 B ogg), bell (7,922 B ogg), Oswald Bold (23,276 B) and SemiBold (23,340 B) and 14 icon PNGs + 3 adaptive-icon XMLs are all inside, renamed by R8 resource shrinking (e.g. res/AM.ogg, res/TG.ogg, res/_J.ttf). Link sent to the owner. Install note: release-signed APK may not install over the old debug-signed app if it is still installed; uninstalling first may wipe his saved career.
- Fallback if signing stays blocked: ship the fixed DEBUG build (crash fix is in main; debug builds are green). Release page still holds the crashing debug APK from run #70 (10,805,590 bytes, SHA-256 1486e38a...) — do not send that link as the fixed build.

## 21. v2.1 fix round (7 Dec 2026 ~23:00 WAT, version 0.7.1, versionCode 8)

Owner, 7 Dec ~22:47 WAT, after playtesting the fixed release build: "Please just vet and fix whatever you can fix" — then went to sleep. Scope: items 41 (music), 42 (dashboard one screen), 43 (guidance + contradiction) plus the known open gaps from the v2 completion note. Five workstreams ran in parallel, partitioned by file ownership so no two edited the same file; the coordinator verified each report by reading the changed regions and checking the cross-workstream contracts by hand. NOT pushed — the GitHub connector returns 403; the parent handles upload, CI and delivery. CI has NOT run on v2.1: no local Android compiler, so nothing here is claimed to compile.

### Item 41 — music recomposed (calmer, more engaging)
- New generator `tools-compose-music-v21.py` (v2's `tools-compose-music.py` left intact). New theme: Fmaj7–Dm7–Bbmaj7–C (I–vi–IV–V in F major), one chord per 7.5 s, 60 s loop (v2 was 50 s, Am7–Fmaj7–Cmaj7–G). Melody: soft stepwise F-major line, enters after ~8 s of pads alone, one clear peak F5 at 38 s, resolves on F4 at 56.5 s; 120 ms attack (v2 was 10 ms), warmer pads (3rd harmonic cut), 2.5 s crossfades, whole-loop swell to the peak then letting go.
- New `app/src/main/res/raw/title_chase_theme.ogg`: 98,118 bytes (limit ~300 KB), OGG Vorbis mono 22050 Hz, 60.000 s. Rendered peak 0.8500, RMS 0.1645; decoded OGG peak 0.8639, RMS 0.1647, no clipping. Decoded seam step 0.0366, inside normal range (max 0.0625, p99.9 0.0380); decode-to-null clean. One catch fixed during verification: sine phase gave a decoded seam past the max step, so pad/bass switched to cosine phase (voices at a peak with zero slope at the loop point). No listening check was possible — verification is by numbers only.
- New `app/src/main/res/raw/crowd.ogg` (`tools-compose-crowd.py`): 30,861 bytes, 10.000 s, mono 22050 Hz Vorbis, band-shaped noise (peak ~500–700 Hz), slow periodic swells, exactly periodic. Decoded peak 0.5170, RMS 0.0948; seam step 0.0048 vs max 0.1761.
- `SoundEffects.kt`: `playCrowd(context)` (looping MediaPlayer, resolved by name `"crowd"`, volume `BASE_VOLUME * soundVolumePct`, safe no-op if missing), `stopCrowd()`, `release()` also calls `stopCrowd()`. Bell code untouched. `MUSIC-NOTE.md` rewritten for v2.1 with v2 details kept as reference.

### Item 42 — dashboard fits one screen, zero scrolling
- `ui/DashboardScreen.kt` full rewrite (760 → ~700 lines); `ui/SettingsScreen.kt` Career section + param + confirm dialog. 0 occurrences of `verticalScroll` in DashboardScreen.kt (verified).
- Layout (budget ~850 dp usable, typical state ~740 dp): compact title row (~40 dp); award banner if present (~40 dp); record banner if present (~40 dp); NEXT STEP banner first with action button inside (~60 dp); NEXT FIGHT card compact (~120 dp); fighter card (~100 dp); ATTRIBUTES as 3-column number grid of the first 6 + "Show all 12 →" navigating to Career (~110 dp); 4 stat tiles without glyphs (~68 dp); challenge as one compact line (~60 dp); goals strip one line, hidden whenever any transient banner shows (28 dp); menu of 8 small 40 dp buttons in 2 rows of 4 (86 dp); full-width gold "☰ MORE — ALL MENU" (40 dp). MORE opens a new `MoreMenuScreen` composable in the same file (grouped FIGHT NIGHT / YOUR CAREER / THE WORLD / GAME, big 64 dp buttons, inside `ScreenScaffold` so BACK is fixed at the bottom). The dashboard itself never scrolls.
- On the dashboard: Arrange Fight, Training Camp, Finance, Advance Month, Save/Load, Career, Rankings, Boxing News. Behind MORE: Ring Walk, Amateur Career, My Stable, Promoter, Dynasty & Legacy, Competitions, Fight Posters, My Story, Career Goals, Personal News, Rivalries, Challenges, Social Feed.
- "Start a new career" removed from the dashboard (param `onNewCareer` kept, unused, documented, so MainActivity still compiles). In SettingsScreen, "🔄 START A NEW CAREER" red button in the Career section (after "START A NEW FIGHTER", before export/import), opening a stock material3 `AlertDialog` ("Start a new career? / Your current career ends and a new one begins from scratch. This cannot be undone." / "Start new career" vs "Keep my career"). New param `onNewCareer: () -> Unit = {}` on SettingsScreen; MainActivity wires it to `viewModel.abandonCareer(); onScreenChange(Screen.Dashboard)`.
- Compile-risk note: worst case (award + record + challenge + save notice at once) is ~845 dp against a ~850 dp budget, so on a shorter-than-assumed phone the MORE button could sit a few dp below the fold; all three banners are dismissible one-liners, typical state has ~110 dp spare. Height budget is estimated, not measured.

### Item 43 — guidance everywhere + the contradiction fixed
- `ui/theme/Theme.kt`: `ScreenHint` composable (compact gold-tinted bar, 💡 glyph, one short line) + optional `hint: String? = null` param on `ScreenScaffold`, rendered at the top of the scrolling content when non-null; default null so other call sites are unaffected; fixed gold BACK button untouched.
- 16 screen files got hints (20 `hint = ` occurrences, 14 `ScreenHint` occurrences, 17 files with hints incl. Theme.kt; `M5Column` in Milestone5Screens got an optional `hint` param with distinct hints at each of its 7 call sites): CampScreens, CareerScreen, ChallengesScreen, FinanceScreens, NewsScreens, Milestone5Screens, SocialFeed, Timeline, Goals.kt, ScoutingScreen, RivalriesScreen, FighterProfileScreen, FightResultScreen, MonthSummaryScreen, InterviewScreens, Drills. No logic/navigation/data changed — additive hint UI only. Heavy Bag and Speed Bag drills skipped deliberately: they already have their own one-line instruction under the title.
- Dashboard next step: `nextStepText` replaced by `nextStep(...)` returning `NextStep(text, buttonLabel, onAction)` using only existing callbacks. Priority: (1) injury FIRST — "Recovering from <type> — N month(s) left. Rest and recover.", button "REST THIS MONTH" → `onMenu(ADVANCE_MONTH)`; no camp/fight action while injured. (2) Broke → "BOOK A FIGHT". (3) Fight week → "WEIGH IN". (4) Fight booked, camp not done → "START CAMP". (5) Press conference available → "PRESS". (6) No fight → "ARRANGE FIGHT"; ranked ≤10 with no belts → "CHALLENGES".
- Next-fight card while injured: no START CAMP, no WEIGH IN; DETAILS + gold "Resting — fight moved back" note.
- Award/record banners with the exact contract names: `career.latestAward != null` → gold "🏆 You won <latestAward>!" with ✕ calling `onDismissAward`; `career.newRecords.isNotEmpty()` → "🎉 NEW RECORD! <first entry>" with ✕ calling `onClearNewRecords`. Both params added with defaults `= {}`; MainActivity wires them to `viewModel.dismissAwardBanner()` / `viewModel.clearNewRecords()` (verified in MainActivity.kt:1053-1054).

### Fight engine — FightSim.kt
- **Hit-chance precedence bug, root cause found:** penalties were chained as `- if (slowStart) 0.05 else 0.0 - if (playerSwelling) SWELLING_HIT_PENALTY else 0.0`. Kotlin reads the second penalty into the first `if`'s else-branch, so with Slow Starter the swelling was ignored, and without Slow Starter the term became `-(0.0 - 0.03)` = +0.03 (a swollen eye ADDED hit chance). Fixed by extracting separate vals in both player and opponent blocks. Traces: Slow Starter + swelling = −0.08; Slow Starter only = −0.05; swelling only = −0.03. No `else 0.0 -` pattern remains (grep-confirmed).
- **Durability now real:** `durabilityFactor(durability)` = `(1.0 - durability/400.0)` clamped 0.75–1.0, applied symmetrically; combined Chin×Durability clamped to 0.50–1.0 so no near-invincibility.
- **Clinch now real:** new clinch exchange, 12% per exchange (`CLINCH_CHANCE = 0.12`, `CLINCH_DAMAGE_MULT = 0.85`). Higher Clinch controls the tie-up; controller takes 15% less damage that exchange and drains the loser 2 + diff/25 stamina (floor 5). Two new commentary lines in the existing voice using `FightAction.CLINCH`.
- **Power scales main damage:** `powerDamageFactor(power)` = `(0.75 + power/200.0)` clamped 0.75–1.25 (Power 50 → ×1.0, 99 → ×1.245), applied symmetrically in both attack blocks. No signatures, scoring, knockdown/count logic, or commentary wording changed.
- Headless mirror `tools/fight-sim.py` updated by the coordinator to match (power/durability helpers, clinch, Slow Starter round-1 term, combined Chin×Durability defence): slugger-vs-weak-chin 64.2% fights with a KD, decisions agree 98.4%; featherfist-vs-iron-chin 43.8%, agree 97.0%; slugger-vs-iron-chin 50.2%, agree 98.3%; KD violations 0 everywhere.

### Game logic — GameViewModel.kt, Models.kt, SaveManager.kt, MainActivity.kt, RankingsScreen.kt, FightScreens.kt, LiveFightScreen.kt, Posters.kt, Fight.kt
- **(a) Injury consistency:** new `postponeInjuredFights()` pushes any booked fight with monthKey before `currentKey + monthsLeft` to the first month after recovery, keeps opponent/venue/belts, bumps on month clashes, appends a note per moved fight. Applied in `finishFight` when a lingering injury is set (plus a Boxing News item), in `advanceMonth` after the injury-recovery step, and in `scheduleFight` (date pushed out automatically, notice says so). `runTrainingCamp` refuses when `career.injury != null` with `showNotice("You cannot train with a broken hand — rest first")` (exact string for a broken hand; the injury's own name for others), leaving state untouched. Note: with an Elite doctor (2 months recovery/month) the postponement math assumes 1/month, so a fight may be pushed one month later than strictly necessary — never inside the window, just conservative.
- **(b) Ledger:** tournament prizes $3000/$5000/$4000 no longer add cash directly; `advanceTournamentAfterBout` returns `moneyLines` on `TournamentBoutResult` ("Knockout Cup prize" / "Champions Tournament prize" / "Nations Cup prize") and `finishFight` posts them via `postMoney`. Camp cost, gym, market buy/sell, business buy/upgrade/sell, home buy/sell, luxury buy/sell, send-money-home, savings deposit/withdrawal, loan borrow/repay, stable signing $500 all now post with original labels. Verified by grep: every remaining `cash =` in GameViewModel goes through `postMoney`/`record()`/purse posting (advanceMonth's local `var cash` accumulator is posted via `postMoney`; the final `copy(cash = finalCash)` carries the posted value). Cash math identical.
- **(c) Vacant belt:** new `CareerState.vacantBelts: List<BeltOrg>` (Models.kt, persisted in SaveManager). The strip in `processChallenges` records the org in `vacantBelts` (via a new `vacantBelts` field on `ChallengeResult`, applied in `advanceMonth`) and its news/note say the belt is vacant and a top-10 contender can fight for it. New `GameViewModel.arrangeVacantBeltFight(org)`: top-10 player only, opponent = highest-rated available top-10 contender (`vacantBeltOpponent()`), books 2 months out (injury-pushed if needed), tags the bout `vacantBeltOrg` (new `ScheduledFight` field). `scheduleFight` auto-attaches the vacant belt when arranging vs a top-10 man while a belt is vacant and the player is top 10. `finishFight` awards the belt on a win (news item included); a loss leaves it vacant. OPEN: no screen calls `arrangeVacantBeltFight()` yet — Competitions/Dashboard screens are outside this workstream; the scheduleFight auto-attach is the only player-facing path until a button is wired there.
- **(d) Records:** `RecordsSection` (RankingsScreen.kt) takes `playerName`, highlights the player's row with a gold border + translucent gold background + "YOU" chip. The player is not in the world roster, so the Records tab builds a synthetic `RosterFighter` from `playerFighter` (new optional `RankingsScreen` param, passed from MainActivity) and includes him in all 7 category pools. `detectNewRecords()` compares the player's wins/KOs/KO% (min 10W)/fights/win% (min 15F) against the roster's current #1; new #1 labels go to `career.newRecords` with a "🏆 NEW RECORD! … you are #1." notice, in both `finishFight` and `advanceMonth`. `clearNewRecords()` added. Note: `detectNewRecords` counts a tie with the current #1 as breaking in (≥), celebrated once per label.
- **(e) Awards:** `awardWonThisYear()` in GameViewModel, called on the January rollover in `advanceMonth`, using the same rules the Awards screen computes: Fighter of the Year via `isFighterOfYear()` from Goals.kt (imported), then Young Fighter (age ≤25, ≥5 wins, strictly youngest), then KO of the Year (≥10 wins, KO% ≥ best roster KO%). Sets `career.latestAward` ("Fighter of the Year (1961)") + notice. `dismissAwardBanner()` added. NewsScreens.kt untouched.
- **(f) Weigh-in Trash Talk:** `applyWeighIn`: TRASH_TALK vs Heart ≥ 70 backfires — `oppAggression` becomes +5 instead of −3, and `weighInNote` is set ("It backfired — … feeds off trash talk. He walks in fired up, not rattled."). The `TRASH_TALK` description in Fight.kt now warns that a big-hearted man feeds off it. The warning also shows in `WeighInScreen` when the choice is selected against a Heart ≥ 70 opponent, and the result line shows on `StrategyScreen`.
- **(g) Repeat last strategy:** new `FightSession.lastStrategy`, set in `playRound` (including the instinct-forced strategy). `StrategyScreen` shows a "↻ Repeat last: <name>" GoldButton at the top when a last strategy exists and round > 1; it calls `onStrategy(lastStrategy)`.
- **(h) Instinct moment:** new `FightSession.instinctPrompt` / `instinctPromptShown` / `instinctAllOut`. `playRound` raises the prompt once when oppHealth drops below 30 (resets if he recovers past 50, so one prompt per hurt episode). `LiveFightScreen` (new optional `onGoAllOut`/`onStayPatient` params, wired in MainActivity to `viewModel.instinctGoAllOut()` / `viewModel.dismissInstinctPrompt()`) shows "💥 HE'S HURT — GO ALL OUT?" with GO ALL OUT / Stay patient buttons. GO ALL OUT forces All Out KO for the next round via the session flag, cleared after use; Stay patient dismisses.
- **(i) Posters FINAL:** no `PosterKind` enum exists — `FightPoster.kind` is a String in Social.kt, so no Media.kt change was needed. `scheduleTournamentBout` now creates a kind `"FINAL"` poster for any tag ending `_FINAL` (CUP/CHAMP/NATIONS finals); `Posters.kt` renders it as "TOURNAMENT FINAL". The result stamp in `finishFight` matches it like any poster.
- **(j) Notices queue:** `saveNotice: StateFlow<String?>`, `clearSaveNotice()`, `showNotice(text)` unchanged. Internally an `ArrayDeque<String>`: a notice shows at once if none is showing, else queues; `clearSaveNotice()` (fired by the dashboard's 4 s auto-clear) pops the next one. Exact duplicates of the showing/queued text are dropped so the autosave note can't flood the queue. `saveGame`, `autosave`, and `importSave` all route through `showNotice` now. Note: dedupe means two identical notices in a row collapse into one.
- **(k) Crowd wiring:** `crowdStart()`/`crowdStop()` helpers in GameViewModel call `SoundEffects.playCrowd(context)` / `stopCrowd()`. Called at fight start (`startDueFight`), on knockdown/KO/TKO in `playRound`, and stopped in `finishFight`, `cancelFight`, `clearFight`. `stopCrowd()` takes no argument (a first draft passed a context and was fixed after reading the signature).
- **(l) MainActivity wiring:** DashboardScreen gets `onDismissAward = { viewModel.dismissAwardBanner() }` and `onClearNewRecords = { viewModel.clearNewRecords() }`; SettingsScreen gets `onNewCareer = { viewModel.abandonCareer(); onScreenChange(Screen.Dashboard) }` (verified at MainActivity.kt:655); LiveFightScreen gets `onGoAllOut`/`onStayPatient`; RankingsScreen gets `playerFighter = currentCareer.fighter`.
- **(m) Models + Save:** `latestAward: String? = null`, `newRecords: List<String> = emptyList()`, `vacantBelts: List<BeltOrg> = emptyList()` added to `CareerState`; full JSON round-trip in SaveManager (`latestAward` nullable, `newRecords`/`vacantBelts` arrays) with `opt*` defaults so old saves load with none. Verified in SaveManager.kt:417-419 and 773-784.

### Cross-workstream verification (coordinator, by hand-reading)
- `CareerState.latestAward` / `newRecords` (Models.kt:337-345) + `SaveManager` round-trip + `GameViewModel.clearNewRecords()` / `dismissAwardBanner()` (GameViewModel.kt:315, 321) all exist; dashboard banners render from them; MainActivity wiring confirmed (Dashboard 1053-1054, Settings 655, LiveFight 919-920, Rankings 448).
- `SoundEffects.playCrowd`/`stopCrowd` exist; GameViewModel calls them via `crowdStart()`/`crowdStop()` at fight start, KD/KO/TKO, and fight end/cancel/clear.
- Injury rule holds on both sides: dashboard never offers START CAMP while injured; engine postpones fights out of the window and refuses camp while injured.
- No two workstreams edited the same file. Brace/paren/bracket balance is 0 in all 9 game-logic files (hand-checked); every import, named argument, and `@Composable` context re-checked; the one smart-cast risk found (property access inside the repeat-last `onClick` lambda) was fixed by capturing a local val.

### What remains open after v2.1
- Vacant-belt UI button: logic + auto-attach done, but no screen button calls `arrangeVacantBeltFight()` yet.
- Claude v2 vetting verdict still pending (free-plan limit; one-time resume cron `claude-v2-review-resume-0205`, Tue 8 Dec 2026 02:05 WAT). Its verdict will be folded in as a follow-up round; it does not block v2.1.
- CI has not run on v2.1 — no local Android compiler; the build is unverified until CI is green. Version bump is in `app/build.gradle.kts` (versionCode 8, versionName "0.7.1").

## 22. v2.1 upload + CI + publish race (7 Dec 2026 ~23:06–23:48 WAT)
- All 40 v2.1 files uploaded via the GitHub website in 3 chunks (16 + 16 + 8), each file its own commit. Heads: chunk 1 `7d3022a`, chunk 2 `6d54c00`, chunk 3 `5a50c17` (113 commits total). No upload failed; no retries needed; GitHub API not used.
- CI run #116 on head `5a50c17` GREEN (3m 27s, assembleRelease, artifact "title-chase-debug-apk" 1.6 MB, 11 warnings only). Intermediate runs during chunk 2 (#92–96) went red while files were only partly uploaded; every run from #97 onward succeeded.
- PUBLISH RACE (lesson): the dev prerelease asset after run #116 was built from `ce1d0ad` (the music upload), NOT the head `5a50c17` — it contained the new theme (98,118 B) but NO crowd.ogg (30,861 B). Runs #115 (ce1d0ad) and #116 (5a50c17) were created 45 seconds apart and their publish steps raced on the same `dev` release tag. Verified by direct download: SHA-256 `0449ee5b666a1148f3be7e13dde427c71e0f4077d4ad11bde24c4b33b8ddf34f`, size 1,811,249 B, `META-INF/version-control-info.textproto` revision `ce1d0ad`, no 30,861 B entry. The asset is a valid v2.1 build except for the missing crowd audio (code falls back to silent, so the game still works, but the crowd feature would not sound).
- FIX: a single manual workflow dispatch on the head commit (no new push, no concurrent runs) was dispatched via the website at ~23:48 WAT to rebuild from `5a50c17` and republish the correct APK. The release asset must be re-downloaded and re-verified (crowd.ogg present, revision `5a50c17`) before the v2.1 link is sent to the owner. NEVER deliver a release asset whose version-control-info revision is not the head commit.
- RULE for future uploads: when files go up in rapid successive commits, the publish steps race and the release asset can end up one commit behind. After the final chunk, always verify the downloaded asset's revision and contents; if it is behind, dispatch ONE manual workflow run on the head and re-verify.
- RESOLVED same night: manual workflow dispatch (run #117, GREEN, 2m 52s, assembleRelease, head `5a50c17`) republished the correct APK. Verified by direct download: 1,842,261 bytes, SHA-256 `0b6d82a59bc19d634d0dd7eb57bd10fd70a3293d7fdfcd6c9b91112ea1c4d309`, revision `5a50c17`, label "Title Chase Boxing", version 0.7.1, new theme 98,118 B + new crowd 30,861 B + bell 7,922 B + Oswald Bold/SemiBold + 15 launcher icons all inside. Link sent to the owner. (Note: a whole-APK byte search for the label/version fails because AndroidManifest.xml is DEFLATE-compressed inside the APK — search the EXTRACTED manifest instead.)

## 23. v2.2 round (8 Dec 2026 ~09:35–09:47 WAT) — version 0.7.2, versionCode 9

- Trigger: owner feedback items 44–50 (8 Dec 2026 ~09:31 WAT) plus the 09:36 WAT priority emphasis: fighting first, arrangement second, competitions third — all three very easy to follow, no confusion.
- Version bump done by the coordinator: `app/build.gradle.kts` versionCode 9, versionName "0.7.2". JUnit line added by the coordinator (patch-spec addendum h): `testImplementation("junit:junit:4.13.2")`.
- Work split across five workers, one workstream each, strict file ownership (no two workers on the same file), then a follow-up worker E2 to apply E's GameViewModel patch spec after B finished. Coordinator hand-verified every changed file (brace/paren/bracket balance, imports, named arguments, @Composable context, call-site compatibility). NOTHING is claimed to compile — no local Android compiler exists; CI is the first compile.
- A — assistant + interface redesign (items 44, 46): NEW `state/NextAction.kt` (322 lines, pure `computeNextAction` + `nextActionForCareer`, 9 action types, fixed priority deadline → money → camp → press → arrange → advance, injury as a note only); NEW `ui/AssistantCard.kt` (209 lines, "YOUR COACH SAYS", full card + compact bar); `ui/DashboardScreen.kt` rewritten (832 lines, was 1,037; zero `verticalScroll`; merged next-fight + next-step into one primary-action card; 12 attributes moved to Career profile; 5 hub tiles Fight / Career / World / Money & Team / Menu; Advance Month pinned at the bottom; followers tile now `compactNumber`); `MainActivity.kt` (1,161 lines; computes `nextAction` once per composition, one `handleNextAction` mapping shared by card and bar, compact bar above every screen except dashboard and the in-fight sequence). Both forwarded wirings landed: `onForfeit` on FightDetailScreen and `onArrangeVacantBelt` on CompetitionsScreen.
- B — fight week + overdue (item 47, Claude game-breaking): `state/GameViewModel.kt` (4,813 → 4,993 lines in B's pass): NEW `forfeitBookings()` + `ForfeitResult` (loss on record, BOXREC FORFEIT entry, rank drop, poster "L — Forfeit", news, no purse; removal by booking instance — `ScheduledFight` has no id field, one booking per opponent makes the instance the identity); `dueScheduledFight()` returns current-month bookings only (`==`); `advanceMonth()` forfeits overdue ordinary bookings on the month turn (notes + news + notice after autosave, live fight session cleared); `scheduleFight()` refuses a second booking against the same opponent; `cancelFight()`/`finishFight()` match by opponent name only. `ui/FightScreens.kt` (1,445 → 1,598 lines): one state banner (fight week tonight / future / missed-forfeited), `isFightWeek` is `==`, WEIGH IN is the primary action, explicit "Forfeit this fight" action (ordinary fights only, confirm card), D's strategy-chips horizontal-scroll fix folded in. `sim/FightSim.kt` and `tools/fight-sim.py` deliberately untouched (overdue logic lives in the ViewModel; `rankAfterFight` already handles a loss). Guard choice: forfeit-on-advance, not block-advance — blocking needs a signal back to MainActivity/DashboardScreen and could soft-lock if the due opponent retired.
- C — music (item 45): NEW `tools-compose-music-v22.py`; `app/src/main/res/raw/title_chase_theme.ogg` replaced in place: 111,801 B (was 98,118), 60 s, OGG Vorbis mono 22050 Hz, Em7–C–G–D, walking bass, broken-chord arpeggio, melody one note per 1.5 s from 4 s, one peak A5 at 40 s resolving G4 at 57 s, decoded seam step 0.0395, no clipping (peak 0.8500). `MUSIC-NOTE.md` updated. Verified by measurements only; nobody has listened to it.
- D — followers + word breaking (items 48, 49): `ui/theme/Theme.kt` (new `compactNumber()` — thousands separators, never `$`; StatTile value shrinks by length, one line + ellipsis); `ui/CareerScreen.kt` ("Fans" now `compactNumber`); `ui/FinanceScreens.kt` (sponsor gate now `compactNumber`); `ui/LiveFightScreen.kt` (speed pills: 2 dp padding, one line + ellipsis). Audit found the ONLY money-formatted follower display in the app was DashboardScreen.kt:609 — fixed via A's file. The owner's exact "hu nt" was never reproduced (only displayed "hunt" is full-width); the pills/stat tiles are the inferred source.
- E — Claude carry-overs + vacant-belt button (item 50) + competitions simplification (09:36 emphasis): `state/SaveManager.kt` (`importRaw` now calls new `isValidImport()` — full parse through the real loaders + explicit checks before any write); `sim/CompetitionSim.kt` (`initialBelts` filters retired; NEW `nationsTeammates()` / `nationsTeamCanWin()` / `maxNationsTeamWins()`, `NATIONS_TEAM_SIZE = 3`); `model/Competitions.kt` (fictional promoters Victor Kane $2,000 / Dana Whitfield $250 / Silas Grant $0 with real trade-off maths; fictional judges Collins, Delgado, Okafor, Whitaker, Marchetti; `legacyScore` rivalry term removed, wins capped 200, KOs capped 100; NEW `AmateurState.olympicsAttemptedYear`); `ui/Milestone5Screens.kt` (AT A GLANCE card — competitions in, next match, one next step; vacant-belt card with one real GoldButton per belt calling new `onArrangeVacantBelt`; Nations Cup plain-language no-team / short-handed notes; finished competitions state the next edition); NEW `app/src/test/` JVM tests (`CompetitionSimTest.kt` 17 tests, `LegacyAndPurseTest.kt` 18 tests — 35 total, E reported 28, an undercount); `.github/workflows/android.yml` (`gradle testDebugUnitTest` step + emulator launch smoke test, API 34 x86_64, 20 s alive + logcat crash check); NEW `PATCH-SPEC-GAMEVIEWMODEL-V22.md` (6 entries + 2 addenda).
- E2 — patch spec applied to `state/GameViewModel.kt` (4,993 → 5,076 lines): (a) `hireTrainer` / `hireCutman` / `hireDoctor` charge one month's fee at hire via `postMoney` (cutman/doctor signature changed Unit → Boolean; MainActivity call sites are Unit-expected lambdas, value discarded); (b) `fightOlympics()` refuses when `olympicsAttemptedYear == career.year`, records the year; (c) `fightAmateurBout()` / `fightOlympics()` write wins/losses to `amateur.record` only; (d) Nations Cup call-up requires `nationsTeamCanWin` at the October site and in `acceptNationsCallUp()` (pre-fix CALLED_UP saves with no team are withdrawn); (e) `signPromoter()` charges the signing fee, returns Boolean; (f) `importSave()` verified no-change-needed. Spec's two optional items deliberately not applied: `teammateWins()` → `nationsTeammates()` swap (same call) and the FinanceScreens.kt signature change (no direct call sites there).
- KEYSTORE VERIFICATION (item 50): local `keystore/title-chase-release.jks` is 2,754 bytes, SHA-256 `d4c9dbbfa58c9717b6992356a4d0b14e6ef2fb47a3e96a09c13dfa2c19724205`, matching the GitHub Actions secret confirmed by CI run #76 diagnostics (2,754 bytes / same SHA / 3,672-char base64). The secret IS the backup, stored outside the workspace. Keystore file was NOT copied anywhere.
- NOT uploaded to GitHub by this round. The main agent uploads. After upload, CI must go green (first compile of all of this, first run of the 35 tests, first emulator smoke test) before any APK link is sent. The v2.1 publish-race rule still applies: verify the downloaded asset's revision is the head commit.
- Honest gaps (see OWNER-FEEDBACK v2.2 status): nothing compiled locally; 35 tests + smoke test unrun; new music listening-unchecked; dashboard height estimated not measured; forfeit keeps belts; `model/Social.kt:279` ungrouped counts; bar hidden in the in-fight sequence; "Call off" still free while a missed fight costs a loss; `canSimulateFight()` still uses `<=`.
