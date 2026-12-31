# Portify

**Um código. Novos destinos.**

Protótipo em Kotlin para migrar um aplicativo Android de uma tela para Kotlin Multiplatform e Compose Multiplatform. O Portify analisa o código-fonte local, mantém a Activity no Android e cria uma ponte para o iOS. O primeiro exemplo é um placar de dois times.

**Resultado da versão 0.2.2.** O placar convertido passou nas duas rodadas de toques no simulador de iPhone. [Ver as sequências e os limites do teste](docs/validacao-0.2.2.md).

## Testar no Windows

Use o PowerShell na raiz do repositório com JDK 21. A primeira compilação baixa o Gradle e as dependências. Depois de instalado, o conversor funciona offline.

```powershell
.\gradlew.bat test installDist
.\build\install\portify\bin\portify.bat analisar exemplos/placar
New-Item -ItemType Directory -Force saida | Out-Null
.\build\install\portify\bin\portify.bat converter exemplos/placar saida/primeira
```

O diretório pai da saída deve existir. O Portify recusa destinos existentes e pastas dentro da entrada.

| Local | Conteúdo |
|---|---|
| [exemplos/placar](exemplos/placar) | Projeto Android de origem |
| [exemplos/gerado](exemplos/gerado) | Referência parcial para o teste remoto. A tela vem do original |
| `app/src/commonMain` | Tela e regra compartilhadas |
| `app/src/androidMain` | Manifesto e Activity do Android |
| `app/src/iosMain` | Ponte entre Compose e UIKit |
| `iosApp` | Entrada SwiftUI e especificação do projeto para XcodeGen |

Para repetir a experiência, altere `pontos + 1` para `pontos + 2` em uma cópia de [Regra.kt](exemplos/placar/app/src/main/java/dev/placar/Regra.kt) no projeto Android. Converta essa cópia para uma pasta nova e compare o arquivo gerado em `commonMain/kotlin`. Dois toques no time A devem valer quatro pontos.

## Diagnóstico e calculadora · v0.2.1

```powershell
.\build\install\portify\bin\portify.bat analisar amostras/calculadora --json
.\build\install\portify\bin\portify.bat converter amostras/calculadora saida/calculadora
```

O relatório lista os arquivos candidatos e os bloqueios detectados, com linha quando disponível. O comando retorna 1 se houver bloqueio. Erros de estrutura podem interromper a leitura antes da análise de chamadas. O status `candidato` indica que o projeto passou nas verificações locais. Confira a compilação e o comportamento separadamente.

A [calculadora](amostras/calculadora) é um segundo exemplo local, com quatro operações e tratamento de divisão por zero. Os testes JVM verificam a lógica e a geração. O fluxo remoto continua restrito ao placar.

Para gerar o pacote com bibliotecas e lançadores, execute `.\gradlew.bat distZip`. Extraia o ZIP de `build/distributions` e execute `bin/portify.bat` com Java 21.

## Limites atuais

O analisador usa a árvore sintática do Kotlin e lê o manifesto como XML. O perfil testado tem um módulo `app`, Gradle Kotlin DSL, fontes em `src/main/java` no mesmo pacote, manifesto simples como o exemplo e uma função Compose sem argumentos chamada por `setContent`. Chamadas como `android.widget.Toast` na tela compartilhada interrompem a geração.

A ferramenta não migra permissões, recursos, serviços, configurações personalizadas, módulos adicionais ou dependências arbitrárias. A análise sintática não resolve tipos ou símbolos externos. Pode deixar de detectar incompatibilidades ou bloquear um identificador local com nome de API Android. A Activity permanece no Android e a ponte iOS abre a tela diretamente. Revise qualquer inicialização adicional.

O Portify lê arquivos sem executar o Gradle da entrada. O código Kotlin copiado continua sendo código executável. Revise os fontes antes de compilar ou abrir projetos de terceiros. A pasta `exemplos` é exclusiva do placar. Guarde projetos externos fora do repositório.

## Validar os APKs no Windows

Use o JDK 21, Android SDK Platform 36, Build Tools 35.0.0 e Platform Tools. Aponte `ANDROID_HOME` para o SDK ou instale-o em `.tools/android` na raiz do projeto. Após compilar o Portify, execute:

```powershell
.\scripts\validar-android.ps1
```

O script cria uma pasta por execução em `saida/validacao-*`. Para cada caso, ele prepara uma cópia limpa, chama o conversor, compila os dois APKs de depuração, verifica a execução dos testes unitários e confere a assinatura com `apksigner`. São seis APKs no total.

| Caso | Entrada | Saída esperada |
|---|---|---|
| Placar 1 | Dois toques em A e um em B | 2 × 1 |
| Placar 2 | Mesmos toques, incremento alterado no Android | 4 × 2 |
| Calculadora | Quatro operações e entradas inválidas | Resultados e mensagens definidos em CalculadoraTest.kt |

Os testes Android exercitam a lógica em JVM. A instalação, os toques no emulador Android e a publicação são etapas separadas.

## Validação por plataforma

A geração local produz fontes editáveis. A compilação de aplicativos é uma etapa separada. O [fluxo do placar](.github/workflows/placar.yml) usa apenas o exemplo em máquinas padrão de repositório público. [Consultar as execuções](https://github.com/Lucas-715/Conversor/actions/workflows/placar.yml).

O GitHub prepara uma cópia provisória da referência em cada rodada. A tela compartilhada é a mesma do original, sem duplicação no Git. Na segunda rodada, o script reproduz a regra de dois pontos na cópia remota. Os testes locais conferem a saída do conversor contra a referência. Para abrir um projeto completo, use o comando de conversão local.

- Android usa SDK 36 e JDK 17 para compilar os dois projetos e testar a pontuação na JVM. O fluxo não interage com o emulador Android.
- iOS usa macOS no GitHub, Xcode, Gradle 8.14.3 e XcodeGen. Em `iosApp`, execute `xcodegen generate` para criar o projeto Xcode. O fluxo inclui testes de toques no simulador. Não há assinatura para distribuição ou confirmação em iPhone físico.

## Documentação

- [Estudo de viabilidade e roteiro do experimento](docs/superpowers/specs/2026-12-30-conversor-android-ios-design.md)
- [Decisões do projeto](docs/decisoes.md)
- [Plano do protótipo](docs/superpowers/plans/2026-12-30-portify.md)
- [Resultados da validação 0.2.1](docs/validacao-0.2.1.md)
- [Skills de desenvolvimento](docs/skills.md)
