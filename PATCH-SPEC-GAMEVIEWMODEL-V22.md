# Patch spec — GameViewModel.kt carry-overs, Title Chase v2.2 (0.7.2)

Workstream E could not edit `GameViewModel.kt` (file ownership), so the
carry-overs that live there are specified here as exact, ready-to-apply
edits. Each entry names the function, the line numbers as read, what is
wrong, and the exact replacement code. Apply them with the function name
as the anchor, not the line number alone.

> **WARNING — line numbers are moving.** `GameViewModel.kt` was 4,813
> lines when this round started and 4,993 lines when this spec was
> written (~09:40 WAT, 8 Dec 2026): other workstreams are editing the
> same file in parallel. Every function body below was re-read at the
> stated line before writing, and the bodies are unchanged — only
> shifted. If a line number no longer matches when you apply an entry,
> find the function by name and apply the same replacement there.

Conventions used in the replacements (all already exist in the file):
- `postMoney(ledger, month, year, cash, label, amount)` returns
  `Pair<List<MoneyEntry>, Long>` (ledger, new cash); amount `0L` is a
  no-op (private fun, ~L167). Follow the `buyGym` pattern: post the
  money, then `copy(cash = posted.second, moneyLedger = posted.first,
  netWorth = career.netWorth - cost)`.
- `showNotice(...)` + `autosave()` after a state change, as the
  neighbouring functions do.
- `nationsTeamCanWin(...)` and `nationsTeammates(...)` are the new
  helpers in `sim/CompetitionSim.kt` (workstream E, already landed).
- `Promoter.signingFee: Long` is the new field in
  `model/Competitions.kt` (workstream E, already landed).
- `AmateurState.olympicsAttemptedYear: Int = 0` is the new field in
  `model/Competitions.kt`, already saved and loaded by
  `state/SaveManager.kt` (workstream E, already landed). Old saves load
  with `0` (never attempted).

---

## (a) Staff hire/fire exploit — charge the staff cost at hire

**Functions:** `hireTrainer` (~L3893), `hireCutman` (~L3944),
`hireDoctor` (~L3953). Month-end charging: `advanceMonth` (~L560
trainer, ~L603 cutman, ~L623 doctor).

**What is wrong (Claude v2, confirmed by reading):** hiring is free.
`hireTrainer` only checks `cash >= monthlyFee` and never takes any
money; `hireCutman` / `hireDoctor` have no cash check at all. The
monthly fees are charged only inside `advanceMonth`. So: hire an Elite
trainer ($700/month) or Elite cutman/doctor ($600/month) after the
month's charge, fight with the Elite corner team, fire before the next
month-end, and pay nothing. The one-fight-a-month scheduling does not
close this.

**Fix:** charge one month's fee as a non-refundable hiring fee at the
moment of hire, on the ledger, with a cash check. This is deliberately
a *hiring* fee, not the month's fee paid early: the monthly fee is
still charged at the next `advanceMonth` exactly as before, so there
is no prepaid flag to track and no double-charge question. Hiring
mid-month and reaching month-end in the same month costs the hiring
fee plus that month's fee — the honest cost of hiring mid-month.
Firing stays free (already the case for `fireTrainer`): the fee was
paid at hire and is not refunded. Hiring `StaffLevel.NONE` (the way a
cutman/doctor is let go) costs $0, as its fee is $0.

**Replacement — `hireTrainer`:** replace the `if (career.cash <
trainer.monthlyFee) return false` line and the `_career.value =
career.copy(...)` block with:

```kotlin
        if (career.cash < trainer.monthlyFee) return false
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Hired trainer ${trainer.name} — hiring fee",
            -trainer.monthlyFee
        )
        _career.value = career.copy(
            trainer = trainer,
            trainerName = trainer.name,
            // Milestone 6 (v2): a new trainer starts at bond 10.
            trainerBond = 10,
            // v2 accurate money: a new trainer starts with no unpaid
            // months and a fresh bond discount to earn.
            trainerBondCutUsed = false,
            trainerUnpaidMonths = 0,
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth - trainer.monthlyFee
        )
        return true
```

**Replacement — `hireCutman`:** replace the whole function with:

