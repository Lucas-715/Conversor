# Conversor de aplicativos para o ecossistema Apple

Estudo de viabilidade • 30 de dezembro de 2026

**Objetivo inicial.** Partir de um projeto Android, trabalhar no Windows e demonstrar a mesma função no simulador de iPhone. O primeiro experimento usa apenas um exemplo nosso, sem dados pessoais e sem gastos. Ainda não há aplicativo convertido.

## O que queremos descobrir

Quanto do trabalho de migrar um aplicativo conseguimos transformar em regras repetíveis? A demonstração precisa mudar de resultado quando o código de entrada muda. Uma tela de iPhone desenhada à mão para imitar a original não responderia à pergunta.

O [NoMac](https://github.com/lucaslessapacheco/NoMac#status) serve como referência de experiência para quem usa Windows. O autor descreve uma simulação própria e cita Swift, Flutter, Expo e React Native. Ele também explica os limites de instalação e publicação. Não há suporte documentado à importação de um app Android nativo em Kotlin e Compose. Não precisamos integrar ou modificar o NoMac no primeiro teste.

## Qual entrada aceitar

| Entrada | O que podemos entregar | Decisão para o primeiro teste |
|---|---|---|
| Projeto Android com código-fonte | Inspecionar telas e regras, gerar arquivos editáveis e comparar comportamentos | Começar aqui |
| APK ou EXE autorizado | Em uma fase futura, identificar formato e metadados disponíveis sem abrir o aplicativo | Fora do conversor inicial |
| Projeto Windows com código-fonte | Escolher a rota conforme a tecnologia e o destino. Por exemplo, [Electron para macOS](https://www.electronjs.org/docs/latest/tutorial/tutorial-packaging) | Avaliar depois do Android |
| Aplicativo Windows para iPhone | Reavaliar teclado, mouse, janelas e acesso ao sistema de arquivos para uso por toque | Tratar como outra migração |

O [analisador de APK do Android](https://developer.android.com/studio/debug/apk-analyzer) mostra que o pacote contém, entre outros itens, código compilado DEX, recursos e manifesto. Isso pode ajudar em um diagnóstico. O pacote não garante acesso ao projeto editável, aos testes ou às configurações originais. Mesmo um executável legítimo pode depender de funções que não existem no iOS.

## Alternativas de produto

| Caminho | Ponto forte | Limite |
|---|---|---|
| Android em Kotlin e Jetpack Compose → Kotlin Multiplatform e Compose Multiplatform | Reaproveitar regras e partes da tela de um app antes exclusivo de Android | Bibliotecas exclusivas, Java, telas XML e integrações nativas exigem tratamento próprio |
| Android em Kotlin → Swift e SwiftUI | Entregar código de tela no padrão da Apple | Exige traduzir a lógica, o estado e a interface e manter duas versões |
| Projeto [Expo/React Native](https://docs.expo.dev/faq/) → iOS | Conseguir uma prévia mais cedo para projetos compatíveis | A base já é multiplataforma. O experimento mede adaptação de um projeto portátil |

A [migração documentada pela JetBrains](https://kotlinlang.org/docs/multiplatform/migrate-from-android.html) mostra um exemplo real. Ela demonstra a viabilidade de compartilhar código. A parte que ainda temos de provar é a automação.

## Experimento escolhido • Placar de dois times

Vamos criar um exemplo exclusivamente Android com uma tela em Jetpack Compose. Cada time tem um botão de pontuação e há uma ação para zerar o placar. A primeira versão mantém o estado em memória e dispensa login, rede, banco de dados e permissões.

**O ponto de partida é importante.** O original terá apenas um módulo Android. A tela será uma função Compose separada da Activity, e a regra de pontuação ficará em Kotlin puro. Não haverá módulo compartilhado nem projeto iOS escondido na entrada. Esse formato favorece a migração e limita o que poderemos afirmar sobre outros apps.

### Da pasta de entrada ao projeto gerado

| Etapa | O que a ferramenta faz | O que demonstra |
|---|---|---|
| Identificar | Lê manifesto, declaração do módulo Android e arquivos Kotlin. Confere se existe uma tela Compose compatível. | Reconhece o tipo de projeto e justifica a decisão. |
| Classificar | Identifica a entrada Android, a tela e a regra. Aceita apenas o subconjunto de dependências que conhecemos. | Explica quais arquivos podem ser compartilhados e quais pertencem ao Android. |
| Gerar | Usa um modelo mínimo de Kotlin Multiplatform. Coloca a tela e a regra compatíveis em `commonMain`, mantém a entrada Android em `androidMain` e cria a ponte para iOS em `iosMain`, com um projeto Xcode para hospedar a tela. | Gera uma cópia editável com dois destinos. A saída continua em Kotlin compartilhado, com uma ponte nativa para iOS. |
| Verificar | Executa o mesmo roteiro no Android original e na saída gerada. Registra o resultado de cada ação, o ambiente e uma captura final. | Compara comportamento, sem exigir imagens idênticas entre sistemas. |

O modelo pode conter os arquivos de configuração e a inicialização das plataformas. **Não pode conter nomes de times, botões do placar ou regras de pontuação.** Esses elementos têm de vir do projeto de entrada. Não precisamos treinar uma IA para fazer esse primeiro teste.

### Como saber se funcionou

| Ação | Exemplo original | Nova conversão após mudar o incremento de 1 para 2 |
|---|---|---|
| Abrir | 0 × 0 | 0 × 0 |
| Tocar duas vezes no time A | 2 × 0 | 4 × 0 |
| Tocar uma vez no time B | 2 × 1 | 4 × 2 |
| Zerar | 0 × 0 | 0 × 0 |

Em cada rodada, testar o Android de origem, o Android gerado e o simulador iOS. Alterar somente a regra no código Android original entre as rodadas. Gerar uma nova saída sem mexer no conversor nem editar o resultado. Comparar também os arquivos de entrada antes e depois da execução para verificar que a ferramenta preservou o original.

**Caso de erro.** Em uma cópia, acrescentar uma chamada Android exclusiva, como `android.widget.Toast`, à tela compartilhável. O conversor deve indicar o arquivo e a chamada incompatível e evitar declarar sucesso. O objetivo é não perder funcionalidades silenciosamente.

**Resultado que vale comemorar.** As duas rodadas passam nos três destinos, a importação recusa o caso incompatível com uma explicação útil e nenhuma etapa exige correções manuais na saída. Isso demonstra uma conversão para uma família pequena de projetos. O próximo teste deve ser um segundo app, com outra estrutura e outra função.

## Ferramentas para uma equipe de duas pessoas

| Ferramenta | Uso | Quando |
|---|---|---|
| Git, JDK e Gradle Wrapper de origem confiável | Versionar o exemplo e executar testes reproduzíveis | Primeiro protótipo |
| [Android Studio e Android SDK](https://developer.android.com/build) | Construir o original e conferir o comportamento no Android | Primeiro protótipo |
| Kotlin/JVM em linha de comando | Ler o projeto e gerar os arquivos com regras pequenas e verificáveis | Primeiro protótipo |
| [Kotlin Multiplatform e Compose Multiplatform](https://kotlinlang.org/docs/multiplatform/quickstart.html) | Compartilhar a regra e os componentes visuais compatíveis | Geração |
| [Testes de Compose](https://kotlinlang.org/docs/multiplatform/compose-test.html) e [XCTest](https://kotlinlang.org/docs/multiplatform/compose-ios-accessibility.html) | Testar a função e tocar nos controles da tela em cada sistema | Validação |
| GitHub Actions, macOS e Xcode | Compilar a saída e rodar o app no simulador oficial | Somente após verificar custo e conteúdo |

Nesta máquina encontrei Git e JDK 21. Não encontrei o Android Studio nem o SDK nos caminhos padrão verificados. A combinação exata de versões de Kotlin, Gradle, Android e Xcode precisa ser validada com um projeto mínimo. Nenhuma instalação é necessária para revisar este estudo.

**Ordem sugerida.** Primeiro confirmar que uma tela mínima de exemplo compila no simulador dentro do limite gratuito. Depois construir o placar só para Android, automatizar a migração e comparar os resultados. Assim descobrimos cedo se a infraestrutura de teste atende ao projeto.

## Como testar sem comprar um Mac ou iPhone

1. **No Windows**, selecionar a pasta do exemplo e gerar a saída localmente. A análise deve funcionar sem internet. Para testar o Android, usar o emulador do Android Studio ou uma máquina Linux do GitHub com aceleração para o emulador.
2. **Na nuvem**, usar somente o exemplo revisado e a configuração mínima de testes. O [GitHub Actions oferece máquinas macOS](https://docs.github.com/en/actions/reference/runners/github-hosted-runners) com [Xcode e simuladores de iPhone](https://github.com/actions/runner-images/blob/main/images/macos/macos-26-arm64-Readme.md). Escolher um simulador disponível e registrar versões do sistema e do Xcode.
3. **De volta ao Windows**, conferir os resultados de cada ação e [baixar as capturas](https://docs.github.com/en/actions/how-tos/manage-workflow-runs/download-workflow-artifacts) se houver cota disponível. A execução automática devolve evidências. Ela não oferece controle ao vivo do aparelho.
4. **Mais tarde**, testar em [um dispositivo físico](https://developer.apple.com/documentation/xcode/running-your-app-on-simulated-or-physical-devices) antes de alegar funcionamento no iPhone. Distribuição, assinatura e TestFlight ficam para outro momento.

**Limite financeiro.** Segundo a [regra de cobrança do GitHub](https://docs.github.com/en/billing/concepts/product-billing/github-actions), os executores padrão têm uso de computação gratuito em repositórios públicos. Nada será tornado público por padrão. Em repositório privado, usar apenas a franquia incluída, conferir também armazenamento e garantir que o excedente esteja [bloqueado](https://docs.github.com/en/billing/how-tos/set-up-budgets). Sem confirmação de custo zero, parar antes da execução remota. Não usar máquinas maiores. Não precisamos adquirir uma assinatura Apple para testar no simulador.

## Cuidados na importação

- Tratar arquivos como dados. O [Gradle explica que scripts de compilação podem executar código com as permissões do usuário](https://docs.gradle.org/current/userguide/securing_build_tool.html). Ler o projeto não deve executar seu Gradle, instalar pacotes ou chamar scripts.
- Ignorar links para fora da pasta, credenciais, arquivos de assinatura e configurações locais. Gerar somente em uma pasta nova. Se a saída já existir, preservar seu conteúdo.
- Para o teste remoto, preparar uma lista explícita de arquivos do exemplo. Revisar código e dependências antes da compilação. Nunca sincronizar automaticamente a pasta de trabalho, o conversor ou projetos de terceiros.
- Distinguir no relatório o que foi gerado, compilado, testado no simulador e testado em aparelho físico. Um resultado desconhecido permanece pendente.

Esses cuidados são requisitos propostos para o protótipo. Ainda não existe implementação para auditar.
