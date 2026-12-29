# UX/UI Premium — Caveira 3D

Guia prático para qualquer IA (principalmente o **Claude**, executor visual do
projeto) deixar o site com cara de profissional premium **sem redesenhar tudo de
uma vez** e sem quebrar o que já funciona. Pedido do Thiago em 2026-12-21:
"ensina meu Claude a fazer uso das regras de UX/UI pra deixar o site com cara de
profissional. Quero um modelo premium."

Leia junto com o `AGENTS.md` (regras do repo e do CSS por página) e o
`docs/COORDENACAO-IAS.md` (fluxo, branches, PRs). Em conflito: o `AGENTS.md`
manda no código, este guia manda nas decisões visuais.

## O que "premium" significa aqui

Premium não é mais efeito, mais cor ou mais animação. É o contrário:

1. **Hierarquia clara** — em cada tela, uma coisa manda (o produto, o preço, o
   botão de comprar) e o resto obedece. Se tudo grita, nada é premium.
2. **Respiro consistente** — espaçamentos repetidos de uma escala curta, nunca
   valores avulsos ("margin-top: 13px" aqui, "17px" ali).
3. **Alinhamento rigoroso** — bordas esquerdas alinhadas, grades regulares,
   textos que começam na mesma linha. Desalinhamento de 2px é o que mais entrega
   amadorismo.
4. **Consistência** — mesmo botão, mesmo raio, mesma sombra, mesmo tom em todas
   as telas. Componente novo nasce do componente existente, não do zero.
5. **Contenção** — menos elementos, melhor executados. Antes de adicionar,
   pergunte o que dá para tirar. Um selo bem feito vale mais que cinco.
6. **Foto e tipografia carregam o luxo** — imagem real, grande e bem cortada +
   título com presença valem mais que qualquer gradiente.

Regra de bolso: se uma mudança visual não melhora hierarquia, respiro,
alinhamento, consistência ou confiança, ela não é premium — é ruído.

## Direção Versão G em mescla com o site atual (estrutura, não só cor)

Reclamação do Thiago em 2026-12-21: "a aparência do site não ficou
semelhante ao design que você propôs". O PR #66 trocou os tokens da
paleta, mas a prévia aprovada é uma **estrutura**, e é ela que manda:

1. **Hero tipográfico gigante** — título display em escala fluida
   (clamp mobile→desktop, até ~132px), caixa alta, linha curta, ponto
   final em degradê azul→ciano, subtítulo pequeno e um CTA azul vivo.
2. **Faixa horizontal em degradê com microtexto** logo abaixo do hero
   (cidade, categorias, contato), texto branco só sobre o azul vivo.
3. **Títulos de seção enormes** terminados em ponto de acento em degradê.
4. **Cards foto + texto pequeno**, alinhados à esquerda, cantos retos,
   preço no azul vivo; desconto continua vermelho.
5. **Citação grande com barra vertical de acento** — sem depoimento
   inventado: usar slogan/manifesto confirmado até haver prova real.
6. **Seção final inteira colorida** (azul/degradê) com chamada gigante
   e contato (WhatsApp/orçamento), antes do rodapé.
7. **Respiro e contenção**: muito branco (60%), azul vivo (30%),
   ciano só como acento grande/decorativo (10%), nunca texto pequeno.

Quem mexer no visual compara com a prévia antes de abrir PR: trocar só
cor/token não é implementar a Versão G.

## Base atual do projeto (não invente tokens)

Estes são os tokens e componentes que **existem hoje** no código. Use-os; não
crie variáveis novas sem necessidade real e registro no PR.

### Cores (`static/css/base.css`, `:root`)

Paleta vigente desde 2026-12-21, por decisão do Thiago: **Versão G**
("startup de produto claro", regra 60/30/10 da referência de paletas SaaS
com azul que ele enviou) — fundo branco/claríssimo 60%, azul vivo 30% e
acento ciano com degradê azul→ciano 10%, só em destaque decorativo. Ele
comparou sete prévias (preto+limão, clara invertida, azul-marinho no claro
e as três paletas SaaS) e escolheu a G: "versão G, implemente no projeto".

