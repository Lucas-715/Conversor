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
destino=(-derivedDataPath "$PWD/DerivedData" -project Mobile.xcodeproj -scheme Mobile
  -destination "platform=iOS Simulator,id=$device" -parallel-testing-enabled NO)
registrar() {
  echo "::notice::$1"
  echo "$1" >> "$GITHUB_STEP_SUMMARY"
}
registrar "Simulador pronto. Compilando o app e os testes."
if ! xcodebuild build-for-testing "${destino[@]}" > "$1/build.log" 2>&1; then
  echo "::error::Falha ao compilar o placar ou a suíte iOS."
  bash ../../testes/diagnostico.sh < "$1/build.log" >> "$GITHUB_STEP_SUMMARY"
  exit 1
fi
registrar "Compilação concluída. Iniciando o placar diretamente pelo simctl."
app="$PWD/DerivedData/Build/Products/Debug-iphonesimulator/Mobile.app"
conferir_plist() {
  python3 - "$app/Info.plist" <<'PY'
import plistlib, sys
with open(sys.argv[1], "rb") as file:
    sys.exit(0 if plistlib.load(file).get("CADisableMinimumFrameDurationOnPhone") is True else 1)
PY
}
if conferir_plist; then
  registrar "Info.plist original confirmou a chave de quadros do Compose."
else
  registrar "Info.plist original sem a chave booleana ativa. Testando declaração explícita."
  python3 - <<'PY'
from pathlib import Path
project = Path("project.yml")
source = project.read_text()
anchor = "    sources: [App.swift]"
assert source.count(anchor) == 1
project.write_text(source.replace(anchor, anchor + """
    info:
      path: Info.plist
      properties:
        CADisableMinimumFrameDurationOnPhone: true"""))
PY
  xcodegen generate
  if ! xcodebuild build-for-testing "${destino[@]}" > "$1/rebuild.log" 2>&1 || ! conferir_plist; then
    echo "::error::Não foi possível validar o Info.plist explícito."
    exit 1
  fi
  registrar "Info.plist explícito verificado. Testando a variante experimental."
fi
if xcrun simctl install "$device" "$app" > "$1/install.log" 2>&1 &&
   xcrun simctl launch --stdout="$1/stdout.log" --stderr="$1/stderr.log" "$device" dev.placar > "$1/launch.log" 2>&1; then
  pid=$(awk '/^dev\.placar: [0-9]+$/ {print $2; exit}' "$1/launch.log")
  sleep 15
  if [[ -n "$pid" ]] && ps -p "$pid" -o comm= | grep -Eq '(^|/)Mobile$'; then
    registrar "Processo Mobile ativo após 15 segundos. Interface ainda sem validação."
    xcrun simctl terminate "$device" dev.placar >/dev/null 2>&1 || true
  else
    registrar "Não foi possível confirmar o processo Mobile após 15 segundos."
    if [[ -s "$1/stderr.log" ]]; then
      registrar "$(bash ../../testes/diagnostico.sh < "$1/stderr.log")"
    fi
  fi
else
  registrar "Falha na instalação ou abertura direta pelo simctl."
fi
registrar "Iniciando XCTest sem recompilar."
if ! xcodebuild test-without-building "${destino[@]}" > "$1/xcode.log" 2>&1; then
  resumo=$(bash ../../testes/diagnostico.sh < "$1/xcode.log")
  echo "::error::$resumo"
  echo "$resumo" >> "$GITHUB_STEP_SUMMARY"
  if [[ -s "$1/app.log" ]]; then
    registrar "$(bash ../../testes/diagnostico.sh < "$1/app.log")"
  fi
  exit 1
fi
registrar "Placar validado pelo XCTest."
