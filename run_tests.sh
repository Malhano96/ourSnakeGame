#!/bin/bash
set -e

# --- OS Detection ---
SEP=":"
if [[ "$OSTYPE" == "msys" || "$OSTYPE" == "cygwin" || "$OSTYPE" == "win32" ]]; then
    SEP=";"
fi

# --- Paths ---
OUT_MAIN="out/main"
OUT_TEST="out/test"
LIB_DIR="lib"
REPORTS_DIR="test-reports"
JUNIT_JAR="$LIB_DIR/junit-platform-console-standalone-1.14.3.jar"
SQLITE_JAR="$LIB_DIR/sqlite-jdbc-3.51.3.0.jar"

# --- Rebuild ---
bash ./build_tests.sh

# --- Build Classpath ---
CP="${JUNIT_JAR}${SEP}${OUT_MAIN}${SEP}${OUT_TEST}"
if [ -f "$SQLITE_JAR" ]; then
    CP="${CP}${SEP}${SQLITE_JAR}"
fi

echo "=== Running Active Tests (Filtering Out Skipped) ==="
echo ""

# --- Execution Logic with Grep Filter ---
# We use -v to EXCLUDE lines. 
# We exclude lines containing [S] SKIPPED, "reason:", "uniqueId:", "parent:", and "source:"
# This leaves only SUCCESS, FAILURE, and the final Summary.

JAVA_OPTS="--enable-native-access=ALL-UNNAMED"

run_junit() {
    java $JAVA_OPTS -cp "$CP" org.junit.platform.console.ConsoleLauncher execute \
        --reports-dir "$REPORTS_DIR" \
        --details verbose \
        --details-theme ascii \
        --disable-ansi-colors \
        "$@" | grep -vE "\[S\] SKIPPED|reason:|uniqueId:|parent:|source:|tags:"
}

if [ $# -eq 0 ]; then
    run_junit --scan-class-path "$OUT_TEST" | tee "$REPORTS_DIR/output.txt"
else
    if [[ "$1" == *"."* ]]; then
        run_junit --select-class "$1" | tee "$REPORTS_DIR/output.txt"
    else
        run_junit "$@" | tee "$REPORTS_DIR/output.txt"
    fi
fi

echo ""
echo "=== Done ==="


echo "Press ENTER to exit..."
#read -r