// Prints de todas as telas da Caveira 3D (computador) e algumas no celular, claro e escuro. Roda no GitHub Actions (prints.yml) com a loja no ar em
// localhost:8080 (perfil ci: contas admin/user com senha 1234). Saída em prints/; erros de JavaScript em prints/erros.txt.
const { chromium } = require('playwright');
const fs = require('fs');
const BASE = 'http://localhost:8080';
const OUT = 'prints';
fs.mkdirSync(OUT, { recursive: true });
const erros = [];
let n = 0;

async function shot(page, nome, url) {
  const arq = `${String(++n).padStart(2, '0')}-${CELULAR ? 'cel-' : ''}${TEMA === 'dark' ? 'esc-' : ''}${nome}`;
  try {
    if (url) await page.goto(BASE + url, { waitUntil: 'networkidle', timeout: 30000 });
    await page.waitForTimeout(800);
    await page.evaluate(() => document.querySelectorAll('*').forEach(e => e.classList.add('revelado', 'visivel', 'is-visible', 'reveal-visivel')));
    await page.screenshot({ path: `${OUT}/${arq}.png`, fullPage: true });
    console.log('ok', arq, page.url());
  } catch (e) { console.log('FALHOU', arq, e.message); erros.push(arq + ': ' + e.message); }
}

async function login(page, user, senha) {
  await page.goto(BASE + '/login');
  await page.fill('#username', user);
  await page.fill('input[name=password]', senha);
  await Promise.all([page.waitForNavigation(), page.locator('form:has(#username)').evaluate(f => f.requestSubmit())]);
}

// PRINTS_CELULAR=1: as mesmas telas em 390 px (iPhone), para conferir a responsividade
const CELULAR = process.env.PRINTS_CELULAR === '1';
// PRINTS_TEMA=dark: mesmas telas no tema escuro (prefixo esc-)
const TEMA = process.env.PRINTS_TEMA === 'dark' ? 'dark' : 'light';
async function contexto(browser) {
  const c = await browser.newContext(CELULAR
    ? { viewport: { width: 390, height: 844 }, deviceScaleFactor: 2, isMobile: true, hasTouch: true, locale: 'pt-BR', colorScheme: TEMA }
    : { viewport: { width: 1440, height: 900 }, locale: 'pt-BR', colorScheme: TEMA });
  const p = await c.newPage();
  p.on('pageerror', e => erros.push(p.url() + ' ' + e.message));
  return [c, p];
}

