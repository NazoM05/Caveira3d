# AGENTS.md — Instruções para IAs (e pessoas) que trabalham neste projeto

Projeto: loja Spring Boot + Thymeleaf (Caveira 3D).
Leia este arquivo **antes de qualquer alteração visual**.

Trabalho dividido entre IAs (Muse, Claude, Grok, ChatGPT): papéis, fluxo, templates de
briefing/relatório e ordem de merge em `docs/COORDENACAO-IAS.md`; tarefas e responsáveis em
`docs/QUADRO-DE-TAREFAS.md`. Uma tarefa = uma branch `feat/<ia>-<slug>` = um PR; merge é do Thiago.

Mudança visual segue também o `docs/UX-UI-PREMIUM.md` (modelo premium pedido pelo Thiago):
princípios, tokens e componentes atuais, regras de implementação, checklist de revisão UX/UI
para colar no PR e processo de uma tela por PR com prints antes/depois.

## Regra principal: CSS quebrado por página (desde 2026-12-21)

O CSS **não** é mais centralizado num arquivo só. Cada página carrega, nesta ordem
(a mesma cascata do antigo `site.css`, para não mudar o visual):

1. `static/css/base.css` — compartilhado por todas as páginas: variáveis (`:root`),
   fontes, barra do topo, sidebar/menu, carrinho lateral, componentes de fragmentos
   (cards de produto, filtros, paginação) e rodapé.
2. Arquivo **comum do grupo**, quando houver: `static/css/admin/comum.css` (todas as
   telas admin) ou `static/css/paginas/conta.css` (área do usuário: login, conta,
   cartões salvos, endereços — também usado por checkout, carteira e meus pedidos).
3. Arquivo **da página**: `static/css/paginas/<pagina>.css` (home, detalhes,
   checkout, institucional, orcamento, perfil, meus-pedidos, favoritos, carteira,
   erros, nota-simulada, sessao-matilha) ou `static/css/admin/<tela>.css`
   (dashboard, configuracoes, pedidos, separacao, usuarios, produtos, comercial,
   filamentos).
4. `static/css/ajustes-globais.css` — o que precisa vencer as regras de página:
   responsividade, utilitários, celular, tema noturno (blocos **gerados** entre
   `MODO NOTURNO GERADO ... BEGIN/END`: não edite à mão), gaveta Preferências,
   acessibilidade e motion.
5. Os `<style th:utext>` de `fragments/css.html` (cores do painel), por último.

Quem monta isso é o fragmento `templates/fragments/css.html`. Toda página chama,
dentro do `<head>`, informando o arquivo dela e o comum do grupo (ou `null`):

```html
<th:block th:replace="~{fragments/css :: css('paginas/home', null)}"></th:block>
<th:block th:replace="~{fragments/css :: css('admin/dashboard', 'admin/comum')}"></th:block>
```

Esse fragmento já inclui: fontes do Google (Anton + Montserrat), os `.css` acima
e as cores escolhidas em Admin > Configurações. Não adicione mais nada de CSS no `<head>`.

## Onde colocar um estilo novo

- Só aparece numa página → arquivo daquela página (`paginas/<pagina>.css` ou
  `admin/<tela>.css`). Página nova ganha arquivo novo e a chamada acima no `<head>`.
- Aparece em várias páginas do mesmo grupo → arquivo comum do grupo
  (`admin/comum.css` ou `paginas/conta.css`).
- É componente de fragmento ou aparece no site todo (barra, sidebar, rodapé,
  cards, botões) → `base.css`.
- Precisa sobrescrever regra de página em qualquer tela (responsivo, tema
  noturno, acessibilidade, motion) → `ajustes-globais.css`, no fim da seção certa.
- Na dúvida entre página e base: se o seletor só casa com classes daquela página,
  é da página. Não duplique a mesma regra em dois arquivos de página; promova
  para o comum/base.

## É proibido

- Criar `.css` fora de `static/css/`, `static/css/paginas/` e `static/css/admin/`,
  ou voltar com um arquivo único tipo `site.css`.
- Colocar blocos `<style>` em templates ou fragmentos.
- Usar atributo `style="..."` no HTML ou em HTML montado por JavaScript
  (template strings, `innerHTML`). Crie uma classe no `.css` certo.
- Adicionar `<link rel="stylesheet">` direto nas páginas (só pelo fragmento).
- Usar `@import` dentro de qualquer `.css`.

## Como adicionar ou alterar estilos

1. Abra o `.css` da página/componente (índice de arquivos acima; cada arquivo tem
   um cabeçalho dizendo o que mora nele) e localize a seção certa.
2. Use prefixo da tela nas classes específicas (`sep-`, `adm-`, `detalhes-`,
   `checkout-`, `config-`, ...) para não colidir com outras páginas.
3. Reaproveite as variáveis já existentes (`--primary-color`, `--primary-contrast`,
   `--ink`, `--muted`, `--font-body` ...). Não crie cores fixas para algo que o
   cliente pode personalizar no painel.
4. Depois de alterar qualquer `.css`, **aumente o número de versão** `v=` em
   `fragments/css.html` (um só, vale para todos os arquivos) para os navegadores
   não usarem a versão antiga em cache.

## Únicas exceções permitidas (dinâmicas, geradas pelo servidor ou pelo usuário)

- `fragments/css.html`: os `<style th:utext>` com as cores do tema
  (`site.cssTema`), as cores personalizadas (`personalizacaoCss`) e as campanhas
  (`campanhasCss`). Eles ficam depois de todos os `.css` de propósito, para as
  escolhas do painel sobrescreverem o padrão.
- `th:style` que só define valor vindo do banco (ex.: `--cor-produto`, `--cor`,
  cor de amostra do produto). Toda a regra visual continua no `.css`; o
  atributo apenas entrega a variável.
- JavaScript que muda estado em tempo de execução (`el.style.display`,
  animação de opacidade, escala da prévia) e a prévia ao vivo de cores em
  Admin > Configurações, que injeta o CSS digitado dentro do iframe de prévia.

Se precisar de qualquer outra exceção, prefira sempre uma classe no `.css` certo.

## Checklist antes de terminar uma tarefa

- [ ] Nenhum `<style>` novo em `templates/` (fora dos `th:utext` de `fragments/css.html`).
- [ ] Nenhum `style="` novo em `templates/` ou em scripts.
- [ ] Nenhum `.css` novo fora de `static/css/{,paginas/,admin/}`.
- [ ] Toda página nova chama `~{fragments/css :: css('paginas/<pagina>', <comum ou null>)}` no `<head>`.
- [ ] Versão `v=` aumentada em `fragments/css.html`, se algum CSS mudou.
- [ ] `CssPorPaginaTests` passando.

Comandos de conferência rápidos:

