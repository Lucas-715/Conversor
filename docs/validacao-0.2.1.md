# Portify 0.2.1 · validação de 30/12/2026

## Windows

O SDK 36 e o Build Tools 35.0.0 foram instalados localmente. O roteiro [validar-android.ps1](../scripts/validar-android.ps1) gerou os seis APKs de depuração a partir de entradas separadas. Todos passaram na verificação de assinatura. Os oito testes de lógica executados na JVM passaram.

| Caso | Android original | Android convertido |
|---|---|---|
| Placar com incremento 1 | 1 teste passou | 1 teste passou |
| Placar com incremento 2 | 1 teste passou | 1 teste passou |
| Calculadora | 2 testes passaram | 2 testes passaram |

Na suíte do Portify, 18 testes passaram e um foi ignorado porque o Windows recusou criar um link simbólico. Em um teste separado, a ferramenta rejeitou uma junção de diretório que apontava para fora do projeto sem criar a saída. A comparação dos arquivos de entrada nas duas rodadas e a preservação de uma pasta já existente passaram.

O ZIP do conversor foi extraído e usado para analisar a calculadora e converter o placar. Os seis APKs extraídos do segundo ZIP conferiram com os hashes registrados em resultados.csv. Esses arquivos ficam locais. Os APKs de uma mesma família compartilham identificador e substituem a instalação anterior.

## GitHub Actions

- [Primeira execução Intel](https://github.com/Lucas-715/Conversor/actions/runs/52858386746) — Android passou. O Xcode compilou o app para simulador, mas o teste não encontrou o placar inicial. Na primeira tentativa de toque o processo do app já estava encerrado. O fluxo excedeu 50 minutos. A causa do encerramento não foi determinada.
- [Segunda execução Intel](https://github.com/Lucas-715/Conversor/actions/runs/52866062654) — Android passou. O simulador iniciou e a primeira rodada ultrapassou o limite de 28 minutos durante o xcodebuild.
- [Execução ARM](https://github.com/Lucas-715/Conversor/actions/runs/52869365235) — as duas rodadas Android passaram. O teste iOS passou a exigir o app em primeiro plano antes de conferir o texto e os botões. O GitHub cancelou o trabalho macOS por falta de capacidade ARM antes de atribuir uma máquina. Essa tentativa não produziu evidência de execução do app iOS.

Apenas o placar de referência foi enviado para execução remota. A calculadora foi validada localmente no Android. Os testes Android verificaram compilação e lógica, sem interação com a interface. A operação em iPhone físico permanece sem verificação.
