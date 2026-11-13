#!/bin/sh
# Integration test with the actual JavaFX toolkit; opens a temporary window.
set -eu
cd "$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
./run.sh -o -B compile
if [ -z "${JAVA_HOME:-}" ]; then
    if [ -x '/Applications/IntelliJ IDEA CE.app/Contents/jbr/Contents/Home/bin/javac' ]; then
        JAVA_HOME='/Applications/IntelliJ IDEA CE.app/Contents/jbr/Contents/Home'
    else
        echo 'Imposta JAVA_HOME a un JDK 21 prima del test grafico.' >&2
        exit 1
    fi
fi
case "$(uname -s)-$(uname -m)" in
    Darwin-arm64) platform=mac-aarch64 ;;
    Darwin-*) platform=mac ;;
    Linux-aarch64) platform=linux-aarch64 ;;
    Linux-*) platform=linux ;;
    *) echo 'Per questo test grafico usa macOS o Linux.' >&2; exit 1 ;;
esac
maven_repo="${QUBIT_MAVEN_REPO:-$HOME/.m2/repository}"
module_path=''
for module in base graphics controls fxml; do
    jar="$maven_repo/org/openjfx/javafx-$module/21.0.8/javafx-$module-21.0.8-$platform.jar"
    if [ ! -f "$jar" ]; then echo "Dipendenza assente: $jar" >&2; exit 1; fi
    module_path="${module_path:+$module_path:}$jar"
done
mkdir -p target/ui-test-classes
"$JAVA_HOME/bin/javac" --release 21 --module-path "$module_path" --add-modules javafx.controls,javafx.fxml -cp target/classes -d target/ui-test-classes src/test/java/org/example/qubit/FxSmokeTest.java
"$JAVA_HOME/bin/java" --module-path "$module_path" --add-modules javafx.controls,javafx.fxml -cp target/classes:target/ui-test-classes org.example.qubit.FxSmokeTest
