#!/bin/bash
# run_tests.sh — Run SnakePlus test suite via JUnit Console Launcher
#
# Usage:
#   ./run_tests.sh                              Run all tests
#   ./run_tests.sh snakeplus.extension.UserTest  Run one test class
#   ./run_tests.sh --tag unit                    Run by tag (if tagged)
#   ./run_tests.sh --include-engine disabled     Include @Disabled tests

set -e

mkdir -p test-reports
exec > >(tee test-reports/output.txt) 2>&1


# ── Paths ─────────────────────────────────────────────────────────────────
OUT_MAIN="out/main"
OUT_TEST="out/test"
LIB_DIR="lib"
REPORTS_DIR="test-reports"

JUNIT_JAR="$LIB_DIR/junit-platform-console-standalone-1.14.3.jar"
SQLITE_JAR="$LIB_DIR/sqlite-jdbc-3.51.3.0.jar"

# ── Checks ────────────────────────────────────────────────────────────────
if [ ! -f "$JUNIT_JAR" ]; then
    echo "ERROR: JUnit JAR not found. Run build_tests.sh first."
    exit 1
fi

if [ ! -d "$OUT_TEST" ]; then
    echo "ERROR: Tests not compiled. Run ./build_tests.sh first."
    exit 1
fi

# ── Build classpath ───────────────────────────────────────────────────────
CP="$JUNIT_JAR:$OUT_MAIN:$OUT_TEST"
if [ -f "$SQLITE_JAR" ]; then
    CP="$CP:$SQLITE_JAR"
fi

# ── Create reports dir ────────────────────────────────────────────────────
mkdir -p "$REPORTS_DIR"

# ── Rebuild before running ────────────────────────────────────────────────
./build_tests.sh

# ── Run ───────────────────────────────────────────────────────────────────
echo "=== Running SnakePlus Tests ==="
echo ""

if [ $# -eq 0 ]; then
    # Run all tests, scan the out/test classpath
    java -Djava.awt.headless=true \
         -jar "$JUNIT_JAR" execute \
         --class-path "$CP" \
         --scan-class-path "$OUT_TEST" \
         --reports-dir "$REPORTS_DIR" \
         --details verbose \
         --details-theme ascii \
         --disable-ansi-colors 
else
    # If argument looks like a class name (contains a dot), select that class
    if [[ "$1" == *"."* ]]; then
        java -Djava.awt.headless=true \
             -jar "$JUNIT_JAR" execute \
             --class-path "$CP" \
             --select-class "$1" \
             --reports-dir "$REPORTS_DIR" \
             --details verbose \
             --details-theme ascii \
             --disable-ansi-colors
    else
        # Pass all arguments through (e.g. --tag, --include-engine)
        java -Djava.awt.headless=true \
             -jar "$JUNIT_JAR" execute \
             --class-path "$CP" \
             --scan-class-path "$OUT_TEST" \
             --reports-dir "$REPORTS_DIR" \
             --details verbose \
             --details-theme ascii \
             --disable-ansi-colors \
             "$@"
    fi
fi

echo ""
echo "=== Test reports saved to $REPORTS_DIR/ ==="
