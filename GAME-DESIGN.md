# Title Chase: Boxing Legacy — game design scope

Owner decision, 7 Dec 2026: our game must include ALL the exciting things from Sim: Heavyweight Boxing, PLUS the new upgrades. Nothing from the original is dropped.

## v2 scope — what is REAL in the code (7 Dec 2026)
This section states the v2 truth, including the points Claude's
first vetting flagged as design-vs-code contradictions:
- **Roster: 300 fighters, heavyweight only.** The roster is 60
  known-record historical heavyweights (Ali, Louis, Marciano,
  Dempsey, Johnson, Foreman, Liston, Frazier, Holmes, Cooper…)
  + 240 generated heavyweights, sorted by rating. Rank ranges in
  Rankings are built from the real size (1-100 / 101-200 /
  201-300 only). There is no 500-fighter division, no 2,500+
  roster, no 300 legends in v2 — those numbers in earlier drafts
  were wrong. **Weight divisions: heavyweight only in v2.**
  "All weight divisions + multi-division champion" is a planned
  upgrade, not built. Creation offers one division (heavyweight).
- **Career starts January 1960.** There is no 1880-to-present era
  system in v2: rounds scale with the player's rank (4 rounds
  below rank 400, 6 to 200, 8 to 50, 10 to 10, 12 in the top 10),
  not with the year. The world sim starts in Jan 1960 with the
  full 300-fighter roster.
- **Belts from day one (deliberate simplification).** The four
  major belts (WBC/WBA/IBF/WBO) are held from career start by the
  top 4 rated fighters, and regional belts by the rest — like the
  original game. Historically the WBC was founded in 1963 and the
  IBF/WBO later; the game does not model sanctioning-body
  founding dates. This is a gameplay simplification, kept
  deliberately, not an oversight.
- **Competitions are real fights, not auto-sims:** Belts all year
  (title fights arranged by the player); Knockout Cup Jan-Mar
  (enter in January, quarter-final Jan, semi-final Feb, final
  Mar — one loss and you are out); Champions Tournament May-Jul
  (invited in April if ranked top 8; two group bouts, May and
  June — win BOTH to reach the July final; no semi-final);
  Nations Cup Nov-Dec every 2 years (called up in October if
  best-ranked from your country; semi-final Nov, final Dec; the
  team needs 2 wins out of 3 bouts — your bout plus your two
  countrymen's, simmed). The player's own tournament bouts are
  booked as real fights and PLAYED round by round, never
  simulated; a missed tournament bout is a forfeit (out of that
  competition). At most one competition runs in any month, and
  no two fights share a month — a plain fight booked in a
  tournament bout's month is bumped a month later. Prizes:
  Cup $3,000, Champions $5,000, Nations $4,000. The Knockout
  Cup final and the Tournament final are the "big fight"
  moments that earn posters.
- **Records leaderboards: only 7 real categories** (most wins,
  most KOs, highest KO% min 10W, most fights, best win% min 15F,
  retired fewest defeats min 30F 25W, oldest active boxer), top 5
  each, computed from the live roster. Reigns, title-fight
  counts, fastest stoppage, career earnings and win streaks are
  NOT tracked, so those categories stay hidden, never faked.
- **Awards: only 3 computable categories** (Fighter of the Year,
  Young Fighter, KO of the Year). Fight of the Year, Upset,
  Comeback, Olympic Champions, World Amateur stay hidden.
- **Finance: 12 tabs, all functional** (Overview, Sponsors,
  Markets, Business, Property, Luxury, Family, Friends, Home,
  Trainer, Bank, News). See the v2 section below.
- **Saves: 3 manual slots + autosave slot 0** (atomic writes,
  schema version 1, `opt*` defaults on load).
- **Music:** one original 50-second loop + one original bell
  sound. No licensed music anywhere in the game.
- **Fonts:** Oswald Bold + SemiBold (Google Fonts, OFL) for
  headings/buttons/big numbers; system sans for body.
- **No-copy rule (owner, 7 Dec 2026):** every line of text,
  every layout, every piece of art/sound in the game is written
  fresh in Title Chase's own words and style. Reference
  screenshots show structure only, never wording. Dream fights
  were proposed and REJECTED by the owner — not in the game.
- **Challenges come TO the player:** rivals (Bad Blood >= 40),
  belt contenders (top 10, when the player holds a belt) and
  mandatory defences (belt held 6 months without a defence)
  issue challenges — Boxing News + feed post + dashboard
  notice. Accept / Decline / Negotiate once. Declining costs
  fans, heat and goodwill; ducking a mandatory warns at 2
  months and STRIPS the belt at 3. A beaten rival with Bad
  Blood >= 30 demands a rematch ~50% of the time.
- **Fighter profiles:** tapping any fighter's row anywhere
  (Rankings, Rivalries, Career, Boxing News, feed, challenge
  cards) opens his full profile — 12 attribute bars, style,
  trait, stance, age, height, weight, country, record, rank,
  belts, last 5 from the living world's fight log — plus
  COMPARE WITH ME (side-by-side attributes). Rank movement
  does not exist yet; roster fighters have no career earnings
  and no hometown (country only).
- **Living world:** every month the AI fighters fight each
  other (up to 24 bouts, results in Boxing News), age, retire
  and are replaced by debuting prospects each January. The
  division moves even when the player does not fight.
- **Quick start, tutorials, scouting, simulate, haptics:**
  Quick Start (one tap, preset boxer, straight to Arrange
  Fight); 6-card quick tutorial after splash + story intro,
  once only, replayable in Settings; first-fight coach tips
  on the strategy and fight screens, once only; scouting
  report on the fight detail screen (strengths, weaknesses,
  how to beat him, last 5); SIMULATE for ordinary fights
  only — title, rivalry, tournament and mandatory fights are
  ALWAYS played; haptics on big moments (toggle in Settings).
  Medical suspensions were DROPPED by the owner — no forced
  rest after a KO loss, ever.
- **Scoring follows the fight:** rounds scored from damage,
  knockdowns (10-8), hurt states and stamina; the decision
  follows the rounds. Robberies are ~3%, close fights only,
  marked CONTROVERSIAL with a rematch path. All three
  judges' cards are shown round by round. Headless sim (500
  fights each): the decision matches the damage-winner AND
  rounds-winner ~97% of the time (slugger-vs-weak-chin 98.5%,
  average 97.0%, featherfist-vs-iron-chin 96.8%,
  slugger-vs-iron-chin 98.8%); wrong winner 0.3-2.3%; KD
  violations 0.
- **Starting money (owner, 7 Dec 2026):** Easy $7,500, Normal
  $4,000, Hard $2,000.
- **Scheduling:** arranged fights are scheduled 1 month out
  (2 months for a belt or Bad Blood >= 30), never the same
  day; a second fight always lands after the last booked one.
  The gap is for camps, sparring, the press conference and
  the weigh-in (fight week).
