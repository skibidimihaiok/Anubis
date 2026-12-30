#!/usr/bin/env python3
"""Render a vertical, dark cinematic edit with FFmpeg."""

from __future__ import annotations

import argparse
import shutil
import subprocess
import sys
from pathlib import Path


ROOT = Path(__file__).resolve().parent


def run(command: list[str]) -> None:
    try:
        subprocess.run(command, check=True)
    except subprocess.CalledProcessError as exc:
        raise SystemExit(f"FFmpeg failed with exit code {exc.returncode}") from exc


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--video", type=Path, default=ROOT / "source.mp4")
    parser.add_argument("--music", type=Path, default=ROOT / "music.mp3")
    parser.add_argument("--output", type=Path, default=ROOT / "output" / "gpt6-cinematic-edit.mp4")
    parser.add_argument("--title", default="GPT-6")
    parser.add_argument("--duration", type=float, default=46.0)
    parser.add_argument("--font", type=Path, help="Optional path to a bold .ttf font")
    args = parser.parse_args()

    if not shutil.which("ffmpeg"):
        sys.exit("FFmpeg was not found. Install FFmpeg and add it to PATH.")
    if not args.video.is_file():
        sys.exit(f"Source video not found: {args.video}")
    if not args.music.is_file():
        sys.exit(f"Music file not found: {args.music}")
    if args.duration <= 0:
        sys.exit("--duration must be greater than zero.")

    args.output.parent.mkdir(parents=True, exist_ok=True)
    title = args.title.replace("\\", "\\\\").replace(":", "\\:").replace("'", "\\'")
    drawtext = (
        f"drawtext=text='{title}':"
        "fontcolor=0xFF8A28:fontsize=104:"
        "borderw=3:bordercolor=0x351307@0.85:"
        "shadowcolor=0xFF5A12@0.75:shadowx=0:shadowy=0:"
        "x=(w-text_w)/2:y=h*0.16:"
        "alpha='if(lt(t,0.5),t/0.5,if(lt(t,3.8),1,if(lt(t,4.4),(4.4-t)/0.6,0)))'"
    )
    if args.font:
        if not args.font.is_file():
            sys.exit(f"Font file not found: {args.font}")
        drawtext = f"drawtext=fontfile='{args.font}':" + drawtext.split(":", 1)[1]

    video_filter = (
        "scale=1080:1920:force_original_aspect_ratio=increase,"
        "crop=1080:1920,"
        "fps=30,"
        "eq=brightness=-0.035:contrast=1.16:saturation=0.88,"
        "colorbalance=rs=0.05:gs=-0.015:bs=-0.045,"
        "vignette=PI/5,"
        f"{drawtext},"
        "fade=t=in:st=0:d=0.45,"
        f"fade=t=out:st={max(0.0, args.duration - 0.65):.3f}:d=0.65,"
        "format=yuv420p"
    )

    command = [
        "ffmpeg", "-y",
        "-stream_loop", "-1", "-i", str(args.video),
        "-stream_loop", "-1", "-i", str(args.music),
        "-t", str(args.duration),
        "-vf", video_filter,
        "-map", "0:v:0", "-map", "1:a:0",
        "-af", f"afade=t=in:st=0:d=0.6,afade=t=out:st={max(0.0, args.duration - 1.2):.3f}:d=1.2,volume=0.9",
        "-c:v", "libx264", "-preset", "medium", "-crf", "18",
        "-c:a", "aac", "-b:a", "192k",
        "-movflags", "+faststart",
        str(args.output),
    ]
    run(command)
    print(f"Rendered: {args.output}")


if __name__ == "__main__":
    main()
