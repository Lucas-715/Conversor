#!/usr/bin/env bash
# Só repassar códigos conhecidos do XCTest ao console público.
awk '
  match($0, /PORTIFY:(abertura|inicial|primeiro-toque|time-a|time-b|zerar):(ausente|interrompido|valor|botao)/) {
    split(substr($0, RSTART, RLENGTH), code, ":")
    print "Placar iOS — " code[2] " / " code[3]
    found = 1
    exit
  }
  /BUILD FAILED|Testing cancelled because the build failed/ { build = 1 }
  END {
    if (found) exit
    if (build) print "Falha de compilação no Xcode."
    else print "Falha sem etapa identificada no Xcode."
  }
'