```kotlin
    /** Hires a cutman at a level. One month's fee is charged as a
     * hiring fee, so hiring Elite, fighting, and firing before
     * month-end is never free. The monthly fee is still charged
     * at each Advance Month. Hiring NONE (letting him go) is free. */
    fun hireCutman(level: StaffLevel): Boolean {
        val career = _career.value ?: return false
        if (career.cash < level.monthlyFee) return false
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Hired cutman (${level.displayName}) — hiring fee",
            -level.monthlyFee
        )
        _career.value = career.copy(
            cutmanLevel = level,
            cutmanUnpaidMonths = 0,
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth - level.monthlyFee
        )
        return true
    }
```

**Replacement — `hireDoctor`:** same shape, with "doctor" wording:

```kotlin
    /** Hires a doctor at a level. One month's fee is charged as a
     * hiring fee, so hiring Elite, fighting, and firing before
     * month-end is never free. The monthly fee is still charged
     * at each Advance Month. Hiring NONE (letting him go) is free. */
    fun hireDoctor(level: StaffLevel): Boolean {
        val career = _career.value ?: return false
        if (career.cash < level.monthlyFee) return false
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Hired doctor (${level.displayName}) — hiring fee",
            -level.monthlyFee
        )
        _career.value = career.copy(
            doctorLevel = level,
            doctorUnpaidMonths = 0,
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth - level.monthlyFee
        )
        return true
    }
```

**Call sites — verified, no change needed, one optional improvement:**
`MainActivity.kt` ~L719–723 passes `{ trainer -> viewModel.hireTrainer(trainer) }`,
`{ level -> viewModel.hireCutman(level) }`, `{ level ->
viewModel.hireDoctor(level) }` as `(Trainer) -> Boolean` /
`(StaffLevel) -> Unit` lambdas. Kotlin discards the returned Boolean
where `(StaffLevel) -> Unit` is expected, so the existing call sites
compile unchanged. Optional: change `FinanceScreens.kt` ~L121–122
`onHireCutman: (StaffLevel) -> Unit` / `onHireDoctor: (StaffLevel) ->
Unit` to `(StaffLevel) -> Boolean` so the Finance screen can show
"could not afford it" when hire returns false, mirroring what it
already does for `onHireTrainer: (Trainer) -> Boolean`.

**How the month-end fee charging interacts (checked):** `advanceMonth`
charges the trainer/cutman/doctor monthly fee when cash covers it
(~L560/603/623), warns on the first unpaid month, and lets the member
leave after 2 unpaid months (3 for a trainer with bond >= 50). None of
that changes. The hiring fee is a separate one-off line, so a hire
never dodges the next month-end charge and no month is ever charged
twice for the same thing.

---

## (b) Olympics once-only — `fightOlympics()` must not be retryable until gold

**Function:** `fightOlympics()` (~L4672–4714).

**What is wrong (Claude v2, confirmed by reading):** the only guards
are `!amateur.phaseActive`, `month != 8`, `year % 4 != 0`. A failed
Olympics (no gold) leaves `phaseActive` true, so the player can call
it again in the same August until he wins gold — and each attempt adds
wins to the pro record (see (c)). There is no record anywhere that the
Olympics were attempted.

**Fix:** record the attempt year in the already-added
`AmateurState.olympicsAttemptedYear` and refuse a second attempt in
the same year. A failed Olympics still leaves the amateur phase open
for ordinary bouts; the next Olympic chance is four years later, by
which time the 5-bout amateur phase is normally over. Gold still ends
the phase, as before.

**Replacement:** in the guard at the top of `fightOlympics()`,
replace:

```kotlin
        if (!amateur.phaseActive || career.month != 8 ||
            career.year % 4 != 0
        ) {
            return null
        }
```

with:

```kotlin
        if (!amateur.phaseActive || career.month != 8 ||
            career.year % 4 != 0 ||
            amateur.olympicsAttemptedYear == career.year
        ) {
            return null
        }
```

And in the `_career.value = career.copy(...)` at the end of the
function, replace:

```kotlin
            amateur = amateur.copy(
                olympicGold = amateur.olympicGold || gold,
                phaseActive = !gold
            )
```

with (this half is shared with (c) — apply both together):

```kotlin
            amateur = amateur.copy(
                record = newAmateurRecord,
                olympicGold = amateur.olympicGold || gold,
                olympicsAttemptedYear = career.year,
                phaseActive = !gold
            )
```

where `newAmateurRecord` is defined just before the copy, as in (c).
The UI side is already done: `AmateurScreen` in
`ui/Milestone5Screens.kt` hides the "Fight the Olympics" button once
`olympicsAttemptedYear == career.year` and shows "Olympics fought
this year — next chance in ${year + 4}."

---

