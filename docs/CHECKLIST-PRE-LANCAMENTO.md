# Checklist de pré-lançamento — Caveira 3D

> **Tarefa bloqueante antes de subir o site final** (pedido do Thiago em 2026-12-21).
>
> O site atual é **protótipo/apresentação para o cliente**, não é o site final em
> operação. Conteúdo genérico/de exemplo pode entrar por enquanto (ex.: textos de
> seminovo/outlet do PR #51). **Antes de lançar de verdade, tudo o que está nesta
> lista precisa ser tirado ou substituído por dado real** — nada daqui pode ir
> para o site final como se fosse verdade.
>
> Como usar: cada item diz onde o conteúdo mora hoje, o que substituir e quem
> fornece o dado real. Marcar `[x]` só com o dado real no ar e conferido.
> Ao concluir tudo, remover o aviso de "fase de testes" e registrar no
> `AGENTS.md` e no `docs/QUADRO-DE-TAREFAS.md`.

## 1. Textos genéricos/de exemplo exibidos ao visitante

- [ ] **Condição de seminovo/outlet (PR #51, ChatGPT)** — textos padrão fictícios
  de condição, checklist de revisão e "garantia de 90 dias" de exemplo.
  Onde: campos `pg.detalhes.seminovo*` e `pg.detalhes.outlet*` em
  Admin > Configurações > Detalhes do produto (padrões em
  `CatalogoPersonalizacao.java` quando o PR entrar).
  Substituir por: condição real, revisões que a oficina realmente faz e prazo/
  cobertura reais de garantia de seminovo e de outlet.
  Quem fornece: **cliente/loja** (política real), via Thiago.
- [ ] **Descrições das seminovas no catálogo** — "Seminova revisada na oficina:
  bico, correias e mesa conferidos" / "com teste de impressão antes da entrega".
  Onde: `src/main/resources/data.sql` (Ender 3 V2 Seminova, Creality K1 Seminova)
  e cadastro no painel.
  Substituir por: estado e revisão reais de cada unidade à venda; remover
  seminova que não existir em estoque.
  Quem fornece: **cliente/loja**.
- [ ] **"Nova, com garantia" nas impressoras** — descrição genérica sem prazo nem
  cobertura. Onde: `data.sql` (descrições) e campo garantia do cadastro
  (exibido só quando preenchido).
  Substituir por: garantia real de cada modelo (prazo, quem cobre, assistência).
  Quem fornece: **cliente/loja**.
- [ ] **Avisos da barra superior** — "Troca facilitada em até 30 dias", frete
  grátis e parcelamento anunciados. Onde: padrões `geral.anuncio1..4` em
  `CatalogoPersonalizacao.java`.
  Substituir por: condições que a loja realmente vai cumprir (conferir com
  Termos e página de trocas).
  Quem fornece: **Thiago/cliente** (decisão comercial).
- [ ] **Slogan "O maior Showroom de impressoras 3D do Rio Grande do Sul"** —
  onde: padrão `geral.slogan` em `CatalogoPersonalizacao.java`.
  Confirmar se o cliente sustenta a afirmação ou trocar por texto comprovável.
  Quem fornece: **cliente**.

## 2. Termos, privacidade e páginas institucionais

- [ ] **Termos e Condições em "fase de testes"** — "nenhuma cobrança real é
  feita, nenhuma peça é enviada e a nota fiscal é simulada. Use dados e cartões
  de teste." Onde: `templates/institucional/termos-e-condicoes.html`.
  Substituir por: termos reais de venda (pagamento, envio, nota fiscal, prazos)
  e atualizar a data da versão.
  Quem fornece: **Thiago/cliente** (revisão jurídica recomendada).
- [ ] **Privacidade: "a nota fiscal desta loja é simulada"** e menção a Render/
  Placehold.co como terceiros. Onde:
  `templates/institucional/politica-de-privacidade.html`.
  Substituir por: situação fiscal real e provedores reais do lançamento.
  Quem fornece: **Thiago**.
- [ ] **Rodapé sem CNPJ/razão social** — linha padrão "© 2026 Caveira 3D ·
  Gravataí/RS". Onde: padrão `geral.rodapeCopyright` em
  `CatalogoPersonalizacao.java`.
  Substituir por: razão social e CNPJ reais (exigência de e-commerce).
  Quem fornece: **cliente**.
- [ ] **E-mail de contato vazio** — padrão `geral.rodapeEmail` em branco; site
  cai para o WhatsApp. Onde: `CatalogoPersonalizacao.java`.
  Substituir por: e-mail oficial da loja (também usado como canal LGPD).
  Quem fornece: **cliente**.
- [ ] **Endereço, horário e WhatsApp a reconfirmar** — Rua Botafogo, 761 -
  Loja 12, Vila Branca, Gravataí/RS, 10h às 19h sem fechar ao meio-dia; WhatsApp
  (51) 99913-3678 (apenas mensagens); Instagram @caveiraa3d; "Willi Garden
  Mall" na página Sobre. Onde: padrões `geral.rodapeEndereco`,
  `geral.rodapeWhatsapp`, `geral.whatsappNumero`, `geral.redeInstagram` em
  `CatalogoPersonalizacao.java` e texto fixo em `templates/institucional/`
  (sobre, privacidade).
  - [x] Grafia da rua: **Botafogo**, tudo junto — confirmado pelo Thiago em 2026-12-21; corrigida no site,
    templates, padrões do painel, testes e docs (PR `feat/claude-visita-video-esquerda-botafogo`).
  Ainda confirmar CEP, horário (inclusive
  fim de semana) e número antes de publicar.
  Quem fornece: **cliente**, via Thiago.

## 3. Catálogo: preços, estoque e fotos de vitrine

- [ ] **Preços de exemplo do catálogo inteiro** — o próprio `data.sql` avisa:
  "Preços de exemplo: a loja confere e ajusta no painel" (peças, impressoras,
  filamentos, outlet com 10–15% OFF). Onde: carga inicial em
  `src/main/resources/data.sql` e cadastro no painel/banco.
  Substituir por: preços reais de venda de cada item; remover produto que a
  loja não vende.
  Quem fornece: **cliente/loja**.
- [ ] **Estoque fictício gerado por fórmula** — quantidades calculadas do id do
  produto (2 a 25; outlet 1 a 5), aplicadas uma vez por banco. Onde:
  `data.sql`, bloco `estoque-dog-v1` (`produto_estoque`).
  Substituir por: estoque real contado, por tamanho; zerar o que não existe. Atenção: a página do produto agora exibe esse estoque ("últimas X unidades — pronta entrega" / "Pronta entrega", tarefa 5 da Fase 2), então quantidade fictícia vira promessa visível ao cliente.
  Quem fornece: **cliente/loja**.
- [ ] **Ficha técnica genérica das peças** — peso, tempo, camada, preenchimento
  e dimensões iguais para toda estátua/busto/miniatura. Onde: `data.sql`,
  bloco `impressao3d-v1`.
  Substituir por: medidas reais de cada peça (ou esconder a ficha).
  Quem fornece: **cliente/loja**.
- [ ] **Carretéis de filamento de exemplo** — estoque interno inicial com
  gramas restantes inventadas. Onde: `data.sql`, tabela `filamento`.
  Substituir por: carretéis reais da oficina.
  Quem fornece: **cliente/loja**.
- [ ] **Fotos: conferir se são do produto real** — as fotos atuais entraram como
  "reais" (PRs #34/#37/#38), mas variantes de cor foram geradas por troca de cor
  e o aviso dos Termos diz "fotos e cores são ilustrativas". Onde:
  `static/img/` e cadastro (`imagem_frente` etc.).
  Substituir por: foto real de cada produto/cor vendido, principalmente
  seminovas (foto da unidade). Produto sem foto cai em imagem "Sem foto" do
  placehold.co no admin — nenhum item à venda pode ficar sem foto.
  Quem fornece: **cliente/loja** (fotos), Thiago confere.
- [ ] **Prova social real** — a seção demonstrativa "Trabalhos entregues" saiu da home em 2026-12-21 (pedido do Thiago: informação desnecessária). Se a loja quiser mostrar trabalhos, volta só com fotos de trabalhos efetivamente entregues, legendas verdadeiras e autorização dos clientes; nada de exemplos apresentados como entregas reais nem avaliações/depoimentos inventados. Confirmar também que `geral.avaliacaoLink` aponta para o perfil oficial do Google. Quem fornece: **cliente/loja** (fotos e autorizações), via Thiago.

- [ ] **Vídeo do ambiente em "Venha nos visitar" é de terceiro** — vídeo do
  @whelixd (reel https://www.instagram.com/reel/DhBlbo1Sf9n/), editado pelo Muse,
  com crédito na seção; o letreiro que aparece nele é "3D STORE", não o da Caveira 3D.
  Onde: `static/img/ambiente-loja.mp4` e `ambiente-loja-poster.jpg`, `berzerk.html`
  (`.visita-video`, `.visita-credito`).
  Antes do lançamento: confirmar por escrito a autorização do @whelixd e
  substituir por vídeo próprio da loja (tirando o crédito junto); sem vídeo
  próprio, remover o vídeo e deixar só a foto da fachada.
  Quem fornece: **cliente/loja** (vídeo), Thiago (autorização).
- [x] **Imagem do hero da home ("SUAS IDEIAS EM 3D")** — saiu em 2026-12-25: o hero agora é a caveira da
  marca em partículas (`js/hero-caveira.js`), sem imagem de terceiro. Os arquivos foram apagados do repositório.
  Quem fornece: **Thiago** (origem/autorização ou arte substituta).

## 4. Condições comerciais de teste

- [ ] **Desconto no Pix de 5% "só pra testar"** — decisão de teste do Thiago em
  2026-12-21, configurável no admin (tarefa 6 da Fase 2). Onde: Configurações ›
  Textos › Desconto no Pix (`geral.pixDescontoPct`; 0 desliga).
  Confirmar o percentual final (ou desligar) antes de anunciar.
  Quem fornece: **Thiago/cliente** (decisão comercial).
- [ ] **Regras de frete de vitrine** — frete grátis a partir de R$ 99 no Sul /
  R$ 250 nas demais regiões e fixo de R$ 19,90 abaixo disso. Onde: padrões em
  `RegrasFrete.java`, editáveis em Configurações > Frete e entrega.
  Confirmar valores reais e se a cotação (Melhor Envio) estará ativa com conta
  real da loja.
  Quem fornece: **Thiago/cliente**.
- [ ] **Parcelamento anunciado** — "Parcele em até {parcelas}x sem juros".
  Onde: padrão `geral.anuncio3` e configuração de parcelas.
  Confirmar número real de parcelas e quem absorve os juros.
  Quem fornece: **Thiago/cliente**.
- [ ] **Kit de filamentos e cashback/carteira** — descontos por quantidade
  (PR #43) e cashback existem como recursos de vitrine. Onde: Configurações.
  Confirmar percentuais/faixas reais ou desligar o que a loja não for operar.
  Quem fornece: **Thiago/cliente**.

- [ ] **Cor principal do painel na Versão G** — o visual novo (branco + azul vivo
  `#2B5CFF` + acento ciano, decisão do Thiago em 2026-12-21) migra sozinho quem
  estava no padrão antigo `#0B1A3A`, mas cor personalizada salva no painel não é
  tocada. Onde: Admin > Configurações > Cor principal e logo, e cores por página.
  Confirmar que nenhuma cor antiga ficou salva por cima do visual novo.
  Quem confere: **Thiago**.

## 5. Pagamento, nota fiscal e operação (ambiente de testes)

- [ ] **Asaas em sandbox** — padrão `asaas.base-url` aponta para
  `api-sandbox.asaas.com` ("Sandbox para demonstração acadêmica"). Onde:
  `src/main/resources/application.properties` e variáveis de ambiente.
  Substituir por: conta Asaas real da loja, URL de produção, chaves e webhook
  reais; testar Pix, cartão e boleto de verdade com valor mínimo.
  Quem fornece: **cliente** (conta), Thiago configura.
- [ ] **Nota fiscal simulada/homologação** — padrões `fiscal.enabled=false`,
  `fiscal.ambiente=homologacao`, CNPJ emitente vazio e emissor simulado com
  DANFE fictícia sem valor fiscal. Onde: `application.properties`,
  `FiscalProperties.java`, `EmissorSimulado.java`.
  Substituir por: CNPJ/UF reais, provedor fiscal contratado, ambiente de
  produção e NCM/tributação conferidos com o contador.
  Quem fornece: **cliente + contador**, Thiago configura.
- [ ] **E-mail transacional** — remetente SMTP (`app.mail.from`) depende de
  variáveis de ambiente. Confirmar provedor e domínio remetente reais para
  pedido, recuperação de senha e Avise-me não caírem em spam.
  Quem fornece: **Thiago/cliente**.
- [ ] **Contas e dados de teste no banco** — pedidos, usuários e avaliações de
  teste criados durante o protótipo; senha de teste antiga já é desativada pelo
  `data.sql`. Onde: banco de produção (Render/PostgreSQL).
  Limpar/arquivar tudo antes de abrir para clientes reais e trocar a senha do
  admin inicial (`ADMIN_INICIAL_EMAIL`/`ADMIN_INICIAL_SENHA`).
  Quem fornece: **Thiago**.

## 6. Domínio e hospedagem

- [ ] **Domínio próprio** — hoje o site vive em `caveira3d.onrender.com`
  (subdomínio do Render, plano gratuito com hibernação). Onde: Render/DNS e
  links divulgados (Instagram, Google).
  Registrar domínio da loja, apontar DNS/HTTPS e atualizar bio do Instagram e
  perfil do Google para o endereço final.
  Quem fornece: **Thiago/cliente** (compra do domínio).
- [ ] **Banco e plano do Render** — sem `DB_URL` o perfil render cai em H2 em
  memória "só para demonstração" e perde tudo a cada reinício. Onde:
  `application-render.properties`.
  Garantir PostgreSQL persistente, backup e plano sem hibernação antes de
  vender.
  Quem fornece: **Thiago**.

## Fechamento

- [ ] Todos os itens acima marcados com dado real conferido no site no ar.
- [ ] Remover o aviso "Loja em fase de testes" dos Termos e a nota de nota
  fiscal simulada da Privacidade **somente depois** de pagamento e fiscal reais
  funcionando.
- [ ] Registrar o lançamento no `AGENTS.md` e fechar a tarefa bloqueante no
  `docs/QUADRO-DE-TAREFAS.md`.


## 5. Guia de filamentos — conteúdo técnico

- [ ] **Conferir faixas de temperatura e recomendações com os fabricantes dos rolos efetivamente vendidos** — o guia usa faixas típicas de referência para PLA, PETG e PLA Silk e informa que a embalagem/ficha técnica prevalece. Onde: `/guia-de-filamentos` e Admin > Configurações (`pg.guiaFilamentos.*`). Confirmar marca/formulação de cada item antes do lançamento. Quem fornece: **loja/cliente**, via Thiago.
- [ ] **Revisar a lista de materiais do guia após alterações no catálogo** — os links são montados dinamicamente a partir dos filamentos ativos fora do Outlet; materiais não cadastrados não devem ser anunciados como disponíveis. Quem confere: **Thiago/loja**.

- [ ] Conferir visual mobile (390px) e desktop largo (1920px) da home após a organização mobile (PR da branch `feat/muse-mobile-organizado`) antes do lançamento.

## 7. Segurança, LGPD e operação (auditoria dos 40 itens, 2027-01-01)

> Auditoria da Caveira contra a lista "40 coisas pro seu app feito com IA não
> virar processo" (@tiagohenriqueon), pedida pelo Thiago. Placar: 19 ok,
> 14 parcial, 7 falta. Segurança já está forte (CSRF, BCrypt, papéis, limite
> de login, webhook com token); abaixo só o que falta/parcial e ainda não
> estava neste checklist.

- [ ] **Excluir conta pelo cliente** — hoje não há autoexclusão; a política
  menciona o direito, mas sem fluxo na conta. Implementar exclusão/anonimização
  respeitando pedidos e nota fiscal. Quem faz: **equipe**, decisão do Thiago.
- [ ] **Direitos LGPD na tela** — ver/corrigir/levar os dados sem depender de
  e-mail manual (exportar dados da conta). Quem faz: **equipe**.
- [ ] **Prazo de retenção definido** — quanto tempo cadastro, conversa/pedido
  e nota ficam guardados, escrito na política final. Quem decide: **Thiago/cliente**.
- [ ] **Base legal e motivo de cada dado** — explicitar na política final
  (contrato, consentimento, obrigação legal) e por que cada campo existe.
  Quem fornece: **Thiago/cliente** (revisão jurídica recomendada).
- [ ] **Opt-in de promoções separado** — aceite de termos já existe no
  cadastro; aviso promocional precisa de consentimento próprio, desligável.
  Quem faz: **equipe**.
- [ ] **Aviso de cookies** — hoje só cookie de sessão; se entrar analytics ou
  pixel, banner com aceitar/recusar antes. Quem decide: **Thiago**.
- [ ] **Fornecedores que tocam nos dados** — registrar Render, Asaas, Melhor
  Envio e e-mail na política final e guardar os contratos/termos aceitos.
  Quem fornece: **Thiago/cliente**.
- [ ] **Backup automático testado** — procedimento já documentado em
  `docs/BANCO-DE-DADOS.md` (pg_dump + retenção), falta automatizar fora do
  Render e testar restauração mensal, incluindo `uploads/`.
  ⚠️ O Postgres gratuito do Render expira em **2027-01-03**: exportar/migrar antes.
  Quem faz: **Thiago/equipe**.
- [ ] **Alerta de invasão e log de login** — hoje há log de ações do admin
  (RegistroAdmin); falta registrar tentativas de login e alertar acesso estranho.
  Quem faz: **equipe**.
- [ ] **Plano de emergência e aviso de vazamento** — documento curto: quem faz
  o quê se o site cair ou vazar dado, e como avisar clientes/ANPD (LGPD).
  Quem decide: **Thiago/cliente**.
- [ ] **Renovação de pacotes automática** — ligar Dependabot (ou equivalente)
  para Spring/Java e revisar alertas; hoje a atualização é manual.
  Quem faz: **equipe**.
- [ ] **Prazo para corrigir bug** — definir SLA interno (ex.: crítico em 24h)
  e canal para o cliente reportar. Quem decide: **Thiago/cliente**.
