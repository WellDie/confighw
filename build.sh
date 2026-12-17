#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"
mode=${1:-}
classes=build/classes
generated=build/generated
sources=build/sources.txt
if [[ $mode == jar ]]; then
    classes=build/jar-classes
    generated=build/jar-generated
    sources=build/jar-sources.txt
fi
mkdir -p "$generated" "$classes"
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
    -Xexact-output-dir -o "$generated" src/main/antlr/Config.g4
find src/main/java "$generated" -name '*.java' -print > "$sources"
if [[ $mode == test ]]; then
    find tests -name '*.java' -print >> "$sources"
fi
javac --release 17 -encoding UTF-8 -cp "$jar" -d "$classes" "@$sources"

if [[ $mode == test ]]; then
    separator=:
    case $(uname -s) in MINGW*|MSYS*) separator=';' ;; esac
    exec java -Dfile.encoding=UTF-8 -cp "$classes$separator$jar" ru.mirea.homework22.TestSuite
fi

if [[ $mode == jar ]]; then
    (cd "$classes" && jar --extract --file "../${jar##*/}" org/antlr/v4/runtime)
    artifact=$(mktemp build/confighw.XXXXXXXX)
    trap 'rm -f -- "$artifact"' EXIT
    jar --create --file "$artifact" --main-class ru.mirea.homework22.Main \
        -C "$classes" ru -C "$classes" org/antlr/v4/runtime -C . licenses/ANTLR.txt
    mv -f -- "$artifact" build/confighw.jar
fi