| Variável | Valor | Uso |
| --- | --- | --- |
| `--bg` | `#FFFFFF` | fundo geral (branco, os 60%) |
| `--tile` | `#E8EFFF` | fundo de foto/card (`.produto-media`) |
| `--ink` | `#07142E` | texto principal (marinho quase preto) |
| `--primary-color` | `#2B5CFF` | azul vivo da marca (os 30%), **editável no painel**; branco sobre ele = 5,15:1 (AA) |
| `--primary-contrast` | `#FFFFFF` | texto sobre a cor principal |
| `--acento-ciano` | `#22B8F0` | acento (os 10%): ponto de título, faixa, barra — **nunca texto pequeno sobre claro** (2,29:1) |
| `--acento-gradiente` | azul→ciano | fio/faixa decorativa e ponto dos títulos de seção |
| `--primary-escura` | derivado via `color-mix` | superfícies grandes (menu, rodapé, visita): sobre o azul vivo puro o texto secundário cairia para ~2,9:1 |
| `--primary-soft` / `--primary-faint` | derivados via `color-mix` | texto secundário sobre fundo escuro |
| `--primary-line` / `--primary-line-forte` | derivados via `color-mix` | linhas/bordas sobre fundo escuro |
| `--primary-hover` | derivado via `color-mix` | hover **escurece** a primária (clarear derrubaria o contraste do branco) |
| `--muted` | `#52637F` | texto secundário sobre fundo claro (6,09:1 sobre branco) |
| `--line` | `#D7E1F5` | bordas e divisórias sobre fundo claro |
| `--soft` | `#EEF3FF` | fundo suave de campo/painel |

Tema escuro da Versão G: marinho profundo (`--bg #050B1D`, `--tile #0E1B3D`,
`--soft #0B1730`, `--muted #AEC1FF` = 11,07:1 sobre o fundo), com o mesmo
azul vivo e ciano de acento. Selo/porcentagem de desconto continua
**vermelho** (`--vermelho-desconto #D32F2F`, decisão anterior do Thiago) e
verde é só WhatsApp/sucesso.

Regras:

- **Nunca fixe cor que o painel pode trocar.** Botão, barra e rodapé usam
  `--primary-color`/`--primary-contrast` e os derivados `--primary-*`. Cor fixa
  nova só para estado semântico (erro, sucesso) e mesmo assim reaproveitando o
  que já existe (ex.: `#b3202a` erro, `#2f7a4b` sucesso em `.avise-me-*`).
- A paleta é a Versão G acima: branco + azul vivo + ciano de acento. Não
  introduza outra cor de destaque (verde, roxo, laranja) sem decisão do
  Thiago. O verde do WhatsApp, o vermelho do desconto/coração
  (`.btn-favorito.ativo`) são exceções semânticas, não paleta.
- Sobre fundo escuro, texto secundário é `--primary-soft`; `--primary-faint` é
  só para o menor nível (rodapé base). Se precisar de mais contraste, suba de
  nível, não invente um cinza novo.
- Tema noturno: os blocos gerados em `ajustes-globais.css` (entre
  `MODO NOTURNO GERADO ... BEGIN/END`) **não se editam à mão**. Toda cor nova
  precisa funcionar nos dois temas — confira o print escuro antes de entregar.

### Tipografia

- `--font-display: 'Anton', Impact, 'Arial Narrow', sans-serif` — títulos de
  impacto, banner, nome grande do rodapé (`.rodape-nome-grande` usa
  `clamp(38px, 6vw, 64px)`). Anton é condensada e pesada: use pouco, grande e
  com respiro. Nunca para texto corrido, preço ou botão pequeno.
- `--font-body: 'Montserrat', Arial, sans-serif` — todo o resto.
- Escala recomendada para trabalho novo (o site hoje usa muitos tamanhos
  avulsos entre 11px e 15px; **não crie tamanhos novos fora desta escala**):

  | Papel | Tamanho | Peso | Observação |
  | --- | --- | --- | --- |
  | Display (banner/rodapé) | `clamp(38px, 6vw, 64px)` | Anton 400 | caixa-alta, `line-height: 1` |
  | Título de seção | 24–32px | 800 | caixa-alta só com `letter-spacing` |
  | Título de card/produto | 14–15px | 500–600 | como `.produto-card h3` |
  | Corpo | 14–16px | 500 | `line-height: 1.5` |
  | Secundário | 13px | 500 | `--muted`, ex.: `.parcelamento` |
  | Rótulo/selo | 11–12px | 800 | caixa-alta + `letter-spacing: .06em–.18em` |

- Caixa-alta é tempero: selo, botão e título curto. Frase longa em caixa-alta
  cansa e perde o premium. Se passar de ~4 palavras, caixa normal.
- Comprimento de linha de texto corrido: no máximo ~65–75 caracteres
  (`max-width` em `ch` ou px equivalente). Texto institucional esticado na
  largura inteira da tela é anti-premium.
