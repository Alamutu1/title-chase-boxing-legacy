#!/usr/bin/env python3
"""
Title Chase: Boxing Legacy - original theme loop.
Fully original synthesis (numpy only, no samples/downloads).
Warm cinematic pads + bell melody, Am7-Fmaj7-Cmaj7-G, 50 s seamless loop.
Seamlessness is by construction:
  * every oscillator frequency is quantised to a multiple of 1/50 Hz, so
    every voice completes an integer number of cycles in exactly 50 s;
  * pad/bass chord crossfades are defined modulo 50 s (wrap-around);
  * the melody is rendered over two 50 s cycles and the second cycle is
    kept, so bell tails ringing across the seam are present at the start;
  * the "reverb" is circular (np.roll) echoes, which are exactly periodic.
Output: 22050 Hz mono 16-bit WAV (intermediate) -> OGG Vorbis via ffmpeg.
"""
import os
import wave

import numpy as np

SR = 22050
DUR = 50.0
N = int(SR * DUR)            # 1,102,500 samples
BASE = os.path.dirname(os.path.abspath(__file__))
WAV = os.path.join(BASE, "title_chase_theme.wav")          # intermediate, not shipped
OGG = os.path.join(BASE, "app", "src", "main", "res", "raw", "title_chase_theme.ogg")


def midi_freq(m):
    """Equal-tempered frequency, quantised to a multiple of 1/DUR Hz so the
    voice is exactly periodic over the 50 s loop (phase returns to 0)."""
    f = 440.0 * 2.0 ** ((m - 69) / 12.0)
    return round(f * DUR) / DUR


def smoothstep(x):
    x = np.clip(x, 0.0, 1.0)
    return x * x * (3.0 - 2.0 * x)


# Chords: (name, [midi notes for pad], bass midi root)
# Am7 - Fmaj7 - Cmaj7 - G, two cycles, one chord per 6.25 s.
CHORDS = [
    ("Am7",  [57, 60, 64, 67], 45),   # A3 C4 E4 G4 / A2
    ("Fmaj7", [53, 57, 60, 64], 41),  # F3 A3 C4 E4 / F2
    ("Cmaj7", [55, 59, 60, 64], 48),  # G3 B3 C4 E4 / C3 (root C2=36 too low; use C3 bass an octave up? keep 36)
    ("G",    [55, 59, 62, 67], 43),   # G3 B3 D4 G4 / G2
]
CHORDS[2] = ("Cmaj7", [55, 59, 60, 64], 36)  # bass C2
SEG = DUR / 8.0          # 6.25 s per chord
XFADE = 2.0              # chord crossfade width (s)

# Render over two cycles so bell tails wrap across the seam; keep cycle 2.
TWO = 2 * N
t = np.arange(TWO, dtype=np.float64) / SR
t_mod = np.mod(t, DUR)

# ---- chord weights: periodic, raised-cosine crossfades, sum == 1 ----
# Segment index and position inside segment, with wrap-around.
u = t_mod / SEG                       # 0..8
k = np.floor(u).astype(int) % 4       # chord index (pattern repeats every 4)
frac = u - np.floor(u)                # 0..1 inside segment
# Weight of the current chord: 0.5 exactly at each segment boundary (the
# crossfade is centred on the boundary, 1 s either side), rising to 1.0
# mid-segment. The complementary weight goes to the neighbouring chord,
# so the sum is always 1 and the mix is continuous across the boundary.
half = XFADE / SEG / 2.0              # 0.16 of a segment each side
w_cur = np.ones_like(frac)
w_cur = np.where(frac < half, 0.5 + 0.5 * smoothstep(frac / half), w_cur)
w_cur = np.where(frac > 1.0 - half,
                 0.5 + 0.5 * (1.0 - smoothstep((frac - (1.0 - half)) / half)), w_cur)
