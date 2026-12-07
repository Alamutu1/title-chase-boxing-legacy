#!/usr/bin/env python3
"""
Title Chase: Boxing Legacy - original theme loop, v2.1 (item 41).
Fully original synthesis (numpy only, no samples/downloads).

Why a new loop: the owner said the v2 theme "wasn't really calm and
engaging". v2 was Am7-Fmaj7-Cmaj7-G with a bell line peaking at C6 and a
fast (10 ms) attack. v2.1 is a genuinely different piece:

  * Progression: Fmaj7 - Dm7 - Bbmaj7 - C  (I-vi-IV-V in F major),
    one chord per 7.5 s, two full cycles in 60 s. Warmer and calmer
    than v2's Am-led cycle; no chord roots in common order with v2.
  * Duration 60 s (not 50 s): at this slower pace the loop needs the
    extra 10 s for an 8 s pad-only intro, two full melody statements
    (statement + varied repeat), a single clear peak and a resolution
    without rushing any of them. 60 s also divides cleanly into
    8 x 7.5 s chord segments.
  * Melody: soft, singable, mostly stepwise in F major, entering only
    after ~8 s of pads alone. First statement stays low (A4-F4),
    second statement varies it and rises to ONE clear peak, F5 at
    38 s, then steps down to resolve on F4 at 56.5 s:
      A4 C5 D5 C5 A4 G4 F4 A4 | C5 D5 F5 E5 D5 C5 A4 G4 F4
    (v2's line was E5 G5 A5 F5 E5 D5 B4 E5 | E5 G5 A5 C6 B5 A5 G5 E5.)
  * Tone: softer attack (120 ms swell-in instead of 10 ms), warmer
    pads (fundamental only, 3rd harmonic cut from 33% to ~13% of the
    fundamental), longer melody decay, slower 2.5 s chord crossfades,
    and a whole-loop swell that builds gently to the 38 s peak and
    then lets go toward the resolution.

Seamlessness is by construction, same as v2:
  * every oscillator frequency is quantised to a multiple of 1/60 Hz, so
    every voice completes an integer number of cycles in exactly 60 s;
  * pad/bass voices use COSINE phase, so they sit at a peak with zero
    slope at the loop point (v2's sine phases crossed zero there with
    maximum slope, and the Vorbis encode widened that step past the
    file's normal step range when decoded — caught in verification);
  * pad/bass chord crossfades are defined modulo 60 s (wrap-around);
  * the melody is rendered over two 60 s cycles and the second cycle is
    kept, so note tails ringing across the seam are present at the start;
  * the "reverb" is circular (np.roll) echoes, which are exactly periodic.
Output: 22050 Hz mono 16-bit WAV (intermediate, deleted) -> OGG Vorbis
via ffmpeg, at app/src/main/res/raw/title_chase_theme.ogg (same filename
as v2, resolved by name, no Kotlin change needed). Target <= 300 KB.
"""
import os
import subprocess
import wave

import numpy as np

SR = 22050
DUR = 60.0
N = int(SR * DUR)            # 1,320,000 samples
BASE = os.path.dirname(os.path.abspath(__file__))
WAV = os.path.join(BASE, "title_chase_theme_v21.wav")      # intermediate, not shipped
OGG = os.path.join(BASE, "app", "src", "main", "res", "raw", "title_chase_theme.ogg")


def midi_freq(m):
    """Equal-tempered frequency, quantised to a multiple of 1/DUR Hz so the
    voice is exactly periodic over the 60 s loop (phase returns to 0)."""
    f = 440.0 * 2.0 ** ((m - 69) / 12.0)
    return round(f * DUR) / DUR


def smoothstep(x):
    x = np.clip(x, 0.0, 1.0)
    return x * x * (3.0 - 2.0 * x)


# Chords: (name, [midi notes for pad], bass midi root)
# Fmaj7 - Dm7 - Bbmaj7 - C, two cycles, one chord per 7.5 s.
CHORDS = [
    ("Fmaj7",  [53, 57, 60, 64], 41),   # F3 A3 C4 E4 / F2
    ("Dm7",    [50, 53, 57, 60], 38),   # D3 F3 A3 C4 / D2
    ("Bbmaj7", [46, 50, 53, 57], 34),   # Bb2 D3 F3 A3 / Bb1
    ("C",      [48, 52, 55, 59], 36),   # C3 E3 G3 B3 / C2
]
SEG = DUR / 8.0          # 7.5 s per chord
XFADE = 2.5              # chord crossfade width (s) — slower than v2's 2.0

# Render over two cycles so melody tails wrap across the seam; keep cycle 2.
TWO = 2 * N
t = np.arange(TWO, dtype=np.float64) / SR
t_mod = np.mod(t, DUR)

# ---- chord weights: periodic, raised-cosine crossfades, sum == 1 ----
u = t_mod / SEG                       # 0..8
k = np.floor(u).astype(int) % 4       # chord index (pattern repeats every 4)
frac = u - np.floor(u)                # 0..1 inside segment
half = XFADE / SEG / 2.0              # 0.1667 of a segment each side
w_cur = np.ones_like(frac)
w_cur = np.where(frac < half, 0.5 + 0.5 * smoothstep(frac / half), w_cur)
w_cur = np.where(frac > 1.0 - half,
                 0.5 + 0.5 * (1.0 - smoothstep((frac - (1.0 - half)) / half)), w_cur)
