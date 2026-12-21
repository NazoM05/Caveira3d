# Coordenação das IAs na Caveira 3D

O Thiago usa quatro IAs no projeto: **Muse, Claude, Grok e ChatGPT**. Não há
conexão direta entre elas — a coordenação é pelo **GitHub** (branches, PRs e este
documento), com o Thiago como mensageiro e aprovador final.

Quadro de tarefas vivo: [QUADRO-DE-TAREFAS.md](QUADRO-DE-TAREFAS.md).

## Papéis

| Quem | Papel |
| --- | --- |
| **Thiago** | Dono do projeto. Decide prioridades, repassa briefings entre as IAs, aprova permissões e **faz os merges**. Exceção (2026-12-21): o Thiago autorizou o **Claude** a mergear o que julgar necessário, inclusive PRs de outras IAs, sempre com CI verde. |
| **Muse** | Coordenador técnico. Divide o trabalho em tarefas delimitadas, prepara briefings, revisa os PRs das outras IAs, indica a ordem de merge e mantém este documento e o quadro atualizados. |
| **Claude, Grok, ChatGPT** | Executoras. Pegam uma tarefa delimitada por vez, trabalham na própria branch, abrem PR e devolvem o relatório no formato abaixo. |

## Regras de trabalho

1. **Uma tarefa = uma branch = um PR.** Nunca commit direto na `master`.
2. **Nome da branch:** `feat/<ia>-<slug-da-tarefa>` (ex.: `feat/grok-logo-wordmark`,
   `feat/claude-filtros-catalogo`). O prefixo `feat/` é obrigatório porque o CI
   (`.github/workflows/build.yml`) roda em push para `master` e `feat/**` — e em
   todo pull request.
3. **Ler o `AGENTS.md` inteiro antes de editar** e seguir as regras dele (CSS por
   página, ritual de registro, status com evidência). Em caso de conflito entre
   este documento e o `AGENTS.md`, vale o `AGENTS.md` para o código e este
   documento para a coordenação.
4. **Atualizar o registro no mesmo PR:** entrada no `AGENTS.md` (seção 3) e linha
   no [quadro de tarefas](QUADRO-DE-TAREFAS.md), sem deixar para depois.
5. **Testes obrigatórios:** rodar os testes pertinentes (e a suíte completa quando
   viável) e registrar o resultado real no PR. Sem validação, o status é
   🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE, nunca 🟢.
6. **Sem segredos** no código, nos testes, nos briefings ou nos PRs: nada de
   tokens, senhas ou dados pessoais reais. Usar variáveis de ambiente e dados
   fictícios.
7. **Não tocar na branch/PR de outra IA** sem combinar antes. Se a sua tarefa
   sobrepõe arquivos de um PR aberto, avise no relatório e empilhe (ver abaixo).
8. **Escopo fechado:** se aparecer trabalho fora do briefing, registre como
   sugestão no relatório/quadro em vez de fazer junto.

## Fluxo

```
briefing (Muse) → Thiago repassa → branch feat/<ia>-<slug> → PR
→ revisão do Muse → ajustes da executora → aprovação do Thiago
→ merge pelo Thiago, na ordem indicada → atualizar o quadro
```

### PRs empilhados e conflitos

Quando duas tarefas mexem nos mesmos arquivos, a segunda branch nasce **a partir
da branch da primeira** (não da `master`), e o PR dela tem como base a branch da
primeira. A ordem de merge é a ordem da pilha, e cada PR diz no corpo sobre qual
ele está empilhado. Quem chega depois adapta o próprio trabalho ao que já está
em PR aberto — nunca desfaz nem reescreve o trabalho da outra IA.

**Caso real (2026-12-21):** o Grok abriu o **PR #7**
(`feat/logo-wordmark-espacamento`, logo/wordmark menor na barra) enquanto o Muse
preparava a quebra do CSS por página, que movia justamente as regras de logo que
estavam no `<style>` de `fragments/css.html`. Em vez de competir, o Muse
empilhou a branch dele sobre a do Grok: o **PR #8** (`feat/css-por-pagina`) tem
base na branch do Grok e já incorpora os valores de logo dele (22px/160px,
26px/180px em telas ≥768px, imagens `?v=3`) no arquivo CSS novo correto
(`ajustes-globais.css`). Ordem de merge combinada: **#7 primeiro, depois o #8**
(trocando a base do #8 para `master` após o merge do #7). Nenhum dos dois PRs
precisou ser refeito e nenhum trabalho foi descartado.

Se houver conflito real de conteúdo (mesma regra, valores diferentes), preserva-se
a intenção mais recente de quem é dono daquela área, e a decisão fica registrada
no corpo do PR e no quadro.

## Template de briefing (copiar e colar para a IA executora)

```markdown
# Tarefa: <título curto>

## Objetivo
<o que deve existir ao final, em 2-4 linhas>

## Contexto
<por que agora, o que já foi feito, PRs/branches relacionados e ordem de merge>

## Antes de começar
- Leia o AGENTS.md inteiro e o docs/COORDENACAO-IAS.md.
- Branch: feat/<ia>-<slug>, a partir de <master | branch X (empilhado)>.
- Não faça merge de nada. Não toque em branches/PRs de outras IAs.

## Arquivos prováveis
- <caminho> — <o que mexer>
- <caminho> — <o que mexer>

## Regras
- <regras específicas da tarefa, além das do AGENTS.md>

## Critérios de aceite
- [ ] <critério verificável>
- [ ] <critério verificável>
- [ ] AGENTS.md e docs/QUADRO-DE-TAREFAS.md atualizados no mesmo PR
- [ ] Testes pertinentes passando (registrar quais e o resultado)

## O que NÃO fazer
- <fora de escopo, arquivos que não devem mudar, decisões já tomadas>

## Relatório de retorno
Use o template de relatório do docs/COORDENACAO-IAS.md.
```

## Template de relatório de retorno (IA executora → Thiago/Muse)

```markdown
# Relatório: <título da tarefa>

- Branch: feat/<ia>-<slug> · PR: #<número> (base: <branch>)
- Status: 🟢 concluído e validado | 🟡 implementado, validação pendente | 🔴 bloqueado

## O que foi feito
- <mudança> (<arquivos>)

## Testes
- <comando>: <resultado real>
- CI do PR: <verde/vermelho/não rodou + por quê>

## Decisões tomadas
- <escolha feita sem perguntar e o motivo>

## Pendências e riscos
- <o que falta, o que pode conflitar com outros PRs, ordem de merge sugerida>

## Sugestões fora do escopo (não implementadas)
- <ideia para o quadro>
```

## Checklist de revisão de PR (Muse)

- [ ] Escopo igual ao briefing, sem mudança não relacionada no diff
- [ ] Branch no padrão `feat/<ia>-<slug>` e base correta (master ou pilha combinada)
- [ ] `AGENTS.md` e quadro de tarefas atualizados no mesmo PR, status honesto
- [ ] Testes pertinentes rodados com resultado registrado; CI verde ou bloqueio explicado
- [ ] Sem segredos, dados pessoais reais ou arquivos temporários no diff
- [ ] Conflitos com outras branches/PRs abertos mapeados; ordem de merge indicada no PR
- [ ] CSS no arquivo certo (base/comum/página/ajustes), sem `<style>` nem `style=` novo
- [ ] Nada mergeado pela IA; merge é do Thiago, na ordem indicada
