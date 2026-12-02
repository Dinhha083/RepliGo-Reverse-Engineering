# RepliGo Reader 4.2.9 – Reverse Engineering

This repository contains reverse-engineered source code extracted from RepliGo Reader 4.2.9.

## Directory structure

- `AIStudio_RepliGo_Source/apktool/` – Decompiled Smali source.
- `AIStudio_RepliGo_Source/jadx/` – Decompiled Java source.

## Research objectives

- Analyze image-first PDF reflow.
- Understand scanned PDF image and OCR text layer handling.
- Analyze image grouping and block detection.
- Study table, graphics, clipping and image transformations.
- Study bitmap decoding, page cache and memory management.

## Important

This repository is intended for technical research and analysis. The source code has been decompiled and may contain incomplete or inaccurate Java translations. Verify important behavior against Smali source.
