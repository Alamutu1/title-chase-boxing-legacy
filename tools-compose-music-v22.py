#!/usr/bin/env python3
"""
Title Chase: Boxing Legacy - original theme loop, v2.2 (item 45).
Fully original synthesis (numpy only, no samples/downloads).

Why a new loop: the owner said the v2.1 theme "is good but I need a
more engaging music". v2.1 (Fmaj7-Dm7-Bbmaj7-C, soft stepwise melody,
one note every 3 s, one gentle swell) is pleasant but too calm and
too still. v2.2 is a genuinely different piece, built for engagement:

  * Progression: Em7 - C - G - D  (vi-IV-I-V in G major), one chord
    per 7.5 s, two full cycles in 60 s. Brighter and more forward than
    v2.1's F-major cycle and v2's Am-led cycle; no chord roots in
    common order with either.
  * Movement: a WALKING bassline (five notes per chord segment -
    root, fifth, octave, chord third, fifth) instead of one held root
    per chord, plus a quiet broken-chord arpeggio ticking through the
    chord tones every 0.75 s, so the loop always has something moving
    under the melody. v2.1 had only static pads + one held bass note.
  * Melody: busier and more memorable - one note every 1.5 s (twice
    v2.1's density), entering after a short 4 s pad intro (v2.1 waited
    8 s), with leaps as well as steps, a clear two-part build, and a
    faster 60 ms attack (v2.1: 120 ms) so each note speaks. Three
    phrases: a low opening statement, a rising middle that climbs
    through G5, and a peak phrase hitting ONE clear peak, A5 at 40 s,
    then stepping down to resolve on G4 at 57 s:
      D5 E5 G4 B4 D5 E5 D5 B4 G4 A4 |
      B4 D5 E5 G5 E5 D5 B4 D5 E5 G5 |
      D5 E5 G5 E5 A5 G5 E5 D5 B4 D5 E5 D5 B4 A4 G4
    (v2.1's line was A4 C5 D5 C5 A4 G4 F4 A4 | C5 D5 F5 E5 D5 C5 A4
    G4 F4, peaking at F5; v2's peaked at C6.)
  * Shape: a clearer lift and release - the whole-loop swell rises
    from 0.91 at the seam to 1.00 exactly at the 40 s peak, then lets
    go back toward the resolution, and the melody itself climbs in
    two stages (G5 in the middle phrase, A5 only at the peak), so the
    build is heard in the notes as well as the level.

Seamlessness is by construction, same as v2.1:
  * every oscillator frequency is quantised to a multiple of 1/60 Hz, so
    every voice completes an integer number of cycles in exactly 60 s;
  * pad/bass voices use COSINE phase, so they sit at a peak with zero
    slope at the loop point (v2's sine phases crossed zero there with
    maximum slope, and the Vorbis encode widened that step past the
    file's normal step range on decode - caught in verification);
  * pad chord crossfades are defined modulo 60 s (wrap-around);
  * the bass and arpeggio patterns repeat identically every 30 s (one
    full chord cycle), so they are exactly periodic over 60 s;
  * the melody is rendered over two 60 s cycles and the second cycle is
    kept, so note tails ringing across the seam are present at the start;
  * the "reverb" is circular (np.roll) echoes, which are exactly periodic.
Output: 22050 Hz mono 16-bit WAV (intermediate, deleted) -> OGG Vorbis
via ffmpeg, at app/src/main/res/raw/title_chase_theme.ogg (same filename
as v2/v2.1, resolved by name, no Kotlin change needed). Target <= 300 KB,
aim under ~120 KB.
"""
import os
import subprocess
import wave

import numpy as np

SR = 22050
DUR = 60.0
N = int(SR * DUR)            # 1,320,000 samples
BASE = os.path.dirname(os.path.abspath(__file__))
WAV = os.path.join(BASE, "title_chase_theme_v22.wav")      # intermediate, not shipped
OGG = os.path.join(BASE, "app", "src", "main", "res", "raw", "title_chase_theme.ogg")


def midi_freq(m):
    """Equal-tempered frequency, quantised to a multiple of 1/DUR Hz so the
    voice is exactly periodic over the 60 s loop (phase returns to 0)."""
    f = 440.0 * 2.0 ** ((m - 69) / 12.0)
    return round(f * DUR) / DUR


def smoothstep(x):
    x = np.clip(x, 0.0, 1.0)
    return x * x * (3.0 - 2.0 * x)


