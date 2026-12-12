#!/usr/bin/env bash
set -euo pipefail
root=$(cd -- "$(dirname -- "$0")" && pwd)
"$root/build.sh"
classes=$root/build/classes
jar=$root/build/antlr-4.13.2-complete.jar
separator=:
case $(uname -s) in
    MINGW*|MSYS*)
        classes=$(cygpath -aw "$classes")
        jar=$(cygpath -aw "$jar")
        separator=';'
        ;;
esac
exec java -Dfile.encoding=UTF-8 -cp "$classes$separator$jar" ru.mirea.homework22.Main "$@"