- Preço é informação, não decoração: `.preco` (600, 17px) manda, preço antigo
  (`.preco-antigo`) e parcelamento (`.parcelamento`) obedecem. Não inverta.

### Espaçamento, raio e sombra

- Escala de espaçamento para trabalho novo: **4, 8, 12, 16, 24, 32, 48, 64px**.
  Margem/padding/gap fora da escala precisa de justificativa no PR.
- Raios que já existem e devem ser repetidos: **4px** botão/campo
  (`.btn-comprar`), **6px** foto/card (`.produto-media`), **pílula** com raio
  derivado da altura (busca, chips — ver "Proporção" abaixo), **50%** botão
  redondo de ícone (`.btn-favorito`). Não introduza raio novo (7px, 10px, 14px
  avulsos) num componente isolado; se um componente novo pede outro raio, ele
  provavelmente deve reusar um existente.
- Sombra é rara neste site — e é assim que fica premium. Use sombra só para
  elemento que flutua de verdade (`.btn-favorito`, gavetas, flutuantes), suave
  e curta (referência atual: `0 2px 8px rgba(0,0,0,.16)`). Card de produto não
  tem sombra: quem separa é o fundo `--tile` e o respiro da grade.
- Borda: 1px em `--line` sobre claro, `--primary-line` sobre escuro. Borda
  grossa ou colorida só como acento deliberado (ex.: `.busca-corrigida`).

## Proporção em botões, pílulas e selos ("bonito é conta")

Regra incorporada a pedido do Thiago (2026-12-22), a partir do reel do
@josecarlosamorim.ai sobre proporção em UI (metodologia creditada no reel ao
@ariakitjs): sem regra de proporção, cada componente erra 1–2px e a tela
inteira passa a sensação de "tem algo errado" sem ninguém saber o quê. A
correção é dar conta ao CSS — **o raio sai da altura, o respiro sai do raio,
o ícone fica no centro óptico da ponta**.

### As contas

1. **Raio derivado da altura.** Numa pílula de altura `H`, o raio é
   `r = H / 2`. Declare a altura uma vez e derive o resto:

   ```css
   .exemplo {
       --botao-altura: 48px;
       --botao-raio: calc(var(--botao-altura) / 2);   /* 24px */
       min-height: var(--botao-altura);
       border-radius: var(--botao-raio);
       padding-inline: var(--botao-raio);
   }
   ```

   `border-radius: 999px` sozinho não muda o desenho (o navegador limita o
   raio a metade da altura), mas quebra qualquer conta derivada dele — foi
   esse o erro do reel. Em componente de altura fixa, use a variável; 999px
   só fica em selo de altura automática, onde nenhuma conta deriva do raio.
2. **Respiro lateral do texto sai do raio.** A curva da ponta "come" os
   cantos: a área comida em cada ponta é `2r²(1 − π/4)`, o que equivale a
   uma faixa de `≈ 0,215 × r` a menos de respiro visual. Então
   `padding-inline ≈ respiro visual desejado + 0,215r`. Na prática, com o
   respiro desejado em torno de `0,8r`, o atalho que fecha a conta é
   **`padding-inline ≈ r`** (aceitável entre `r − 4px` e `r + 2px`).
   Padding lateral avulso sem relação com a altura (ex.: 14px numa pílula de
   44px, raio 22px) deixa o texto visualmente colado na curva.
3. **Ícone na ponta fica no centro do semicírculo.** O centro do ícone
   coincide com o centro da ponta redonda:
   `padding do lado do ícone = r − (tamanho do ícone / 2)`.
   Exemplo real da busca glass: altura 44px (`r = 22px`), lupa de 18px →
   padding direito de `22 − 9 = 13px`. Com ícone + texto, o lado do ícone
   usa esta conta e o lado do texto usa a conta 2 — os dois paddings são
   diferentes de propósito, não é erro.
4. **Elemento interno concêntrico.** Pílula dentro de pílula (contador,
   botão "×", knob de interruptor): `raio interno = raio externo − inset`,
   e o inset é o mesmo em volta. Exemplos que já fecham no site: o "×" de
   24px dentro da `.filtro-tag` de 36px (inset direito de 6px =
   18 − 12) e o knob de 22px do interruptor `.cfg-sw` de 28px de altura
   (inset de 3px = 14 − 11). Se o inset não bate com a conta, a curva
   interna parece torta mesmo com tudo "alinhado" na grade.
