#!/bin/bash
set -euo pipefail
cd "$1/gerado/iosApp"
cp ../../testes/PlacarTests.swift .
cat >> project.yml <<'YML'
  MobileTests:
    type: bundle.ui-testing
    platform: iOS
    sources: [PlacarTests.swift]
    settings:
      base:
        GENERATE_INFOPLIST_FILE: YES
        PRODUCT_BUNDLE_IDENTIFIER: dev.placar.tests
        TEST_TARGET_NAME: Mobile
    dependencies:
      - target: Mobile
schemes:
  Mobile:
    build:
      targets:
        Mobile: all
    test:
      targets: [MobileTests]
YML
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
xcodegen generate
device=$(xcrun simctl list devices available -j | python3 -c 'import json,sys; print(next(d["udid"] for k,devices in json.load(sys.stdin)["devices"].items() if "iOS" in k for d in devices if d["name"].startswith("iPhone")))')
echo "::notice::Iniciando o simulador"
xcrun simctl bootstatus "$device" -b
xcrun simctl spawn "$device" log stream --style compact --level debug --predicate 'process == "Mobile"' > "$1/app.log" 2>&1 &
logger_pid=$!
trap 'kill "$logger_pid" 2>/dev/null || true' EXIT
echo "::notice::Simulador pronto. Iniciando xcodebuild."
xcodebuild test -quiet -maximum-concurrent-test-simulator-destinations 1 -derivedDataPath "$PWD/DerivedData" -project Mobile.xcodeproj -scheme Mobile -destination "platform=iOS Simulator,id=$device" -parallel-testing-enabled NO > "$1/xcode.log" 2>&1 || {
  resumo=$(bash ../../testes/diagnostico.sh < "$1/xcode.log")
  if grep -Eiq 'fatal error|uncaught exception|unhandled kotlin exception' "$1/app.log"; then
    echo "::notice::O log do Mobile também contém indicação de erro fatal ou exceção."
  fi
  echo "::error::$resumo"
  echo "$resumo" >> "$GITHUB_STEP_SUMMARY"
  exit 1
}
echo "Placar validado em $(xcodebuild -version | head -1)" >> "$GITHUB_STEP_SUMMARY"
