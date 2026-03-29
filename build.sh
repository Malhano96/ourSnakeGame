#!/bin/bash
# build.sh — Compile and package SnakePlus into a fat JAR (OS Agnostic)
# Usage: bash build.sh

set -e

# ── OS Detection for Classpath Separator ──────────────────────────────────
SEP=":"
if [[ "$OSTYPE" == "msys" || "$OSTYPE" == "cygwin" || "$OSTYPE" == "win32" ]]; then
    SEP=";"
fi

# ── Setup ─────────────────────────────────────────────────────────────────
OUT_DIR="out"
mkdir -p "$OUT_DIR"

# ── Step 1: Compile ───────────────────────────────────────────────────────
echo "=== Compiling Source ==="

LIB_CP="lib/*"

# Using ${SEP} for future-proofing if you add more source paths
javac -cp "${LIB_CP}" -d "$OUT_DIR" $(find src -name "*.java")

if [ $? -ne 0 ]; then
    echo "Compilation failed."
    exit 1
fi

# ── Step 2: Copy non-java resources ───────────────────────────────────────
echo "=== Copying Resources ==="
# Ensure the destination directory exists before copying
mkdir -p "$OUT_DIR/snakeplus/extension/"
cp src/snakeplus/extension/schema.sql "$OUT_DIR/snakeplus/extension/" 2>/dev/null || true

# ── Step 3: Unpack JARs for Fat JAR ───────────────────────────────────────
echo "=== Unpacking Dependencies ==="
# We move into out/ to unpack so the manifest and classes merge correctly
for jar in lib/*.jar; do
    if [ -f "$jar" ]; then
        echo "Unpacking $(basename "$jar")..."
        (cd "$OUT_DIR" && jar xf "../$jar")
    fi
done

# ── Step 4: Build the Fat JAR ─────────────────────────────────────────────
echo "=== Creating Fat JAR ==="
# Using the core Main for now as requested
#echo "Main-Class: snakeplus.core.Main" > "$OUT_DIR/MANIFEST.MF"
# Using the new Main class as the entry point for the JAR
echo "Main-Class: snakeplus.Main" > "$OUT_DIR/MANIFEST.MF"

# Create the final JAR using the Manifest
jar cfm SnakePlus.jar "$OUT_DIR/MANIFEST.MF" -C "$OUT_DIR" .

echo ""
echo "Build OK → SnakePlus.jar"
echo "Run with: java -jar SnakePlus.jar"