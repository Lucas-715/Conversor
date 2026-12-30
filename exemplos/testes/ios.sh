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
command -v xcodegen || brew install xcodegen
xcodegen generate
device=$(xcrun simctl list devices available -j | python3 -c 'import json,sys; print(next(d["udid"] for k,devices in json.load(sys.stdin)["devices"].items() if "iOS" in k for d in devices if d["name"].startswith("iPhone")))')
xcrun simctl boot "$device" || xcrun simctl bootstatus "$device" -b
xcodebuild test -derivedDataPath "$PWD/DerivedData" -project Mobile.xcodeproj -scheme Mobile -destination "platform=iOS Simulator,id=$device" -parallel-testing-enabled NO
