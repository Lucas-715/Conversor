# Portify • limites e controles públicos

Recorte da validação do placar, conforme a [decisão 013](decisoes.md). O [índice](threat-model.json) lista os arquivos de cada controle. As seções sem entradas ficam reservadas ao formato do verificador. Este recorte não contabiliza riscos em aberto.

# Assets

# Actors

# Trust boundaries

- **B1 — Do repositório ao executor.** A validação remota recebe o placar de referência em `exemplos/`. A conversão dos projetos do usuário fica na máquina local.
- **B2 — Do Xcode ao relatório público.** Os logs do processo Mobile e do comando de teste ficam no diretório temporário de cada rodada. Só o resumo do diagnóstico é enviado pelo script ao console e ao resumo da etapa.

# Threats

# Controls

- **C1 — Seleção do exemplo.** O [fluxo](../.github/workflows/placar.yml) exige repositório público, limita o checkout a `/exemplos/`, solicita leitura de conteúdo e não persiste as credenciais. Esse limite vale para o fluxo do placar. **Counters:** none yet.
- **C2 — Verificação dos downloads.** O mesmo fluxo confere SHA-256 de Gradle e XcodeGen antes da extração. A conferência cobre esses dois arquivos. **Counters:** none yet.
- **C3 — Mensagens delimitadas.** [ios.sh](../exemplos/testes/ios.sh) e [diagnostico.sh](../exemplos/testes/diagnostico.sh) divulgam apenas etapas e categorias previstas ou uma mensagem fixa. A filtragem cobre a saída do teste Xcode e do log Mobile. As outras etapas têm saída própria. **Counters:** none yet.
