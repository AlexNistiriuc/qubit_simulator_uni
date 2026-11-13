#!/bin/sh
# Use the project directory even when launched from another working directory.
set -eu
cd "$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
idea_home='/Applications/IntelliJ IDEA CE.app/Contents'
if [ -z "${JAVA_HOME:-}" ]; then
    if /usr/libexec/java_home -v 21 >/dev/null 2>&1; then
        JAVA_HOME=$(/usr/libexec/java_home -v 21)
        export JAVA_HOME
    elif [ -x "$idea_home/jbr/Contents/Home/bin/java" ]; then
        JAVA_HOME="$idea_home/jbr/Contents/Home"
        export JAVA_HOME
    fi
fi
if command -v mvn >/dev/null 2>&1; then
    maven_cmd=mvn
elif [ -x "$idea_home/plugins/maven/lib/maven3/bin/mvn" ]; then
    maven_cmd="$idea_home/plugins/maven/lib/maven3/bin/mvn"
else
    echo 'Maven non trovato: installa Maven o usa quello incluso in IntelliJ.' >&2
    exit 1
fi
if [ "$#" -eq 0 ]; then set -- javafx:run; fi
exec "$maven_cmd" "$@"
