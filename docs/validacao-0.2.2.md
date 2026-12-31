# Portify 0.2.2 • validação do placar

Em 30/12/2026, o [teste iOS](https://github.com/Lucas-715/Conversor/actions/runs/52884466563/job/163720985741) do commit [e7ff216](https://github.com/Lucas-715/Conversor/commit/e7ff216) executou duas partidas no simulador de iPhone em macOS 15 ARM. O XCTest procurou o placar inicial, tocou nos controles e conferiu os rótulos após cada ação.

| Regra | Início | Time A | Time A | Time B | Zerar |
|---|---|---|---|---|---|
| Um ponto | 0 × 0 | 1 × 0 | 2 × 0 | 2 × 1 | 0 × 0 |
| Dois pontos | 0 × 0 | 2 × 0 | 4 × 0 | 4 × 2 | 0 × 0 |

O [teste Android](https://github.com/Lucas-715/Conversor/actions/runs/52884466563/job/163720986122) compilou os projetos original e convertido e testou a regra na JVM nas duas rodadas. A interação com a tela foi verificada somente no simulador de iPhone.

O Portify rodou localmente. A suíte comparou a saída com a referência usada na nuvem. Passaram 18 testes e o Windows ignorou o de link simbólico. O filtro de diagnóstico passou em dez casos locais. A execução remota montou apenas o placar de referência, com a tela original. O teste do pacote exige a chave de quadros ativa e não corrige o aplicativo durante a execução. Consulte as [decisões 014 a 016](decisoes.md) para acompanhar o diagnóstico.

O resultado cobre este exemplo em Kotlin e Compose. Não houve teste em aparelho físico, distribuição pela App Store ou validação de aplicativos arbitrários.
