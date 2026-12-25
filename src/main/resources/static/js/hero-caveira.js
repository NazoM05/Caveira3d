// Hero da home: a caveira da marca desenhada em partículas azuis que se desmancham num redemoinho
// e voltam a se montar (referência em vídeo do Thiago, 2026-12-25, com a caveira no lugar da orb).
// Sem movimento: com prefers-reduced-motion ou "Reduzir animações" do menu de acessibilidade, a caveira fica montada.
// Reage ao mouse (e ao dedo no celular): as partículas fogem do ponteiro e a caveira inclina para ele.
// Pausa fora da tela e com a aba escondida.
(function () {
  var canvas = document.querySelector('[data-caveira-particulas]');
  if (!canvas || !canvas.getContext) return;
  var ctx = canvas.getContext('2d');
  var CICLO = 11000;              // ms: montada ~6s, redemoinho e volta ~5s
  var CORES = ['#2B5CFF', '#3D8BFF', '#22B8F0', '#9FE3FF', '#FFFFFF']; // --primary-color → --acento-ciano → branco
  var sistemaReduz = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  function semMovimento() { return sistemaReduz || document.documentElement.hasAttribute('data-acess-animacoes'); }

  var pontos = [];                // [x, y, cor, atraso, giro, raio] em coordenadas 0..1 da arte
  var largura = 0, altura = 0, dpr = 1, visivel = true, quadro = 0, inicio = performance.now();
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
        Math.min(4, Math.floor(c[2] * 7)),                  // cor pela claridade do pixel
        (c[0] * .6 + (1 - c[1]) * .4) * .1 + Math.random() * .03, // onda varre de baixo/esquerda para cima/direita
        (1.6 + Math.random() * 2.4) * (Math.random() < .5 ? -1 : 1),
        .15 + Math.random() * .55]);
    }
    proporcao = H / W;
    medir(); desenhar(performance.now());
    if (!semMovimento()) quadro = requestAnimationFrame(loop);
  };
  var proporcao = 1.3;
  img.src = canvas.getAttribute('data-src');

  function medir() {
    var r = canvas.getBoundingClientRect();
    dpr = Math.min(window.devicePixelRatio || 1, 2);
    largura = r.width; altura = r.height;
    canvas.width = Math.round(largura * dpr); canvas.height = Math.round(altura * dpr);
  }

  function suave(t) { t = t < 0 ? 0 : t > 1 ? 1 : t; return t * t * (3 - 2 * t); }

  function desenhar(agora) {
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    ctx.clearRect(0, 0, largura, altura);
    if (!pontos.length) return;
    var h = Math.min(altura * .86, largura * .86 * proporcao), w = h / proporcao;
    forca += (alvoForca - forca) * .08; incX += (alvoX - incX) * .06; incY += (alvoY - incY) * .06;
    var ox = (largura - w) / 2 + incX * w * .05, oy = (altura - h) / 2 + incY * h * .04, cx = largura / 2, cy = altura / 2;
    var raio = h * .22, raio2 = raio * raio;
    var fase = semMovimento() ? 0 : ((agora - inicio) % CICLO) / CICLO;
    var respira = semMovimento() ? 0 : Math.sin((agora - inicio) / 1600) * .012;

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
        // f sobe e desce entre 50% e 100% do ciclo, atrasado pela posição: o redemoinho percorre a caveira
        var f = suave((fase - .5 - pt[3]) / .12) - suave((fase - .7 - pt[3]) / .17);
        if (f > 0) {
          var dx = x - cx, dy = y - cy, a = f * pt[4], s = 1 + f * pt[5];
          var co = Math.cos(a), si = Math.sin(a);
          x = cx + (dx * co - dy * si) * s; y = cy + (dx * si + dy * co) * s - f * f * h * .08;
        } else {
          x = cx + (x - cx) * (1 + respira); y = cy + (y - cy) * (1 + respira);
        }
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

  function loop(agora) {
    quadro = 0;
    if (!visivel || document.hidden || semMovimento()) return;
    desenhar(agora);
    quadro = requestAnimationFrame(loop);
  }
  function retomar() { if (!quadro && visivel && !document.hidden && !semMovimento() && pontos.length) quadro = requestAnimationFrame(loop); }

  var area = canvas.closest('section') || canvas;
  function aponta(ev) {
    var r = canvas.getBoundingClientRect();
    mx = ev.clientX - r.left; my = ev.clientY - r.top; alvoForca = 1;
    alvoX = Math.max(-1, Math.min(1, (mx - r.width / 2) / (r.width / 2)));
    alvoY = Math.max(-1, Math.min(1, (my - r.height / 2) / (r.height / 2)));
  }
  area.addEventListener('pointermove', aponta, { passive: true });
  area.addEventListener('pointerdown', aponta, { passive: true });
  function solta() { alvoForca = 0; alvoX = 0; alvoY = 0; }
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
    espera = setTimeout(function () { medir(); desenhar(performance.now()); }, 120);
  });
})();