```bash
rg -n '<style' src/main/resources/templates | grep -v fragments/css.html
rg -n '(^|[\s<`])style="' src/main/resources/templates src/main/resources/static --glob '!*.svg' --glob '!*.css'
find src/main/resources/static -name '*.css' ! -path '*/css/*'
```

Os três devem voltar vazios.

Há também um teste automático que quebra o build se a regra for violada:
`src/test/java/caveira/estilo/CssPorPaginaTests.java`
(rode com `./mvnw test -Dtest=CssPorPaginaTests`). Não desative nem afrouxe esse teste.


## Entrega

- O código vai para o GitHub (`NazoM05/Caveira3D`): uma branch por mudança e PR para a `master`.
- O CI (`.github/workflows/build.yml`) compila, roda `./mvnw test` e sobe a aplicação com PostgreSQL e com H2.
  Em push na `master` ou numa branch `feat/**`, o resumo (erros, testes que falharam e logs) vai para a branch
  `ci-resultados`, para quem não tem acesso à aba Actions.

---

# Plano de desenvolvimento e controle de conclusão

## Origem do projeto

A loja online da **Caveira 3D** (Gravataí/RS: impressoras 3D novas e seminovas, filamentos, peças impressas e
manutenção) foi criada em 2026-12-20 a partir do DogSpringing (`NazoM05/DogSpringing`, commit `a1bed8a`), que por
sua vez veio do ELS (`NazoM05/ELS`). Tudo o que eles faziam veio junto: vitrine, coleções e campanhas, Outlet,
favoritos, carrinho na conta, checkout com Pix/cartão/boleto pelo Asaas, cartões e endereços salvos, carteira com
cashback, cupons, frete pelo Melhor Envio, pedidos, separação, trocas e devoluções, avaliações, avise-me, NF-e,
e-mails, painel administrativo, personalização, acessibilidade, páginas de erro e os recursos de impressão 3D.

## 1. Regras obrigatórias de execução (anti-retrabalho)

1. **Consultar antes de implementar:** ler este `AGENTS.md`, verificar o código, os testes,
   a documentação relacionada e o estado atual da tarefa. Não presumir que uma funcionalidade
   está ausente ou pronta apenas pelo nome de uma classe ou tela.
2. **Uma etapa por vez:** trabalhar na menor etapa coerente do plano. Não reimplementar
   algo que já esteja marcado como concluído e tenha evidências válidas.
3. **Atualizar este arquivo no mesmo trabalho:** ao terminar uma etapa, alterar seu status,
   registrar data, resumo objetivo, arquivos/módulos afetados e comandos/testes executados.
   Não deixar a atualização do plano para uma tarefa futura.
4. **Não marcar como concluído só porque o código foi escrito.** Conclusão exige:
   implementação revisada, testes pertinentes executados com sucesso, regressões verificadas
   e documentação/configuração atualizada quando aplicável.
5. **Se não for possível validar:** usar `🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE`, nunca
   marcar como concluído. Registrar exatamente o bloqueio (ex.: JDK ausente, serviço externo
   indisponível, credenciais de homologação ausentes).
6. **Se já estiver pronto:** não repetir a implementação. Conferir evidências; se válidas,
   manter concluído. Se estiver desatualizado ou quebrado, abrir uma tarefa de correção
   específica, sem apagar o histórico.
7. **Mudança de escopo:** novas solicitações devem ser adicionadas como itens novos, com
   justificativa e fase, antes de começar. Não apagar itens concluídos para acomodar escopo novo.
8. **Dependências e segurança:** nunca inserir tokens, senhas, dados pessoais reais ou segredos
   no código, nos testes, neste arquivo ou no ZIP. Usar variáveis de ambiente e dados fictícios.
9. **Persistência do progresso:** preservar este arquivo em todos os ZIPs e branches. Todo agente
   deve atualizar o mesmo checklist; não criar um segundo plano concorrente.
10. **Entrega:** pelo GitHub (branch + PR para a `master`). ZIP só se o responsável pedir.

### Legenda única de status

- `⬜ NÃO INICIADO` — ainda não implementado.
- `🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE` — código existe, mas falta teste, revisão ou validação externa.
- `🟢 CONCLUÍDO E VALIDADO` — critérios de aceite atendidos e evidências registradas.
- `🔴 BLOQUEADO` — depende de decisão, credencial, serviço ou trabalho externo; explicar o motivo.
- `♻️ REABERTO` — item anteriormente concluído que falhou em regressão ou foi invalidado por mudança.

**Regra de marcação:** só trocar para `🟢 CONCLUÍDO E VALIDADO` depois de executar e registrar
os testes. Ao reabrir uma etapa, preservar o motivo e atualizar a evidência.

### Legenda única de status

- `⬜ NÃO INICIADO` · `🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE` · `🟢 CONCLUÍDO E VALIDADO` · `🔴 BLOQUEADO` · `♻️ REABERTO`

## 2. O que é próprio da Caveira 3D

- Pacote Java `caveira`, aplicação `Caveira3DApplication`, artefato `Caveira3D`.
- Marca: caveira de cristal azul com boné "3D" (recortada da foto do letreiro da loja) em `static/brand/logo-caveira*.png`,
  favicon, `og-image.png` e nas páginas de erro (`static/img/mascote-*.png`). Paleta Versão G desde
  2026-12-21 (decisão do Thiago): branco + azul vivo `#2B5CFF` + acento ciano `#22B8F0` em degradê
  (`css/base.css` `:root` e `Aparencia.COR_PADRAO`; ver `docs/UX-UI-PREMIUM.md`).
  favicon, `og-image.png` e nas páginas de erro (`static/img/mascote-*.png`). Paleta azul-marinho + azul elétrico
  (`css/base.css` `:root` e `Aparencia.COR_PADRAO`).
- Contato padrão (Configurações › Textos): WhatsApp (51) 99913-3678 (apenas mensagens), Instagram @caveiraa3d, endereço Rua Botafogo, 761 -
  Loja 12, Vila Branca, Gravataí/RS, das 10h às 19h (grafia "Botafogo", tudo junto, confirmada pelo Thiago em 2026-12-21). Sem e-mail cadastrado: os links de contato das páginas institucionais caem no WhatsApp.
- Categorias (`model/Categoria`): IMPRESSORA e FILAMENTO (revenda) + ESTATUA, BUSTO e MINIATURA (peças impressas). `Categoria.isImpressa()` decide quem tem escolha de material, ficha de impressão e baixa de
  filamento; impressoras e filamentos não têm.
- Catálogo inicial (`data.sql`): 6 impressoras (4 novas, 2 seminovas), 8 carretéis de filamento (PLA, PETG, PLA Silk) e
  8 personagens originais de exemplo (3 estátuas, 3 bustos, 2 miniaturas de RPG), cada um em Cinza, Branco e Dourado (Silk).
  **Preços e produtos de exemplo**: a loja troca pelos reais no painel. As imagens são ilustrações geradas por script; trocar por fotos.
- Coleções fixas: Impressoras 3D (`/colecao/impressoras`), Feirão de Filamentos (`/colecao/filamentos`) e Peças 3D
  (`/colecao/pecas-3d`); a home e o Outlet mostram tudo.
- **Orçamento** (`/orcamento`, `OrcamentoController`, `Orcamento`): o cliente envia a ideia e/ou um arquivo 3D (STL, OBJ,
  3MF, STEP ou ZIP, até 10 MB, guardado no banco como bytea); o admin vê em `/admin/orcamentos`, baixa o arquivo (sempre como
  download) e marca como respondido. Limite de 5 envios por hora por IP e campo invisível contra robôs. Link no menu, no
  rodapé e atalho no painel. Teste: `OrcamentoTests`.
- **Marca** (`Produto.marca`): no cadastro e na edição o admin marca uma das marcas já usadas (`ProdutoRepository.marcas`,
  chips `campos-produto :: marca`) ou digita uma nova no campo "marcaNova", que vale mais; a grafia da existente é
  mantida ("fusionx" → "FusionX", `ProdutoService.normalizarMarca`). As marcas mudam com a categoria: cada chip tem
  `data-categorias` (`ProdutoService.categoriasPorMarca`) e um script no fragmento esconde as de outra categoria. No menu da
  loja há "Impressoras" por marca e "Filamentos" por material e marca. Teste: `MarcaProdutoTests`.
- **Marca** (`Produto.marca`, cadastro do produto): filamentos FusionX, Elegoo e Bambu Lab; impressoras Creality e Bambu Lab.
  O menu lateral "Filamentos" lista material (coluna `tipo`) → marcas à venda (`AparenciaAdvice.filamentosMenu`) e abre a
  vitrine com `categoria=FILAMENTO` e a busca "PLA FusionX"; por isso o nome do filamento segue
  "Filamento <material> <marca> ...". Ideia tirada da Caverna 3D.
- **Venha nos visitar** (home, `berzerk.html` seção `.visita`): vídeo vertical do ambiente (`img/ambiente-loja.mp4` + poster,
  de @whelixd, provisório) numa coluna estreita na extrema esquerda (`object-fit: cover`) e o texto no resto da largura,
  lado a lado também no celular; o vídeo fica por cima da foto da fachada (`img/fachada-caveira.*`, que fica de fallback), endereço e
  horário vindos de Configurações › Textos (`geral.rodapeEndereco`, o horário depois de " · "), botão "Como chegar"
  (Google Maps) e WhatsApp. Só na 1ª página da home sem filtros.
- Código do pedido começa com `CV-`; referências no Asaas com `CAV3D-`.
- Tamanhos: "Único", P, M e G (escala da impressão). Gênero não aparece (coluna fica UNISSEX).

### Recursos de impressão 3D (2026-12-17)

- **Material** (`model/Material`: PLA, PETG + R$ 8,00, PLA Silk + R$ 5,00). `Produto.materiais` guarda os oferecidos;
  o primeiro (ordem do enum) é o padrão e já está no preço (`Produto.acrescimoDo` soma só a diferença). O carrinho
  manda `id:tamanho:quantidade:material` (o 4º campo é opcional); `PedidoService.conferir` recusa material não
  oferecido; `ItemPedido.material` guarda o escolhido.
- **Recomendações de materiais**: `Material.descricao` orienta usos típicos de PLA, PETG e PLA Silk; a página de detalhes atualiza a recomendação conforme o material selecionado, sem alterar preço ou carrinho. A página Sobre lista marcas por categoria a partir dos produtos ativos cadastrados.
- **Ficha técnica** no produto (peso, tempo de impressão, altura de camada, preenchimento, medidas): cadastro em
  `campos-produto :: impressao3d`, exibição em `detalhes.html` (`.detalhes-ficha`).
- **Etapas de produção**: `StatusPedido.IMPRIMINDO` e `ACABAMENTO` entre PAGO e EM_SEPARACAO, com colunas no quadro
  de separação.
- **Estoque de filamentos** (`/admin/filamentos`, `Filamento`, `FilamentoService`): carretéis por material + cor,
  entrada/uso manual e baixa automática (peso x quantidade) quando o pedido entra em "Imprimindo", uma vez por
  pedido (`Pedido.filamentoBaixado`). Atalho no painel com o número de carretéis acabando.
- Banco: colunas novas criadas pelo Hibernate; `db/migration/V17__impressao_3d.sql` para o perfil prod; `data.sql`
  carrega materiais, ficha técnica e carretéis iniciais uma vez (marcador `impressao3d-v1`).

### Pendências conhecidas

- [ ] Easter egg "Sessão da Matilha" (busca "aproveitando o assunto") ainda é o do buldogue do ELS/DogPrinting.
- [ ] Fotos reais das impressoras, filamentos e peças (hoje são ilustrações).
- [ ] Preços, estoque e marcas reais do catálogo; CNPJ e e-mail de contato da loja.
- [ ] Medidas reais de embalagem por categoria e NCM das peças (provável 3926.90.90, confirmar com o contador).

## 3. Registro de execução

- 2026-12-22 — Muse (pedido do Thiago a partir do reel do @josecarlosamorim.ai, metodologia
  creditada ao @ariakitjs): **regra de proporção em botões/pílulas/selos** ("bonito é conta") no
  `docs/UX-UI-PREMIUM.md` (raio derivado da altura em vez de 999px, respiro lateral ≈ raio com a
  correção da curva `0,215r`, ícone no centro do semicírculo, elemento interno concêntrico,
  escala de alturas 32/40/44/48/52, exemplo numérico e checklist) + auditoria dos botões do site
  e correções mínimas de CSS onde a violação era clara: lupa da busca no centro da ponta,
  `.filtro-tag`/paginação com respiro derivado do raio, botões de compra da página do produto
  com a mesma altura (o secundário tinha padding 15px contra 16px do primário), chip de material
  de ~38px para 44px, e `--botao-altura`/`calc(altura/2)` nos pills de altura fixa (home,
  detalhes, orçamento, kit, meus pedidos, erros, institucional, perfil, checkout, admin).
  Cores intactas (ação azul, desconto vermelho); selos de altura automática e links da barra
  glass ficaram como estavam (registrado no PR). `v=` do CSS: `20261222-proporcao-botoes`.
  Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando CI/revisão do Thiago).
  Branch `feat/muse-regra-proporcao-botoes`.

- 2026-12-21 — Guia de filamentos evoluído na branch `feat/chatgpt-guia-filamentos`: comparação de PLA, PETG e PLA Silk (somente materiais presentes no catálogo), temperaturas típicas com ressalva de fabricante, facilidade, resistência, recomendações e links dinâmicos para filamentos ativos; CSS exclusivo da página, textos principais editáveis em Admin > Configurações e versão de cache atualizada. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (CI/testes e revisão visual pendentes). Arquivos: `ProdutoService.java`, `InstitucionalController.java`, `CatalogoPersonalizacao.java`, `templates/institucional/guia-de-filamentos.html`, `static/css/paginas/guia-filamentos.css`, `templates/fragments/css.html`.


- 2026-12-15 — Portabilidade do ELS para o Caveira3D (pedido do responsável). Ver seção 2.
  Evidência: CI do GitHub Actions na branch `feat/funcoes-els` (ver `ci-resultados`).
- 2026-12-20 — Repositório novo da Caveira 3D a partir do DogSpringing (marca, contato, catálogo de impressoras e
  filamentos, coleções). Evidência: CI no repositório `NazoM05/Caveira3D`.
- 2026-12-20 — Peças do DogPrinting trocadas por estátuas, bustos e miniaturas de personagens originais (pedido do responsável).
- 2026-12-17 — Recursos de impressão 3D (material, ficha técnica, etapas de produção, estoque de filamentos), pedido
  do responsável. Teste novo: `ImpressaoRecursosTests`. Evidência: CI na branch `feat/recursos-3d`.

- 2026-12-20 — Recomendações de filamentos e apresentação de marcas implementadas na branch `feat/recomendacoes-filamentos-marcas`; testes `MaterialTests` e `MarcaProdutoTests` ampliados. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando CI e revisão do PR). Arquivos: `Material.java`, `detalhes.html`, `jshome.js`, `InstitucionalController.java`, `institucional/sobre.html`, `MaterialTests.java`, `MarcaProdutoTests.java`.

- 2026-12-21 — CSS quebrado por página (pedido do responsável, substituindo a regra do CSS centralizado):
  `site.css` (7.496 linhas) dividido em `css/base.css`, `css/ajustes-globais.css`, `css/paginas/*.css` e
  `css/admin/*.css`, carregados nessa ordem pelo fragmento `fragments/css.html` com o arquivo da página
  como parâmetro; regra nova registrada no topo deste arquivo e teste `CssCentralizadoTests` substituído
  por `CssPorPaginaTests`. Refactor sem mudança visual intencional: nenhuma regra foi reescrita, só movida
  de arquivo, e a cascata (mesmo seletor/propriedade) foi conferida página a página contra o arquivo antigo.
  Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando CI e revisão do PR). Branch `feat/css-por-pagina`.

- 2026-12-21 — Sistema de coordenação das IAs (pedido do responsável): `docs/COORDENACAO-IAS.md`
  (papéis de Thiago/Muse/Claude/Grok/ChatGPT, regras, fluxo, templates de briefing e de relatório,
  checklist de revisão e o caso real PR #7 do Grok empilhado com o PR #8 do Muse),
  `docs/QUADRO-DE-TAREFAS.md` (pilha atual, ordem de merge, fases seguintes com sugestão de IA e
  briefing pronto para o Claude) e template de issue `.github/ISSUE_TEMPLATE/tarefa-ia.md`.
  Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando revisão do PR). Branch
  `feat/coordenacao-ias`, empilhada sobre `feat/css-por-pagina`.

- 2026-12-21 — Fase 1 do plano de melhorias (correções rápidas), já sobre o CSS por página: chips de marca
  da sidebar sem estourar a gaveta, título da faixa de coleção legível de imediato, aba Preferências inteira
  na borda, botão flutuante de WhatsApp nas páginas públicas, valor de cada parcela na página do produto,
  "Cor" só quando cadastrada e seletor de tamanho só onde faz sentido (`Produto.isMostraSeletorTamanho`,
  teste `ProdutoSeletorTamanhoTests`). Junto: WhatsApp corrigido para (51) 99913-3678 / 5551999133678
  (padrão em `CatalogoPersonalizacao` e migração do valor antigo salvo no painel em
  `PersonalizacaoService`), "apenas mensagens" no rodapé, no botão flutuante e no destaque do produto, e
  slogan editável `geral.slogan` ("O maior Showroom de impressoras 3D do Rio Grande do Sul") na seção
  "Venha nos visitar" da home e no destaque da página Sobre. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO
  PENDENTE (aguardando CI e revisão do PR). Branch `feat/fase1-correcoes-rapidas-v2`, empilhada sobre
  `feat/coordenacao-ias`.

- 2026-12-21 — Claude: recorte do texto da logo refeito (pedido do responsável): fundo liso tirado também do miolo
  das letras (A, R, D), borda suavizada sem serrilhado e sem halo branco; o texto fica branco e azul nos dois
  temas (sai `caveira-texto-escuro.png`, que deixava a letra preta no tema claro), com contorno sutil no fundo
  claro. Arquivos: `static/brand/caveira-texto.png`, `logo-caveira*.png`, `og-image.png`, `ajustes-globais.css`,
  `fragments/css.html` (v=), templates com `caveira-texto.png(v=4)`. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE
  — 🟢 CONCLUÍDO E VALIDADO depois: CI verde e merge na master (PR #11/#13). Branch `feat/claude-logo-texto-recorte`, empilhada sobre `feat/coordenacao-ias`.
- 2026-12-21 — Claude: no celular, o espaço abaixo do rodapé ficava preto (fundo do body vazando para a tela
  inteira); `html` agora usa a cor do rodapé e o `body` ocupa ao menos a altura da tela. Arquivo:
  `ajustes-globais.css`. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE — 🟢 CONCLUÍDO E VALIDADO depois: CI verde e merge na master (PR #12/#13).
  Branch `feat/claude-rodape-mobile`, empilhada sobre `feat/coordenacao-ias`.
- 2026-12-21 — Detalhes do vídeo do @davidosite ("10 detalhes que tiram a cara de amador do site"),
  auditados um a um: já existiam logo clicável para a home, favicon, imagem Open Graph, animações de
  interação (motion.js) e hover nos botões; foram implementados/melhorados navbar que recolhe ao rolar
  para baixo e volta ao rolar para cima (sem recolher no admin, com menu/carrinho aberto ou busca
  focada), scrollbar da página fina na paleta, scroll suave com `prefers-reduced-motion` respeitado,
  favicon também nas páginas que não tinham link próprio (agora no fragmento `css.html`), acordeões
  `<details>` animados onde o navegador suporta, hover com elevação só com mouse e footer com nome da
  loja em tipografia grande + slogan. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando CI e
  revisão do PR). Branch `feat/detalhes-video`, empilhada sobre `feat/coordenacao-ias` (pilha do PR #13).

- 2026-12-21 — Claude (Fase 2, recorte inicial do quadro): campo opcional **Garantia / assistência** no cadastro
  do produto (`Produto.garantia`, até 80 caracteres, aparado em `ProdutoService.validarFicha`), mostrado na página do
  produto só quando preenchido; "O que você precisa saber" agora vem aberto. Migração `V19__produto_marca_garantia.sql`
  (também cria `produto.marca`, que faltava para o perfil prod com Flyway). **Preço no Pix não feito:** a loja não tem
  desconto no Pix em lugar nenhum (nem no checkout); mostrar um preço de Pix sem o checkout cobrar esse valor seria
  enganoso, e o briefing proíbe mexer no checkout — fica 🔴 bloqueado até decidirem o desconto e ele valer no checkout.
  Testes: `ImpressaoRecursosTests` (garantia some sem cadastro, aparece com cadastro, informações abertas, campo
  aparado/limitado). Status: 🟢 CONCLUÍDO E VALIDADO para garantia e informações abertas (CI verde, 556 testes; merge PR #14);
  Pix 🔴 BLOQUEADO. Branch `feat/claude-produto-pix-garantia`.

- 2026-12-21 — Claude: arquivo acima de 10 MB no orçamento volta para o formulário com aviso (compactar em ZIP ou
  mandar pelo WhatsApp) em vez da página de erro 413 (`ArquivoGrandeAdvice`; outros envios seguem para o 413), e o
  formulário avisa antes de enviar quando o arquivo escolhido passa do limite (o texto digitado não se perde).
  Teste: `OrcamentoTests`. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando CI). Branch `feat/claude-orcamento-arquivo-grande`.

- 2026-12-21 — Claude: últimos textos de cachorro que vieram do DogSpringing trocados pela marca (página de acesso
  negado e 404). A "Sessão da Matilha" (easter egg do Thiago) ficou como está. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO
  PENDENTE (aguardando CI). Branch `feat/claude-textos-sem-cachorro`.

- 2026-12-21 — Claude: **sidebar quebrada** fora da área do usuário (ícones gigantes, texto quebrando): na quebra do
  CSS por página as regras dos grupos "Geral"/"Área do usuário" da sidebar foram para `paginas/conta.css` e
  `admin/usuarios.css`, que não carregam nas outras páginas. Movidas para o fim do `base.css`; teste novo em
  `CssPorPaginaTests` impede regra da sidebar fora do `base.css`/`ajustes-globais.css`. Junto: no tema escuro a barra
  voltava a mostrar a caveira + texto (regra antiga com `logo-caveira-branca.png` vencia pela especificidade) —
  removida, fica só o texto nos dois temas. Status: 🟢 CONCLUÍDO E VALIDADO (CI verde, 558 testes; PR #18; prints de
  celular claro/escuro com o menu aberto conferidos).
  Branch `feat/claude-logo-escuro-so-texto`.

- 2026-12-21 — Claude (Fase 4, parte "orçamento em destaque"): bloco "Tem uma ideia? A gente imprime." na 1ª página
  da home (antes de "Venha nos visitar", mesma condição) e chamada "Peça um orçamento" na página das peças impressas
  (não aparece em impressora nem filamento). Textos editáveis em Configurações (`pg.inicio.orcTitulo/orcTexto/orcBotao`,
  `pg.detalhes.orcamento`; título/chamada em branco escondem). CSS em `paginas/home.css` e `paginas/detalhes.css`.
  Teste: `OrcamentoTests`. Status: 🟢 CONCLUÍDO E VALIDADO (CI verde, 559 testes; PR #20). Branch `feat/claude-orcamento-destaque`.
  Conteúdo de apoio (guias, comparativos) da Fase 4 continua sem dono.

- 2026-12-21 — Claude (Fase 5, parte SEO): `/robots.txt` (tira admin, checkout, carrinho, conta e busca; aponta o
  sitemap) e `/sitemap.xml` (páginas públicas, coleções e todos os produtos ativos), em `SeoController`, liberados no
  `SecurityConfig`. Endereço montado a partir da requisição. Teste: `SeoTests`. Status: 🟢 CONCLUÍDO E VALIDADO
  (CI verde; PR #21). Branch `feat/claude-seo-basico`.

- 2026-12-21 — Claude (Fase 4, conteúdo de apoio): página `/guia-de-filamentos` (PLA, PETG e PLA Silk: para que serve
  cada um, a partir das descrições de `Material`, tabela comparativa com faixas típicas de temperatura e uso, e cuidados
  para guardar o rolo), link no rodapé (Coleções) e no sitemap. CSS `guia-tabela` em `paginas/institucional.css`.
  Teste: `SeoTests`. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando CI). Branch `feat/claude-guia-filamentos`.

- 2026-12-21 — Claude (pedido do responsável): a divisória do rodapé deixou de ser o papel rasgado e virou uma
  impressora 3D imprimindo: o cabeçote (SVG em `.rodape::after`) corre da esquerda para a direita e a linha de filamento
  (`.rodape::before`) vai sendo depositada atrás dele, em loop de 9 s. Com movimento reduzido (sistema ou Preferências),
  a linha fica pronta e o cabeçote some. Junto: no celular o espaço reservado para os botões flutuantes saiu do `body`
  (aparecia uma faixa clara abaixo do rodapé) e foi para o próprio rodapé. Arquivo: `ajustes-globais.css`.
  Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando CI). Branch `feat/claude-rodape-impressora`.
- 2026-12-21 — Claude: **coração de favoritar fora do lugar e cards quebrados fora da home** — na quebra do CSS por
  página a regra `.btn-favorito` foi cortada ao meio (metade no topo do `base.css`, metade aberta no `favoritos.css`) e
  as regras dos cards de produto ficaram só no `home.css` (cards de detalhes e favoritos sem estilo). Regra do coração
  refeita inteira no `base.css`; cards e grade movidos para o `base.css`. Teste novo em `CssPorPaginaTests`: nenhum
  arquivo com declaração solta ou chave aberta. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando CI).
  Branch `feat/claude-css-compartilhado`.
- 2026-12-21 — Claude (pedido do responsável): sidebar sem os grupos "Impressoras" e "Filamentos" com chips de
  marca (muita informação). No lugar, filtro **Marca** na barra de filtros do catálogo (home, coleções e Outlet), ao
  lado de Categoria: uma marca por vez, só marcas à venda e, com categoria marcada, só as daquela categoria; vira
  etiqueta removível e entra na paginação (`?marca=`). Consulta pela coluna `produto.marca` (`ProdutoRepository.filtrar`
  e `buscarEmTudo`). Teste: `ColecaoAcessoPublicoTests`. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando CI).
  Branch `feat/claude-filtro-marca`. Junto: "voltar ao topo" das páginas institucionais em cima do WhatsApp
  flutuante (os dois ocupavam o mesmo canto); prints do CI agora tiram todas as telas também em 390 px.

- 2026-12-21 — Claude: **auditoria da quebra do CSS por página.** Para cada página, as classes que ela usa (com os
  fragmentos que inclui) foram cruzadas com os seletores do `site.css` antigo: 219 regras usadas por uma página mas
  deixadas no arquivo de outra (formulários de endereço do checkout, alertas, aviso de completar perfil na home, itens
  de pedido no admin, Pix, carteira, botões do topo...) voltaram para o fim do `base.css`, cada uma com o arquivo de
  origem anotado. Prints de todas as telas em 390 px e 1440 px conferidos. Junto: rodapé só com a logo (sem o nome
  repetido em texto grande). Status: 🟢 CONCLUÍDO E VALIDADO (CI verde; prints 390/1440 px conferidos; PR #27). Branch
  `feat/claude-css-compartilhado-2`.

- 2026-12-21 — Claude: Admin › Filamentos no celular: campo de ajuste e botões quebram linha em vez de se espremer;
  cadastro de carretel com campos no estilo do painel (`admin/filamentos.css`). Status: 🟡 IMPLEMENTADO — VALIDAÇÃO
  PENDENTE (aguardando CI). Branch `feat/claude-filamentos-celular`.

- 2026-12-21 — Claude (pedido do responsável): banners do carrossel e faixas das coleções trocados pelas artes
  enviadas (loja com atendente e impressora, estoque de filamentos, fliperama impresso em 3D), recortadas em 1776×592
  e 2000×450 (`static/img/banner-*.jpg/.webp`, `faixa-*.jpg/.webp`, `?v=2`) e textos alternativos novos.
  Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando CI). Branch `feat/claude-banners-fotos`.

- 2026-12-21 — Claude (pedido do responsável): botões flutuantes da direita numa pilha única (WhatsApp → voltar ao
  topo → aba Preferências), com posições calculadas das mesmas variáveis CSS para não se sobreporem em nenhuma página;
  ícone do botão flutuante trocado de telefone para o símbolo do WhatsApp; "apenas mensagens" removido de todos os
  textos (padrões e textos já salvos no painel, em `PersonalizacaoService`). Status: 🟡 IMPLEMENTADO — VALIDAÇÃO
  PENDENTE (aguardando CI). Branch `feat/claude-flutuantes-whats`.

- 2026-12-21 — Muse (pedido do responsável: ensinar o Claude a usar regras de UX/UI, "modelo
  premium"): novo `docs/UX-UI-PREMIUM.md`, guia acionável ancorado nos tokens/componentes atuais
  (paleta `--primary-color`/`--ink`/`--muted`, Anton + Montserrat, `.btn-comprar`/`.produto-card`,
  raios 4/6/999px, breakpoints e lição dos PRs #24/#27 sobre regra compartilhada no base/comum),
  com princípios, tipografia, cor, componentes, motion, responsivo, acessibilidade, confiança de
  e-commerce, checklist de revisão para PR, lista de "não faça" e processo de uma tela por PR.
  Ponteiro no topo deste arquivo e tarefa pronta para o Claude no quadro (auditoria da home +
  página do produto). Só documentação, sem mudança visual. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO
  PENDENTE (aguardando revisão/merge do PR). Branch `feat/muse-ux-ui-premium`.

- 2026-12-21 — Muse (revisão do PR #34, pedido do responsável): os PRs das fotos reais (#34, #37 e #38) trocaram 43
  ilustrações .png por .jpg de mesmo nome e apagou os .png, mas o `data.sql` só insere produto novo
  (`INSERT ... WHERE NOT EXISTS`) — produto já existente no banco do Render continuaria apontando para o
  .png removido. Ajuste em `data.sql`: UPDATE idempotente trocando `.png` por `.jpg` só onde o valor atual
  é exatamente um dos 43 nomes removidos, nas 4 colunas de imagem do produto e em `item_pedido.imagem`;
  foto trocada manualmente no painel para outro arquivo não é tocada. Como os PRs de fotos já tinham entrado na
  master quando o ajuste foi preparado, ele vai em PR próprio para a master. Status: 🟡 IMPLEMENTADO —
  VALIDAÇÃO PENDENTE (aguardando CI/revisão). Branch `feat/muse-ajuste-fotos-v2`.

- 2026-12-21 — Claude (UX/UI premium, 1ª tela: home), seguindo `docs/UX-UI-PREMIUM.md`: auditoria da home e da página
  do produto (no PR), e na home: bloco de orçamento e "Venha nos visitar" dentro do mesmo contêiner da grade (bordas
  alinhadas com os produtos), raio 6px e respiro da escala (32/24px) nesses blocos; foto do card de produto em 1:1
  (sumiu a faixa vazia em cima e embaixo da foto); coração com área de toque de 44px sem aumentar o desenho; setas das
  Novidades 44px; coluna da marca do rodapé alinhada ao topo das outras colunas. Prints do CI agora também no tema
  escuro (prefixo `esc-`). Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando CI). Branch `feat/claude-ux-premium-home`.
- 2026-12-21 — Claude: fotos reais (enviadas pelo responsável) no lugar das ilustrações: impressoras Creality Ender 3
  V3 SE, Creality K1C, Bambu Lab A1 e A1 Mini; filamentos PLA Bambu Lab Basic Preto e PLA Elegoo Matte Preto; peças
  Cavaleiro Rúnico, Dragão Ancestral, Busto Pirata Caveira, Busto Astronauta Explorador, Golem de Pedra, Bruxa da
  Floresta e Robô Sucata. As outras cores de cada peça (Cinza/Branco/Dourado) e o PLA Elegoo Matte Branco/Cinza foram
  geradas da foto enviada, trocando só a cor da peça/do fio (pedido do responsável, script fora do repo), 900×900 JPG
  em `static/img/`, `data.sql` apontando para os .jpg. Continuam ilustração: seminovas (Ender 3 V2, K1), Samurai Raposa,
  PLA Bambu Branco e os filamentos FusionX. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando CI). Branch
  `feat/claude-fotos-produtos`.

- 2026-12-21 — Claude (pedido do responsável): convite "Avalie-nos no Google" no rodapé de todas as páginas da loja
  (coluna da marca, abaixo das redes): texto "Sua avaliação é muito importante para o nosso crescimento..." e botão
  pílula de 44px que abre o formulário de avaliação do Google da loja (place id da ficha "CAVEIRA 3D", R. Botafogo 761).
  Link, texto e botão editáveis em Configurações › Textos (`geral.avaliacaoLink/avaliacaoTexto/avaliacaoBotao`; link
  vazio esconde). CSS em `base.css`. Nenhuma nota ou avaliação do Google é mostrada no site. Teste:
  `ColecaoAcessoPublicoTests`. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando CI). Branch `feat/claude-avalie-google`.

- 2026-12-21 — Claude: fotos reais (900×900 JPG, fundo branco) da Estátua Samurai Raposa (cinza enviada pelo
  responsável; branco e dourado gerados pelo `recolor`) e das impressoras seminovas Ender 3 V2 e K1. `data.sql` aponta
  para os .jpg; os .png antigos foram removidos. Status: 🟡 aguardando CI. Branch `feat/claude-fotos-samurai-impressoras`.

- 2026-12-21 — Claude: fotos reais dos filamentos (900×900 JPG). Bambu PLA Basic Branco com a foto do responsável;
  FusionX PLA/PETG preto, branco e azul com as fotos enviadas (carretel sem marca); PLA vermelho e PLA Silk dourado
  gerados trocando só a cor do fio azul (mistura em BGR para não manchar as bordas). Agora nenhum produto usa
  ilustração. Status: 🟡 aguardando CI. Branch `feat/claude-fotos-filamentos`.

- 2026-12-21 — Claude (pedido do responsável: "final do site bagunçado"): home termina só com a seção "Venha nos
  visitar". Saiu o bloco de orçamento da home (`.orc-destaque`, chaves `pg.inicio.orc*`; o orçamento continua no menu e
  nas peças impressas). O convite "Avalie-nos no Google" saiu do rodapé e virou o link secundário da seção da loja
  física (no lugar de "Falar no WhatsApp", que já tem o botão flutuante), com a frase curta logo abaixo.
  Testes: `OrcamentoTests`, `ColecaoAcessoPublicoTests`. Branch `feat/claude-home-final-enxuto`.

- 2026-12-21 — Claude: /orcamento no tema escuro — o cartão do formulário (`.orc-caixa`) era branco fixo e os
  rótulos/título claros sumiam (print do responsável no iPhone). Agora usa `var(--tile)` no escuro (`orcamento.css`).

- 2026-12-21 — Claude (pedido do responsável): páginas de erro mais profissionais. Títulos e textos diretos, sem
  piadas nem legenda sob o mascote (400, 401, 403, 404, 405, 413, 500). Mascotes novos do responsável (recortados do
  fundo branco, mesmos nomes de arquivo, `v=5`): 404 lupa + caixa vazia, 500 consertando fios, 413 carregando caixas,
  400 confuso, 403 fita "keep out", 405 braços cruzados. 401 mantém a caveira de boné. Imagem decorativa (`alt=""`). Testes de erro atualizados.

- 2026-12-21 — Claude (pedido do responsável): **kit de filamentos** com desconto por quantidade. Página pública
  `/kit-filamentos` (`KitFilamentoController`, `kit-filamentos.html`, `paginas/kit-filamentos.css`,
  `js/kit-filamentos.js`): lista os filamentos ativos fora do Outlet, com − / + por cor (cores iguais ou misturadas),
  prévia do desconto e "Adicionar kit ao carrinho" (vai para o carrinho comum). O desconto é do SERVIDOR:
  `PedidoService` soma os carretéis (1 kg cada) de filamento fora do Outlet no carrinho e aplica a faixa
  (`KitFilamento`) no preço de cada carretel; o cheio aparece riscado e a linha conta como promoção (cupom não
  acumula). Faixas editáveis em Configurações › Textos (`geral.kitFilamentoFaixas`, padrão `5:5;10:10` = 5 kg 5%,
  10 kg 10%; vazio desliga; % limitado a 1–30). Links: rodapé (Coleções) e página de cada filamento. Teste:
  `KitFilamentoTests`. Branch `feat/claude-kit-filamentos`.

- 2026-12-21 — ChatGPT (Fase 5, polimento SEO): criado teste de regressão `SeoMetadataTests` para garantir que a home pública continue expondo description, Open Graph (site_name, type, title, description e image) e Twitter Card. Não altera templates, controllers ou o trabalho de outras IAs. Arquivo: `src/test/java/caveira/controller/SeoMetadataTests.java`. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando CI; execução local não realizada neste ambiente). Branch `feat/chatgpt-seo-meta-regression-tests`.

- 2026-12-21 — Muse: briefing da Fase 2 (restante) no `docs/QUADRO-DE-TAREFAS.md`, a pedido do Thiago.
  Mapeado o já entregue (fotos reais PRs #34/#37/#38 + ajuste #44, garantia/informações abertas #14, ficha da
  peça impressa, avaliações, outlet e estoque básico) e o que falta, em 7 tarefas uma por PR com prompt pronto:
  frete por CEP no produto (Claude), UX premium da página do produto (Claude), especificações de
  impressora/filamento (Grok), condição de seminovo/outlet (ChatGPT), estoque real exibido (Grok), preço no Pix
  (Claude, 🔴 depende do percentual do Thiago) e prova social (ChatGPT, 🔴 depende de fotos/autorização).
  Briefings antigos da Fase 2 e da auditoria UX foram substituídos sem duplicar; linhas desatualizadas do quadro
  corrigidas. Só documentação. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando revisão/merge do Thiago).
  Branch `feat/muse-briefing-fase2`.

- 2026-12-21 — Claude (Fase 2, tarefa 1 do quadro): **frete por CEP na página do produto**. Campo CEP + "Calcular"
  em `detalhes.html` (só com o produto disponível); o navegador descobre o estado pelo ViaCEP (como no checkout) e
  chama `GET /frete/estimar` (público, só ele liberado no `SecurityConfig`; 30 consultas por IP a cada 10 min), que
  monta o resumo de 1 item (tamanho, quantidade e material escolhidos) com o mesmo `PedidoService.montarResumo` do
  checkout — nenhuma regra ou valor novo de frete. Mostra opções, prazo (só o que a cotação devolve) e valor; no grátis,
  o motivo (mínimo da regra para o estado) e, fora dele, quanto falta. CEP inválido/não encontrado e produto
  indisponível dão erro em texto e o CEP digitado fica no campo; nada é gravado nem exige login. Nota na tela: "o valor
  que vale é o recalculado ao confirmar o pedido". Arquivos: `FreteController`, `SecurityConfig`, `detalhes.html`,
  `js/frete-produto.js`, `paginas/detalhes.css`. Teste: `FreteEstimativaTests`. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO
  PENDENTE (aguardando CI). Branch `feat/claude-frete-cep-produto`.

- 2026-12-21 — Muse: decisão do Thiago registrada no `docs/QUADRO-DE-TAREFAS.md` — **desconto de 5% no Pix,
  percentual configurável no admin, "só pra testar"** (valor inicial de teste, ajustável pelo painel sem mexer em
  código). Isso destrava a tarefa 6 da Fase 2 (preço no Pix, Claude, `feat/claude-preco-pix`): briefing atualizado
  com o percentual, mesmo cálculo no servidor para página, cards, carrinho e checkout, sem desconto duplicado e
  arredondamento consistente. Só documentação; a feature em si continua sendo a tarefa 6 na ordem da rodada.
  Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando revisão/merge do Thiago). Branch
  `feat/muse-pix-5-briefing`.

- 2026-12-21 — Claude: tarefa 6 da Fase 2, **preço no Pix com desconto configurável** (padrão 5%, decisão de teste do
  Thiago). Percentual em Configurações › Textos › "Desconto no Pix" (`geral.pixDescontoPct`, 1 a 30; 0, vazio ou
  inválido desliga sem resíduo). Um único cálculo no servidor (`PrecoPix.aplicar`, por unidade, HALF_UP ao centavo,
  via `PedidoService.precoPix`) alimenta o card, a página do produto (com o valor de cada material pronto em
  `data-pix`) e a cobrança: no checkout Pix o `ItemPedido.precoUnitario` já sai com o desconto e o subtotal/total do
  pedido acompanham, sem coluna nova. Regras: o Pix incide uma vez sobre o preço final do item (Outlet, kit de
  filamentos e acréscimo de material já aplicados), o frete não entra na base nem muda o mínimo do frete grátis, o
  cupom continua calculado como no cartão e acumula (total nunca negativo), parcelas e boleto seguem sem desconto. No
  checkout aparece "Total no Pix" abaixo do total, atualizado junto com frete/cupom/cashback. Arquivos: `PrecoPix`,
  `PedidoService`, `ResumoCheckout`, `CatalogoPersonalizacao`, `fragmentos.html`, `detalhes.html`, `checkout.html`,
  `jshome.js`, `base.css`, `paginas/detalhes.css`. Testes: `PrecoPixTests` (novo); `PedidoServiceTests` e
  `ImpressaoRecursosTests` passaram a usar boleto para conferir o preço de tabela. `./mvnw test`: 661 testes, 0 falhas;
  inicialização com H2 (perfis `render,ci`) sem erro novo. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando
  CI e revisão do PR). Branch `feat/claude-preco-pix`.

- 2026-12-21 — Muse: botões de ação da loja pública em azul da marca, decisão do Thiago após simulação
  (vermelho × âmbar × marinho): a porcentagem/selo de desconto continua vermelha, os botões não. Classes
  `btn-vermelho-cheio`/`btn-vermelho-borda` renomeadas para `btn-azul-cheio`/`btn-azul-borda` (comprar, adicionar
  ao carrinho, avise-me e enviar avaliação em `detalhes.html`), usando `--primary-color`/`--primary-hover`/
  `--primary-soft` (tema escuro) e `--soft` no hover do contorno; token `--vermelho-acao` virou
  `--vermelho-desconto`, restrito ao selo de desconto. Também saíram do vermelho: botão/anel do aviso de perfil
  (`base.css`), selo de completude do perfil (`paginas/perfil.css`), "remover" do carrinho lateral, miniatura
  ativa e ícones de vantagens da página do produto. Mantidos vermelhos de propósito: selo/porcentagem de
  desconto (`.outlet-desconto`), erro de formulário, coração de favorito e ações de perigo. `v=` do CSS
  aumentado para `20261221-botoes-azuis`. Arquivos: `paginas/detalhes.css`, `paginas/perfil.css`, `base.css`,
  `ajustes-globais.css`, `templates/detalhes.html`, `templates/fragments/css.html`. Status: 🟡 IMPLEMENTADO —
  VALIDAÇÃO PENDENTE (aguardando CI/revisão do Thiago). Branch `feat/muse-botoes-azuis`.
- 2026-12-21 — Claude (UX/UI premium, 2ª tela: página do produto, tarefa 2 da Fase 2), seguindo
  `docs/UX-UI-PREMIUM.md` e empilhado sobre os botões azuis do Muse (PR #49, cores das ações ficam as dele): foto principal 1:1 em fundo branco (sem faixa vazia nem borda grossa na cor
  do produto) e fixa ao rolar no desktop (sumiu o vão sob a foto); raios 6px no bloco de compra, ficha, garantia e
  miniaturas; seletor de quantidade com 44px; títulos "Ficha técnica" e "O que você precisa saber..." em Montserrat
  700 16px (caixa-alta longa em Anton); textos das vantagens nos tokens `--ink`/`--muted` (12px); trilha do celular sem
  repetir o nome do produto e alinhada. Nada de preço, desconto, garantia ou avaliação mudou. Arquivos:
  `paginas/detalhes.css`, `ajustes-globais.css` (regras do escuro fora do bloco gerado), `fragments/css.html` (v=).
  Branch `feat/claude-ux-premium-produto`.

- 2026-12-21 — Muse: selo de desconto vermelho também nos cards, decisão do Thiago (ele curtiu a
  porcentagem de desconto em vermelho; só os botões viraram azul no PR #49). O selo dos cards
  (`.badge-desconto`, fragmento compartilhado por home, catálogo, busca e outlet) estava azul-marinho
  sólido; passou a usar `--vermelho-desconto` (#D32F2F, branco por cima = contraste 4,98:1, AA), o mesmo
  vermelho da página do produto. Token movido do CSS da página de detalhes para o `base.css`
  (regra compartilhada na base, lição #24/#27) e `.outlet-desconto` em `ajustes-globais.css` alinhado ao
  token (era #c62828). Nenhum botão voltou a ser vermelho; selos que não são de desconto não mudaram.
  `v=` do CSS aumentado para `20261221-selo-desconto`. Arquivos: `base.css`, `paginas/detalhes.css`,
  `ajustes-globais.css`, `templates/fragments/css.html`, `docs/QUADRO-DE-TAREFAS.md`. Status: 🟡
  IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando CI/revisão do Thiago). Branch
  `feat/muse-selo-desconto-vermelho-v3`.

- 2026-12-21 — Claude (pedido do responsável: "mesma estética anterior só com a cor alterada"): no tema escuro o
  "Comprar agora" perdeu o contorno claro (`--primary-soft`) e ficou todo na cor da marca, como era o vermelho; o
  "Adicionar ao carrinho" usa um azul clareado (`--azul-acao-escuro`, só na página do produto) no lugar do cinza,
  como o vermelho clareava. Arquivo: `ajustes-globais.css`. Branch `feat/claude-botoes-azuis-borda`.

- 2026-12-21 — Muse (checklist de pré-lançamento, pedido do Thiago): o site atual é protótipo/apresentação
  para o cliente, não o site final em operação; conteúdo genérico/de exemplo pode entrar por enquanto (ex.:
  textos de seminovo/outlet do PR #51 do ChatGPT). Antes de subir o site final é obrigatório tirar/substituir
  todas as informações genéricas por dados reais. Criado `docs/CHECKLIST-PRE-LANCAMENTO.md` com a varredura do
  que foi encontrado (textos de exemplo, Termos em fase de testes, preços/estoque/ficha de vitrine no
  `data.sql`, Pix de 5% de teste, Asaas sandbox, nota fiscal simulada, domínio Render etc.), cada item com
  onde mora e quem fornece o dado real; tarefa bloqueante registrada no `docs/QUADRO-DE-TAREFAS.md`. Só
  documentação, nenhum conteúdo do site alterado. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando
  revisão/merge do Thiago). Branch `feat/muse-checklist-pre-lancamento`.

- 2026-12-21 — Muse (reatribuição de tarefas, decisão do Thiago): o Grok ficou sem tokens, então o Thiago
  dividiu as tarefas dele na Fase 2: a 3 (especificações técnicas abertas) vai para o Claude
  (`feat/claude-specs-produto`) e a 5 (estoque real exibido) para o ChatGPT (`feat/chatgpt-estoque-exibido`);
  prompts prontos atualizados no `docs/QUADRO-DE-TAREFAS.md`. Sequência sugerida: Claude termina a 6 (Pix 5%)
  e pega a 3; ChatGPT termina a 4 (seminovo/outlet), faz a prova social genérica de protótipo e pega a 5;
  specs, estoque e seminovo mexem na página do produto, então só uma dessas por vez nessa tela. Só
  documentação. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando revisão/merge do Thiago).
  Branch `feat/muse-reatribui-grok-claude`.

- 2026-12-21 — Muse (Fase 2, tarefa 5, assumida a pedido do Thiago no lugar do ChatGPT):
  **estoque real exibido na página do produto**. O rótulo junto da quantidade deixou de ser o genérico
  "Estoque disponível": com estoque baixo cadastrado mostra "Últimas X unidades — pronta entrega"
  (singular com 1), com estoque normal "Pronta entrega", sempre do tamanho selecionado
  (`Produto.EstoqueTamanho.getTextoPublico`, `data-estoque-texto` nos botões de tamanho e atualização
  em `jshome.js` ao trocar). Sem estoque cadastrado ou esgotado, a página fica igual à atual (texto
  editável de sempre e avise-me mantido). Retirada na loja não entrou: depende de confirmação do Thiago.
  Nenhuma baixa de estoque, carrinho ou checkout alterado; sem CSS novo (reusa `.detalhes-estoque`).
  Como o estoque atual é fictício de protótipo, o item correspondente do
  `docs/CHECKLIST-PRE-LANCAMENTO.md` ganhou o alerta de que a quantidade agora é promessa visível.
  Sobrepõe `detalhes.html`/`AGENTS.md`/quadro com o PR #51 (seminovo/outlet): mergear um e depois o
  outro resolvendo os registros. Teste: `ModelosTests` (texto público por situação). Arquivos:
  `model/Produto.java`, `templates/detalhes.html`, `static/jshome.js`, `ModelosTests.java`. Status:
  🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando CI/revisão do Thiago). Branch `feat/muse-estoque-exibido`.
- 2026-12-21 — Claude (pedido do responsável, ao Claude; briefing da tarefa 3 da Fase 2, sugerida ao Grok, feita em
  `feat/claude-specs-produto`): **especificações técnicas** de impressora e filamento. Campo opcional
  `Produto.especificacoes` (até 1000 caracteres, uma por linha "Rótulo: valor"; aparado em
  `ProdutoService.aparaEspecificacoes`: sem linhas vazias, até 20 linhas de 120 caracteres), textarea no cadastro e na
  edição do produto (`campos-produto :: impressao3d`, logo abaixo da ficha) e seção aberta "Especificações técnicas" na
  página do produto (`detalhes.html`, `.detalhes-specs`: rótulo/valor em duas colunas, uma no celular; linha sem ":"
  ocupa a largura). Sem cadastro, a página não muda. Nenhuma especificação foi preenchida (dados reais são da loja).
  Migração `V20__produto_especificacoes.sql` (`add column if not exists`). Teste: `EspecificacoesProdutoTests`.
- 2026-12-21 — Claude (pedido do responsável; vídeo editado pelo Muse): **vídeo do ambiente em "Venha nos visitar"**.
  `static/img/ambiente-loja.mp4` (576×832, 15 s, sem áudio, só trechos do ambiente, sem legendas, degradê nas
  laterais) e `ambiente-loja-poster.jpg`, sobre a foto da fachada: mudo, em loop, `playsinline`, `preload="none"`,
  inteiro (`object-fit: contain`) no fundo escuro. O `jshome.js` só dá play com a seção visível e sem movimento
  reduzido (sistema ou Preferências › Reduzir animações); se o vídeo não carregar, ele sai e a fachada aparece.
  Crédito discreto "Vídeo: @whelixd" com link ao reel. **Provisório**: confirmar a autorização do @whelixd e trocar
  por vídeo próprio da loja antes do lançamento (`docs/CHECKLIST-PRE-LANCAMENTO.md`). CSS em `paginas/home.css`,
  `v=` do CSS `20261221-video-visita`, `jshome.js(v=16)` na home. Sobrepõe `berzerk.html`, `home.css`, `css.html` e os
  docs com o PR #60 (prova social): mergear o #60 primeiro e depois atualizar esta branch com a master. Status:
  🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (aguardando CI/revisão do Thiago). Branch `feat/claude-video-ambiente-visita`.
- 2026-12-21 — Claude (pedido do Thiago): **"Venha nos visitar" com o vídeo na extrema esquerda** e o texto ao lado,
  ocupando o resto da largura, no PC e no celular (sem empilhar). Coluna do vídeo `clamp(200px, 24%, 300px)` no desktop
  e `clamp(128px, 40%, 220px)` até 820px, sempre na proporção do vídeo (576×832, `aspect-ratio`): no celular ele não
  estica até a altura do texto (o fundo do bloco continua abaixo); `object-fit: cover` (não distorce); texto com
  `min-width: 0` e quebra de palavra, tamanhos do guia no celular (título 26–34px, corpo 14–15px, botão 44px) e
  parágrafo limitado a 60ch no desktop; crédito "Vídeo: @whelixd" mantido discreto. Junto: grafia da rua corrigida para
  **Rua Botafogo, 761 - Loja 12, Vila Branca, Gravataí/RS** (padrão `geral.rodapeEndereco`, textos de exemplo da home,
  Sobre e Política de Privacidade, testes) e `PersonalizacaoService` troca "Bota Fogo" por "Botafogo" em textos já
  salvos no painel. `data.sql` não tinha o endereço. CSS em `paginas/home.css`, `v=20261221-visita-botafogo`. Teste novo
  em `PersonalizacaoServiceTests`; `ColecaoAcessoPublicoTests` e `PaginasInstitucionaisTests` atualizados. Testes não
  rodados localmente (Maven Central bloqueado nesta sessão): validação pelo CI. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO
  PENDENTE. Branch `feat/claude-visita-video-esquerda-botafogo`.

- 2026-12-21 — Muse (decisão do Thiago: "versão G, implemente no projeto"): **visual Versão G**
  ("startup de produto claro", regra 60/30/10) aplicado via tokens, sem redesenhar telas: fundo branco,
  `--primary-color #2B5CFF` (também `Aparencia.COR_PADRAO` e preset do painel; padrão antigo salvo
  `#0B1A3A` migra uma vez em `AparenciaService`, cor personalizada não é tocada), acento ciano
  `#22B8F0`/degradê só decorativo (ponto dos títulos de seção da home, faixa sob a barra do topo, fio
  da faixa de confiança/cards de trabalhos, topo do rodapé), `--primary-escura` derivada para menu,
  rodapé e "Venha nos visitar" (texto secundário AA; sobre o azul vivo puro cairia para ~2,9:1),
  hover da primária escurecendo, tema escuro em marinho profundo coerente. Desconto continua vermelho,
  verde só WhatsApp/sucesso, botões de ação azuis. Home: hero com título maior e CTA azul vivo, faixa
  de confiança e trabalhos nos tokens novos; layout da visita não foi tocado (convive com o PR #64) e
  endereço não foi tocado (PR #65). Guia `docs/UX-UI-PREMIUM.md` atualizado com a paleta vigente.
  Contrastes conferidos: branco/#2B5CFF 5,15:1, #2B5CFF/branco 5,15:1, `--muted`/branco 6,09:1, ciano
  só decorativo (2,29:1 sobre branco, 5,41:1 sobre a superfície escura), escuro `--muted`/fundo 11,07:1.
  Arquivos: `css/base.css`, `css/paginas/home.css`, `css/ajustes-globais.css`, `fragments/css.html`
  (`v=20261221-visual-versao-g`), `model/Aparencia.java`, `service/AparenciaService.java`,
  `service/PersonalizacaoService.java`, `controller/ConfiguracaoController.java`, `AparenciaTests`.
  Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (sem Java no ambiente do Muse; CI e prints
  390px/1440px claro/escuro pendentes de revisão do Thiago). Branch `feat/muse-visual-versao-g`.
  Ordem de merge: #64 e #65 primeiro (layout da visita e rua), depois este resolvendo registros/`v=`.

- 2026-12-21 — Muse (reclamação do Thiago: "a aparência do site não ficou semelhante ao design
  que você propôs"): **visual Versão G em mescla com o site atual**. O PR #66 trocou tokens; este PR traz a
  estrutura da prévia na home: hero atual de campanhas com tipografia maior, faixa de microtexto
  em degradê, títulos de seção enormes, cards foto+texto pequeno alinhados à esquerda, citação do
  slogan com barra de acento (sem depoimento inventado) e seção final colorida com chamada gigante
  + WhatsApp/orçamento. Vídeo à esquerda na visita, desconto vermelho e tema escuro mantidos;
  catálogo/produto/checkout herdam tokens/tipografia. Arquivos: `templates/berzerk.html`,
  `css/paginas/home.css`, `css/base.css` (título de seção), `fragments/css.html`
  (`v=20261221-visual-versao-g-fiel`), `docs/UX-UI-PREMIUM.md`, `docs/QUADRO-DE-TAREFAS.md`.
  Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (CI e prints 390px/1440px claro/escuro).
  Branch `feat/muse-visual-versao-g-fiel`, sem PR aberto concorrente na abertura.

- 2026-12-21 — Muse (print do Thiago: "ficou muito bagunçado no móbile"): **organização
  mobile da home + equilíbrio em telas largas**. Mobile (<=760px): faixa degradê de microtexto
  em duas linhas centradas, barra de anúncios enxuta, títulos de seção proporcionais
  (28–36px), carrosséis com card de 68% mostrando o próximo parcial com blur, cards de
  confiança 2x2 com ícone acima do texto, flutuantes menores (WhatsApp 48px, aba
  Preferências 28px). Telas largas (>=1280px): visita e CTA final com largura máxima
  1280px e conteúdo distribuído (CTA em duas colunas), rodapé com colunas distribuídas;
  grade de produtos com título limitado a 2 linhas de altura igualada e preço alinhado.
  Arquivos: `css/paginas/home.css`, `css/base.css`, `css/ajustes-globais.css`,
  `fragments/css.html` (`v=20261221-mobile-organizado`), quadro e checklist.
  Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (CI e prints 390px/1920px).
  Branch `feat/muse-mobile-organizado`.

- 2026-12-22 — Claude (pedido do Thiago, com referência de dashboard escuro): **dashboard do admin** grafite escuro
  (sempre, nos dois temas) com detalhes no degradê azul do site (`--acento-gradiente`, `--acento-ciano`). No topo do menu,
  a caveira da marca num anel em degradê no lugar da foto, com o primeiro nome do admin logado; item ativo com filete em
  degradê; contador de pedidos em pílula degradê. Conteúdo: "Bem-vindo, <nome>!" + pedidos aguardando ação; gráfico de
  barras finas com as vendas pagas dos últimos 12 meses (dados reais, `AdminDashboardController.Mes`, faturamento por mês
  e total no selo); três números (total de pedidos e faturamento com mini gráfico de linha dos 12 meses, clientes) e
  barras de progresso dos produtos ativos por categoria. Painéis de cupons, estoque baixo, estornos, pedidos recentes e
  atalhos mantidos no mesmo visual. `admin/dashboard.css` reescrito (sem bloco de tema noturno gerado, já que a tela é
  sempre escura); repositório ganhou `findAllByCriadoEmGreaterThanEqualAndStatusNotIn`. Prints do CI: dashboard com o
  menu aberto. Teste: `AdminDashboardTests`. Branch `feat/claude-dashboard-escuro`.

- 2026-12-22 — Claude (pedido do Thiago): o **admin inicial** (`app.admin-inicial.email`, no Render
  `ADMIN_INICIAL_EMAIL`) aparece como **"Product Owner"** no topo do menu do dashboard (os outros admins: "Caveira 3D ·
  Admin"). A "Área perigosa" (encerrar minha conta) do perfil só aparece para clientes (`ROLE_USUARIO`); o servidor já
  recusava o encerramento de admin/separador em `ContaService.encerrarConta`. Testes: `PerfilEUsuariosTelaTests`,
  `AdminDashboardTests`. Branch `feat/claude-product-owner`.

- 2026-12-22 — Claude (pedido do Thiago): **cadastro do produto** mostra só a "Imagem da Frente"; verso, peça em uso e
  medidas ficam em "Adicionar mais fotos" (`<details>` em `campos-produto :: imagens`, aberto sozinho quando o produto já
  tem alguma delas; os campos e o uso na loja não mudaram). Junto: **título das telas do admin no celular** (ex.: "Produtos
  / 43 produtos cadastrados") estava jogado para a direita — a regra do celular em `base.css` vinha antes da regra geral
  `.adm-topo { align-items: flex-end }` e perdia; agora empilha à esquerda (`ajustes-globais.css`, até 640px). CSS em
  `admin/comum.css`. Branch `feat/claude-admin-campos`.

- 2026-12-22 — Claude (pedido do Thiago: "tirar o que tem a ver com roupas"): **tamanho P/M/G virou "Escala da
  peça"** (decisão dele entre tirar tudo e renomear). No banco segue Único/P/M/G (sem migração); na tela
  `Produto.rotuloEscala` mostra Pequena/Média/Grande e `temEscala` esconde o "Único" de carrinho, checkout, pedido,
  separação, dashboard, e-mail e nota fiscal (`sufixoEscala`: " - Escala Média"). Cadastro: "Escala e estoque", e com
  categoria Impressora ou Filamento só "Único" fica à vista (escala marcada é desmarcada). Página do produto: "Escala da
  peça:", avise-me e chamada de orçamento falam em escala. Junto: ícone de camiseta do menu "Produtos" do admin trocado
  por uma impressora 3D (moldura, cabeçote com bico e peça na mesa); textos de filtro de "Gênero" tirados de Configurações › Textos (sem uso); exemplos "Camiseta/Calça" dos
  templates e do teste de NF-e trocados por itens da loja. Junto: o contador de pedidos do menu do dashboard só aparece com pedido aguardando ação
  (zero some). Testes: `ProdutoEscalaTests`, `NfePayloadBuilderTests`.
  Branch `feat/claude-admin-campos`.

- 2026-12-22 — Claude (aprovado pelo Thiago na varredura de campos sem uso do admin): saíram as **telas avulsas de Pix
  e Cashback** (`admin/pix.html`, `admin/cashback.html` e o CSS delas em `admin/comercial.css`), que repetiam os campos
  da central "Pix, Cashback e e-mails" (`/admin/comercial`). Os endereços antigos `/admin/pix` e `/admin/cashback`
  redirecionam para a central (`#pix`/`#cashback`); os links de Configurações › "Em outras telas" apontam para ela. Na
  varredura não apareceu campo sem uso: textos e cores de Configurações e campos do cadastro de produto são todos usados.
  Teste: `AdminEmailsPedidoTests`, `CsrfProtecaoTests`. Branch `feat/claude-sem-telas-pix-cashback`.

- 2026-12-23 — Claude (pedido do Thiago: aplicar o que o guia sugere ao mergear o PR #77 do Muse): os dois itens que
  o #77 deixou "fora do PR" foram feitos. **Alturas de botão na escala do guia** (32/40/44/48/52): `.btn-comprar`/
  `.adm-btn`, avise-me, cadastro de carretel e chips do admin 42→44px; botão pequeno do admin 36→40; botões dos cartões
  salvos 38→40; ações de "Meus pedidos" sem a variante de 42px; compra do produto (primário e secundário) 54→48px com
  respiro = raio; botão do login 54→48; chamada final da home 56→52; menu e carrinho do topo 40/42/38→44 (40 no
  celular até 480px, os dois iguais). **Links da barra glass** como pílula de 40px com respiro de 16px (≈ raio − 4,
  faixa do guia) acima de 1440px, 12px até 1440px e 10px entre 1081 e 1280px, para os 6 links caberem com a busca. Arquivos: `base.css`,
  `ajustes-globais.css`, `admin/comum.css`, `admin/filamentos.css`, `paginas/{conta,detalhes,home,meus-pedidos}.css`.
  Branch `feat/claude-alturas-escala`.

- 2026-12-25 — Claude (pedido do Thiago, com vídeo de referência): **luz ondulando no painel em degradê** do login e do
  criar conta, nos tons do site: painel agora escuro (marinho → preto, brilho ciano no topo) com duas fitas de luz
  branco/ciano/azul em SVG no `::after` de `.login-degrade .login-marca` (abaixo do grão, 14s, parada com
  `prefers-reduced-motion`). Arquivo: `paginas/conta.css`.
  Branch `feat/claude-login-luz`.

- 2026-12-25 — Claude (pedido do Thiago, com vídeo de referência de uma orb de partículas, "em vez da orb, a caveira"):
  **hero da home com a caveira em partículas**. Fundo escuro, título "Suas ideias em 3D" (Anton, "em 3D" no degradê),
  slogan (`geral.slogan`), botão "Ver produtos" (#catalogo) e link "Pedir orçamento"; à direita um `<canvas>`
  (`js/hero-caveira.js`) amostra `brand/caveira-marca.png` em ~5.200 partículas (2.600 no celular) azul → ciano →
  branco que a cada 11 s se desmancham num redemoinho e voltam a se montar. Pausa fora da tela e com a aba escondida;
  com movimento reduzido (sistema ou Preferências) a caveira fica montada. Até 900px a caveira vai para cima e o texto
  centraliza embaixo. Saíram as imagens `hero-suas-ideias-3d.svg`/`-mobile.webp` (direito de uso nunca confirmado;
  item do checklist fechado). A mão do vídeo não entrou (seria foto de terceiro). Arquivos: `berzerk.html`,
  `paginas/home.css`, `js/hero-caveira.js`. Teste: `ConfiguracoesCampanhasTelaTests`. Branch `feat/claude-hero-caveira`.

- 2026-12-25 — Claude (pedido do Thiago): a **caveira do hero reage ao mouse** (e ao dedo no celular, Android e iPhone: toque empurra por meio segundo, arrastar de lado sobre a caveira segue o dedo, arrastar para cima/baixo rola a página): as partículas
  perto do ponteiro são empurradas com queda suave e voltam quando ele sai, e a caveira inclina um pouco na direção dele
  (`js/hero-caveira.js`, `v=2`; sem efeito com movimento reduzido). Junto: as **fitas de luz do login/criar conta mais
  desfocadas** ("linhas muito bem definidas"): desfoque do miolo 1,6→5 e do brilho 10→18 no SVG de `paginas/conta.css`.
  Branch `feat/claude-hero-mouse-luz-suave`.

- 2026-12-25 — Claude (pedido do Thiago: "somente reagir ao mouse, sem aquela animação do granulado explodindo"): a
  caveira do hero fica parada e só se mexe com o mouse/dedo; saíram o redemoinho automático de 11 s e a respiração.
  Sem ponteiro e já assentada, o canvas para de redesenhar (economiza bateria). `js/hero-caveira.js` `v=5`.
  Branch `feat/claude-hero-sem-explosao`.

- 2026-12-25 — Muse (pedido do Thiago, prévia aprovada das ideias Originkit/Profitize, "menos a do
  'venha nos visitar' mantenha como está hoje"): home ganha botão glass com luz que segue o cursor no
  "Pedir orçamento" (barra e hero; off em touch/movimento reduzido; nunca em botão de compra), marcas
  à venda em marquee reto lento (pausa no hover), processo numerado do orçamento em 5 passos antes da
  chamada final (sem prazo prometido), segunda foto do card em ~300ms no hover, reveal por linha dos
  títulos de seção e selo editorial numerado (01, 02...) nas impressoras em destaque. Seção "Venha nos
  visitar" NÃO foi tocada. Conceitos recriados com código próprio, sem importar Originkit/Profitize.
  Arquivos: `berzerk.html`, `css/paginas/home.css`, `css/base.css`, `jshome.js` (v=20), `fragments/css.html`
  (`v=20261225-ideias-home`). Status: 🟡 implementado, validação pendente (CI/prints). Branch `feat/muse-ideias-home`.

- 2026-12-25 — Claude (pedido do Thiago): título das sugestões da página do produto "Combina com" → **"Você também
  pode gostar"** (padrão `pg.detalhes.recomendados` e troca do padrão antigo salvo no painel em `PersonalizacaoService`).
  Não usamos "quem comprou também levou": a lista vem da categoria (`ProdutoService`), não de compras reais.
  Teste: `MelhoriasCatalogoTests`. Branch `feat/claude-titulo-sugestoes`.

- 2026-12-25 — Claude (pedido do Thiago: "elementos do login e criar conta mal distribuídos"): o painel em degradê
  ficou só com a logo, no canto de cima (centro no celular, faixa de 112px), e o título ("Acesse sua conta", "Crie sua
  conta") foi para o topo do formulário, alinhado à esquerda com os campos: uma coluna de leitura só, sem o título solto
  no pé do painel. **Esqueci e redefinir senha** passaram ao mesmo visual (antes tinham título escuro em fundo escuro e
  rótulos invisíveis) e perderam a logo HD de 1,8 MB que servia só de fundo (arquivo removido). Chaves
  `pg.login.painel`/`pg.criarConta.painel` agora "Título acima do formulário". Prints 1440/390 conferidos.
  Branch `feat/claude-login-distribuicao`.
- 2026-12-25 — Claude (pedido do Thiago: "talvez o site possa ser otimizado"): **imagens e cache**. Versão .webp ao
  lado das 43 fotos de produto e do poster do vídeo (3,4 MB → 1,4 MB; o `WebpResourceResolver` já entrega a .webp na
  mesma URL para quem aceita). A caveira do hero e o avatar do dashboard leem `img/caveira-particulas.png` (310 px,
  35 KB / 27 KB em webp) em vez da `brand/caveira-marca.png` de 377 KB. `/css/**` e `/js/**` (sempre chamados com
  `?v=`) com cache de 30 dias e `/brand/**` de 7 dias (`ImagensWebConfig`; antes não mandavam Cache-Control).
  Teste: `ImagensWebpTests`. Branch `feat/claude-otimiza-imagens`.

- 2026-12-26 — Claude (prévia aprovada pelo Thiago): **"Como funciona o orçamento" virou timeline** na home: 5 bolinhas
  numeradas ligadas por uma linha; clicar abre o cartão do passo, as anteriores ficam marcadas e a linha em degradê
  avança até a aberta; selecionada com degradê diagonal uniforme e brilho (pedido dele); "Anterior/Próximo" e setas do
  teclado (padrão de abas, `role=tab`). Sem JS a lista dos 5 passos aparece como antes. `js/processo-orcamento.js`,
  `paginas/home.css`, `berzerk.html`. Junto: **login no celular** ocupa a altura da tela (o `ajustes-globais` zerava o
  `min-height`) com o painel da luz mais alto (38svh, 260–340px), para o rodapé não aparecer no meio da tela; vale
  também para esqueci/redefinir senha (mesma classe `pg-login`). Criar conta sem mudança. Branch
  `feat/claude-timeline-orcamento-login`.

## 5. Ritual obrigatório para todo agente em cada tarefa

### Antes de editar
- [ ] Ler este `AGENTS.md` inteiro.
- [ ] Identificar a fase e o item correspondente.
- [ ] Conferir se já está concluído; se estiver, não reimplementar.
- [ ] Inspecionar o código e testes atuais para localizar o ponto correto da alteração.
- [ ] Definir critérios de aceite e testes antes de codificar.

### Depois de editar
- [ ] Executar testes específicos e, quando possível, a suíte completa.
- [ ] Revisar diff para detectar alterações não relacionadas.
- [ ] Atualizar este plano: status, histórico, evidências e arquivos afetados.
- [ ] Atualizar documentação técnica relacionada.
- [ ] Confirmar que `AGENTS.md` foi preservado.

### Regra de encerramento da tarefa
A resposta final do agente deve informar: o que foi feito, quais itens do plano mudaram de
status, quais testes foram executados e quais limitações permanecem. Se não houve validação,
deve dizer explicitamente que a etapa está implementada, mas ainda não concluída.




2026-12-21 — Estrutura de condição de seminovo/outlet: campos opcionais inicialmente vazios em Configurações, blocos condicionais na página de detalhes e estilo discreto. Nenhum texto comercial, revisão ou garantia é presumido. Classificação usa `Produto.tipo == Seminova` e `Produto.outlet`; preço/desconto/cadastro não alterados. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE; testes e CI não executados. Branch `feat/chatgpt-condicao-seminovo`.


2026-12-21 — Protótipo comercial: os textos padrão de seminovo/outlet são exemplos fictícios para apresentação visual ao cliente. Revisões, condição e prazo são ilustrativos e devem ser substituídos por informações reais antes de publicar. Não interpretar como registro de inspeção ou política vigente.


- 2026-12-21 — Protótipo da seção de trabalhos entregues: inclusão na home de três cards com imagens já existentes de peças impressas, textos editáveis em Admin > Configurações > Textos e aviso explícito de conteúdo demonstrativo. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (CI e revisão visual pendentes). Branch `feat/chatgpt-prova-social-prototipo`. Antes do lançamento, substituir imagens/textos por trabalhos reais e obter autorização de publicação dos clientes; ver `docs/CHECKLIST-PRE-LANCAMENTO.md`.

- 2026-12-21 — Login e criar conta em degradê (Muse, branch `feat/muse-login-degrade`): estilo da referência aprovada pelo Thiago ("gostei da tela de login") — página escura dividida 55/45, painel com cantos arredondados em degradê ciano → azul vivo → marinho/preto com grão fino, logo, título, subtítulo e stepper de 3 passos da loja (ativo branco); formulário sem cartão à direita, campos escuros sem borda, CTA branco sólido, mobile com painel compacto no topo. Só visual/estrutura: autenticação e cadastro reais mantidos, erros/ajudas preservados; sem botões sociais (não há login Google/Apple no backend) e sem "lembrar de mim" (não há remember-me configurado) para não fingir função. Arquivos: `templates/login.html`, `templates/criar-conta.html`, `css/paginas/conta.css` (escopo `.login-degrade`), `v=20261221-login-degrade`. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE (CI: 586 testes verdes, um job falhou em etapa transitória e foi reexecutado; prints 390px/1440px pendentes).

- 2026-12-21 — Hero glass da home sem banners (Muse, branch `feat/muse-hero-glass`, pedido do
  Thiago após aprovar a prévia: "ficou massa implemente ao site, e remova os banners"): na 1ª
  página da home sem filtros, o carrossel de banners de campanha saiu e entrou hero em tela
  cheia com a imagem azul "SUAS IDEIAS EM 3D" enviada pelo Thiago (recortada sem a barra/HUD
  "3D STUDIO" da referência, 1120×546) e a barra da loja flutuante em vidro fosco
  (`.barra-glass` em `css/base.css`: blur/backdrop-filter com fallback, fixa ao rolar e com
  fundo mais fechado sobre conteúdo claro via classe `.rolou` do `jshome.js`). Na barra: só o
  nome CAVEIRA 3D (wordmark, sem a caveira), links Início/Impressoras/Filamentos/Peças/Outlet/
  Sobre (somem ≤1080px, viram menu lateral), barra de pesquisa visível em vidro ligada à busca
  real (`formBusca`, placeholder padrão "Buscar impressoras, filamentos…" com migração do
  padrão antigo salvo no painel), favoritos, carrinho e botão ciano "Pedir orçamento" (some
  ≤680px, fica no menu; nesse tamanho a pesquisa ganha linha própria dentro do vidro). Avisos
  da loja viram pílula glass no rodapé do hero; faixa de microtexto e faixa de confiança seguem
  abaixo do hero. Coleções, Outlet, busca/filtros e página 2+ mantêm barra de anúncios + barra
  branca atuais. **Banners removidos só da exibição na home**: campanhas continuam cadastráveis
  em Admin > Configurações > Campanhas e coleções, páginas `/colecao/...` e faixa de coleção
  intactas, fragmento `banner-novidades`/`js/hero.js` preservados sem uso na home. A imagem vai
  em `static/img/hero-suas-ideias-3d.svg` com o JPEG otimizado (91 KB, q84) embutido em base64
  (arquivo de texto de 123 KB) porque o conector do GitHub das IAs só empurra UTF-8, sem
  binário; origem/direito de uso a confirmar ou substituir por arte própria antes do lançamento
  (item novo no `docs/CHECKLIST-PRE-LANCAMENTO.md`). Arquivos: `templates/berzerk.html`,
  `css/base.css`, `css/paginas/home.css`, `static/jshome.js` (v=19), `fragments/css.html`
  (`v=20261221-hero-glass`), `CatalogoPersonalizacao.java`, `PersonalizacaoService.java`,
  teste `ConfiguracoesCampanhasTelaTests`. Status: 🟡 IMPLEMENTADO — VALIDAÇÃO PENDENTE
  (CI e prints 390px/1440px claro/escuro).

- 2026-12-21 — Claude (pedido do Thiago: "muito botão redundante, muita informação desnecessária" no login e no
  cadastro): o painel em degradê ficou só com a logo e o título (saíram o subtítulo e os 3 passos "Crie sua conta /
  Escolha... / Imprima...", que no login nem faziam sentido); o formulário perdeu o título repetido ("Entrar"/"Criar
  conta", o botão já diz), o subtítulo e o "Voltar para a loja" (a logo leva para a loja). O WhatsApp flutuante não
  aparece nessas duas telas (cobria o olho da senha) e, no celular, os campos ganharam 32px de lateral para a aba
  Preferências não cobrir a borda. Chaves sem uso tiradas de Configurações › Textos (`pg.login.h2`, `pg.login.voltar`,
  `pg.criarConta.h2`, `pg.criarConta.voltar`). Esqueci/Redefinir senha não mudaram. CSS em `paginas/conta.css`,
  `v=20261221-login-enxuto`. Teste: `PersonalizacaoServiceTests` (chave de exemplo trocada para `pg.login.btnEntrar`).
  Status: 🟢 CONCLUÍDO E VALIDADO (CI verde `98eb885`; prints 390px de login e cadastro conferidos; merge PR #71). Branch `feat/claude-login-enxuto`.
- 2026-12-21 — Claude (pedido do Thiago: "hero section bugada" no celular e "verifique toda informação redundante e
  desnecessária, remova da página principal"): **hero do celular** sem a altura fixa que deixava um vão azul em cima da
  imagem: a imagem fica inteira logo abaixo da barra glass e a pílula de avisos (frete) vem embaixo dela, numa linha e
  sem a faixa cinza do degradê para o fundo claro. **Home enxuta**: saíram a faixa azul de microtexto (cidade, categorias
  e "WhatsApp: apenas mensagens", repetidos no menu, no hero e na seção da loja), a seção "Trabalhos entregues" (exemplos
  demonstrativos com as mesmas fotos dos produtos), o "manifesto" (repetia o slogan que já está em "Venha nos visitar"),
  a frase longa de avaliação, o parágrafo de enchimento da visita (fica "Dentro do Willi Garden Mall.") e o botão "Chamar
  no WhatsApp" da chamada final (o flutuante já faz isso; fica só "Pedir orçamento"). Chaves sem uso tiradas de
  Configurações › Textos (`geral.trabalhos*`, `geral.avaliacaoTexto`) e o CSS dessas seções removido de `paginas/home.css`
  e `ajustes-globais.css`. Os carrosséis de produto (Novidades e por categoria) e a grade não mudaram. `v=20261221-home-enxuta`.
  No celular (até 820px), "Venha nos visitar" ocupa só a altura do vídeo (pedido do Thiago): coluna do vídeo em 44%,
  ficam título, endereço, horário e "Como chegar" (kicker, slogan, shopping e "Avalie-nos" aparecem a partir do tablet).
  Status: 🟢 CONCLUÍDO E VALIDADO (CI verde `052fa3b`; prints 390/360px e 1440px conferidos; merge PR #72). Branch `feat/claude-hero-mobile`.

- 2026-12-22 — Claude (pedido do Thiago: "cheque a página inteira buscando por textos desnecessários e elementos que só
  poluem a página, capricha na versão mobile da Hero Section"): **hero do celular** com a imagem grande (85vw, de 280 a
  420px) sob a barra glass, que fica por cima do topo da imagem como no desktop; 64px acima deixam "Suas ideias em 3D"
  abaixo da barra e o corte em `object-position: 76%` mantém o texto inteiro de 360 a 680px; a base da imagem se funde
  no azul (`mask-image`) e a pílula de avisos fica logo abaixo. **Home sem o carrossel "Novidades"** (repetia os produtos
  dos carrosséis por categoria e da grade; saem também `ProdutoService.novidades` e `ProdutoRepository.maisRecentes`, que
  só ele usava). Faixa de vantagens compacta no celular (ícone ao lado do texto), chamada final sem o kicker "■ Orçamento
  de impressão" (repetia o título) e sem os vãos extras antes e depois de "Venha nos visitar". Parcelamento nos cards
  não mudou (é opção do painel). Teste: `MelhoriasCatalogoTests`. `v=20261222-home-polimento`.
  Status: 🟢 CONCLUÍDO E VALIDADO (CI verde; prints 390/1440px claro e escuro conferidos; merge PR #73). Branch `feat/claude-home-polimento`.
- 2026-12-22 — Claude (pedido do Thiago, prévia aprovada por ele): no celular (até 680px) o hero usa a imagem 4:3
  enviada por ele (`static/img/hero-suas-ideias-3d-mobile.webp`, 1152×864, via `<picture>`/`<source media>` em
  `berzerk.html`) cobrindo o hero inteiro, atrás da barra glass e da pílula de avisos, que fica por cima da mesa da
  impressora. Altura `clamp(440px, 133vw, 600px)` e `object-position: 77% 50%` mantêm "Suas ideias em 3D" inteiro e
  abaixo da barra de 360 a 680px. Desktop sem mudança (imagem larga). `v=20261222-hero-mobile-4x3`. Direito de uso da
  imagem continua no `docs/CHECKLIST-PRE-LANCAMENTO.md`. Branch `feat/claude-home-polimento` (PR #73).
- 2026-12-22 — Claude (pedido do Thiago, prévia aprovada): cards de produto dos carrosséis da home um pouco menores:
  celular 56% da largura (era 68%), tablet ~3,6 por vez (era 3), desktop 5 + parcial do próximo (era 4). Só
  `paginas/home.css`; grade de produtos e outras páginas sem mudança. `v=20261222-cards-menores`. PR #73.
