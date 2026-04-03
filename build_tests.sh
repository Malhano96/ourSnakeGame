#!/bin/bash
# build_tests.sh — Compile SnakePlus test suite (OS Agnostic)
# Requires: JDK 17+, junit-platform-console-standalone-1.14.3.jar in lib/
#           sqlite-jdbc-3.51.3.0.jar in lib/

set -e

# ── OS Detection for Classpath Separator ──────────────────────────────────
# Windows javac requires ';' while Linux/Mac require ':'
SEP=":"
if [[ "$OSTYPE" == "msys" || "$OSTYPE" == "cygwin" || "$OSTYPE" == "win32" ]]; then
    SEP=";"
fi

# ── Paths ─────────────────────────────────────────────────────────────────
SRC_DIR="src"
TEST_DIR="test"
OUT_DIR="out"
OUT_MAIN="$OUT_DIR/main"
OUT_TEST="$OUT_DIR/test"
LIB_DIR="lib"

JUNIT_JAR="$LIB_DIR/junit-platform-console-standalone-1.14.3.jar"
SQLITE_JAR="$LIB_DIR/sqlite-jdbc-3.51.3.0.jar"

# ── Checks ────────────────────────────────────────────────────────────────
if [ ! -f "$JUNIT_JAR" ]; then
    echo "ERROR: JUnit JAR not found at $JUNIT_JAR"
    exit 1
fi

# ── Build Initial Classpath ───────────────────────────────────────────────
CP="$JUNIT_JAR"
if [ -f "$SQLITE_JAR" ]; then
    CP="${CP}${SEP}${SQLITE_JAR}"
fi

# ── Clean ─────────────────────────────────────────────────────────────────
echo "=== Cleaning $OUT_DIR ==="
rm -rf "$OUT_DIR"
mkdir -p "$OUT_MAIN" "$OUT_TEST"

# ── Compile main source ──────────────────────────────────────────────────
echo "=== Compiling main source ==="
# Find all java files in src
MAIN_FILES=$(find "$SRC_DIR" -name "*.java" 2>/dev/null)

if [ -z "$MAIN_FILES" ]; then
    echo "WARNING: No .java files found in $SRC_DIR/"
else
    # Compile main logic into out/main
    javac -encoding UTF-8 -d "$OUT_MAIN" -cp "$CP" $MAIN_FILES
    echo "Main source compiled to $OUT_MAIN/"
fi

# ── Compile test source ──────────────────────────────────────────────────
echo "=== Compiling test source ==="
TEST_FILES=$(find "$TEST_DIR" -name "*.java")

if [ -z "$TEST_FILES" ]; then
    echo "ERROR: No test files found in $TEST_DIR/"
    exit 1
fi

# Link the compiled main classes (OUT_MAIN) using the correct OS separator
javac -encoding UTF-8 -d "$OUT_TEST" -cp "${CP}${SEP}${OUT_MAIN}" $TEST_FILES
cp -f "$TEST_DIR"/junit-platform.properties "$OUT_TEST"/ 2>/dev/null || true
echo "Tests compiled to $OUT_TEST/"

echo ""
echo "=== Build successful ==="
echo "Run tests with: bash run_tests.sh"