# GPT-6 cinematic edit

A separate video-editing workspace inside the Anubis repository. It does not change or depend on the Minecraft mod.

## Style
- Vertical 9:16 output (1080×1920)
- Dark, cinematic grade with warm orange highlights
- Short punchy cuts and subtle vignette
- Orange title overlays
- Uses the music file you provide locally

## Requirements
- Python 3.10+
- FFmpeg and FFprobe installed and available on PATH

## Quick start
1. Put your source video in this folder as `source.mp4`.
2. Put the exact music track you want to use in this folder as `music.mp3`.
3. Run:

```bash
python edit.py
```

The rendered file is `output/gpt6-cinematic-edit.mp4`.

You can override the inputs and title:

```bash
python edit.py --video source.mp4 --music music.mp3 --title "GPT-6" --duration 46
```

This is an editing template, not a finished render: the source footage and music must be supplied locally. Only use music you have permission to use.