## (c) Amateur wins separate from the pro record

**Functions:** `fightAmateurBout()` (~L4632–4670),
`fightOlympics()` (~L4672–4714).

**What is wrong (Claude v2, confirmed by reading):** both functions
write amateur results into `career.fighter.record` — the professional
record. `fightAmateurBout` copies `wins`/`losses` onto the pro
record; `fightOlympics` adds up to 3 wins (and a loss) to it. So a
player starts his pro career with amateur wins already on the books,
and the pro record, rankings logic, `experienceLabel`, and
`legacyScore` all read amateur fights as pro fights. The amateur
record (`AmateurState.record`) exists and is saved — including the
Olympic hopeful's starting 12-1 in `newCareer` — but nothing ever
writes to it after creation.

**Fix:** write amateur results to `amateur.record` only. The pro
record (`fighter.record`) is untouched until the first professional
fight. Consequence, checked: a 5-bout amateur now turns pro 0-0,
which is correct; nothing else reads `amateur.record` for display yet
(the Amateur screen shows bouts fought, gold, and phase), so no
display breaks — showing the amateur W-L on that screen is a
follow-up, not part of this fix.

**Replacement — `fightAmateurBout()`:** replace:

```kotlin
        val newFighter = career.fighter.copy(
            attributes = career.fighter.attributes.plus(mapOf(focus to 1)),
            record = career.fighter.record.copy(
                wins = career.fighter.record.wins + if (won) 1 else 0,
                losses = career.fighter.record.losses + if (won) 0 else 1
            )
        )
        val boutsFought = amateur.boutsFought + 1
        val phaseOver = boutsFought >= 5
        _career.value = career.copy(
            fighter = newFighter,
            followers = career.followers + if (won) 5 else 0,
            amateur = amateur.copy(
                boutsFought = boutsFought,
                phaseActive = !phaseOver
            )
        )
```

with:

```kotlin
        val newFighter = career.fighter.copy(
            attributes = career.fighter.attributes.plus(mapOf(focus to 1))
        )
        val boutsFought = amateur.boutsFought + 1
        val phaseOver = boutsFought >= 5
        val newAmateurRecord = amateur.record.copy(
            wins = amateur.record.wins + if (won) 1 else 0,
            losses = amateur.record.losses + if (won) 0 else 1
        )
        _career.value = career.copy(
            fighter = newFighter,
            followers = career.followers + if (won) 5 else 0,
            amateur = amateur.copy(
                record = newAmateurRecord,
                boutsFought = boutsFought,
                phaseActive = !phaseOver
            )
        )
```

**Replacement — `fightOlympics()`:** replace:

```kotlin
        val gold = wins == 3
        val newFighter = career.fighter.copy(
            record = career.fighter.record.copy(
                wins = career.fighter.record.wins + wins,
                losses = career.fighter.record.losses + if (gold) 0 else 1
            )
        )
        _career.value = career.copy(
            fighter = newFighter,
            followers = career.followers + if (gold) 1000 else wins * 20,
            amateur = amateur.copy(
                olympicGold = amateur.olympicGold || gold,
                phaseActive = !gold
            )
        )
```

with:

```kotlin
        val gold = wins == 3
        val newAmateurRecord = amateur.record.copy(
            wins = amateur.record.wins + wins,
            losses = amateur.record.losses + if (gold) 0 else 1
        )
        _career.value = career.copy(
            followers = career.followers + if (gold) 1000 else wins * 20,
            amateur = amateur.copy(
                record = newAmateurRecord,
                olympicGold = amateur.olympicGold || gold,
                olympicsAttemptedYear = career.year,
                phaseActive = !gold
            )
        )
```

(Apply together with (b): the `olympicsAttemptedYear` line above is
the (b) half of the same copy.)

---

## (d) Nations Cup call-up guard — never call up a player with no team

**Functions:** `processCompetitions()` month-10 branch (~L1780–1830,
call-up at ~L1788–1820), `acceptNationsCallUp()` (~L1282–1310).
Helper: `teammateWins()` (~L1383–1402).

**What is wrong (Claude v2, confirmed by reading):** the October
call-up goes out whenever `isBest` is true, and `isBest` is true when
`bestRank == null` — i.e. when there is NO roster fighter from the
player's country at all. But the tie needs 2 wins out of 3
(`NATIONS_SEMI` / `NATIONS_FINAL` branches), and the two teammates
come from `bestFromCountry(..., 2, ...)` in `teammateWins()`. With
zero countrymen the team can win at most 1 of 3 — unwinnable — yet the
player is still called up. (With one countryman the tie is still
winnable: both bouts must be won. So the guard is "at least one
countryman", not a full squad of two. This was checked against the
`teamWins >= 2` threshold, not assumed.)

