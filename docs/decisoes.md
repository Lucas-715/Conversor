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

## 006 — Apresentar o conversor como OneCode by Portify

**Aceita em 30/12/2026.** Portify é a marca que assina o projeto. OneCode é o nome do conversor e faz referência ao código de origem que queremos reaproveitar em outras plataformas. Essa distinção permite que a Portify lance outras ferramentas no futuro.

Usamos **OneCode by Portify** na apresentação e **OneCode** no texto e na interface. A frase de apresentação é “Um código. Novos destinos.” O repositório continua em `Lucas-715/Conversor` para preservar os links existentes.