# Chords: (name, [midi notes for pad], [midi notes for arpeggio],
#          bass midi root, [walking-bass midi notes per segment])
# Em7 - C - G - D, two cycles, one chord per 7.5 s.
CHORDS = [
    ("Em7", [52, 55, 59, 62], [64, 59, 62, 67], 40,
     [40, 47, 52, 43, 47]),   # E2 B2 E3 G2 B2
    ("C",   [48, 52, 55, 59], [60, 55, 59, 64], 36,
     [36, 43, 48, 40, 43]),   # C2 G2 C3 E2 G2
    ("G",   [55, 59, 62, 66], [62, 59, 66, 67], 43,
     [43, 50, 55, 47, 50]),   # G2 D3 G3 B2 D3
    ("D",   [50, 54, 57, 60], [62, 57, 61, 66], 38,
     [38, 45, 50, 42, 45]),   # D2 A2 D3 F#2 A2
]
SEG = DUR / 8.0          # 7.5 s per chord
XFADE = 2.0              # chord crossfade width (s) - a touch quicker
                         # than v2.1's 2.5 s, part of the extra movement

# Render over two cycles so melody tails wrap across the seam; keep cycle 2.
TWO = 2 * N
t = np.arange(TWO, dtype=np.float64) / SR
t_mod = np.mod(t, DUR)

# ---- chord weights: periodic, raised-cosine crossfades, sum == 1 ----
u = t_mod / SEG                       # 0..8
k = np.floor(u).astype(int) % 4       # chord index (pattern repeats every 4)
frac = u - np.floor(u)                # 0..1 inside segment
half = XFADE / SEG / 2.0              # 0.1333 of a segment each side
w_cur = np.ones_like(frac)
w_cur = np.where(frac < half, 0.5 + 0.5 * smoothstep(frac / half), w_cur)
w_cur = np.where(frac > 1.0 - half,
                 0.5 + 0.5 * (1.0 - smoothstep((frac - (1.0 - half)) / half)), w_cur)
w_prev = 1.0 - w_cur
pad = np.zeros(TWO)
for idx, (name, notes, arp, root, walk) in enumerate(CHORDS):
    w = np.zeros(TWO)
    w += np.where(k == idx, w_cur, 0.0)
    w += np.where((frac < half) & (k == (idx + 1) % 4), w_prev, 0.0)
    w += np.where((frac > 1.0 - half) & (k == (idx - 1) % 4), w_prev, 0.0)
    # Pad: two detuned COSINE voices per note (zero slope at the seam,
    # same lesson as v2.1). A touch more presence than v2.1: fundamental
    # 0.055, 3rd harmonic 0.010 (v2.1: 0.060 / 0.008).
    for m in notes:
        f = midi_freq(m)
        for det in (-0.05, 0.05):
            ff = round((f + det) * DUR) / DUR
            pad += w * (0.055 * np.cos(2 * np.pi * ff * t)
                        + 0.010 * np.cos(2 * np.pi * (3 * ff) * t))

# ---- walking bass: five notes per 7.5 s segment (root, fifth, octave,
#      chord third, fifth), cosine phase, short pluck envelope.
#      The pattern repeats identically every 30 s, so it is exactly
#      periodic over the 60 s loop. ----
bass = np.zeros(TWO)
BASS_STEP = 1.5                       # s per walking note
for seg in range(16):                 # 8 segments per cycle x 2 cycles
    idx = seg % 4
    walk = CHORDS[idx][4]
    for j, m in enumerate(walk):
        start = int((seg * SEG + j * BASS_STEP) * SR)
        ln = int(1.6 * SR)
        tt = np.arange(ln, dtype=np.float64) / SR
        f = midi_freq(m)
        env = np.exp(-tt / 0.55) * np.minimum(1.0, tt / 0.03)
        note = (np.cos(2 * np.pi * f * tt)
                + 0.30 * np.cos(2 * np.pi * (2 * f) * tt) * np.exp(-tt / 0.3))
        n_avail = min(ln, TWO - start)
        bass[start:start + n_avail] += 0.16 * env[:n_avail] * note[:n_avail]

# ---- arpeggio: quiet broken-chord plucks, one every 0.75 s, cycling
#      the chord tones. Same 30 s repeat as the bass, so exactly
#      periodic. This is the ticking movement under the melody. ----
arp = np.zeros(TWO)
ARP_STEP = 0.75                       # s per arpeggio note
for seg in range(16):
    idx = seg % 4
    tones = CHORDS[idx][2]
    for j in range(int(SEG / ARP_STEP)):
        m = tones[j % len(tones)]
        start = int((seg * SEG + j * ARP_STEP) * SR)
        ln = int(0.9 * SR)
        tt = np.arange(ln, dtype=np.float64) / SR
        f = midi_freq(m)
        env = np.exp(-tt / 0.35) * np.minimum(1.0, tt / 0.02)
        note = (np.sin(2 * np.pi * f * tt)
                + 0.35 * np.sin(2 * np.pi * (2 * f) * tt) * np.exp(-tt / 0.2))
        n_avail = min(ln, TWO - start)
        arp[start:start + n_avail] += 0.030 * env[:n_avail] * note[:n_avail]