**Fix (two places):**
1. The call-up site: only issue the call-up when the team can win.
2. `acceptNationsCallUp()`: re-check, so a save that already holds a
   `CALLED_UP` stage from before this fix cannot be answered into an
   unwinnable cup.

Workstream E already landed the sim side
(`nationsTeamCanWin()` in `sim/CompetitionSim.kt`) and the UI side
(`CompetitionsScreen` in `ui/Milestone5Screens.kt` now says plainly
when there are no countrymen, and warns when there is only one).

**Replacement 1 — call-up site.** Add the import next to the existing
one (~L102):

```kotlin
import com.titlechase.boxinglegacy.sim.nationsTeamCanWin
```

Then replace:

```kotlin
                    val isBest = bestRank == null ||
                        career.rank <= bestRank
                    if (isBest) {
```

with:

```kotlin
                    val isBest = bestRank == null ||
                        career.rank <= bestRank
                    val hasTeam = nationsTeamCanWin(
                        world.fighters, career.fighter.countryCode, newYear
                    )
                    if (isBest && hasTeam) {
```

And in the `else` branch of the same `if`, replace the note:

```kotlin
                                note = "${bestCountryman?.name} is " +
                                    "ranked ahead for " +
                                    "${career.fighter.country}."
```

with:

```kotlin
                                note = if (!hasTeam) {
                                    "No countrymen in the division — " +
                                        "no team to call up."
                                } else {
                                    "${bestCountryman?.name} is " +
                                        "ranked ahead for " +
                                        "${career.fighter.country}."
                                }
```

**Replacement 2 — `acceptNationsCallUp()`.** Immediately after the
existing stage guard:

```kotlin
        if (career.competitions.nations.stage != NationsStage.CALLED_UP) {
            return
        }
```

insert:

```kotlin
        // v2.2: a save from before the call-up guard can still hold
        // a CALLED_UP stage with no team behind it. Refuse it
        // cleanly instead of answering the player into an unwinnable cup.
        if (!nationsTeamCanWin(
                _world.value.fighters, career.fighter.countryCode, career.year
            )
        ) {
            _career.value = career.copy(
                competitions = career.competitions.copy(
                    nations = career.competitions.nations.copy(
                        stage = NationsStage.NOT_ENTERED,
                        note = "Call-up withdrawn — no countrymen " +
                            "in the division."
                    )
                )
            )
            showNotice(
                "The call-up was withdrawn — your country has no team."
            )
            autosave()
            return
        }
```

**Optional, same area:** `teammateWins()` (~L1383) calls
`bestFromCountry(_world.value.fighters, career.fighter.countryCode, 2,
career.year)`; replacing that call with
`nationsTeammates(_world.value.fighters, career.fighter.countryCode,
career.year)` gives the identical list with the intent named. Not
required — the two are the same call.

---

## (e) Promoter signing cost — signing is no longer free

**Function:** `signPromoter()` (~L4531–4535).

**What is wrong (Claude v2, confirmed by reading):** signing is free
— `signPromoter` just sets `promoter = promoter`. Combined with the
old near-identical pool, there was never a reason not to sign the
biggest-cut promoter. Workstream E already fixed the pool itself in
`model/Competitions.kt`: three fictional promoters with distinct
cuts (30/15/8%), distinct boosts (+60/+20/+5%), and distinct signing
fees ($2,000/$250/$0). The fee only bites if this call site charges
it.

**Fix:** charge `promoter.signingFee` on the ledger at signing, refuse
when the player cannot afford it, and return whether it worked.
Leaving a promoter stays free and refunds nothing
(`leavePromoter()` unchanged). Switching promoters charges the new
promoter's fee each time; leaving and re-signing the same one charges
again — intended, and the Promoter screen now shows every fee before
the player taps Sign.

**Replacement — `signPromoter`:** replace the whole function with:

