#!/usr/bin/env bash
set -euo pipefail
unset JAVA_TOOL_OPTIONS JDK_JAVA_OPTIONS _JAVA_OPTIONS

cd "$(dirname "$0")"
if (($# == 0)); then
    set -- clean test buildPlugin verifyPlugin
fi
exec ./gradlew "$@"
