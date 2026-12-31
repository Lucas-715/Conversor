# Skills de desenvolvimento do Portify

As skills ajudam no desenvolvimento. O aplicativo distribuído funciona sem elas. A instalação local reúne 25 módulos de nove repositórios. O [catálogo](skills-lock.json) fixa as revisões pelo identificador completo de cada commit.

| Quando usar | Origem e módulos |
|---|---|
| Esclarecer decisões de produto em aberto | [Grill Me e Grilling](https://github.com/mattpocock/skills) |
| Planejar mudanças, testar, investigar erros e verificar resultados | [Superpowers](https://github.com/obra/superpowers), com 15 módulos. Para o problema do iOS, começar por `systematic-debugging` e concluir com `verification-before-completion`. |
| Revisar escopo e evitar dependências desnecessárias | [Ponytail](https://github.com/DietrichGebert/ponytail) |
| Revisar riscos no código e dependências | [Security Audit da Cloudflare](https://github.com/cloudflare/security-audit-skill). Revisar previamente o que sai da máquina em consultas externas. |
| Registrar decisões e mapear riscos da importação, geração e compilação | [ADR Setup e Threat Model da Codeminer42](https://github.com/Codeminer42/skills). Manter o [registro existente](decisoes.md). |
| Pedir pareceres independentes quando houver autorização para delegar | [Council de Matt Akins](https://github.com/mattakins/Council) |
| Coordenar tarefas delegadas quando houver escopo e autorização | [Alethe Orchestrate](https://github.com/Kc1t/alethe-orchestrate-skill) |
| Desenhar e revisar a interface | [Impeccable](https://github.com/pbakaus/impeccable) e [Hallmark](https://github.com/Nutlope/hallmark) |

## Conferir ou restaurar no Windows

Na raiz do projeto, execute `.\scripts\skills.ps1` para conferir a presença dos arquivos e os nomes declarados. Para restaurar módulos ausentes, revise o catálogo e execute `.\scripts\skills.ps1 -Install` com Python e o instalador oficial do Codex disponíveis. O instalador baixa as revisões fixadas em `.agents/skills` e preserva as pastas existentes. O Codex pode descobrir os módulos a partir do turno seguinte.

A verificação local confere os metadados. Ela não compara uma pasta preexistente com o GitHub. Na instalação inicial, os arquivos foram comparados byte a byte com os pacotes das revisões selecionadas. Ao atualizar, revise a nova origem e as instruções antes de substituir uma versão local.

A presença de uma skill não significa que a tarefa associada foi executada. Por exemplo, um relatório de auditoria deve informar quais arquivos foram analisados, quais verificações ocorreram e o que ficou pendente.