```kotlin
    /** Signs a promoter: bigger purses, a cut of every purse, no manager cut.
     * Signing costs the promoter's one-off signing fee (see
     * PROMOTER_POOL): free for Silas Grant, $250 for Dana Whitfield,
     * $2,000 for Victor Kane. Returns false when the player cannot
     * afford the fee. */
    fun signPromoter(promoter: Promoter): Boolean {
        val career = _career.value ?: return false
        if (career.cash < promoter.signingFee) return false
        val posted = postMoney(
            career.moneyLedger, career.month, career.year, career.cash,
            "Signed promoter ${promoter.name} — signing fee",
            -promoter.signingFee
        )
        _career.value = career.copy(
            promoter = promoter,
            cash = posted.second,
            moneyLedger = posted.first,
            netWorth = career.netWorth - promoter.signingFee
        )
        return true
    }
```

(`postMoney` with amount `0L` is a no-op, so the free promoter needs
no special case.)

**Call site — verified, no change needed:** `MainActivity.kt` ~L568
passes `onSign = { promoter -> viewModel.signPromoter(promoter) }` as
`(Promoter) -> Unit`; Kotlin discards the returned Boolean, so it
compiles unchanged. The UI cannot yet tell the player the signing
failed for lack of cash — the Promoter screen shows the fee up front,
so this is acceptable for v2.2.

---

## (f) `importSave()` call-site — NO CHANGE NEEDED

**Function:** `importSave()` (~L4952–4965).

**Verified by reading:** it reads the picked file's text and delegates
to `SaveManager.importRaw(context, text)`, showing the notice only
when that returns true. `importRaw` now fully parse-checks the import
(`isValidImport` in `state/SaveManager.kt`, workstream E, already
landed): version, required fighter/attributes/record/competitions/
amateur/world structure, sane ranges, and a full parse through the
real `careerFromJson` / `worldFromJson` loader — all BEFORE any write.
A malformed import returns false and the autosave slot is untouched,
so there is nothing for the call site to add.

**Known gap, out of scope, not a fix for this entry:** after a
successful import the ViewModel does not reload the career into
memory — the imported save appears as Continue on the title screen
after a relaunch. That was already the behaviour before this round.

---

## Addendum (g) — MainActivity: wire the vacant-belt button

**File:** `MainActivity.kt` (not workstream E's file).
**Call site:** `CompetitionsScreen(...)` (~L506–515).

Workstream E added the button itself in `ui/Milestone5Screens.kt`:
a "VACANT BELTS" card on the Competitions screen with one real
`GoldButton` per vacant belt ("Fight for the vacant X belt"), shown
only when the player is ranked top 10, calling the new
`onArrangeVacantBelt: (BeltOrg) -> Unit = {}` parameter. The target
function is verified to exist: `arrangeVacantBeltFight(org: BeltOrg):
Boolean` (~L369), which already enforces top-10-only and vacant-only
and returns false otherwise.

**One line to add** to the `CompetitionsScreen(...)` call:

```kotlin
                onArrangeVacantBelt = { viewModel.arrangeVacantBeltFight(it) },
```

Until this line lands, the screen compiles and the button renders,
but tapping it does nothing (the parameter defaults to `{}`). The
returned Boolean is discarded by the `(BeltOrg) -> Unit` parameter
type, so no other change is needed.

---

## Addendum (h) — JUnit dependency for the new JVM tests

**File:** `app/build.gradle.kts` (coordinator's file, not workstream E's).

Workstream E added `app/src/test/java/com/titlechase/boxinglegacy/
CompetitionSimTest.kt` and `LegacyAndPurseTest.kt`, written in
standard JUnit 4 style. The project declares **no** test dependency
anywhere, so the tests cannot compile until one line is added to the
`dependencies` block:

```kotlin
    testImplementation("junit:junit:4.13.2")
```

Until that lands, the `testDebugUnitTest` step added to
`.github/workflows/android.yml` fails at compile time. The tests
have not been run anywhere (no local Android compiler in this
environment) — CI is their first run.

---

## Deliberately NOT in this spec

The following Claude carry-overs were verified as real but belong to
other workstreams (owner priority for this round: fighting first,
arrangement second, competitions third), so they are listed here so
they are not mistaken for missed items:
- Overdue ordinary fights never removed / same man fought repeatedly
  for fresh purses (arrangement workstream).
- FightSim fixes: swelling sign bug, Power scaling damage, Durability
  / Clinch / Stamina unwired, stoppage asymmetry, scorecard/robbery
  edge cases (fighting workstream).
- Autosave overwriting the single-slot notice; unpaid bills vanishing
  ("the bill is still waiting" is false); `retire()` not vacating
  belts; title-defence over-count; dynasty son's year and Hall of
  Fame status; `rankChange` hard-coded 0 (other workstreams).
