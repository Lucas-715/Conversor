# Trabalho neste repositório

- Consulte o README e [as decisões do projeto](docs/decisoes.md) antes de alterar o projeto.
- Use Lucas Almeida (`Lucas-715`) como autor dos commits deste projeto. Confira a identidade local do Git antes de criar commits e use o endereço privado do GitHub associado à conta.
- Registre decisões relevantes em `docs/decisoes.md` com número, data, estado, motivo e consequências. Separe propostas de decisões aceitas.
- Para cada atualização concluída, valide o que mudou, revise os arquivos incluídos, faça um commit descritivo em português e envie ao remoto `origin` na branch de trabalho. Confirme o envio e informe qualquer pendência. Preserve o histórico remoto e as mudanças alheias.
- Mantenha credenciais, chaves, configurações pessoais e projetos importados fora do Git. O versionamento não autoriza executar testes pagos ou enviar projetos de terceiros para a nuvem.

## Skills do Portify

Consulte [o guia de uso](docs/skills.md) ao escolher as skills da tarefa. A instalação local pode ser conferida com `./scripts/skills.ps1`. Diferencie na comunicação o que foi consultado, aplicado e validado. Não execute automaticamente serviços externos, hooks ou agentes adicionais por estarem disponíveis.

## Limites públicos do placar

<!-- BEGIN GENERATED threat-model boundaries: change the JSON, then run the fix command -->

| Boundary | What it separates | Paths |
| --- | --- | --- |
| [B1](docs/threat-model.md#trust-boundaries) | Do repositório ao executor | `.github/workflows/placar.yml` |
| [B2](docs/threat-model.md#trust-boundaries) | Do Xcode ao relatório público | `exemplos/testes/ios.sh`, `exemplos/testes/diagnostico.sh` |

<!-- END GENERATED threat-model boundaries -->
