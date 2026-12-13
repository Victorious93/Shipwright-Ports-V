#!/usr/bin/env bash
set -euo pipefail

repo=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
build=$(mktemp -d)
trap 'rm -rf -- "$build"' EXIT

# Read the tracked upstream inputs without modifying a possibly dirty submodule.
git -C "$repo/libultraship" archive HEAD \
    include/ship/port/mobile/MobileImpl.h \
    src/ship/port/mobile/MobileImpl.cpp \
    src/libultraship/controller/controldeck/ControlDeck.cpp | tar -x -C "$build"
(
    cd -- "$build"
    git apply --ignore-whitespace --whitespace=nowarn \
        "$repo/patches/libultraship-touch-camera-active.patch"
    git apply --ignore-whitespace --whitespace=nowarn \
        "$repo/patches/libultraship-touch-start.patch"
)
"${CXX:-c++}" -std=c++17 -Wall -Wextra -Werror -pthread -I"$build/include" \
    "$repo/scripts/tests/touch_start_test.cpp" -o "$build/touch_start_test"
"$build/touch_start_test"
