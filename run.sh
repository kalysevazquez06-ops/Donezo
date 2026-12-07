#!/bin/bash
# Compiles and runs Donezo on Mac or Linux.
# Run it from inside the Donezo folder:  ./run.sh   (first time: chmod +x run.sh)

mkdir -p out
javac -d out src/*.java || { echo "Compile failed. Read the error above."; exit 1; }

java -cp "out:lib/sqlite-jdbc-3.36.0.3.jar" DonezoApp
