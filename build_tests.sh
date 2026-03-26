#!/bin/bash
# build_tests.sh — Compile SnakePlus test suite
# Requires: JDK 17+, junit-platform-console-standalone-1.14.3.jar in lib/
#           sqlite-jdbc-3.51.3.0.jar in lib/

set -e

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
    echo "Download from:"
    echo "  https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.10.2/junit-platform-console-standalone-1.14.3.jar"
    echo "Place it in lib/"
    exit 1
fi

if [ ! -f "$SQLITE_JAR" ]; then
    echo "WARNING: SQLite JDBC JAR not found at $SQLITE_JAR"
    echo "DB-dependent tests will fail. Download from:"
    echo "  https://github.com/xerial/sqlite-jdbc/releases"
    # Don't exit — some tests may work without it
fi

# ── Build classpath ───────────────────────────────────────────────────────
CP="$JUNIT_JAR"
if [ -f "$SQLITE_JAR" ]; then
    CP="$CP:$SQLITE_JAR"
fi

# ── Clean ─────────────────────────────────────────────────────────────────
rm -rf "$OUT_DIR"
mkdir -p "$OUT_MAIN" "$OUT_TEST"

# ── Compile main source ──────────────────────────────────────────────────
echo "=== Compiling main source ==="
MAIN_FILES=$(find "$SRC_DIR" -name "*.java" 2>/dev/null)
if [ -z "$MAIN_FILES" ]; then
    echo "WARNING: No .java files found in $SRC_DIR/"
    echo "Make sure your source files are in src/"
else
    javac -d "$OUT_MAIN" -cp "$CP" $MAIN_FILES
    echo "Main source compiled to $OUT_MAIN/"
fi

# ── Compile test source ──────────────────────────────────────────────────
echo "=== Compiling test source ==="
TEST_FILES=$(find "$TEST_DIR" -name "*.java")
if [ -z "$TEST_FILES" ]; then
    echo "ERROR: No test files found in $TEST_DIR/"
    exit 1
fi

javac -d "$OUT_TEST" -cp "$CP:$OUT_MAIN" $TEST_FILES
echo "Tests compiled to $OUT_TEST/"

echo ""
echo "=== Build successful ==="
echo "Run tests with: ./run_tests.sh"
