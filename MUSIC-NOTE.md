# Title Chase: Boxing Legacy — theme music (v2.1) and crowd bed

## Theme file

File: `app/src/main/res/raw/title_chase_theme.ogg`
Generator: `tools-compose-music-v21.py` (run it to regenerate; it writes an
intermediate WAV next to itself, encodes with
`ffmpeg -i title_chase_theme_v21.wav -ac 1 -ar 22050 -c:a libvorbis -b:a 32k
app/src/main/res/raw/title_chase_theme.ogg`, deletes the WAV, and asserts
the OGG is under 300,000 bytes). The v2 generator
(`tools-compose-music.py`) is kept intact for reference only.

## What it is (v2.1, item 41)

Fully original synthesis (Python + numpy only). No downloads, no samples,
no copyrighted material. The owner said the v2 theme "wasn't really calm
and engaging", so v2.1 is a genuinely new piece, not a remix of v2:

- **Progression:** Fmaj7 – Dm7 – Bbmaj7 – C (I–vi–IV–V in F major), one
  chord per 7.5 s, two full cycles in 60 s. Warmer and calmer than v2's
  Am7–Fmaj7–Cmaj7–G.
- **Duration 60 s (not v2's 50 s):** at this slower pace the loop needs
  the extra 10 s for an 8 s pad-only intro, two full melody statements,
  a single clear peak and a resolution without rushing any of them.
- **Pad:** two detuned cosine voices per chord note plus a very soft 3rd
  harmonic (0.008 vs 0.060 fundamental — v2 used 0.018 vs 0.055, a much
  glassier tone), slow 2.5 s crossfades between chords.
- **Bass:** soft cosine root per chord plus a quiet octave.
- **Melody:** soft, singable, mostly stepwise in F major, entering only
  after ~8 s of pads alone, with a slow 120 ms attack (v2: 10 ms) and a
  long decay. First statement stays low; the second varies it, rises to
  ONE clear peak, F5 at 38 s, then steps down to resolve on F4 at 56.5 s:
  A4 C5 D5 C5 A4 G4 F4 A4 | C5 D5 F5 E5 D5 C5 A4 G4 F4.
  (v2's line was E5 G5 A5 F5 E5 D5 B4 E5 | E5 G5 A5 C6 B5 A5 G5 E5.)
- **Shape:** a gentle whole-loop swell that builds to the 38 s peak
  (1.00) and then lets go toward the resolution (0.83 at the seam).

## Verification (measured 7 Dec 2026, v2.1)

- **Duration:** 60.000 s (ffprobe) — 1,320,000 samples
- **Format:** OGG Vorbis, mono, 22050 Hz (`ffprobe`: codec vorbis, 1 channel)
- **Size:** 98,118 bytes — under the 300,000 byte limit
- **Peak / RMS:** rendered WAV peak 0.8500, RMS 0.1645; decoded OGG
  peak 0.8639, RMS 0.1647 — no clipping (peak < 0.95)
- **Seamless loop:** built periodic by construction — every oscillator
  frequency quantised to a multiple of 1/60 Hz (integer cycles per loop),
  chord crossfades centred on the boundaries (50/50 at the seam), melody
  rendered over two cycles so note tails ring across the seam, reverb
  circular. One construction change from v2, caught in verification:
  v2's pad/bass used sine phase, crossing zero with maximum slope at the
  loop point; the raw WAV seam step (0.0497) looked fine, but after the
  Vorbis encode the decoded seam step grew to 0.0809, past the file's
  max single-sample step (0.0718). v2.1 uses cosine phase for pad/bass,
  so every voice sits at a peak with zero slope at the loop point.
  Decoded check now passes: the step across the loop point is 0.0366,
  inside the file's normal range (max single-sample step 0.0625,
  p99.9 step 0.0380, 1,820 steps in the file are that large or larger),
  and the slope is continuous across the wrap (last steps 0.0121,
  0.0076, 0.0037 into first steps 0.0064, 0.0085, 0.0158) — no click
  or pop at the loop point. Raw WAV seam step 0.000627.
- **Decode:** `ffmpeg -i title_chase_theme.ogg -f null -` runs with no errors.

## Crowd bed (v2.1, gap item 4)

File: `app/src/main/res/raw/crowd.ogg`
Generator: `tools-compose-crowd.py` (same pattern: intermediate WAV,
encode `-ac 1 -ar 22050 -c:a libvorbis -b:a 32k`, delete the WAV, assert
under 60,000 bytes). Fully original synthesis (numpy only).

- **What it is:** a 10 s arena-crowd murmur loop for fight screens —
  band-shaped noise (broad peak around 500–700 Hz, rolled off below
  120 Hz and above 4 kHz so it never hisses) with slow periodic swells
  (0.1 / 0.2 / 0.3 Hz), so the crowd "breathes". Built exactly periodic
  in the frequency domain (random phases on 1/10 Hz bins), so it loops
  without a click. Mastered quiet (peak 0.50) because it plays at the
  bell's BASE_VOLUME — the file itself carries the low bed level.
- **Wiring:** `SoundEffects.playCrowd(context)` / `stopCrowd()` in
  `app/src/main/java/com/titlechase/boxinglegacy/state/SoundEffects.kt`
  — looping MediaPlayer, resolved by name `"crowd"`, volume
  `BASE_VOLUME * soundVolumePct`, safe no-op if the file is missing,
  following the bell pattern. `stopCrowd()` releases the crowd player
  (the next `playCrowd()` creates a fresh one); `release()` calls it.
  No other file was changed for the crowd; the fight screens call
  `playCrowd`/`stopCrowd` (separate workstream).
- **Verification (measured 7 Dec 2026):** duration 10.000 s (ffprobe) —
  220,500 samples; OGG Vorbis, mono, 22050 Hz; size 30,861 bytes —
  under the 60,000 byte target. Rendered WAV peak 0.5000, RMS 0.0907;
  decoded OGG peak 0.5170, RMS 0.0948 — no clipping. Decoded seam step
  0.0048, far inside the file's normal range (max step 0.1761, p99.9
  0.1164, 193,647 steps that large or larger). `ffmpeg -f null -`
  decode runs with no errors.