- **Money:** every purse, team cut, camp cost, monthly fee,
  living expense, sponsor payment and investment result is a
  line in Finance with a running balance; team cuts come out
  of each purse automatically. Unpaid team members are warned
  first, then leave after a second unpaid month (trainer:
  bond >= 50 waits 3 months; bond >= 75 works one fight for
  a 5% cut once). The trainer NEVER leaves over losses —
  non-payment is the only exception. Tournament prizes are
  the one cash source not yet on a ledger line (follow-up).
- **Injuries in v2** are cuts and swelling from accumulated
  damage only — no broken hands, no concussions, no random
  career-enders (owner fairness rule). The "Proposed ideas"
  injury line below is aspirational, not built.
- **Count stages:** during a referee count the downed
  fighter's state is visible — flat/dazed at 1-3, visibly
  trying to rise at 4-7 if his Heart is high (on one knee at
  6), rising wobbly or sinking back at 8-10. Trying depends
  on Heart, not on the outcome.
- **Release build:** R8 minified release; signing keystore
  kept in the workspace (never in the repo), passwords only
  in local.properties. CI builds the signed release when the
  4 GitHub secrets exist, debug fallback otherwise.
- **Asset tolerance:** music, bell and Oswald resolve by
  NAME at runtime — the build compiles and runs without the
  binary assets (silent/system-sans fallback) and the full
  experience activates once the 4 files (res/raw theme +
  bell, res/font Oswald x2) are in the repo.

## Rule
Real historical boxers and trainers, like the original (owner decision 7 Dec 2026: "Use real name"). No copied text, art, code or assets from Sim: Heavyweight Boxing or any other game — only the names and the historical facts (records, dates) that the genre uses.

## Features from the original (all included, fictionalised)
- Create a boxer: name, country, fighting style, stance, ability level, age.
- 12 attributes: Power, Killer Instinct, Speed, Accuracy, Counterpunching, Stamina, Defence, Chin, Durability, Recovery, Heart, Clinch.
- Core loop: Advance Month, Arrange Fight, Rankings, News, with earnings, energy and followers.
- Career starts January 1960 with a 300-fighter heavyweight division (60 historical + 240 generated). No era system in v2.
- Training camps, rivalries, annual awards, Hall of Fame, Continue Universe.
- Dynasty mode: continue the career as your son.

## The 8 upgrades (ours only)
1. Free full career, no trial wall, no paywall to keep playing.
2. All weight divisions, plus multi-division champion. PLANNED, NOT BUILT IN v2: the game is heavyweight-only for now; creation offers one division.
3. Playable amateur career with the Olympics.
4. Gym and stable management mode alongside single-fighter career.
5. Dynasty and family depth from day one.
6. Simple 2D fight view.
7. Proper file-based saves with multiple slots (no confusing copy-paste).
8. Rivalry and media choices with real consequences.

## Constraints
- Size target: under 10 MB download.
- Stack: native Kotlin + Jetpack Compose, built free via GitHub Actions (public repo).
- Repo: https://github.com/Alamutu1/title-chase-boxing-legacy
- No publishing to Google Play by the agent; the owner handles the Play listing.
- Owner playtests; agent builds in stages, tested before advancing.

## Dashboard screens (from owner's screenshots, 7 Dec 2026)
Original screenshots saved in reference-screenshots/. Same screens and sections in ours, same layout feel (dark navy/gold, big yellow headers, coloured menu buttons). Real historical names in ours, per owner decision.

- **Main dashboard:** boxer name + nickname, age, style, stance, org status, record, talent label (e.g. Generational Talent), trainer bonus (+3.0 in fights) and manager name. 12 attribute bars with values and trend arrows, plus "+3 all stats on fight night". Stat tiles: net worth, condition, rank, followers. Menu buttons: Personal News, Finance, Career, Rivalries, Boxing News, Rankings, Arrange Fight, Advance Month, Buy, Save / Load. Settings gear.
- **Available Fights:** next available fight date shown. Opponent cards: flag, name, rank, record (W-L-D, KOs), rounds, age, height, style, stance, experience label (e.g. Learning His Trade, Raw Beginner), manager comment badge (e.g. WALKOVER), your purse vs opponent purse, View Stats and Agree Fight buttons.
- **Rankings:** tabs Rankings, Retired, HOF, Records, Lineage. Organisation filters: RING, WBC, WBA, IBF, WBO, NABF, European, Cwealth, British, ABU, OPBF, PABA. Rank ranges 1-100 / 101-200 / 201-300 (300 fighters). Fighter rows: rank with movement, nickname in quotes, age, style, label (e.g. Proven Champion, Knockout Artist, Lightning Contender), net worth, record with KOs, belt badges (e.g. WBA:C, Ring Magazine).
- **Career Statistics:** tabs Fights, Boxrec, Rivals. Fight record (wins/losses/draws), knockouts, win streak, titles won, ranking, date of birth, height, weight, hometown, total earnings, fans. Organisation rankings. Fighter bio paragraph (auto-written from career so far). Buttons: Back, Retire, Retire & Create New Fighter.
- **Finance:** net worth, cash, change this month. Tabs: Overview, News, Family, Friends, Home, Trainer, Bank, Sponsors, Markets, Business, Property, Luxury. Manager card (name, description, age, perk, quote). Trainer card (name, tier, age, stat bonus, cut %, years, quote). Financial acumen grade (e.g. C, Just starting out). Career earnings breakdown (fight purses, sponsorships, total, net worth, cash). Team cut (manager % of purse + sponsorship, trainer % of purse, total paid). Living expenses section.
- **Personal News:** boxer header (name, record, rank, age, hometown). Status Report paragraph (debut status, trainer view). Rankings (world rank, org rank). Next Fight (or none scheduled, with pointer to Arrange Fight). Trainer's Corner (trainer name, tier, quote about progress and what is being worked on).
- **Boxing News:** world news feed (separate from Personal News) — results, upcoming bouts, division news. Finance tab also has its own News feed.

## Names rule (owner decision, 7 Dec 2026)
Use real names, like the original: real historical boxers and trainers (Muhammad Ali, Sonny Liston, Henry Cooper, Angelo Dundee, etc.). Risk noted in the design: famous boxers' estates (especially Muhammad Ali's) can object to commercial use of a name, and the original game carries the same risk. The owner accepted this. If any name ever has to come out, it can be swapped for a fictional one without changing the game.

