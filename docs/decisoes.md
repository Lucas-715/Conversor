# Decisões do projeto

## 001 — Começar pelo código-fonte Android

**Aceita em 30/12/2026.** A primeira entrada será um projeto Android em Kotlin com Jetpack Compose. APK e EXE ficam fora do primeiro experimento porque um pacote compilado não garante acesso ao código editável e aos testes originais.

O conversor deverá preservar os arquivos de entrada e apontar incompatibilidades. A leitura inicial não deverá executar scripts do projeto importado.

## 002 — Validar a conversão com um placar

**Aceita em 30/12/2026.** Usaremos um placar de dois times criado para Android. Para provar que a conversão depende do código de entrada, repetiremos o teste após mudar o valor de cada ponto.

A abordagem proposta é compartilhar tela e regras com Kotlin Multiplatform e Compose Multiplatform. A viabilidade da automação ainda precisa ser demonstrada.

## 003 — Limitar os testes remotos ao exemplo e a custo zero

**Aceita em 30/12/2026.** Como não há iPhone disponível para o primeiro teste, usaremos o simulador oficial da Apple em macOS remoto. Somente o exemplo e os arquivos indispensáveis ao teste podem ser enviados para execução, após confirmação de custo zero. Sem essa confirmação, o teste remoto fica pendente.

O resultado no simulador deve ser identificado separadamente da validação em um iPhone físico.

## 004 — Manter o histórico no GitHub