5. **Alturas de uma escala curta.** Chip pequeno 32px, chip/aba 40px,
   padrão e alvo de toque 44px, ação primária 48px, hero 52px. Botões da
   mesma fileira/bloco têm **a mesma altura** — primário e secundário lado a
   lado diferindo 2px é exatamente o erro que esta regra existe para pegar.
   Ao mudar a altura num breakpoint, mude `--botao-altura` e deixe raio e
   respiro acompanharem; não ajuste cada valor na mão.

### Exemplo numérico completo

Botão primário com ícone, altura 48px: `r = 24px`, ícone de 20px à
esquerda, texto à direita.

- `border-radius: 24px` (não 999px);
- padding esquerdo `24 − 10 = 14px` (centro do ícone sobre o centro da
  ponta), `gap: 8px` entre ícone e texto;
- padding direito `≈ 24px` (respiro de ~19px + correção da curva de
  `0,215 × 24 ≈ 5px`);
- no celular, se a altura cair para 44px, só `--botao-altura` muda:
  raio 22px, padding esquerdo 12px, direito ≈ 22px.

### Checklist de proporção (revisão de botão/pílula/selo)

- [ ] Altura declarada uma vez (`--botao-altura`) e raio derivado dela?
- [ ] `padding-inline` do texto ≈ raio (entre `r − 4px` e `r + 2px`)?
- [ ] Ícone na ponta com o centro no centro do semicírculo
      (`padding = r − ícone/2`)?
- [ ] Elemento interno concêntrico (`raio interno = raio externo − inset`)?
- [ ] Altura dentro da escala (32/40/44/48/52) e igual à dos vizinhos da
      mesma fileira?
- [ ] Breakpoint muda a altura pela variável, sem valores avulsos novos?

## As 7 regras da tela que não grita (reel @theecommguy)

Referência trazida pelo Thiago em 2026-12-28: reel do @theecommguy
redesenhando a página de acompanhamento de pedido. Tese: **para de fazer
todo botão ser primário**. Vale para qualquer tela/card do site, não só
pedidos — vasculhe cada página e veja onde se aplica.

1. **Um botão principal por tela/card** — a ação que importa agora
   (pagar o Pix, acompanhar, finalizar compra). Secundárias discretas ou
   atrás de "Mais ações", a um toque de distância, nunca competindo em
   tamanho/cor com a principal.
2. **Linguagem humana** — nada de código técnico, status cru ou sigla de
   sistema ("IN_TRANSIT_02" vira "A caminho"). Se houver data real no
   sistema, diga como gente ("chega quinta"); sem dado real, não invente.
3. **Progresso visível** — processo em etapas mostra a trilha
   (Recebido → Pago → Preparando → A caminho → Entregue), com a etapa
   atual marcada. Vale para pedido, checkout e orçamento.
4. **Foto real do item** — onde há produto/pedido, a foto dele, nunca
   ícone genérico de caixa.
5. **Nomes antes de números** — título do card é o nome do produto;
   código do pedido, ID e SKU são secundários, em texto menor.
6. **Sem botão repetido** — nada de "Ver detalhes" em todo card se o
   título/card já leva ao mesmo lugar: título clicável com chevron.
7. **Cor só no que importa** — etiqueta colorida só onde pede atenção
   (aguardando pagamento, erro, prazo vencendo). Status normal é texto
   neutro. Desconto continua vermelho e ação azul — são o padrão da loja,
   não grito.

### Checklist das 7 regras (revisão de tela/card)

- [ ] Um único botão principal, e é a ação que importa agora?
- [ ] Secundárias discretas ou atrás de "Mais ações"?
- [ ] Nenhum código/status técnico visível para o cliente?
- [ ] Processo em etapas com trilha de progresso e etapa atual marcada?
- [ ] Foto real onde há item; nome do produto antes de código/ID?
- [ ] Nenhum botão repetido levando ao mesmo destino do card/título?
- [ ] Cor de destaque só onde pede atenção de verdade?

## As 10 regras de animação (reel @theecommguy)

Segunda referência do mesmo autor, trazida pelo Thiago em 2026-12-28
("aplica lá"): como a interface se move. Tokens em `ajustes-globais.css`
(seção Motion): `--mo-ease` (saída suave), `--mo-inout`, `--mo-entra`
(.24s), `--mo-sai` (.15s), `--mo-mola` (só deleite).

1. **Cascata** — listas/grades entram em onda, ~50ms entre itens, com
   teto (8º em diante mesmo atraso) pra não virar espera.
