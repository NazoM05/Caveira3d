// Hero da home: a caveira da marca desenhada em partículas azuis (referência em vídeo do Thiago, 2026-12-25,
// com a caveira no lugar da orb). Parada; só se mexe com o mouse/dedo (pedido do Thiago: sem a "explosão" automática).
// Com prefers-reduced-motion ou "Reduzir animações" do menu de acessibilidade, não reage.
// Reage ao mouse (e ao dedo no celular): as partículas fogem do ponteiro e a caveira inclina para ele.
// Pausa fora da tela e com a aba escondida.
(function () {
  var canvas = document.querySelector('[data-caveira-particulas]');
  if (!canvas || !canvas.getContext) return;
  var ctx = canvas.getContext('2d');
  var CORES = ['#2B5CFF', '#3D8BFF', '#22B8F0', '#9FE3FF', '#FFFFFF']; // --primary-color → --acento-ciano → branco
  var sistemaReduz = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  function semMovimento() { return sistemaReduz || document.documentElement.hasAttribute('data-acess-animacoes'); }

  var pontos = [];                // [x, y, cor] em coordenadas 0..1 da arte
  var largura = 0, altura = 0, dpr = 1, visivel = true, quadro = 0;
  // Mouse/dedo: as partículas perto do ponteiro são empurradas e voltam; a caveira inclina um pouco na direção dele.
  var mx = -9999, my = -9999, forca = 0, alvoForca = 0, incX = 0, incY = 0, alvoX = 0, alvoY = 0;

  var img = new Image();
  img.onload = function () {
    // Amostra a imagem pequena: cada pixel claro e opaco vira candidato; olhos e sombras (escuros) ficam vazios.
    var W = 150, H = Math.round(W * img.height / img.width);
    var o = document.createElement('canvas'); o.width = W; o.height = H;
    var octx = o.getContext('2d'); octx.drawImage(img, 0, 0, W, H);
    var d = octx.getImageData(0, 0, W, H).data;
    var limite = window.innerWidth < 680 ? 2600 : 5200, candidatos = [];
    for (var y = 0; y < H; y++) for (var x = 0; x < W; x++) {
      var i = (y * W + x) * 4, lum = (d[i] * .3 + d[i + 1] * .59 + d[i + 2] * .11) / 255;
      if (d[i + 3] > 140 && lum > .12) candidatos.push([x / W, y / H, lum]);
    }
    var passo = Math.max(1, candidatos.length / limite);
    for (var k = 0; k < candidatos.length; k += passo) {
      var c = candidatos[Math.floor(k)], j = .5 / W;
      pontos.push([c[0] + (Math.random() - .5) * j, c[1] + (Math.random() - .5) * j,
        Math.min(4, Math.floor(c[2] * 7))]);                // cor pela claridade do pixel
    }
    proporcao = H / W;
    medir(); desenhar();
  };
  var proporcao = 1.3;
  img.src = canvas.getAttribute('data-src');

  function medir() {
    var r = canvas.getBoundingClientRect();
    dpr = Math.min(window.devicePixelRatio || 1, 2);
    largura = r.width; altura = r.height;
    canvas.width = Math.round(largura * dpr); canvas.height = Math.round(altura * dpr);
  }

  function desenhar() {
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    ctx.clearRect(0, 0, largura, altura);
    if (!pontos.length) return;
    var h = Math.min(altura * .86, largura * .86 * proporcao), w = h / proporcao;
    forca += (alvoForca - forca) * .08; incX += (alvoX - incX) * .06; incY += (alvoY - incY) * .06;
    var ox = (largura - w) / 2 + incX * w * .05, oy = (altura - h) / 2 + incY * h * .04, cx = largura / 2, cy = altura / 2;
    var raio = h * .22, raio2 = raio * raio;

    // Brilho atrás da caveira, como o halo da orb
    var g = ctx.createRadialGradient(cx, cy, 0, cx, cy, h * .62);
    g.addColorStop(0, 'rgba(34,184,240,.42)'); g.addColorStop(.5, 'rgba(43,92,255,.14)'); g.addColorStop(1, 'rgba(43,92,255,0)');
    ctx.fillStyle = g; ctx.fillRect(0, 0, largura, altura);

    ctx.globalCompositeOperation = 'lighter';
    var tam = Math.max(1.3, h / 300);
    for (var c = 0; c < 5; c++) {
      ctx.fillStyle = CORES[c];
      ctx.globalAlpha = c === 4 ? .9 : .75;
      for (var p = 0; p < pontos.length; p++) {
        var pt = pontos[p]; if (pt[2] !== c) continue;
        var x = ox + pt[0] * w, y = oy + pt[1] * h;
        if (forca > .01) {
          var px = x - mx, py = y - my, d2 = px * px + py * py;
          if (d2 < raio2 && d2 > .01) { var d = Math.sqrt(d2), e = (1 - d / raio); e = e * Math.sqrt(e) * raio * .5 * forca; x += px / d * e; y += py / d * e; }
        }
        ctx.fillRect(x, y, tam, tam);
        if (c > 1) { ctx.globalAlpha = .07; ctx.fillRect(x - tam * 1.5, y - tam * 1.5, tam * 4, tam * 4); ctx.globalAlpha = c === 4 ? .9 : .75; } // brilho
      }
    }
    ctx.globalAlpha = 1; ctx.globalCompositeOperation = 'source-over';
  }

  function loop() {
    quadro = 0;
    if (!visivel || document.hidden || semMovimento()) return;
    desenhar();
    // parada e sem ponteiro: para de desenhar até o próximo movimento (poupa bateria)
    if (alvoForca === 0 && forca < .005 && Math.abs(incX) + Math.abs(incY) < .002) return;
    quadro = requestAnimationFrame(loop);
  }
  function retomar() { if (!quadro && visivel && !document.hidden && !semMovimento() && pontos.length) quadro = requestAnimationFrame(loop); }

  var area = canvas.closest('section') || canvas;
  function aponta(ev) {
    var r = canvas.getBoundingClientRect();
    mx = ev.clientX - r.left; my = ev.clientY - r.top; alvoForca = 1;
    alvoX = Math.max(-1, Math.min(1, (mx - r.width / 2) / (r.width / 2)));
    alvoY = Math.max(-1, Math.min(1, (my - r.height / 2) / (r.height / 2)));
    retomar();
  }
  area.addEventListener('pointermove', aponta, { passive: true });
  area.addEventListener('pointerdown', aponta, { passive: true });
  function solta() { alvoForca = 0; alvoX = 0; alvoY = 0; retomar(); }
  area.addEventListener('pointerleave', function (ev) { if (ev.pointerType === 'mouse') solta(); }); // no toque o leave vem logo após o up
  // No celular o toque é curto: o empurrão fica meio segundo antes de soltar. Ao rolar a página o navegador cancela.
  var espTo;
  function soltaToque(ev) { if (ev.pointerType === 'mouse') return; clearTimeout(espTo); espTo = setTimeout(solta, 500); }
  area.addEventListener('pointerup', soltaToque);
  area.addEventListener('pointercancel', soltaToque);

  if ('IntersectionObserver' in window) {
    new IntersectionObserver(function (e) { visivel = e[0].isIntersecting; retomar(); }).observe(canvas);
  }
  document.addEventListener('visibilitychange', retomar);
  var espera;
  window.addEventListener('resize', function () {
    clearTimeout(espera);
    espera = setTimeout(function () { medir(); desenhar(); }, 120);
  });
})();