**Aceita em 30/12/2026.** Usaremos [Lucas-715/Conversor](https://github.com/Lucas-715/Conversor) para versionar a documentação e as atualizações do projeto. Cada mudança coerente terá um commit descritivo. Uma decisão que substituir outra deverá referenciar a anterior e explicar a mudança, preservando o histórico.

## 005 — Atribuir os commits a Lucas Almeida

**Aceita em 30/12/2026.** Para associar os commits ao perfil de Lucas Almeida (`Lucas-715`) sem expor seu e-mail pessoal, usamos o endereço privado do GitHub na configuração local deste repositório. A decisão complementa a 004 e inclui a correção da autoria dos dois commits iniciais.

## 006 — Separar os nomes da marca e do produto

**Substituída pela decisão 007 em 30/12/2026.** A apresentação inicial atribuía nomes diferentes à marca e ao conversor por uma interpretação incorreta da referência criativa.

## 007 — Usar Portify como nome único

**Aceita em 30/12/2026.** Portify é o nome oficial da marca e do conversor. OneCode serviu apenas de inspiração para a ideia de reaproveitar o mesmo código em diferentes plataformas. Essa ideia aparece no slogan “Um código. Novos destinos.” Usamos somente **Portify** na apresentação, na documentação do produto e na interface.

## 008 — Gerar localmente e testar o exemplo em separado

**Adotada em 30/12/2026.** O primeiro Portify é uma ferramenta de terminal em Kotlin/JVM. A análise usa regras textuais para um perfil limitado de projetos Android. O modelo gera código compartilhado e um projeto iOS descrito em XcodeGen. Esse recorte permite testar a migração antes de investir em uma interface gráfica.

O GitHub Actions recebe para execução apenas a pasta de exemplos. Versionamos a saída de referência para que os testes remotos não precisem executar o conversor. Um teste local compara os arquivos dessa referência com uma nova conversão. Alterações nos modelos exigem atualizar a amostra correspondente. O fluxo usa máquinas padrão apenas se o repositório for público, sem envio de artefatos ou contratação de serviços.

## 009 — Analisar Kotlin e XML por estrutura

**Adotada em 30/12/2026.** A v0.2.0 substitui a análise textual da decisão 008 por Kotlin PSI e leitura de XML com DTD desabilitada. Isso evita confundir comentários com chamadas e aceita variações de espaços no manifesto. A interface Converter separa a inspeção e a geração da apresentação dos resultados. O único conversor disponível é Android Compose para Kotlin Multiplatform.

O compilador incorporado aumenta o tamanho do pacote. Mantemos Kotlin 2.2.21 e as dependências fixadas no Gradle. A inicialização do PSI usa uma API K1 com aviso de descontinuação, a revisar antes de atualizar Kotlin. A calculadora fica em amostras para testes locais. Mantemos a execução remota restrita ao placar.

## 010 — Validar duas rodadas do placar e compilar localmente

**Adotada em 30/12/2026.** A v0.2.1 complementa as decisões 008 e 009. O executor ARM do GitHub ficou sem capacidade nas duas execuções anteriores. O modelo agora também admite o simulador Intel. O fluxo escolhe uma máquina padrão macOS Intel e mantém a condição de repositório público, sem publicar artefatos.

Para evitar repetir a tela no repositório, a referência remota usa o arquivo original e os testes locais verificam que a saída gerada é idêntica. O Windows executa a conversão das duas rodadas e da calculadora antes da compilação. O fluxo remoto só prepara o placar de referência. A calculadora continua local.

## 011 — Validar o início do app no simulador

**Adotada em 30/12/2026.** A execução Intel compilou o aplicativo, mas ele já estava fechado na primeira tentativa de toque. O teste deve parar na primeira falha, conferir o estado em primeiro plano e aguardar os controles antes de tocar. O fluxo usa XcodeGen pré-compilado com checksum verificado e registra diagnósticos do processo Mobile. A escolha de executor da decisão 010 passa para macOS 15 ARM padrão, mantendo o suporte Intel no modelo.

## 012 — Instalar as skills por projeto

**Adotada em 30/12/2026.** Para manter os demais projetos do computador independentes, instalamos as skills em `.agents/skills`. O arquivo [skills-lock.json](skills-lock.json) fixa os repositórios, revisões e pastas. O Git acompanha o catálogo e o instalador de apoio. A seleção das skills depende da tarefa, conforme o [guia](skills.md).

## 013 — Distinguir as etapas do placar no iOS e limitar o relatório público

**Adotada em 30/12/2026.** Complementa a decisão 011. A ausência do texto esperado pode significar perda de primeiro plano, rótulo inacessível ou outro valor visível à automação. O teste verifica também o primeiro toque nas duas rodadas. Mantemos a tela original para comparar a mesma hierarquia de título, placar, ações dos times e reinício.

O [modelo público](threat-model.md) contém somente limites e controles. O teste mantém logs brutos temporários no executor e informa a etapa e o tipo de falha por códigos conhecidos. `interrompido` indica que o primeiro plano não foi confirmado, `ausente` que não se encontrou um rótulo numérico no formato esperado, `valor` que se encontrou esse formato após o tempo de espera e `botao` que faltou o controle. Esses sinais orientam a investigação. Uma falha interna do XCTest sem código pode produzir apenas o aviso genérico.

## 014 — Testar a abertura do placar separadamente no Intel

**Adotada em 30/12/2026.** A falta de capacidade ARM motivou uma nova tentativa no macOS 26 Intel padrão. O limite da primeira rodada sobe para 65 minutos para incluir a compilação a frio. O Xcode compila uma vez por rodada. Antes do XCTest, o simctl instala e abre o aplicativo e o script confere o processo após 15 segundos. O diagnóstico é auxiliar e não substitui a validação dos toques. O teste de interface ainda roda se a sondagem direta falhar. A saída detalhada continua temporária conforme a decisão 013.

## 015 — Conferir o Info.plist compilado

**Experimento em 30/12/2026.** A [tentativa Intel](https://github.com/Lucas-715/Conversor/actions/runs/52874661316) compilou o app. A sondagem não confirmou o processo após 15 segundos e o XCTest perdeu o primeiro plano ao conferir o placar inicial. A [tentativa ARM](https://github.com/Lucas-715/Conversor/actions/runs/52874318162) falhou sem identificar a etapa no Xcode.

Vamos repetir a separação da decisão 014 no ARM e conferir a [chave de duração de quadros exigida pelo Compose](https://kotlinlang.org/docs/multiplatform/whats-new-compose-170.html) no pacote compilado. Se faltar o booleano ativo, testar uma declaração explícita só na cópia temporária e identificar a variante no relatório. Sucesso dessa variante não valida o gerador original.

## 016 — Declarar o Info.plist no projeto gerado pelo Portify 0.2.2

**Adotada em 30/12/2026.** No [experimento 015](https://github.com/Lucas-715/Conversor/actions/runs/52880944607/job/163709238183), a configuração original não produziu o booleano ativo em nenhuma das duas rodadas. A variante com a seção `info` do XcodeGen produziu o valor correto, manteve o processo ativo após 15 segundos e passou nos dois testes de interface.

O modelo e a referência agora declaram a chave diretamente no Info.plist. O teste só verifica o pacote e falha se faltar a chave. Removemos a segunda compilação corretiva para que o teste não esconda regressões. Projetos gerados com versões anteriores precisam ser regenerados em outra pasta ou atualizados manualmente.
