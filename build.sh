#!/bin/bash
# Compile and package SnakePlus into a fat JAR
# Usage: ./build.sh
# Output: SnakePlus.jar (runnable with: java -jar SnakePlus.jar)

mkdir -p out

# Step 1: Compile
javac -cp "lib/*" -d out $(find src -name "*.java")
if [ $? -ne 0 ]; then
    echo "Compilation failed."
    exit 1
fi

# Step 2: Copy non-java resources (schema.sql) into out/
cp src/snakeplus/extension/schema.sql out/snakeplus/extension/ 2>/dev/null

# Step 3: Unpack the SQLite JDBC driver into out/ so it's bundled in the JAR
for jar in lib/*.jar; do
    [ -f "$jar" ] && (cd out && jar xf "../$jar")
done

# Step 4: Build the fat JAR with manifest
# The following line will be when our main works, till then the legacy main is invoked
#echo "Main-Class: snakeplus.Main" > out/MANIFEST.MF
echo "Main-Class: snakeplus.core.Main" > out/MANIFEST.MF
jar cfm SnakePlus.jar out/MANIFEST.MF -C out .

echo "Build OK → SnakePlus.jar"
echo "Run with: java -jar SnakePlus.jar"