# ---- melody: busier, more memorable line in G major, one note every
#      1.5 s, entering after a short 4 s pad intro. Three phrases:
#      opening statement low, rising middle through G5, peak phrase
#      hitting ONE clear peak, A5 (81) at 40 s, then stepping down to
#      resolve on G4 (67) at 57 s. ----
MELODY = [
    (74, 4.0), (76, 5.5), (67, 7.0), (71, 8.5),
    (74, 10.0), (76, 11.5), (74, 13.0), (71, 14.5),
    (67, 16.0), (69, 17.5),
    (71, 19.0), (74, 20.5), (76, 22.0), (79, 23.5),
    (76, 25.0), (74, 26.5), (71, 28.0), (74, 29.5),
    (76, 31.0), (79, 32.5),
    (74, 34.0), (76, 35.5), (79, 37.0), (76, 38.5),
    (81, 40.0), (79, 41.5), (76, 43.0), (74, 44.5),
    (71, 46.0), (74, 47.5), (76, 49.0), (74, 50.5),
    (71, 52.0), (69, 53.5), (67, 55.0), (67, 57.0),
]
melody = np.zeros(TWO)
for cycle in range(2):
    for m, t0 in MELODY:
        start = int((t0 + cycle * DUR) * SR)
        # 2.8 s of tone, faster attack (60 ms) than v2.1's 120 ms so
        # each note speaks, decay matched to the 1.5 s spacing.
        ln = int(2.8 * SR)
        tt = np.arange(ln, dtype=np.float64) / SR
        f = midi_freq(m)
        env = np.exp(-tt / 1.2) * np.minimum(1.0, tt / 0.06)
        note = (np.sin(2 * np.pi * f * tt)
                + 0.25 * np.sin(2 * np.pi * (2 * f) * tt) * np.exp(-tt / 0.6)
                + 0.06 * np.sin(2 * np.pi * (3 * f) * tt) * np.exp(-tt / 0.35))
        n_avail = min(ln, TWO - start)
        melody[start:start + n_avail] += 0.13 * env[:n_avail] * note[:n_avail]

mix = pad + bass + arp + melody

# ---- circular "reverb": a few quiet delayed taps, exactly periodic ----
out = mix.copy()
for delay_s, gain in ((0.34, 0.20), (0.61, 0.12), (0.97, 0.06)):
    out += gain * np.roll(mix, int(delay_s * SR))

# Keep the second 60 s cycle (melody tails from cycle 1 ring into its start).
y = out[N:2 * N].copy()

# Whole-loop swell with a clear lift to the 40 s peak and a release:
# 0.91 at the seam, 1.00 exactly at t=40. Periodic over 60 s (value
# and slope match at the seam).
swell = 0.94 + 0.06 * np.sin(2 * np.pi * (t_mod[:N] / DUR) - 2.618)
y *= swell

# Normalise to peak 0.85 (no clipping, headroom for the Vorbis encode).
peak = float(np.max(np.abs(y)))
y *= 0.85 / peak
rms = float(np.sqrt(np.mean(y ** 2)))
peak = float(np.max(np.abs(y)))

# Seam check (same method as v2/v2.1): the step across the loop point
# must sit inside the file's normal step range, with a continuous slope.
steps = np.abs(np.diff(y))
seam_step = float(abs(y[0] - y[-1]))
max_step = float(np.max(steps))
p999_step = float(np.percentile(steps, 99.9))
typical_step = float(np.median(steps))
n_ge_seam = int(np.sum(steps >= seam_step))
last_steps = np.abs(np.diff(y[-4:]))
first_steps = np.abs(np.diff(y[:4]))

print(f"peak={peak:.4f} rms={rms:.4f} seam_step(last->first)={seam_step:.6f} "
      f"max_step_in_file={max_step:.6f} p99.9_step={p999_step:.6f} "
      f"typical_step={typical_step:.6f} steps>=seam_step={n_ge_seam}")
print(f"last_steps={np.round(last_steps, 4).tolist()} "
      f"first_steps={np.round(first_steps, 4).tolist()}")

# Write 16-bit PCM WAV (intermediate).
pcm = np.clip(np.round(y * 32767), -32768, 32767).astype(np.int16)
with wave.open(WAV, "wb") as wf:
    wf.setnchannels(1)
    wf.setsampwidth(2)
    wf.setframerate(SR)
    wf.writeframes(pcm.tobytes())
print("wrote", WAV, os.path.getsize(WAV), "bytes")

# Encode to OGG Vorbis (same settings as v2/v2.1: mono 22050 Hz, 32 kbps).
subprocess.run(
    ["ffmpeg", "-y", "-v", "error", "-i", WAV,
     "-ac", "1", "-ar", "22050", "-c:a", "libvorbis", "-b:a", "32k", OGG],
    check=True,
)
print("wrote", OGG, os.path.getsize(OGG), "bytes")
assert os.path.getsize(OGG) <= 300_000, "theme ogg over the 300 KB limit"
os.remove(WAV)
print("title_chase_theme.ogg OK: under 300 KB")