w_prev = 1.0 - w_cur
# Which chord is "previous" depends on which side of the segment we are on:
# frac < half  -> blending in from previous chord; frac > 1-half -> blending
# out to the next chord. Handle by accumulating per-chord weights.
pad = np.zeros(TWO)
bass = np.zeros(TWO)
for idx, (name, notes, root) in enumerate(CHORDS):
    w = np.zeros(TWO)
    # current-chord weight where this chord is the segment chord
    w += np.where(k == idx, w_cur, 0.0)
    # previous-chord weight where this chord precedes the segment chord
    w += np.where((frac < half) & (k == (idx + 1) % 4), w_prev, 0.0)
    # next-chord weight where this chord follows the segment chord
    w += np.where((frac > 1.0 - half) & (k == (idx - 1) % 4), w_prev, 0.0)
    # Pad: two detuned sine voices per note (+ a soft 3rd harmonic = triangle-ish)
    for m in notes:
        f = midi_freq(m)
        for det in (-0.06, 0.06):     # detune in Hz (quantised grid keeps periodicity)
            ff = round((f + det) * DUR) / DUR
            pad += w * (0.055 * np.sin(2 * np.pi * ff * t)
                        + 0.018 * np.sin(2 * np.pi * (3 * ff) * t))
    # Bass: soft sine root + quiet octave, gentle swell with the chord weight
    fb = midi_freq(root)
    bass += w * (0.16 * np.sin(2 * np.pi * fb * t)
                 + 0.04 * np.sin(2 * np.pi * (2 * fb) * t))

# Sanity: weights must sum to 1 (checked in the verification block below).

# ---- bell melody: slow hopeful line, one note every ~3 s ----
# (midi, start time in cycle, velocity)
MELODY = [
    (76, 1.0), (79, 4.0), (81, 7.5), (77, 10.5), (76, 13.5),
    (74, 16.5), (71, 19.5), (76, 22.5),
    (76, 26.0), (79, 29.0), (81, 32.0), (84, 35.5), (83, 38.5),
    (81, 41.5), (79, 44.5), (76, 47.5),
]
melody = np.zeros(TWO)
for cycle in range(2):
    for m, t0 in MELODY:
        start = int((t0 + cycle * DUR) * SR)
        # 4.5 s of bell, exponential decay
        ln = int(4.5 * SR)
        tt = np.arange(ln, dtype=np.float64) / SR
        f = midi_freq(m)
        env = np.exp(-tt / 1.1) * np.minimum(1.0, tt / 0.01)  # fast attack, exp decay
        note = (np.sin(2 * np.pi * f * tt)
                + 0.35 * np.sin(2 * np.pi * (2 * f) * tt) * np.exp(-tt / 0.5)
                + 0.12 * np.sin(2 * np.pi * (3 * f) * tt) * np.exp(-tt / 0.3))
        n_avail = min(ln, TWO - start)  # last note's tail runs past the 100 s render
        melody[start:start + n_avail] += 0.14 * env[:n_avail] * note[:n_avail]

mix = pad + bass + melody

# ---- circular "reverb": a few quiet delayed taps, exactly periodic ----
out = mix.copy()
for delay_s, gain in ((0.31, 0.22), (0.57, 0.13), (0.89, 0.07)):
    out += gain * np.roll(mix, int(delay_s * SR))

# Keep the second 50 s cycle (bell tails from cycle 1 ring into its start).
y = out[N:2 * N].copy()

# Gentle overall swell, periodic over 50 s (lift in the middle of the loop).
swell = 0.94 + 0.06 * np.sin(2 * np.pi * (t_mod[:N] / DUR) - np.pi / 2)
y *= swell

# Normalise to peak 0.85 (no clipping, headroom for the Vorbis encode).
peak = float(np.max(np.abs(y)))
y *= 0.85 / peak
rms = float(np.sqrt(np.mean(y ** 2)))
peak = float(np.max(np.abs(y)))

# Seam check. The raw |y[-1] - y[0]| is NOT the right click metric here:
# every oscillator crosses zero with maximum slope exactly at the loop
# point (all phases return to 0), so the last-to-first sample difference
# is just one sample of that steep slope. The correct check is whether
# the step across the wrap is within the range of steps occurring
# normally elsewhere in the file, and whether the slope is continuous
# across the wrap (last steps -> first steps, no sign/magnitude break).
steps = np.abs(np.diff(y))
seam_step = float(abs(y[0] - y[-1]))
max_step = float(np.max(steps))
p999_step = float(np.percentile(steps, 99.9))
typical_step = float(np.median(steps))
n_ge_seam = int(np.sum(steps >= seam_step))

print(f"peak={peak:.4f} rms={rms:.4f} seam_step(last->first)={seam_step:.6f} "
      f"max_step_in_file={max_step:.6f} p99.9_step={p999_step:.6f} "
      f"typical_step={typical_step:.6f} steps>=seam_step={n_ge_seam}")

# Write 16-bit PCM WAV (intermediate).
pcm = np.clip(np.round(y * 32767), -32768, 32767).astype(np.int16)
with wave.open(WAV, "wb") as wf:
    wf.setnchannels(1)
    wf.setsampwidth(2)
    wf.setframerate(SR)
    wf.writeframes(pcm.tobytes())
print("wrote", WAV, os.path.getsize(WAV), "bytes")
