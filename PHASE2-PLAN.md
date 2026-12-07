# Title Chase: Boxing Legacy — Phase 2 build plan

Owner said "Go" on 7 Dec 2026. Phase 1 verified: Kotlin + Jetpack Compose
builds in GitHub Actions, APK 9,445,016 bytes (9.01 MB), dev prerelease live.
Phase 2 builds the real game, in milestones. Each milestone must compile
and produce a working APK before the next starts. Owner playtests each
milestone. Size must stay under 10 MB — watch the roster data size.

## Milestone 1 — Core + boxer creation + dashboard
- Data model: Fighter (12 attributes: Power, Killer Instinct, Speed,
  Accuracy, Counterpunching, Stamina, Defence, Chin, Durability,
  Recovery, Heart, Clinch), Record, Title, Rivalry, Career state.
- Boxer creation: name, country, style, stance, ability, age, weight
  division, origin story (street kid / Olympic hopeful / ex-soldier /
  gym rat) with starting bonuses, fighter traits, difficulty
  (Easy/Normal/Hard, default Normal).
- Dashboard screen: boxer header, 12 attribute bars, stat tiles
  (net worth, condition, rank, followers), menu buttons (Personal News,
  Finance, Career, Rivalries, Boxing News, Rankings, Arrange Fight,
  Advance Month, Buy, Save/Load). Dark navy/gold look.

## Milestone 2 — Advance Month + rankings + news
- Advance Month loop: ageing, condition, money, followers, world
  simulation (other fighters fight, rankings move).
- Rankings screen: 500-fighter living division, real historical names,
  tabs (Rankings/Retired/HOF/Records/Lineage), org filters
  (RING, WBC, WBA, IBF, WBO, NABF, European, Cwealth, British, ABU,
  OPBF, PABA), rank ranges.
- Personal News + Boxing News feeds. Career Statistics screen.

## Milestone 3 — Fights (the heart of the game)
- Arrange Fight screen: opponent cards, purses, rank-gated call-outs.
- Weigh-in screen with Bad Blood meter and the four choices.
- Round Strategy screen: coach advice, health/stamina bars, camp
  modifiers, 10 strategy buttons.
- Fight simulation engine: round-by-round, commentary feed,
  knockdowns, corner decisions between rounds, judges scoring,
  hometown bias, split decisions.
- Live fight screen with speed controls and stamina bars.
- Victory/defeat screen: Compubox stats, purse split, ranking climb,
  highlight reel hook, rivalry heat preview, fan reactions.
- Post-fight interview modal with five mic choices and real
  consequences (fans, Bad Blood, next-opponent heat).

## Milestone 4 — Camps, money, rivalries
- Training Camp: 6 camp focuses with stat trade-offs, sparring partner
  choice, camp length (4/6/8 weeks), camp incidents, trainer bonus,
  camp diary, condition carry-over.
- Finance screen: net worth, cash, manager/trainer cards, team cuts,
  living expenses, sponsors, gym building.
- Rivalries: Bad Blood meter, lifetime rivalries, haters (ducking,
  money demands, call-outs), rematch/trilogy reignition.
- Injuries, ageing/decline, retirement.

## Milestone 5 — Competitions, dynasty, saves, polish
- Competitions: Belts (WBC/WBA/IBF/WBO + regionals), Champions
  Tournament (top-8, May–Jul), Knockout Cup (open draw, Jan–Mar),
  Nations Cup (team event, Nov–Dec every 2 years). Staggered calendar
  in the Advance Month loop; no fighter in two competitions in a month.
- Gym/stable management mode, promoter system, judges/controversy,
  legacy score + Hall of Fame, ring walk, amateur career + Olympics,
  dynasty mode (son inherits rivals), proper multi-slot file saves.
- Simple 2D fight view.

## Delivery
- Code lives in app/src/main/java/com/titlechase/boxinglegacy/ plus
  data files under app/src/main/assets/ (roster as compact JSON).
- Push route: GitHub connector push-files if it works (test first);
  otherwise the GitHub website, one file per commit.
- Every milestone: CI build must pass and the APK must stay under
  10 MB before the next milestone starts.
