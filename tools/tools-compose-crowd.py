#!/usr/bin/env python3
"""
Title Chase: Boxing Legacy - crowd-murmur loop (v2.1 gap item 4).
Fully original synthesis (numpy only, no samples/downloads).

A small arena-crowd bed for fight screens: band-shaped noise with slow
periodic swells, so it sounds like a live crowd breathing rather than
static hiss, and loops without a click.

Seamlessness is by construction:
  * the noise is built in the frequency domain with random phases on
    bins that are exact multiples of 1/10 Hz, so the waveform is exactly
    periodic over the 10 s loop (inverse FFT of a 10 s-periodic spectrum);
  * the swell envelope is a sum of sines at 0.1 / 0.2 / 0.3 Hz, also
    exactly periodic over 10 s;
  * nothing else is added after the periodic construction, so the last
    sample flows into the first sample exactly as any other step does.
Output: 22050 Hz mono 16-bit WAV (intermediate, deleted) -> OGG Vorbis
via ffmpeg, at app/src/main/res/raw/crowd.ogg. Target under 60 KB.
"""
import os
import subprocess
import wave

import numpy as np

SR = 22050
DUR = 10.0
N = int(SR * DUR)            # 220,500 samples
BASE = os.path.dirname(os.path.abspath(__file__))
WAV = os.path.join(BASE, "crowd.wav")                        # intermediate, not shipped
OGG = os.path.join(BASE, "app", "src", "main", "res", "raw", "crowd.ogg")

rng = np.random.default_rng(20261207)

# ---- periodic noise: random-phase spectrum, band-shaped magnitude ----
# rfft bins are k / DUR Hz, k = 0..N/2 — every component completes an
# integer number of cycles in exactly 10 s, so the time signal is periodic.
freqs = np.fft.rfftfreq(N, d=1.0 / SR)
# Crowd murmur lives mostly in 250-1500 Hz: gentle rise from 150 Hz,
# broad peak around 500-700 Hz, roll-off above ~2 kHz so it stays soft
# and never hisses. Below 120 Hz and above 4 kHz: (near) silence.
mag = np.zeros_like(freqs)
band = (freqs >= 120.0) & (freqs <= 4000.0)
# Smooth band shape: log-normal-ish bump centred on 600 Hz.
mag[band] = np.exp(-0.5 * (np.log(freqs[band] / 600.0) / 0.85) ** 2)
mag[band] *= np.where(freqs[band] < 250.0,
                      (freqs[band] - 120.0) / 130.0, 1.0)  # low-end taper
mag[0] = 0.0
phases = rng.uniform(0.0, 2 * np.pi, size=freqs.shape)
spectrum = mag * np.exp(1j * phases)
y = np.fft.irfft(spectrum, n=N)
y /= float(np.max(np.abs(y)))  # peak 1.0 before the envelope

# ---- slow periodic swells: the crowd "breathes" ----
# Components at 1, 2 and 3 cycles per loop (0.1 / 0.2 / 0.3 Hz).
t = np.arange(N, dtype=np.float64) / SR
env = (1.0
       + 0.22 * np.sin(2 * np.pi * t / DUR + 0.7)
       + 0.12 * np.sin(2 * np.pi * 2 * t / DUR + 2.1)
       + 0.06 * np.sin(2 * np.pi * 3 * t / DUR + 4.0))
y *= env

# Master it quiet: it is a bed under the fight, and SoundEffects plays it
# at BASE_VOLUME (0.9) like the bell, so the file itself carries the
# low level. Peak 0.50, RMS about 0.09 (measured 0.0907).
peak = float(np.max(np.abs(y)))
y *= 0.50 / peak
rms = float(np.sqrt(np.mean(y ** 2)))
peak = float(np.max(np.abs(y)))

# Seam check (same method as the theme scripts): the step across the loop
# point must sit inside the file's normal step range.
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

pcm = np.clip(np.round(y * 32767), -32768, 32767).astype(np.int16)
with wave.open(WAV, "wb") as wf:
    wf.setnchannels(1)
    wf.setsampwidth(2)
    wf.setframerate(SR)
    wf.writeframes(pcm.tobytes())
print("wrote", WAV, os.path.getsize(WAV), "bytes")

# Encode to OGG Vorbis (mono 22050 Hz, 32 kbps — a 10 s bed).
subprocess.run(
    ["ffmpeg", "-y", "-v", "error", "-i", WAV,
     "-ac", "1", "-ar", "22050", "-c:a", "libvorbis", "-b:a", "32k", OGG],
    check=True,
)
print("wrote", OGG, os.path.getsize(OGG), "bytes")
assert os.path.getsize(OGG) < 60_000, "crowd.ogg over the 60 KB target"
os.remove(WAV)
print("crowd.ogg OK: under 60 KB")