w_prev = 1.0 - w_cur
pad = np.zeros(TWO)
bass = np.zeros(TWO)
for idx, (name, notes, root) in enumerate(CHORDS):
    w = np.zeros(TWO)
    w += np.where(k == idx, w_cur, 0.0)
    w += np.where((frac < half) & (k == (idx + 1) % 4), w_prev, 0.0)
    w += np.where((frac > 1.0 - half) & (k == (idx - 1) % 4), w_prev, 0.0)
    # Pad: two detuned COSINE voices per note; cosine phase (not sine)
    # puts every voice at a peak, with ZERO slope, exactly at the loop
    # point, so the step across the seam is tiny instead of the steepest
    # step in the file (v2's sine phases crossed zero at the seam with
    # maximum slope, and the Vorbis encode widened that step past the
    # file's normal range on decode). Phase is inaudible in a steady
    # pad. The 3rd harmonic is much quieter than in v2 (0.008 vs 0.055
    # fundamental) for a warmer, less glassy tone. Detune in Hz
    # (quantised grid keeps periodicity).
    for m in notes:
        f = midi_freq(m)
        for det in (-0.05, 0.05):
            ff = round((f + det) * DUR) / DUR
            pad += w * (0.060 * np.cos(2 * np.pi * ff * t)
                        + 0.008 * np.cos(2 * np.pi * (3 * ff) * t))
    # Bass: soft cosine root + quiet octave (same zero-slope-at-seam idea).
    fb = midi_freq(root)
    bass += w * (0.15 * np.cos(2 * np.pi * fb * t)
                 + 0.035 * np.cos(2 * np.pi * (2 * fb) * t))

# ---- melody: soft stepwise line in F major, enters after ~8 s ----
# (midi, start time in cycle). One clear peak: F5 (77) at 38 s.
# First statement stays low; second statement varies it, peaks, resolves.
MELODY = [
    (69, 8.0), (72, 11.0), (74, 14.0), (72, 17.0),
    (69, 20.0), (67, 23.0), (65, 26.0), (69, 29.0),
    (72, 32.0), (74, 35.0), (77, 38.0), (76, 41.0),
    (74, 44.0), (72, 47.0), (69, 50.0), (67, 53.0), (65, 56.5),
]
melody = np.zeros(TWO)
for cycle in range(2):
    for m, t0 in MELODY:
        start = int((t0 + cycle * DUR) * SR)
        # 5.5 s of soft tone, slow attack (120 ms) and long exponential decay.
        ln = int(5.5 * SR)
        tt = np.arange(ln, dtype=np.float64) / SR
        f = midi_freq(m)
        env = np.exp(-tt / 1.6) * np.minimum(1.0, tt / 0.12)
        note = (np.sin(2 * np.pi * f * tt)
                + 0.25 * np.sin(2 * np.pi * (2 * f) * tt) * np.exp(-tt / 0.7)
                + 0.06 * np.sin(2 * np.pi * (3 * f) * tt) * np.exp(-tt / 0.4))
        n_avail = min(ln, TWO - start)
        melody[start:start + n_avail] += 0.11 * env[:n_avail] * note[:n_avail]

mix = pad + bass + melody

# ---- circular "reverb": a few quiet delayed taps, exactly periodic ----
out = mix.copy()
for delay_s, gain in ((0.34, 0.20), (0.61, 0.12), (0.97, 0.06)):
    out += gain * np.roll(mix, int(delay_s * SR))

# Keep the second 60 s cycle (melody tails from cycle 1 ring into its start).
y = out[N:2 * N].copy()

# Gentle whole-loop swell: builds to the melody peak at 38 s, then lets
# go toward the resolution. Periodic over 60 s (value and slope match
# at the seam). Peak 1.00 at t=38, 0.83 at t=0/60.
swell = 0.90 + 0.10 * np.sin(2 * np.pi * (t_mod[:N] / DUR) - 2.408)
y *= swell

# Normalise to peak 0.85 (no clipping, headroom for the Vorbis encode).
peak = float(np.max(np.abs(y)))
y *= 0.85 / peak
rms = float(np.sqrt(np.mean(y ** 2)))
peak = float(np.max(np.abs(y)))

# Seam check (same method as v2): the step across the loop point must sit
# inside the file's normal step range, with a continuous slope across it.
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

# Encode to OGG Vorbis (same settings as v2: mono 22050 Hz, 32 kbps).
subprocess.run(
    ["ffmpeg", "-y", "-v", "error", "-i", WAV,
     "-ac", "1", "-ar", "22050", "-c:a", "libvorbis", "-b:a", "32k", OGG],
    check=True,
)
print("wrote", OGG, os.path.getsize(OGG), "bytes")
assert os.path.getsize(OGG) <= 300_000, "theme ogg over the 300 KB limit"
os.remove(WAV)
print("title_chase_theme.ogg OK: under 300 KB")
