# Title Chase: Boxing Legacy — theme music

File: `app/src/main/res/raw/title_chase_theme.ogg`
Generator: `tools-compose-music.py` (re-run it to regenerate; it writes an
intermediate WAV next to itself, then encode with
`ffmpeg -i title_chase_theme.wav -ac 1 -ar 22050 -c:a libvorbis -b:a 32k
app/src/main/res/raw/title_chase_theme.ogg`).

## What it is

Fully original synthesis (Python + numpy only). No downloads, no samples,
no copyrighted material. Warm, slow, cinematic and relaxing, with a gentle
lift — the mood the owner asked for (carries the player along, goosebumps,
enjoyable AND relaxing).

- **Progression:** Am7 – Fmaj7 – Cmaj7 – G, one chord per 6.25 s, two full
  cycles in 50 s.
- **Pad:** two detuned sine voices per chord note plus a soft 3rd harmonic
  (triangle-like), slow 2 s crossfades between chords.
- **Bass:** soft sine root per chord plus a quiet octave.
- **Melody:** bell-like line (sine + decaying 2nd/3rd harmonics, exponential
  decay) playing a slow hopeful line, one note every ~3 s, rising to a C6
  peak in the second cycle: E5 G5 A5 F5 E5 D5 B4 E5 | E5 G5 A5 C6 B5 A5 G5 E5.
- **Space:** circular feedback-style "reverb" — three quiet delayed taps
  (0.31 s / 0.57 s / 0.89 s) — plus a gentle whole-loop swell.

## Verification (measured 7 Dec 2026)

- **Duration:** 50.000 s (ffprobe) — 1,102,500 samples
- **Format:** OGG Vorbis, mono, 22050 Hz (`ffprobe`: codec vorbis, 1 channel)
- **Size:** 92,222 bytes — under the 300,000 byte limit
- **Peak / RMS:** rendered WAV peak 0.8500, RMS 0.1991; decoded OGG
  peak 0.8691, RMS 0.1994 — no clipping (peak < 0.95)
- **Seamless loop:** built periodic by construction — every oscillator
  frequency quantised to a multiple of 1/50 Hz (integer cycles per loop),
  chord crossfades centred on the boundaries (50/50 at the seam), melody
  rendered over two cycles so bell tails ring across the seam, reverb
  circular. Check: the step across the loop point is 0.069 in the decoded
  OGG, inside the file's normal range (max single-sample step 0.124,
  p99.9 step 0.077, 2,244 steps in the file are that large or larger), and
  the slope is continuous across the wrap (last steps 0.061, 0.068, 0.073
  into first steps 0.080, 0.079, 0.074) — no click or pop at the loop point.
