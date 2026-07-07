#!/usr/bin/env bash

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
TARGET="${1:-all}"

android_tasks=(
  ":aipokerAndroidApp:assembleDebug"
)
ios_tasks=(
  ":aipoker:compileKotlinIosSimulatorArm64"
)
miniapp_tasks=(
  ":aipokerMiniApp:jsMiniAppProductionWebpack"
)
test_tasks=(
  ":aipoker:testDebugUnitTest"
)

usage() {
  cat <<'EOF'
Usage: ./aipoker/build-all.sh [all|verify|android|ios|miniapp]

  all      Build Android APK, iOS Simulator shared code, and Mini App production output.
  verify   Run tests and build every supported AIPoker target.
  android  Build only the Android debug APK.
  ios      Compile only the iOS Simulator Arm64 shared code.
  miniapp  Build only the WeChat Mini App production output.
EOF
}

case "${TARGET}" in
  all)
    tasks=("${android_tasks[@]}" "${ios_tasks[@]}" "${miniapp_tasks[@]}")
    ;;
  verify)
    tasks=(
      "${test_tasks[@]}"
      "${android_tasks[@]}"
      "${ios_tasks[@]}"
      "${miniapp_tasks[@]}"
    )
    ;;
  android)
    tasks=("${android_tasks[@]}")
    ;;
  ios)
    tasks=("${ios_tasks[@]}")
    ;;
  miniapp)
    tasks=("${miniapp_tasks[@]}")
    ;;
  -h|--help)
    usage
    exit 0
    ;;
  *)
    usage >&2
    exit 2
    ;;
esac

cd "${REPO_ROOT}"

echo "Building AIPoker target: ${TARGET}"
./gradlew \
  "${tasks[@]}" \
  -PpageName=AIPokerHome

echo "AIPoker ${TARGET} build completed."