## Pre-fight screens (from owner's screenshots, 7 Dec 2026)
- **The Weigh-In:** "Gym back room, a scale and a handful of onlookers." Both fighters weighed with camp quality shown (e.g. 231 lbs vs 225 lbs, Solid camp). Bad Blood meter (Bad Blood to Cordial). Narrative paragraph written from the weigh-in (setting, embrace, each fighter's shape, weight difference). Player choice with consequences: Stay Composed (cool and professional, both come in sharp), Intense Stare-Down (ramp tension, both more aggressive), Trash Talk (he comes in rattled, you stay cool), Shove Him (big heat, both fired up and reckless). Buttons: Continue — Go to Fight, Cancel.
- **Round Strategy (each round):** "Round X of Y Strategy." Coach's Corner opening bell with tailored advice quotes (opponent weakness called out by number, e.g. "His defense is poor (26)", counter advice, style read, "Touch gloves and fight!"). Health and stamina bars for both fighters. Your Camp and Opponent Camp cards (camp name and tier, e.g. Brawler Camp — Solid, with stat modifiers like +3 Killer Instinct, +2 Chin, +2 Heart, +2 Durability, -3 Defence, -2 Speed). View Fighter Stats button. Strategy buttons: Natural, All Out KO, Jab & Move, Go for KO, Inside Def, Inside Off, Outside Def, Outside Off, Cover Up, Body Attack. Strategy Guide expander.

## Live fight screen (from owner's screenshot, 7 Dec 2026)
- **Round header:** "Round X of Y", round timer counting down (e.g. 2:31), current strategy shown (e.g. All Out KO!). Speed controls: FF, FR, Fast, Normal, Slow, Slowest.
- **Commentary feed:** timestamped play-by-play lines, e.g. "[2:54] Smart defence from you — Lorenzo Guiledo's educated jab goes nowhere!", "[2:52] Lorenzo Guiledo lands a devastating right hand — puts you on your heels!", "[2:49] Lorenzo Guiledo IS WOBBLING with over two and a half minutes left! — he felt that one!", "[2:43] You land a DEVASTATING lead left hook — and you can see the shock on Lorenzo Guiledo's face!", "[2:43] Lorenzo Guiledo IS OUT ON HIS FEET! The referee could stop this at any moment!". Colour-coded by who landed and how big the moment is (green for your good work, orange/red for damage and danger). Flavour lines between the blows: crowd noise ("The crowd is going ABSOLUTELY WILD!"), trainer reactions ("Guiledo's trainer is going BALLISTIC in the corner!"), referee watch ("the referee is watching this VERY closely!"), knockdown and clinch calls ("Referee separates them!").
- **Stamina bars at the bottom:** Your Stamina % with condition label (e.g. 95% FRESH), Opp Stamina % with condition label (e.g. 93% STUNNED).

## Training Camp (from owner's screenshot, 7 Dec 2026)
- **Entering camp banner:** fight scheduled date and matchup (e.g. "Fight scheduled: May 1960, Muhammad Ali vs Julian König").
- **Head to head, fight-night stats:** side-by-side bars for both fighters across all 10 stats shown on the card (Power, Speed, Stamina, Defence, Killer Instinct, Chin, Accuracy, Recovery, Heart, Counterpunching), with each fighter's numbers.
- **Select your training camp focus:** 6 camp options, each with a description and stat modifiers (gains in green, losses in red):
  - Power Camp (heavy bag work, strength training): +4 Power, +2 Killer Instinct, +1 Durability | -3 Speed, -2 Stamina
  - Speed Camp (pad work, footwork drills): +4 Speed, +3 Accuracy, +1 Counterpunching | -2 Power, -1 Chin
  - Defence Camp (sparring focus, head movement): +4 Defence, +3 Counterpunching, +2 Recovery | -2 Killer Instinct, -1 Power
  - Cardio Camp (running, endurance sparring): +5 Stamina, +3 Heart, +2 Recovery | -2 Power, -1 Speed
  - Technical Camp (film study, combo drilling): +3 Accuracy, +3 Counterpunching, +2 Defence | -2 Chin, -1 Heart
  - Brawler Camp (aggressive sparring, body work): +3 Killer Instinct, +2 Chin, +2 Heart, +2 Durability | -3 Defence, -2 Speed
- Camp tier shown on the weigh-in (e.g. Solid camp); camp quality affects the modifiers.

## Better than theirs (owner instruction, 7 Dec 2026: "Our game should be better than theirs")
Standing rule: every screen we copy from the original gets at least one improvement. Training Camp upgrades over the original:
1. Sparring partner choice: pick a sparring partner whose style mimics your opponent (Boxer, Slugger, Counter-Puncher, Out-Boxer), so the camp boosts land on the stats that matter for this fight.
2. Camp length choice: 4, 6 or 8 weeks. Longer camp means bigger gains but more fatigue and a higher injury risk.
3. Camp incidents: sparring injuries can cut a camp short, great sparring sessions add a bonus, a media visit can raise followers or distract.
4. Trainer camp bonus: your trainer's specialty adds extra to one camp type.
5. Camp diary: weekly progress lines in the commentary voice, so the camp feels alive instead of one silent pick.
6. Condition carry-over: camp choices set your starting condition and stamina for fight night, shown on the strategy screen.

## Victory screen (from owner's screenshot, 7 Dec 2026)
- **Header:** "VICTORY!" with trophy, month/year.
- **Narrative quote:** crowd reaction in italics ("The noise hits you like a physical force! ... what an EXPLOSIVE finish in just 1 rounds!").
- **Result line:** "After a count of ten, your winner by KNOCKOUT... Muhammad Ali!"
- **Trainer quote card:** Angelo Dundee: "A good start to our partnership. I like what I'm seeing — we're going to do big things together."
- **Manager quote card:** Desmond Pierce: "WOW! That was SPECTACULAR! The highlight reels are going to be playing that knockout for WEEKS! Everyone wants to see you now!"
- **Compubox stats table:** You vs opponent — Total Punches landed/thrown and % (e.g. 23/36 (64%) vs 2/15 (13%)), Jabs, Normal Punches, Power Punches, Counters Landed, Knockdowns.
- **Purse split:** your purse in green (+$389) vs opponent's ($122).
- **Career totals:** Total Career Earnings ($944) and New Ranking (#431) as two cards.
- **Continue button** (big gold).

### Better than theirs (victory screen)
- Highlight reel: replay the best punch of the fight in the 2D fight view, not just numbers.
- Rivalry heat preview: the win updates the Bad Blood meter with the next rival right on the victory screen.
- Ranking climb animation: show the jump from the old rank to the new one.
- Fan reaction feed: short social-style reactions after the win.

## Post-fight interview (from owner's screenshot, 7 Dec 2026)
- **Modal:** "THE WINNER SPEAKS — You beat Lorenzo Guiledo by referee stoppage. The mic is yours." Shown over the Scheduled Fights list after a win.
- **Five mic choices:**
  - HUMBLE & GRACIOUS — Respect your opponent, win over fans
  - BRASH & CONFIDENT — Swagger, followers love it
  - MILK THE KNOCKOUT — Play the highlight to the crowd
  - TRASH THE BEATEN RIVAL — Twist the knife (heat up)
  - CALL OUT WHO'S NEXT — Line up your next fight
- **Background (Scheduled Fights):** Training Camp Complete card (your camp Brawler Camp Solid vs opponent Speed Camp Solid); your completed fight card (Muhammad Ali #471 | 1-0 (1), WIN, referee stoppage R1/4, vs Lorenzo Guiledo #489 | 0-1 (0)); other scheduled bouts (e.g. Art Swiden Rank #24 vs Bob Murphy Rank #29, 10 Rds, Arena Gothenburg Sweden, WATCH button); CONTINUE — Advance Month button.

### Better than theirs (interview)
- Real consequences: each mic choice moves fans, Bad Blood with the beaten rival, and heat with the next opponent — shown as numbers, not just flavour.
- Interview quotes appear in Boxing News the next month.
- CALL OUT WHO'S NEXT is rank-gated and logical (owner rule, 7 Dec 2026): you can only call out a fighter near your rank (up to about 50 ranks above you, one tier up). A rank 500 fighter CANNOT call out the world champion — illogical call-outs are greyed out with the reason shown. The champion only becomes callable once you are a top-10 contender. A valid call-out opens the fight-arrange screen with that opponent pre-selected.

## Lifetime rivalries (owner rule, 7 Dec 2026)
- Rivalries never expire. Once a rivalry exists it lasts your whole career unless it is settled in the ring, and even a settled one can reignite with a rematch or a trilogy.
- There is ALWAYS a rival. As you climb, new and tougher rivals appear. There is always someone above you and someone who hates you.
- Haters: some fighters actively dislike you because of your words, your call-outs, or beating their friends. Haters may duck you, demand more money to fight you, or call you out in the press.
- Tougher opponents keep coming: the ladder never ends. After the champion, the next era's young lion arrives. In dynasty mode, your son inherits your old rivals and their grudges.
- Bad Blood meter: every rivalry carries a heat level that rises with trash talk, call-outs and stolen wins, and falls only when the score is settled in the ring.

## Competitions (owner idea, 7 Dec 2026: football-style multiple trophies)
Like football has the league, the Champions League, the FA Cup and the World Cup, boxing in our game has several separate competitions to chase at the same time, not just one championship ladder:
- **The Belts (the leagues):** the four major world titles WBC, WBA, IBF and WBO, plus regional belts (NABF, European, Commonwealth, British, ABU, OPBF, PABA). Each is its own ladder, like a league title.
- **The Champions Tournament (Champions League):** an annual invitational for the top 8 ranked heavyweights. Two group bouts (May, June) — win both to reach the July final. Winner is crowned Champion of Champions, with a big purse and a large ranking and follower boost.
- **The Knockout Cup (FA Cup):** an open single-elimination cup anyone can enter, seeded draw, one loss and you are out. A low-ranked fighter can go on a cup run, beat bigger names and jump the rankings.
- **The Nations Cup (World Cup):** a team event where fighters represent their country. Each round your nation fights 3 bouts — yours plus your two countrymen's — and needs 2 wins to go through. Win it and your country lifts the cup; your fighters gain fans at home and abroad.
- All four run alongside the normal career, so there is always another trophy to chase.

### Competition calendar (owner question, 7 Dec 2026: yes, staggered)
They run at different times of the year, so they never clash and there is always something to play for:
- **Belts:** all year round. This is the career backbone; title fights can be arranged any month.
- **Knockout Cup:** January to March. Early rounds in January and February, final in March.
- **Champions Tournament:** May to July. Group bouts in May and June, final in July — the big summer event.
- **Nations Cup:** November to December, every 2 years, so it stays special like a real World Cup. The season finale.
- A fighter cannot fight in two competitions in the same month (fatigue and injury), and the calendar shows what is coming, so the player plans the year around it. The Advance Month loop is where the calendar lives.

## Proposed ideas (APPROVED by owner 7 Dec 2026: "just do the best" — Merlin's judgement on which to include; all 11 included, with the fairness rule below)
1. Origin story at creation: street kid, Olympic hopeful, ex-soldier or gym rat. Each gives different starting bonuses and its own story beats through the career.
2. Corner decisions between rounds: your cutman offers 3 choices each round break (work the cut, ice the swelling, rally talk). Each changes the next round.
3. Ageing and decline: attributes peak in your late 20s, then fall. Retirement timing becomes a real decision, and your legacy score is the final judgement.
4. Promoter system: sign with a promoter who gets you big fights but takes a cut, or go independent and arrange your own fights for full purses but slower progress.
5. Fighter traits: Iron Chin, Glass Jaw, Slow Starter, Big Heart, Fast Hands. Traits change how a fight plays, not just the numbers.
6. Injury system: broken hand, cut eye, concussion. Real recovery time, and fighting injured is a gamble that can end a career.
7. Gym building: buy and upgrade your own gym (heavy bags, ring, sparring partners, physio room). Better equipment means better training gains.
8. Sponsorships: brands offer deals based on your followers. Wear their logo, get paid monthly. A scandal or a bad interview can lose the deal.
9. Judges and controversial decisions: different judges score differently, hometown bias exists, split decisions happen, and a robbery demands a rematch.
10. Legacy score and Hall of Fame: one number that sums your whole career (titles, defences, rivalries settled, money, fans). The real goal after the belts.
11. Ring walk: pick your entrance music and walk-out style. The crowd size and noise affect your fighter's morale in round 1.

## Difficulty and fairness (owner rule, 7 Dec 2026: "Don't make the game unnecessarily hard for gamers")
- Three difficulty levels: Easy, Normal, Hard. Default is Normal. The player picks at career start and can change it later.
- Easy: generous training gains, rare injuries, friendly judges, slower ageing.
- Normal: balanced and fair. The game is about the story and the climb, not about punishing the player.
- Hard: for veterans. Tougher opponents, real injury risk, stricter judges.
- No punishing randomness: injuries and robberies are rare and always telegraphed. The player is warned before any risky choice (fighting injured, taking a short-notice fight).
- No permanent loss of a career to one bad random event. A loss stings, it never deletes your progress.

## Owner additions (7 Dec 2026, all approved: "just do the best")

### Employ a trainer — rarity tiers (Milestone 4)
The player can hire a trainer, and trainers come in tiers like Rookie, Pro, Elite, Epic, Legendary. Higher tiers cost more (bigger monthly fee and a bigger cut of purses) and give bigger camp bonuses. Each trainer has a specialty (power, defence, conditioning, speed) that shapes what camp focuses do best, and a personality (Motivator, Technician, Taskmaster, Calm) that shows in Trainer's Corner advice and corner lines. A trainer can be fired by the player, but NEVER leaves over losses: the v2 Trainer Journey rule (owner, 7 Dec 2026) removed the old "leaves after 3 straight losses" harshness entirely. The ONLY way a trainer leaves on his own is unpaid fees (see Money in the v2 scope above) — and a high bond makes him wait longer. The trainer is a former fighter who never won a belt; the player's career is his second chance, and the bond only grows (+2 per camp, cap 100, +1 camp bonus per 25 bond). Legendary trainers are rare and expensive, only talk to top-100 fighters, and give the biggest bonuses plus a special camp effect: camps with a Legendary trainer never cause injuries. The starting trainer is Angelo Dundee (Pro, Conditioning, Motivator). Trainer wages live in Finance; the trainer camp bonus is the planned Training Camp improvement.

### Impromptu unexpected short interviews (Milestone 4)
Separate from the planned post-fight interview: at random moments between months (after training, at a weigh-in, in the street) a reporter catches the fighter with 2-3 quick questions. Short and unexpected, one screen, two or three choices, then back to the dashboard. Each answer has small real consequences shown on the choice itself: fans up or down, Bad Blood up or down with a rival, sponsor risk on the brash answers. Nothing career-ending; a scandal answer can cost a sponsor deal, and the choice says so before the player picks it.

### Press conferences before big fights (Milestone 4)
A hype step before title fights (opponent holds a belt, is top 10, or Bad Blood is 30+): trash talk, respect or silence moves a hype meter, and higher hype grows the purse. Trash Talk adds the most hype and Bad Blood; Show Respect adds hype and fans and cools Bad Blood; Say Nothing adds a little hype and nothing else. The purse scales with the final hype. The press conference sits between Arrange Fight and the weigh-in.

### Fan buzz (Milestone 4, connects to M3 fight offers)
A buzz level (Unknown, Local Hero, Rising Star, Fan Favourite, Superstar) from followers and win streak. Buzz changes sponsorship money (higher buzz pays more per month and unlocks bigger brands) and which fights get offered: at Rising Star and above, marquee opponents ranked above the player start offering fights. Buzz is shown on the dashboard and in Finance.

### Corner team — the owner's favourite (Milestone 4)
Hire a cutman and a doctor alongside the trainer. They matter when the fighter gets cut or hurt. A cut can happen when the opponent lands a big punch: while cut, the fighter takes more damage, and if the cut is bad and health is low the ringside doctor can stop the fight — unless a good cutman has the bleeding under control. Between rounds, Work the Cut is stronger with a better cutman (a Pro or Elite cutman can clear the cut entirely), and the doctor advises in the corner ("the cut is under control, keep boxing" / "one more bad round and I stop it"). A good doctor also speeds injury recovery between months. Cutman and doctor are hired and paid in Finance, like the trainer.

### Post-retirement career (Milestone 5, dynasty)
After the fighter retires, the player can keep playing as a trainer or promoter, training or managing other fighters. The retired fighter becomes a hireable trainer with a tier from his own legacy, and a promoter manages a stable, arranges fights and takes a cut. Connects to dynasty mode: the player's son can also be trained by his retired father.

### Title unification (Milestone 5, competitions)
Holding all four belts (WBC, WBA, IBF, WBO) at once gives a special legacy bonus and a unification crown: the Undisputed Champion crown, a large legacy score bonus, a news event, and a permanent crown badge on the dashboard and career screen. Belts are won by beating their holders; unification is the endgame of the belts ladder.

## v2 — owner playtest feedback build (7 Dec 2026, version 0.7.0)

### Splash + intro (every launch)
Full-screen splash on every launch: deep navy, gold trim frame, soft gold glow, belt art large, "TITLE CHASE" / "BOXING LEGACY" in huge gold Oswald Bold, one rotating hype line (5 lines), pulsing "TAP TO CONTINUE". It STAYS until the player taps — no timer, no auto-advance (owner correction). Tap handler covers the whole screen. First launch ever: fuller story intro (young fighter, fast hands, big dream), then boxer creation. Later launches: start choices (Continue / Load / New Career) when saves exist. Music starts on the splash, quiet, swelling as the name appears.

### Continue / Load + autosave (the launch bug, fixed)
The bug: the launch flow never checked the save slots, so a returning player was forced to create a new career. Fixed: the start choices offer Continue (most recently played career) and Load (3 slots) whenever any save exists; the Saves screen is reachable with no career in memory. Autosave slot 0 (separate from the 3 manual slots) writes after every fight result, every Advance Month, and on app pause/stop; "✓ Autosaved" shows so the player trusts it. Saves are atomic (temp file + rename), schema version 1, defaults on load, try/catch so a bad file never crashes. Settings can export (share the JSON via FileProvider) and import (validated, lands in the autosave slot).

### Music + toggle + bell (all original, no licensed audio)
Theme loop: 50 s, 22050 Hz mono OGG (92,222 bytes), Am7-Fmaj7-Cmaj7-G pads + bell melody + soft bass, composed in code. Plays on intro/menu/dashboard, quietly under fights. Toggle on the splash, story intro, start choices, dashboard and Settings; persisted, default ON; off stops at once, on resumes at once, no restart. Music volume slider in Settings. Bell: original 2 s bell (7,922 bytes), volume 0.9 x Sound Volume, rings on the opening bell, every round start/end, and the final bell — and still rings with the music OFF. Sound Volume slider (bell/crowd) is separate from music volume.

### Fight scene
One event stream drives text and 2D graphics. The log reveals one line at a time at the persisted Commentary Speed (Normal 1.4 s), auto-scrolls to the newest line, with pause/resume and six speed pills. The 2D view draws exactly the action of the current line (jab/cross/hook/uppercut/body shot/combination/counter/block/dodge/clinch/knockdown/KO/TKO/cut/hurt). Stamina tiles show % + bar + stamina word + STUNNED/TIRING status from real health/stamina.

### Knockdowns + referee count (measured, not guessed)
Per-landed-punch knockdown chance from Power, punch type, victim Chin/Durability and damage already taken (base 0.045 big / 0.006 normal, punch multipliers UPPERCUT 1.4 / HOOK 1.2 / COMBINATION 1.1 / CROSS-COUNTER 1.0 / JAB 0.6 / BODY_SHOT 0.5, Glass Jaw x1.5, Iron Chin x0.5, clamped 0.002-0.20); fall costs -8 health; 3 KDs in a round = TKO. Headless sim (500 fights each, NORMAL, 10 rounds): slugger-vs-weak-chin 68.8% of fights have a KD, 1.06 KD/fight, count-outs 22.0%, beat the count 79.3%; average 67.6%, 1.04/fight; featherfist-vs-iron-chin 45.4%, 0.60/fight; slugger-vs-iron-chin 52.4%, 0.72/fight. Injuries in 23.2% of slugger-vs-weak-chin fights, lingering cut eye ~2.6%. Cuts and swelling happen to both fighters (cut on a big punch to a worn-down man, swelling on a hurt man). The referee count: "Down he goes!" then one count line per number in the log text, in step with the big on-screen numbers (64sp + count*6sp, "THE COUNT") and the downed fighter + referee in the 2D view. Beat chance from Chin/Heart/Recovery/health, -0.20 per extra KD this round; rise-at 3-9; beating it costs -5 health, -10 stamina; failing at 10 is a KO. Badly hurt after rising (health < 25): the corner/doctor decision is shown, never silent. Fight result screen has "The Fight Story"; Boxing News reports the count, knockdowns, cuts and swelling from the real numbers.

### Hurt escalation, corner shouts, crowd, referee stoppage
Health crossing 50 then 30 fires a hurt line once per threshold per fighter. Corner shouts when a big punch lands on a hurt man (25%). Crowd lines on big moments (30%). Referee stoppage when a big punch leaves a previously-knocked-down fighter at health 1-10 (TKO, distinct from a count-out KO and from a doctor stoppage). All lines written fresh in our own words.

### Distinct section graphics + colourful rule
One shared dark navy base; every section has its own accent, tinted background, glyph, tagline and header style (BANNER/STRIP/PLATE): Dashboard gold, Training orange, Fight red, Rankings sky, Finance emerald, News magenta, Competitions purple, Dynasty silver, Saves teal, Amateur lime, Stable tan, Promoter cyan, Ring Walk rose, Creation gold, Feed indigo, Posters deep orange, Timeline deep purple, Goals green. Every screen has a FIXED gold Back button at the bottom, outside the scroll area — except forward-only flow screens (live fight, corner, interviews, month summary, result), where Continue/answer buttons are the way forward, and the weigh-in, where Back cancels the fight. Dashboard shows the full name "TITLE CHASE" + "BOXING LEGACY" in gold Oswald, a Next-step banner from real state, grouped menus with each destination's section colour, and a goals strip.

### Settings
Commentary Speed (6), Font Size (5, applies live), Music toggle + volume, Sound Volume (bell/crowd), Career (new fighter / share save / load save), version line. Gear on the dashboard opens it.

### Personal News / Boxing News / Awards
Personal News: identity card, dynamic status report, rankings, next fight, Trainer's Corner (real quote + Trainer Journey bond line), This Month life events (real events only), Last Fight, Finances (net worth shown honestly — total career earnings is not tracked separately), press box (state-derived), reputation slider (0-100 from sponsors, Bad Blood, family, win streak, social goodwill), rivalries count, condition bar. Boxing News ("The Fight Paper"): monthly newspaper from real world news, with an Awards button. Awards ("The Year in Boxing"): only Fighter of the Year, Young Fighter, KO of the Year.

### Finance (12 tabs, all functional, each better than the original's)
Overview, Sponsors (trade-offs + loyalty + manager deals), Markets (6 assets, grade reacts), Business (monthly income), Property (buy/sell, recovery), Luxury (fans/reputation trade-off), Family (morale/condition, dynasty tie-in), Friends (morale/gym/opportunities), Home (rest/recovery/home gym), Trainer (state-derived advice + corner team), Bank (savings interest, loans, overdraft warning), News (money news moves the markets). The MONEY SENSE grade reacts to markets, loans, businesses and savings, so bad investments show up.

### Career / Rankings / Records / Rivalries
Career: FIGHTS / BOXREC / RIVALS tabs; BOXREC is the player's own full record book (opponent, result, method, date, round, purse). Rankings: data-driven rank ranges (300 fighters), org filters, pinned YOU card. Records: 7 real categories only. Rivalries: rank-gated call-outs (champion only from top 10), "Grudges closed" count, head-to-head from fight history, HEAT bar.

### Six approved unique features (owner, 7 Dec ~17:09 WAT)
1. Living Social Feed: posts from rivals, fans and press generated from real career events; replies (respectful/confident/trash talk/silent) move followers, goodwill and Bad Blood.
2. Fight Posters: gold-framed posters for big fights (title/rivalry), saved in a collection (cap 30).
3. Your Story Timeline: career milestones as nodes (debut, first win/KO/loss, comeback, 10th win, rivalry settled, champion today, undefeated run); tapping a node opens that fight's result.
4. Real Training Drills: Heavy Bag (sweet-spot taps) and Speed Bag (rhythm taps) in camp; the score scales the camp bonus (perfect 1.15x, poor 0.5x); skippable with the standard bonus; results in the camp diary.
5. Career Goals: all four belts, retire undefeated, avenge a loss (names the real opponent), beat a rival 3x, Fighter of the Year, earn $1M (tracked career earnings); completion shows a celebration banner and +10 legacy.
6. Trainer Journey: the trainer is a former fighter who never won a belt; the bond only grows (never sours, never walks away); longer together = better camp bonuses + sharper corner advice; shared celebration on the first title; inducted together at the Hall of Fame. Dream fights were REJECTED — not built.

## v2.1 — owner playtest feedback round 2 (7 Dec 2026, version 0.7.1)

Owner, 7 Dec ~22:47 WAT, after playtesting the fixed release build: "Please just vet and fix whatever you can fix" — then went to sleep. Items 41, 42, 43 plus the open gaps from the v2 completion note, all fixed in code. Version 0.7.1, versionCode 8. Not yet compiled — CI is the only compile check; no local Android compiler.

### Music (item 41) — recomposed, calmer and more engaging
New theme loop, composed in code (`tools-compose-music-v21.py`, v2 generator left intact): 60 s, Fmaj7–Dm7–Bbmaj7–C (I–vi–IV–V in F major), one chord per 7.5 s. Soft stepwise F-major melody enters after ~8 s of pads alone, one clear peak (F5) at 38 s, resolves on F4 at 56.5 s; 120 ms attack (v2 was 10 ms), warmer pads (3rd harmonic cut), 2.5 s crossfades, whole-loop swell to the peak then letting go. Same format: 22050 Hz mono OGG in `res/raw/title_chase_theme.ogg`, 98,118 bytes (limit ~300 KB). Seam verified by numbers (decoded seam step 0.0366, inside the normal range); no listening check was possible. Crowd noise is real sound now: original 10 s procedural crowd loop `res/raw/crowd.ogg` (30,861 bytes), band-shaped noise with slow swells, looping under the Sound Volume slider like the bell — starts at fight start and on knockdowns/KOs, stops when the fight ends or is cancelled. `SoundEffects.playCrowd()` / `stopCrowd()`; bell untouched.

### Dashboard (item 42) — one screen, ZERO scrolling
Full rewrite of `DashboardScreen.kt` (0 occurrences of `verticalScroll`). Budget ~850 dp usable, typical state ~740 dp: compact title row; award banner if present; record banner if present; NEXT STEP banner FIRST with its action button inside; compact NEXT FIGHT card; fighter card; ATTRIBUTES as a 3-column number grid of the first 6 + "Show all 12 →" (navigates to Career, never expands); 4 stat tiles; challenge as one compact line; goals strip one line, hidden whenever any transient banner shows; menu of 8 small buttons in 2 rows of 4; full-width gold "☰ MORE — ALL MENU". MORE opens a `MoreMenuScreen` (grouped FIGHT NIGHT / YOUR CAREER / THE WORLD / GAME, big 64 dp buttons, BACK fixed at the bottom). "Start a new career" is OFF the dashboard entirely — it lives in Settings behind a confirm dialog ("Start a new career? / Your current career ends and a new one begins from scratch. This cannot be undone."). Height budget is estimated, not measured: worst case (award + record + challenge + save notice at once) is ~845 dp against ~850 dp, so on a shorter-than-assumed phone the MORE button could sit a few dp below the fold; all three banners are dismissible one-liners and the typical state has ~110 dp spare.

### Guidance + the contradiction (item 43) — one next step, no contradictions
`nextStepText` replaced by `nextStep(...)` returning one instruction + one button, priority order: (1) injury FIRST — "Recovering from <type> — N month(s) left. Rest and recover." with "REST THIS MONTH" (Advance Month); no camp/fight action while injured. (2) Broke → "BOOK A FIGHT". (3) Fight week → "WEIGH IN". (4) Fight booked, camp not done → "START CAMP". (5) Press conference available → "PRESS". (6) No fight → "ARRANGE FIGHT"; ranked ≤10 with no belts → "CHALLENGES". The NEXT FIGHT card while injured shows no START CAMP and no WEIGH IN — DETAILS + gold "Resting — fight moved back" note. Injury consistency is enforced in the engine too: `postponeInjuredFights()` pushes any booked fight inside the recovery window to the first month after recovery (keeps opponent/venue/belts, bumps on month clashes, notes each move), applied when an injury is set, in `advanceMonth` after recovery, and in `scheduleFight`; `runTrainingCamp` refuses while injured with "You cannot train with a broken hand — rest first". The owner's screenshot contradiction (rest up / start camp on the same screen) cannot recur. Every screen gets a short "what to do here" hint at the top: `ScreenHint` bar (gold-tinted, 💡) + optional `hint` param on `ScreenScaffold`, on 16 screens (Training Camp, Career, Challenges, Finance, News, Awards, Competitions, Dynasty & Legacy, Save/Load, Amateur Career, Ring Walk, My Stable, Promoter, Social Feed, Timeline, Career Goals, Scouting Report, Rivalries, Fighter Profile, Fight Result, Month Summary, Interviews, Drill Picker). Heavy Bag / Speed Bag drills already have their own one-line instruction, so no hint bar there.

### Fight engine (items from the v2 gaps)
- **Hit-chance precedence (bug, fixed):** the swelling penalty was chained into the Slow Starter `if`'s else-branch, so a swollen eye ADDED hit chance without Slow Starter and was ignored with it. Separate penalty vals now in both player and opponent blocks; traces: Slow Starter + swelling −0.08, Slow Starter only −0.05, swelling only −0.03.
- **Durability is real:** `durabilityFactor` = (1.0 − durability/400) clamped 0.75–1.0, symmetric; combined Chin×Durability clamped 0.50–1.0.
- **Clinch is real:** 12% per exchange; higher Clinch controls the tie-up, controller takes 15% less damage that exchange, loser loses 2 + diff/25 stamina (floor 5); two new commentary lines in the existing voice.
- **Power scales main damage:** `powerDamageFactor` = (0.75 + power/200) clamped 0.75–1.25 (Power 50 → ×1.0, 99 → ×1.245), symmetric. Headless mirror `tools/fight-sim.py` updated to match; numbers stay in the v2 bands (slugger-vs-weak-chin 64.2% fights with a KD, decisions agree 98.4%; featherfist-vs-iron-chin 43.8%, agree 97.0%; slugger-vs-iron-chin 50.2%, agree 98.3%; KD violations 0).

### Money, belts, records, awards (v2 gaps closed)
- **Ledger:** every cash movement now routes through the shared `postMoney` helper — camps, gym, market/business/property/luxury buys and sells, bank moves, send-money-home, savings, loans, stable signings, and tournament prizes ($3,000 / $5,000 / $4,000, returned as `moneyLines` and posted in `finishFight`). Cash math unchanged; money is now fully traced.
- **Vacant belts:** a belt stripped for ducking a mandatory is recorded in `CareerState.vacantBelts`; news says it is vacant and a top-10 contender can fight for it. `arrangeVacantBeltFight(org)` (top-10 player only, opponent = highest-rated available top-10 contender, booked 2 months out, injury-pushed if needed, bout tagged `vacantBeltOrg`); `scheduleFight` auto-attaches the vacant belt when arranging vs a top-10 man while a belt is vacant and the player is top 10; `finishFight` awards the belt on a win, leaves it vacant on a loss. OPEN: no screen button calls `arrangeVacantBeltFight()` yet — the auto-attach is the only player-facing path until a Competitions/Dashboard button is wired.
- **Records:** the player's row is highlighted on the Records tab (gold border + translucent gold background + "YOU" chip); the player is included in all 7 category pools via a synthetic roster entry, so a #1 of his is visible. `detectNewRecords()` compares wins/KOs/KO% (min 10W)/fights/win% (min 15F) against the roster's current #1; new #1 labels go to `career.newRecords` with a "🏆 NEW RECORD! … you are #1." notice, in both `finishFight` and `advanceMonth`.
- **Awards:** `awardWonThisYear()` on the January rollover (same rules the Awards screen computes: Fighter of the Year via `isFighterOfYear()`, then Young Fighter, then KO of the Year) sets `career.latestAward` ("Fighter of the Year (1961)") + notice; the dashboard shows a gold "🏆 You won <award>!" banner with ✕ (`dismissAwardBanner()`).
- **Weigh-in Trash Talk backfires:** vs Heart ≥ 70 the opponent's aggression becomes +5 instead of −3 and the note says it backfired ("feeds off trash talk… walks in fired up, not rattled"); the choice description warns, and the warning shows on the WeighIn screen when selected against a Heart ≥ 70 man, with the result line on the Strategy screen.
- **Repeat last strategy:** "↻ Repeat last: <name>" button at the top of the Strategy screen when a last strategy exists and round > 1 (includes the instinct-forced strategy).
- **Instinct moment:** when the opponent's health drops below 30, once per hurt episode, the live fight shows "💥 HE'S HURT — GO ALL OUT?" — GO ALL OUT forces All Out KO for the next round; Stay patient dismisses. Recovers past 50 resets it.
- **Posters FINAL:** tournament finals now produce a kind `"FINAL"` poster, rendered "TOURNAMENT FINAL".
- **Notices queue:** `showNotice` now queues (`ArrayDeque`) instead of last-one-wins — the first-title celebration is no longer overwritten by the goal notice that follows it. Public API identical (`saveNotice`, `clearSaveNotice()`, `showNotice(text)`); the dashboard's 4 s auto-clear pops the next one; exact duplicates are dropped so the autosave note cannot flood the queue.

### What is still open after v2.1
- Vacant-belt UI button (see above) — logic + auto-attach done, no dedicated button yet.
- Claude's v2 vetting verdict is still pending (free-plan limit; resumes Tue 8 Dec 2026 02:00 WAT). Its verdict will be folded in as a follow-up round.
- CI has not run on v2.1 — no local Android compiler; the build is unverified until CI is green.

## v2.2 (0.7.2) — 8 Dec 2026

Owner feedback items 44–50 plus the priority emphasis (8 Dec 2026 ~09:36 WAT): fighting first, arrangement second, competitions third — all three very easy to follow, no confusion. Version 0.7.2, versionCode 9. Nothing in this round is claimed to compile (no local Android compiler); CI is the first compile.

- **In-game assistant (item 44).** One pure function, `computeNextAction()` in NEW `state/NextAction.kt`, from the career state only. Fixed priority: (a) deadline this month — due fight (WEIGH IN), mandatory-defence warning, expiring challenge (2+ months pending), Champions Tournament invite, Nations Cup call-up; (b) money problem that costs something this month (cash < $200 living + trainer + cutman + doctor + gym fees → BOOK A FIGHT); (c) booked fight with camp possible (START CAMP); (d) press conference available (PRESS); (e) no fight booked (ARRANGE FIGHT; rank ≤10 with no belt gets a chase-a-title wording); (f) otherwise ADVANCE MONTH. Injury is a note on the winning step, never a competing instruction — except the camp step while injured, where the action becomes ADVANCE MONTH (camp is refused while injured) with the injury explained. NEW `ui/AssistantCard.kt` ("YOUR COACH SAYS") renders it: full card on the dashboard, compact bar above every screen except the dashboard and the in-fight sequence. Advisory only — the player may always choose a different action; the bar sits above content, never over it.
- **Interface redesign (item 46).** Dashboard rebuilt: 5 hub tiles (Fight, Career, World, Money & Team, Menu — each opening a grouped hub screen; Menu shows the full grouped menu plus Settings, so every previous destination stays reachable), next-fight and next-step merged into ONE primary-action card (the assistant card, with the opponent/date line), the 12 attributes moved off the dashboard to the Career profile (one-line link), Advance Month pinned at the bottom. Zero scrolling on the dashboard (estimated ~522 dp typical; promised only at default font on phones 360x640 dp or larger — not device-measured).
- **Fight week + overdue fights (item 47).** One fight, one week, one result, then it is gone. An overdue ordinary fight is FORFEITED when the month advances: loss on the record (BOXREC entry, method FORFEIT), rank drop, poster stamped "L — Forfeit", Boxing News item, no purse. `dueScheduledFight()` returns only a booking dated in the current month. One booking per opponent (a challenge accept can no longer double-book a man). Fight detail shows one state banner: fight week tonight (gold border, WEIGH IN primary) / fight in N weeks / missed-forfeited. Explicit "Forfeit this fight" action in fight week (ordinary fights only, confirm card, same price as missing it). A stale booking can never block tournament bouts (overdue ordinary bookings are gone before the due fight is picked). Removal is by the booking instance — `ScheduledFight` has no id field; one booking per opponent makes the instance the identity. Forfeit-on-advance was chosen over blocking Advance Month (blocking needs a signal back to MainActivity and could soft-lock if the due opponent retired).
- **Competitions simplification (09:36 emphasis).** The Competitions screen now opens with an AT A GLANCE card: what competitions the player is in, the next match (opponent, record, date, countdown), and ONE next step in priority order (invite → call-up → Cup entry in January → next booked bout → mid-competition → vacant belt → next opening). Every finished competition states when the next edition runs. Nations Cup card says plainly when there are no countrymen (no call-up) or only one (short-handed, both bouts must be won).
- **Music (item 45).** Theme recomposed from scratch (`tools-compose-music-v22.py`): Em7–C–G–D, walking bass (five notes per segment), broken-chord arpeggio every 0.75 s, melody one note per 1.5 s entering at 4 s, one peak A5 at 40 s resolving G4 at 57 s. 111,801 B, 60 s, OGG Vorbis mono 22050 Hz. Verified by measurements only (seam step 0.0395, no clipping); nobody has listened to it yet.
- **Followers + word breaking (items 48, 49).** New `compactNumber()` (Theme.kt): plain number with thousands separators, never a `$` sign. Followers shown as plain numbers everywhere (dashboard, Career, Finance sponsor gate). Words stay whole: live-fight speed pills fixed (slim padding, one line + ellipsis); StatTile values shrink by length with one line + ellipsis. The owner's exact "hu nt" was never reproduced (the only displayed "hunt" is full-width); the pills/stat tiles are the inferred source.
- **Claude carry-overs (item 50).** Staff hire charges one month's fee at hire (hireTrainer / hireCutman / hireDoctor via `postMoney`; cutman/doctor now return Boolean, call sites discard it). Nations Cup: never call up a player with no roster countrymen (needs at least one; one countryman is still winnable). Import: fully parse-checked (`isValidImport()`) before it overwrites the autosave slot. Olympics once-only (`olympicsAttemptedYear`). Amateur wins go to `amateur.record` only — a player turns pro 0-0. Legacy farming closed: rivalry fights add 0, wins capped at 200 pts, KOs at 100. Promoters are a real trade-off: Victor Kane 30% cut / +60% boost / $2,000 signing fee, Dana Whitfield 15% / +20% / $250, Silas Grant 8% / +5% / free (net per $1 pre-boost: $0.96 / $0.90 / $0.86 vs $0.80 with no promoter). Judges and promoters are fictional names (Collins, Delgado, Okafor, Whitaker, Marchetti; Kane, Whitfield, Grant). Vacant belts: a real button per vacant belt on the Competitions screen (top 10 only), wired to `arrangeVacantBeltFight()`. JVM tests: 35 tests (`CompetitionSimTest.kt` 17, `LegacyAndPurseTest.kt` 18) + `testDebugUnitTest` CI step + emulator launch smoke test (API 34, 20 s alive + logcat crash check); JUnit 4.13.2 dependency added. Keystore verified against the GitHub Actions secret (2,754 bytes, matching SHA-256) — the secret is the backup.
- **What is still open after v2.2.** Nothing in this round compiled locally; the 35 tests and the smoke test have never run (CI is their first run). New music is measurement-verified only. Dashboard height is estimated, not device-measured. A forfeit does not strip belts or touch rivalries. `model/Social.kt:279` still shows raw ungrouped follower counts. The assistant bar is hidden during the in-fight sequence. "Call off" stays free while missing a fight costs a loss. `canSimulateFight()` still uses `<=` (unreachable in practice). The v2.1 gap list items (vacant-belt button, Claude verdict) are now closed; the CI-not-run caveat carries forward to v2.2.
