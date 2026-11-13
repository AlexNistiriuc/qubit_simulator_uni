#!/bin/sh
# Offline domain/application tests: no Maven download and no JavaFX toolkit.
set -eu
cd "$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
if [ -n "${JAVA_HOME:-}" ]; then
    java_cmd="$JAVA_HOME/bin/java"
    javac_cmd="$JAVA_HOME/bin/javac"
elif [ -x '/Applications/IntelliJ IDEA CE.app/Contents/jbr/Contents/Home/bin/javac' ]; then
    java_cmd='/Applications/IntelliJ IDEA CE.app/Contents/jbr/Contents/Home/bin/java'
    javac_cmd='/Applications/IntelliJ IDEA CE.app/Contents/jbr/Contents/Home/bin/javac'
else
    java_cmd=java
    javac_cmd=javac
fi
mkdir -p target/offline-tests
find src/main/java/org/example/qubit/model src/main/java/org/example/qubit/application src/main/java/org/example/qubit/simulation src/test/java -name '*.java' ! -name 'FxSmokeTest.java' > target/offline-test-sources.txt
"$javac_cmd" --release 21 -d target/offline-tests @target/offline-test-sources.txt
"$java_cmd" -cp target/offline-tests org.example.qubit.TestSuite