2. **Dropdown em 150–250ms** — mais lento, a UI parece "pensando".
3. **Saída mais curta que entrada** — ninguém assiste algo indo embora
   (toast, acordeão, gaveta).
4. **Popover/modal nasce em scale(.95)**, nunca do zero, com origem no
   ponto que o chamou.
5. **Squash & stretch** — knob de switch estica enquanto desliza.
6. **Antecipação** — mini recuo antes do movimento/clique grande.
7. **Follow-through** — contêiner chega, conteúdo assenta logo depois.
8. **Arco, não reta** — o que é arremessado (peça voando pra sacola)
   viaja em arco; reta é robô.
9. **Ease-in-out** pro que se move na tela; saída suave pra entrada.
10. **Sem bounce no cotidiano** — mola só em deleite (favorito,
    contador da sacola); menu, diálogo e navegação não quicam.

Tudo respeita `prefers-reduced-motion` e o interruptor de acessibilidade
"reduzir animações": estado final direto, sem movimento.

### Checklist das 10 regras (revisão de animação)

- [ ] Lista/grade entra em cascata de ~50ms, com teto?
- [ ] Dropdown/menu abre em 150–250ms?
- [ ] Saída mais curta que a entrada correspondente?
- [ ] Popover/modal nasce em .95, com origem certa?
- [ ] Switch com squash; clique grande com antecipação?
- [ ] Deslocamento em arco e ease-in-out onde se move?
- [ ] Bounce só em deleite, nunca em navegação/diálogo?
- [ ] Reduced-motion e acessibilidade desligam tudo?

## Componentes

### Botões

- Primário: `.btn-comprar` (fundo `--primary-color`, texto
  `--primary-contrast`, 800 12px caixa-alta, raio 4px). Secundário:
  `.btn-secundario` (branco, borda, inverte no hover). **Uma ação primária por
  tela/bloco**; o resto é secundário ou link.
- Estados obrigatórios em todo botão/link clicável: repouso, `:hover` (só onde
  há mouse — proteja com `@media (hover: hover)` quando o hover desloca algo),
  `:focus-visible` (contorno visível, ver Acessibilidade), `:active` (resposta
  imediata ao toque) e desabilitado (opacidade reduzida + `cursor: not-allowed`,
  sem sumir com o texto).
- Área de toque mínima: **44×44px** para qualquer alvo principal. Hoje
  `.btn-favorito` tem 38px e `.menu-btn` 40px — ao mexer neles, suba para 44px
  sem aumentar o desenho (padding/área clicável maior que o ícone).
- Texto de botão diz a ação e o destino: "Adicionar ao carrinho", "Pedir
  orçamento", "Como chegar". Nunca "Clique aqui", "Enviar" sozinho ou "OK".
- Botão que processa (checkout, orçamento) mostra estado de carregando e
  bloqueia clique duplo; ao terminar, confirma com mensagem, não só some.

### Cards de produto

- Estrutura atual: `.produto-card` + `.produto-media` (foto 4/5, `object-fit:
  cover`, fundo `--tile`, raio 6px), `.badge-desconto` no canto, coração
  `.btn-favorito`, título, `.preco`, `.parcelamento`.
- Foto é o elemento premium do card: mesma proporção em todos os cards da
  grade, sem faixa vazia, sem distorcer. Ilustração genérica derruba o premium
  mais que qualquer CSS — foto real é prioridade de conteúdo (Fase 2 do plano).
- Hover atual (zoom leve da foto, troca frente/costas quando há foto) é o
  teto: não adicione sombra forte, borda colorida ou salto do card no hover.
- Título com no máximo 2 linhas (corte com reticências), preço alinhado entre
  cards vizinhos mesmo com títulos de alturas diferentes.
- Selo: um por card, curto ("-10%", "Seminovo", "Outlet"). Dois selos brigando
  no mesmo canto = cara de liquidação barata.

### Formulários

- Label visível sempre (placeholder não é label), acima do campo, 13–14px,
  peso 600. Campo com altura mínima de 44px, raio 4px, borda `--line`, fundo
  branco ou `--soft` consistente com a tela.
- Foco do campo: borda `--ink` ou contorno `:focus-visible` — nunca remover o
  foco sem substituir por algo igualmente visível.
