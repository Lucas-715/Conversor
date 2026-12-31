#!/usr/bin/env bash
set -euo pipefail
# Só o placar de referência é preparado na nuvem. A geração é verificada localmente.
work=$(mktemp -d)
for step in "$@"; do
  [[ "$step" == 1 || "$step" == 2 ]] || exit 2
  root="$work/round-$step"
  mkdir -p "$root"
  cp -R exemplos/{placar,gerado,testes} "$root/"
  original="$root/placar/app/src/main/java/dev/placar"
  shared="$root/gerado/app/src/commonMain/kotlin"
  cp "$original/Tela.kt" "$shared/Tela.kt"
  if [[ $step == 2 ]]; then
    python3 - "$root" <<'PY'
from pathlib import Path
import sys

root = Path(sys.argv[1])
def change(relative, before, after):
    file = root / relative
    source = file.read_text(encoding="utf-8")
    if source.count(before) != 1:
        raise ValueError(f"Unexpected fixture: {relative}")
    file.write_text(source.replace(before, after), encoding="utf-8")

change("placar/app/src/main/java/dev/placar/Regra.kt", "pontos + 1", "pontos + 2")
change("testes/PlacarTests.swift", "2 × 0", "4 × 0")
change("testes/PlacarTests.swift", "1 × 0", "2 × 0")
change("testes/PlacarTests.swift", "2 × 1", "4 × 2")
change("testes/RegraTest.kt", "assertEquals(2,", "assertEquals(4,")
change("testes/RegraTest.kt", "assertEquals(1,", "assertEquals(2,")
PY
    cp "$original/Regra.kt" "$shared/Regra.kt"
  fi
  cmp "$original/Regra.kt" "$shared/Regra.kt"
  echo "Rodada $step"
  case "$(uname -s)" in
    Darwin) bash exemplos/testes/ios.sh "$root" ;;
    Linux)
      mkdir -p "$root/placar/app/src/test/java" "$root/gerado/app/src/androidUnitTest/kotlin"
      cp "$root/testes/RegraTest.kt" "$root/placar/app/src/test/java/"
      cp "$root/testes/RegraTest.kt" "$root/gerado/app/src/androidUnitTest/kotlin/"
      for project in placar gerado; do
        gradle -p "$root/$project" :app:assembleDebug :app:testDebugUnitTest
        [[ -s "$root/$project/app/build/test-results/testDebugUnitTest/TEST-dev.placar.RegraTest.xml" ]]
      done ;;
    *) echo "Use Linux ou macOS" >&2; exit 1 ;;
  esac
done