(async () => {
  const browser = await chromium.launch();

  const [c1, p] = await contexto(browser);
  for (const [nome, url] of [
    ['home', '/'], ['peca-impressa', '/detalhes/1'], ['impressora', '/detalhes/25'], ['filamento', '/detalhes/31'],
    ['colecao-impressoras', '/colecao/impressoras'], ['colecao-filamentos', '/colecao/filamentos'],
    ['colecao-pecas-3d', '/colecao/pecas-3d'], ['outlet', '/outlet'], ['busca', '/pesquisa?p=dragao'],
    ['sobre', '/sobre'], ['trocas-e-devolucoes', '/trocas-e-devolucoes'], ['frete-e-entrega', '/frete-e-entrega'],
    ['orcamento', '/orcamento'], ['kit-filamentos', '/kit-filamentos'], ['guia-filamentos', '/guia-de-filamentos'], ['termos', '/termos-e-condicoes'], ['privacidade', '/politica-de-privacidade'], ['login', '/login'],
    ['criar-conta', '/criar-conta'], ['esqueci-senha', '/esqueci-senha'], ['pagina-nao-encontrada', '/pagina-que-nao-existe'],
  ]) await shot(p, nome, url);
  try {
    await login(p, 'user', '1234');
    await p.goto(BASE + '/detalhes/1', { waitUntil: 'networkidle' });
    await p.getByRole('button', { name: /adicionar ao carrinho/i }).first().click();
    await p.waitForTimeout(800);
    await shot(p, 'carrinho', null);
    for (const [nome, url] of [['checkout', '/checkout'], ['perfil', '/perfil'], ['favoritos', '/favoritos'],
      ['meus-pedidos', '/meus-pedidos'], ['carteira', '/carteira']]) await shot(p, nome, url);
  } catch (e) { erros.push('cliente: ' + e.message); }
  await c1.close();

  const [c2, pa] = await contexto(browser);
  try {
    await login(pa, 'admin', '1234');
    for (const [nome, url] of [
      ['admin-painel', '/admin/dashboard'], ['admin-produtos', '/admin/produto/listar'], ['admin-produto-novo', '/admin/produto/cadastrar'],
      ['admin-produto-editar', '/admin/produto/editar/1'], ['admin-produto-visualizar', '/admin/produto/visualizar/25'],
      ['admin-pedidos', '/admin/pedidos'], ['admin-separacao', '/admin/separacao'], ['admin-filamentos', '/admin/filamentos'], ['admin-orcamentos', '/admin/orcamentos'],
      ['admin-acoes', '/admin/acoes'], ['admin-comercial', '/admin/comercial'], ['admin-cashback', '/admin/cashback'],
      ['admin-avaliacoes', '/admin/avaliacoes'], ['admin-historico', '/admin/historico'], ['admin-pix', '/admin/pix'],
      ['admin-usuarios', '/admin/usuarios'], ['admin-configuracoes', '/admin/configuracoes'],
      ...['400', '401', '403', '405', '413', '500'].map((c) => ['erro-' + c, '/admin/previa-erro/' + c]),
    ]) await shot(pa, nome, url);
    // dashboard com o menu lateral aberto
    await pa.goto(BASE + '/admin/dashboard', { waitUntil: 'networkidle' });
    await pa.click('#admMenuBtn');
    await pa.waitForTimeout(500);
    await pa.screenshot({ path: `${OUT}/${String(++n).padStart(2, '0')}-${CELULAR ? 'cel-' : ''}${TEMA === 'dark' ? 'esc-' : ''}admin-painel-menu.png` });
  } catch (e) { erros.push('admin: ' + e.message); }
  await c2.close();

  // Celular (iPhone), claro e escuro: home, menu lateral aberto e fim da página (rodapé)
  for (const tema of (TEMA === 'light' ? ['light', 'dark'] : [])) {
    const cm = await browser.newContext({ viewport: { width: 390, height: 844 }, deviceScaleFactor: 2, isMobile: true, hasTouch: true,
      locale: 'pt-BR', colorScheme: tema });
    const pm = await cm.newPage();
    pm.on('pageerror', e => erros.push(pm.url() + ' ' + e.message));
    try {
      await pm.goto(BASE + '/', { waitUntil: 'networkidle', timeout: 30000 });
      await pm.screenshot({ path: `${OUT}/${String(++n).padStart(2, '0')}-celular-${tema}-topo.png` });
      await pm.click('#menuBtn');
      await pm.waitForTimeout(600);
      await pm.screenshot({ path: `${OUT}/${String(++n).padStart(2, '0')}-celular-${tema}-menu.png` });
      await pm.goto(BASE + '/sobre', { waitUntil: 'networkidle', timeout: 30000 });
      await pm.evaluate(() => window.scrollTo(0, document.body.scrollHeight));
      await pm.waitForTimeout(600);
      // botões flutuantes não podem se sobrepor (WhatsApp, voltar ao topo, aba Preferências)
      const sobrepostos = await pm.evaluate(() => {
        const r = ['.whats-flutuante', '.inst-top-button', '.pref-gaveta'].map(s => document.querySelector(s))
          .filter(e => e && getComputedStyle(e).display !== 'none').map(e => [e.className, e.getBoundingClientRect()]);
        const out = [];
        for (let i = 0; i < r.length; i++) for (let j = i + 1; j < r.length; j++) {
          const a = r[i][1], b = r[j][1];
          if (a.left < b.right && b.left < a.right && a.top < b.bottom && b.top < a.bottom) out.push(r[i][0] + ' x ' + r[j][0]);
        }
        return out;
      });
      if (sobrepostos.length) erros.push('flutuantes sobrepostos (' + tema + '): ' + sobrepostos.join('; '));
      // congela a impressora do rodapé no meio do caminho, para o print mostrar cabeçote e linha
      await pm.evaluate(() => document.getAnimations().forEach(a => { try { a.pause(); a.currentTime = 4000; } catch (_) {} }));
      await pm.screenshot({ path: `${OUT}/${String(++n).padStart(2, '0')}-celular-${tema}-rodape.png` });
    } catch (e) { erros.push('celular ' + tema + ': ' + e.message); }
    await cm.close();
  }

  await browser.close();
  fs.writeFileSync(`${OUT}/erros${CELULAR ? '-celular' : ''}${TEMA === 'dark' ? '-escuro' : ''}.txt`, erros.join('\n') + '\n');
  console.log('erros JS:', erros.length);
})();
