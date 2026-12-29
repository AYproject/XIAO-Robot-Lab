"""Check Spark's published images without flashing hardware (Python 3.9+)."""

import argparse
import hashlib
import json
import struct
from pathlib import Path

DOCS = Path(__file__).resolve().parents[1] / "docs"
PARTS = {
    "firmware/bootloader.bin": 0,
    "firmware/partition-table.bin": 0x8000,
    "firmware/xiao_motor_firmware.bin": 0x10000,
}


def require(condition, message):
    if not condition:
        raise ValueError(message)


def check(docs, build_dir=None):
    manifest = json.loads((docs / "manifest.json").read_text(encoding="utf-8"))
    require(manifest["version"].strip(), "Missing kit release version")
    build, = manifest["builds"]
    require(build["chipFamily"] == "ESP32-S3", "Expected ESP32-S3")
    parts = build["parts"]
    require(len(parts) == len(PARTS) and all(type(p["offset"]) is int for p in parts),
            "Expected three images with integer byte offsets")
    require({p["path"]: p["offset"] for p in parts} == PARTS, "Unexpected image paths or offsets")

    sums = (docs / "firmware/SHA256SUMS").read_text(encoding="ascii").splitlines()
    images = {}
    for path in PARTS:
        image = (docs / path).read_bytes()
        require(image, f"Empty image: {path}")
        digest = hashlib.sha256(image).hexdigest()
        require(f"{digest}  {Path(path).name}" in sums, f"SHA-256 mismatch: {path}")
        images[path] = image
    require(len(sums) == len(PARTS), "Unexpected checksum entries")

    table = images["firmware/partition-table.bin"]
    require(len(table) % 32 == 0 and len(table) <= 4096, "Invalid partition table size")
    # ESP-IDF partition entries start with magic, type, subtype, offset and size.
    entries = [struct.unpack_from("<HBBII", table, i) for i in range(0, len(table), 32)]
    capacity, = [size for magic, kind, subtype, off, size in entries
                 if magic == 0x50AA and kind == subtype == 0 and off == PARTS["firmware/xiao_motor_firmware.bin"]]
    require(len(images["firmware/bootloader.bin"]) <= PARTS["firmware/partition-table.bin"],
            "Bootloader overlaps partition table")
    require(len(images["firmware/xiao_motor_firmware.bin"]) <= capacity, "App exceeds factory partition")

    if build_dir:
        args = json.loads((build_dir / "flasher_args.json").read_text(encoding="utf-8"))
        require(args["extra_esptool_args"]["chip"] == "esp32s3", "Wrong build target")
        files = args["flash_files"]
        layout = {Path(path).name: int(offset, 0) for offset, path in files.items()}
        require(len(files) == len(PARTS) and layout == {Path(k).name: v for k, v in PARTS.items()},
                "ESP-IDF flash layout differs from manifest")
        for path in files.values():
            artifact = (build_dir / path).resolve()
            require(artifact.is_relative_to(build_dir.resolve()) and artifact.stat().st_size > 0,
                    f"Invalid output: {path}")
            # App/bootloader contain build metadata. Only the partition table must match byte-for-byte.
            if artifact.name == "partition-table.bin":
                require(artifact.read_bytes() == table, "Build and web partition tables differ")
    print(f"Spark {manifest['version']}: {len(parts)} images OK, factory partition {capacity} bytes")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--build-dir", type=Path, help="ESP-IDF build directory")
    check(DOCS, parser.parse_args().build_dir)