- Erro: mensagem ao lado/abaixo do campo, em linguagem humana ("Arquivo acima
  de 10 MB — compacte em ZIP ou mande pelo WhatsApp"), cor de erro + texto
  (nunca só cor). O que a pessoa digitou **não se perde** ao voltar com erro.
- Sucesso: confirmação explícita do que aconteceu e do próximo passo (prazo de
  resposta do orçamento, número do pedido), não só uma cor verde.
- No celular, campo de texto com `font-size` de pelo menos 16px evita o zoom
  automático do iOS; se o desenho pede menor, compense e teste no aparelho.

### Navegação, menu e rodapé

- Barra do topo (`.barrabranca`, sticky com blur) recolhe ao rolar para baixo
  e volta ao rolar para cima — mas **nunca esconde busca/carrinho de quem está
  comprando**: não recolhe com menu/carrinho aberto, busca focada ou no admin.
- Menu lateral: poucos grupos, nomes do cliente ("Impressoras", "Filamentos",
  "Peças 3D"), nada de despejar todas as marcas/categorias de uma vez. Filtro
  mora na barra do catálogo, não no menu.
- Logo clicável volta para a home em todas as páginas, com `:focus-visible`.
- Rodapé (`.rodape`): fundo `--primary-color`, nome/slogan com presença,
  colunas com títulos em rótulo (800 11px, `letter-spacing: .18em`), links com
  área de toque generosa. Rodapé não é depósito de links: se não ajuda a
  comprar ou confiar, não entra.
- Botões flutuantes (WhatsApp, voltar ao topo, Preferências) numa pilha só,
  sem se sobreporem em nenhuma página nem cobrirem o botão de comprar no
  celular. Confira no print de 390px.

### Banners e seções

- Um banner = uma mensagem + uma ação. Título curto em Anton, subtítulo em
  Montserrat, botão único. Texto sobre foto exige contraste garantido
  (sombra/escurecimento atrás), nunca "torcer para ler".
- Seção nova entra com título, respiro vertical da escala (48–64px no desktop,
  32px no celular) e largura máxima alinhada com o resto da página
  (referência atual: 1440px no rodapé). Seção colada na anterior sem respiro
  parece erro, não economia.

## Feedback e motion

- Transição padrão: **150–250ms** para hover/estado, até **400–500ms** para
  abertura de gaveta/acordeão e troca de foto (referências atuais: `.15s` nos
  botões, `.5s` no zoom da foto do card). Mais que isso parece lento; instantâneo
  demais parece seco.
- Anime `transform` e `opacity`, não `width`/`height`/`margin` (evita tremida
  de layout). Acordeão `<details>` animado só onde o navegador suporta, sem
  quebrar onde não suporta.
- **`prefers-reduced-motion: reduce` é obrigatório** em toda animação nova —
  o projeto já faz isso em vários lugares (`.btn-favorito`, motion.js, rodapé
  impressora). Com movimento reduzido: sem deslocamento, sem loop, estado final
  direto.
- Carregamento: se algo demora, mostre que está carregando (skeleton no formato
  do conteúdo ou indicador no botão). Tela branca/parada sem sinal = quebrado.
- Nada de animação que atrase ou esconda a compra: preço, botão e formulário
  aparecem de imediato; animação de entrada (reveal) é só para bloco decorativo
  abaixo da dobra, e nunca deixa conteúdo invisível se o JS falhar.
- Loop infinito só com propósito e pausa respeitando movimento reduzido
  (exemplo aceito: cabeçote da impressora no rodapé). Piscar, girar e flutuar
  sem motivo é anti-premium.

## Responsivo — celular primeiro

- A maioria do tráfego de loja é celular: desenhe e confira **390px primeiro**,
  depois 1440px. Os prints do CI já cobrem os dois — olhe os dois antes do PR.
- Breakpoints: o CSS atual tem muitos valores históricos (480, 600, 620, 640,
  700, 760, 800, 900, 1000...). Para trabalho novo, prefira os que já mandam no
  layout: **640px** (grade de produtos 2→3 colunas), **760px** e **900px**
  (estruturas maiores). Não crie breakpoint novo para um componente só sem
  registrar o porquê.
- Nada de rolagem horizontal, texto cortado ou botão fora da tela em 390px.
  Nome de produto, preço e e-mail longos quebram linha (`overflow-wrap`) em vez
  de estourar o card.
- Alvo de toque ≥ 44px, espaçamento entre alvos vizinhos ≥ 8px. Hover não
  existe no toque: nenhuma informação essencial pode depender de passar o mouse.
- Grade de produtos: 2 colunas no celular (atual), respiro consistente; card
  não vira lista de 1 coluna só porque a tela é pequena, salvo decisão registrada.

## Acessibilidade (faz parte do premium)

- Contraste mínimo WCAG AA: **4.5:1** para texto normal, **3:1** para texto
  grande (≥ 24px ou 19px negrito) e elementos de interface. `--muted` sobre
  `--bg` e `--primary-soft` sobre `--primary-color` são os pares de risco:
  confira antes de usar em texto pequeno.
- Foco visível em tudo que é clicável: o padrão do site é
  `:focus-visible { outline: 2px solid var(--ink); outline-offset: 2px }`.
  Nunca `outline: none` sem substituto equivalente.
- Toda imagem informativa tem `alt` que descreve o produto/cena; imagem
  decorativa tem `alt=""`. Alt não é nome de arquivo nem repete o título ao lado.
- Botão só de ícone (coração, menu, redes) tem nome acessível
  (`aria-label`) e estado quando alterna (`aria-pressed`/`aria-expanded`).
- Navegação por teclado completa: ordem de tabulação segue a ordem visual,
  menu/gaveta fecha com Esc e devolve o foco para quem abriu.
- Cor nunca é o único sinal: erro tem texto, desconto tem número, estado ativo
  tem forma/peso além da cor.
- Respeite as Preferências do próprio site (tema, movimento, acessibilidade):
  mudança visual nova não pode furar o que o usuário escolheu lá.

## Confiança de e-commerce premium

Premium em loja é, antes de tudo, **não gerar dúvida**:

- Preço completo e honesto na página do produto: valor, preço no Pix **somente
  se o checkout cobrar esse valor**, valor de cada parcela ("3x de R$ X"), e o
  que está incluso. Nunca mostre desconto que não existe no fechamento.
- Frete: condição clara antes do checkout (hoje: grátis a partir de R$ 99 para
  a Região Sul, divulgado na barra de anúncios). Surpresa no frete mata a venda.
- Garantia/assistência e condição de seminovo/outlet escritos na página do
  produto quando cadastrados; sem cadastro, o bloco some — não invente texto.
- Prova social real: avaliações de clientes, fotos de trabalhos entregues, foto
  da fachada ("Venha nos visitar"), endereço e horário consistentes em site,
  Google e Instagram. Número inventado ou avaliação falsa destrói o premium.
- Contato fácil e honesto: WhatsApp visível, clicável, com o número certo
  ((51) 99913-3678). Prometa só o canal que a loja atende.
- Página do produto decide sem chamar no WhatsApp: especificações abertas,
  material, prazo, troca/devolução resumidos com link para a página completa.
- Enquanto os Termos disserem "loja em fase de testes", nenhum polimento visual
  compensa: sair do modo teste (cobrança, envio, nota e domínio próprios) é a
  mudança premium número um. Registre isso se a tarefa esbarrar nela.

## Regras de implementação neste repo

Resumo do `AGENTS.md` aplicado a trabalho visual — leia o original antes:

1. **Onde o estilo mora** (ordem de carregamento: base → comum → página →
   ajustes-globais → cores do painel):
   - Componente de fragmento ou site todo (barra, sidebar, rodapé, cards,
     botões) → `static/css/base.css`.
   - Várias telas do mesmo grupo → `admin/comum.css` ou `paginas/conta.css`.
   - Só uma página → `paginas/<pagina>.css` ou `admin/<tela>.css`.
   - Precisa vencer regra de página (responsivo, tema, acessibilidade, motion)
     → `ajustes-globais.css`.
2. **Lição dos PRs #24/#27 (não repetir):** na quebra do CSS por página, regras
   compartilhadas foram parar no arquivo de uma página só e quebraram as outras
   (sidebar gigante, coração fora do lugar, cards sem estilo, checkout sem
   formulário). Antes de mover/criar regra, pergunte: **"quais páginas usam esta
   classe?"** Se a resposta for mais de uma, a regra é do base/comum — nunca só
   da página onde você está mexendo. Na dúvida, base.
3. Proibido: `<style>` em template, atributo `style="..."`, `@import`,
   `<link rel="stylesheet">` fora do fragmento, `.css` fora de
   `static/css/{,paginas/,admin/}`. Exceções dinâmicas estão no `AGENTS.md`.
4. Mexeu em qualquer `.css` → aumente o `v=` em `fragments/css.html`
   (um só, vale para todos). Imagem trocada → aumente o `?v=` dela.
5. Classe nova de tela leva prefixo da tela (`detalhes-`, `checkout-`, `adm-`,
   `config-`...). Classe compartilhada não leva prefixo de página.
6. `CssPorPaginaTests` precisa passar; ele protege exatamente as lições acima
   (arquivo certo, sem declaração solta, sidebar no base). Não afrouxe o teste
   para a mudança passar — corrija a mudança.

## Processo de trabalho (para o Claude aplicar)

1. **Auditar antes de mexer:** prints da tela atual em 390px e 1440px, claro e
   escuro, listando o que fere este guia (hierarquia, respiro, alinhamento,
   contraste, toque, estados). Sem print do "antes", não há como provar o depois.
2. **Uma tela por PR** (ex.: home; depois página do produto). Redesenho geral de
   uma vez é proibido: mistura risco, impede revisão e quebra a coordenação.
3. Branch `feat/claude-<slug>` a partir da `master` (ou empilhada, se sobrepõe
   PR aberto — ver `docs/COORDENACAO-IAS.md`). Não toque em branch de outra IA.
4. Mudança mínima que resolve o problema da auditoria. Se a tela pede token ou
   componente novo, registre a proposta no PR em vez de espalhar pelo site.
5. Conferir prints do CI (390/1440, claro/escuro) e os estados: hover, foco,
   erro, vazio, carregando, movimento reduzido.
6. Atualizar `AGENTS.md` (seção 3) e `docs/QUADRO-DE-TAREFAS.md` no mesmo PR,
   com status honesto e testes reais. Merge segue a regra de coordenação vigente.

## Checklist de revisão UX/UI (colar no PR)

- [ ] Uma ação primária clara por tela/bloco; hierarquia legível em 3 segundos?
- [ ] Tela/card passa nas 7 regras (um principal, linguagem humana, progresso, foto, nome antes do código, sem repetido, cor só no que importa)?
- [ ] Animação passa nas 10 regras (cascata, dropdown 150–250ms, saída curta, nasce em .95, squash, antecipação, arco, ease-in-out, sem bounce cotidiano, reduced-motion)?
- [ ] Espaçamentos só da escala (4/8/12/16/24/32/48/64) e alinhamentos conferidos?
- [ ] Botões/pílulas/selos na regra de proporção (raio = altura/2, respiro ≈ raio, ícone no centro da ponta)?
- [ ] Cores só dos tokens existentes; nada fixo que o painel deveria controlar?
- [ ] Tipografia dentro da escala; caixa-alta só em rótulo/título curto?
- [ ] Botões e links com hover, foco visível, ativo e desabilitado?
- [ ] Alvos de toque ≥ 44px e nada essencial dependendo de hover?
- [ ] Formulários com label visível, erro em texto humano e dado preservado?
- [ ] Motion ≤ 500ms, só transform/opacity, com `prefers-reduced-motion`?
- [ ] 390px e 1440px conferidos (print), claro e escuro, sem rolagem horizontal?
- [ ] Contraste AA, `alt` nas imagens, `aria-label` nos botões de ícone?
- [ ] Preço/Pix/parcelas/frete/garantia claros e verdadeiros (sem inventar)?
- [ ] Estilo no arquivo certo (base/comum/página/ajustes) e `v=` aumentado?
- [ ] Sem `<style>`, sem `style=`, sem `@import`; `CssPorPaginaTests` passando?
- [ ] Prints antes/depois no PR e registro no `AGENTS.md`/quadro?

## Não faça (o que tira a cara premium)

- Não adicione uma segunda cor de destaque, gradiente chamativo ou sombra forte
  para "dar vida" — vida vem de foto, respiro e hierarquia.
- Não coloque tudo em caixa-alta, tudo em negrito ou tudo grande: sem contraste
  de peso/tamanho, nada se destaca.
- Não empilhe selos, faixas e pop-ups competindo com o produto e o preço.
- Não esconda preço, frete ou condição atrás de clique/hover/WhatsApp.
- Não anime a entrada de preço, botão de comprar ou formulário.
- Não crie botão/card/campo novo se `.btn-comprar`, `.produto-card` ou o campo
  padrão resolvem com ajuste pequeno.
- Não mova regra compartilhada para o CSS de uma página (lição #24/#27).
- Não "melhore" dez telas num PR só, nem mude paleta/fonte sem decisão do Thiago.
- Não use foto de banco genérica fingindo ser a loja/produto, nem avaliação,
  número ou garantia inventados.
- Não remova foco visível, não baixe contraste para ficar "suave" e não ignore
  o tema escuro nem o movimento reduzido.
