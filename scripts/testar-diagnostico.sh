#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/.."
check() {
  actual=$(printf '%s\n' "$1" | bash exemplos/testes/diagnostico.sh)
  [[ "$actual" == "$2" ]] || { echo "Obtido: $actual"; exit 1; }
}
check 'error: dados privados' 'Falha sem etapa identificada no Xcode.'
check 'error: PORTIFY:inicial:ausente dados privados' 'Placar iOS — inicial / ausente'
check 'PORTIFY:primeiro-toque:interrompido' 'Placar iOS — primeiro-toque / interrompido'
check 'PORTIFY:privado:ausente' 'Falha sem etapa identificada no Xcode.'
check $'PORTIFY:zerar:valor\nPORTIFY:inicial:ausente' 'Placar iOS — zerar / valor'
check '** BUILD FAILED **' 'Falha de compilação no Xcode.'
echo '6 diagnósticos conferidos.'
