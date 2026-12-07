#!/usr/bin/env python3
"""
Title Chase: Boxing Legacy - ring bell sound effect.
Fully original synthesis (numpy only, no samples/downloads).
A struck bell: sine partials at an inharmonic series over a ~660 Hz
fundamental, each with its own exponential decay, ~1.5 s of ring.
The attack fades in over 5 ms so there is no click at the start.
Output: 22050 Hz mono 16-bit WAV (intermediate) -> OGG Vorbis via ffmpeg.
Target: under 40 KB.
"""
import os
import subprocess
import wave

import numpy as np

SR = 22050
DUR = 2.0
N = int(SR * DUR)
BASE = os.path.dirname(os.path.abspath(__file__))
WAV = os.path.join(BASE, "bell.wav")                       # intermediate, not shipped
OGG = os.path.join(BASE, "app", "src", "main", "res", "raw", "bell.ogg")

F0 = 660.0  # E5, a bright ring-bell fundamental
# (partial ratio, amplitude, decay time constant in seconds)
PARTIALS = [
    (1.00, 1.00, 1.50),
    (1.51, 0.60, 0.90),
    (2.51, 0.35, 0.60),
    (3.76, 0.20, 0.40),
    (5.40, 0.10, 0.25),
]

t = np.arange(N, dtype=np.float64) / SR
y = np.zeros(N)
for ratio, amp, tau in PARTIALS:
    f = F0 * ratio
    y += amp * np.sin(2 * np.pi * f * t) * np.exp(-t / tau)

# 5 ms fade-in: no click at the very start of the strike.
fade = int(0.005 * SR)
y[:fade] *= np.linspace(0.0, 1.0, fade)

# Normalise to peak 0.85 (headroom for the Vorbis encode).
peak = float(np.max(np.abs(y)))
y *= 0.85 / peak
peak = float(np.max(np.abs(y)))
rms = float(np.sqrt(np.mean(y ** 2)))
print(f"peak={peak:.4f} rms={rms:.4f} first_sample={y[0]:.6f} "
      f"max_first_5ms={float(np.max(np.abs(y[:fade]))):.4f}")

pcm = np.clip(np.round(y * 32767), -32768, 32767).astype(np.int16)
with wave.open(WAV, "wb") as wf:
    wf.setnchannels(1)
    wf.setsampwidth(2)
    wf.setframerate(SR)
    wf.writeframes(pcm.tobytes())
print("wrote", WAV, os.path.getsize(WAV), "bytes")

# Encode to OGG Vorbis (quality 4, mono 22050 Hz — a 2 s bell).
subprocess.run(
    ["ffmpeg", "-y", "-v", "error", "-i", WAV,
     "-c:a", "libvorbis", "-q:a", "4", OGG],
    check=True,
)
print("wrote", OGG, os.path.getsize(OGG), "bytes")
assert os.path.getsize(OGG) < 40 * 1024, "bell.ogg over the 40 KB target"
os.remove(WAV)
print("bell.ogg OK: under 40 KB, fade-in verified, no click at start")
