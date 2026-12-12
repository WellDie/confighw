#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"
mkdir -p build/generated build/classes
jar=build/antlr-4.13.2-complete.jar
sha=eae2dfa119a64327444672aff63e9ec35a20180dc5b8090b7a6ab85125df4d76
verify_jar() {
    local actual
    if command -v sha256sum >/dev/null; then
        actual=$(sha256sum "$1")
    else
        actual=$(shasum -a 256 "$1")
    fi
    [[ ${actual%% *} == "$sha" ]]
}

if [[ ! -f $jar ]]; then
    temp=$(mktemp build/antlr.XXXXXXXX)
    trap 'rm -f -- "$temp"' EXIT
    curl -fsSL "https://www.antlr.org/download/${jar##*/}" -o "$temp"
    if ! verify_jar "$temp"; then
        echo 'Ошибка контрольной суммы ANTLR.' >&2
        exit 1
    fi
    mv -f -- "$temp" "$jar"
elif ! verify_jar "$jar"; then
    echo "Ошибка контрольной суммы ANTLR. Удалите $jar и повторите сборку." >&2
    exit 1
fi

java -jar "$jar" -Werror -visitor -no-listener -package ru.mirea.homework22 \
    -Xexact-output-dir -o build/generated src/main/antlr/Config.g4
find src/main/java build/generated -name '*.java' -print > build/sources.txt
if [[ ${1:-} == test ]]; then
    find tests -name '*.java' -print >> build/sources.txt
fi
javac --release 17 -encoding UTF-8 -cp "$jar" -d build/classes @build/sources.txt

if [[ ${1:-} == test ]]; then
    separator=:
    case $(uname -s) in MINGW*|MSYS*) separator=';' ;; esac
    exec java -Dfile.encoding=UTF-8 -cp "build/classes$separator$jar" ru.mirea.homework22.TestSuite
fi
