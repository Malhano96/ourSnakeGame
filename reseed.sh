#!/bin/bash
./build.sh
rm snakeplus_data/snakeplus.db
java --enable-native-access=ALL-UNNAMED \
     -cp SnakePlus.jar \
     snakeplus.extension.SeedData
./run.sh
