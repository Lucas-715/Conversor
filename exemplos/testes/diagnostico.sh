#!/usr/bin/env bash
# Só repassar códigos conhecidos do XCTest ao console público.
awk '
  match($0, /PORTIFY:(abertura|inicial|primeiro-toque|time-a|time-b|zerar):(ausente|interrompido|valor|botao)/) {
    split(substr($0, RSTART, RLENGTH), code, ":")
    print "Placar iOS — " code[2] " / " code[3]
    found = 1
    exit
  }
  /CADisableMinimumFrameDurationOnPhone/ { frames = 1 }
  /[Mm]etal|MTLDevice/ && /[Ff]atal|[Uu]navailable|[Ee]xception|[Ff]ailed/ { metal = 1 }
  /Uncaught Kotlin exception|Unhandled Kotlin exception/ { kotlin = 1 }
  /BUILD (FOR TESTING )?FAILED|Testing cancelled because the build failed/ { build = 1 }
  END {
    if (found) exit
    if (build) print "Falha de compilação no Xcode."
    else if (frames) print "Verificar configuração de quadros do Compose no Info.plist."
    else if (metal) print "Indício de falha gráfica no simulador."
    else if (kotlin) print "Exceção Kotlin no placar."
    else print "Falha sem etapa identificada no Xcode."
  }
'
