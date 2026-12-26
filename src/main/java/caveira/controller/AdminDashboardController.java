package caveira.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import caveira.model.StatusPedido;
import caveira.repository.PedidoRepository;
import caveira.repository.ProdutoRepository;
import caveira.repository.UsuarioRepository;
import caveira.service.ProdutoService;

@Controller
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    // Pedidos que ainda não contam como venda
    private static final List<StatusPedido> NAO_PAGOS = List.of(StatusPedido.AGUARDANDO_PAGAMENTO, StatusPedido.CANCELADO);
    private static final List<StatusPedido> EM_ABERTO = java.util.Arrays.stream(StatusPedido.values())
            .filter(StatusPedido::isEmAberto).toList();

    private final PedidoRepository pedidoRepository;
    private final ProdutoRepository produtoRepository;
    private final ProdutoService produtoService;
    private final UsuarioRepository usuarioRepository;

    public AdminDashboardController(PedidoRepository pedidoRepository, ProdutoRepository produtoRepository,
            ProdutoService produtoService, UsuarioRepository usuarioRepository) {
        this.pedidoRepository = pedidoRepository;
        this.produtoRepository = produtoRepository;
        this.produtoService = produtoService;
        this.usuarioRepository = usuarioRepository;
    }

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private caveira.service.CupomService cupomService;

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private caveira.service.RelatorioVendasService relatorioVendas;

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private caveira.service.AvaliacaoService avaliacaoService;

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private caveira.service.FilamentoService filamentoService;

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private caveira.service.OrcamentoService orcamentoService;

    /** Tamanhos com até esta quantidade entram no alerta de estoque baixo. */
    static final int LIMITE_ESTOQUE_BAIXO = 2;

    /** Pedidos em CSV (Excel/Planilhas), com filtro opcional de período pela data do pedido. */
    @GetMapping("/admin/relatorios/pedidos.csv")
    public org.springframework.http.ResponseEntity<byte[]> pedidosCsv(
            @org.springframework.web.bind.annotation.RequestParam(required = false)
            @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate de,
            @org.springframework.web.bind.annotation.RequestParam(required = false)
            @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate ate) {
        String nome = "pedidos" + (de != null ? "-de-" + de : "") + (ate != null ? "-ate-" + ate : "") + ".csv";
        return org.springframework.http.ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nome + "\"")
                .header(org.springframework.http.HttpHeaders.CACHE_CONTROL, "no-store")
                .contentType(org.springframework.http.MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(relatorioVendas.pedidosCsv(de, ate));
    }

    /** Um mês do gráfico: pedidos pagos, faturamento e altura da barra (% do maior mês). */
    public record Mes(String rotulo, long pedidos, BigDecimal faturamento, int altura) {}

    /** Uma linha das barras de progresso (produtos ativos por categoria). */
    public record Barra(String rotulo, long quantidade, int pct) {}

    private static final String[] MESES = {"JAN", "FEV", "MAR", "ABR", "MAI", "JUN", "JUL", "AGO", "SET", "OUT", "NOV", "DEZ"};

    /** Pontos de um mini gráfico de linha (viewBox 0 0 110 30), com 2px de folga em cima e embaixo. */
    static String sparkline(List<? extends Number> valores) {
        double max = valores.stream().mapToDouble(Number::doubleValue).max().orElse(0);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < valores.size(); i++) {
            double x = valores.size() == 1 ? 0 : i * 110.0 / (valores.size() - 1);
            double y = max <= 0 ? 28 : 28 - valores.get(i).doubleValue() / max * 26;
            if (i > 0) sb.append(' ');
            sb.append(Math.round(x * 10) / 10.0).append(',').append(Math.round(y * 10) / 10.0);
        }
        return sb.toString();
    }

    // Conta do admin inicial (Render: ADMIN_INICIAL_EMAIL): é o Product Owner da loja
    @org.springframework.beans.factory.annotation.Value("${app.admin-inicial.email:}")
    private String emailProductOwner;

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model, java.security.Principal principal) {
        boolean productOwner = principal != null && !emailProductOwner.isBlank() && emailProductOwner.trim().equalsIgnoreCase(principal.getName());
        model.addAttribute("adminPapel", productOwner ? "Product Owner" : "Caveira 3D · Admin");
        // Saudação com o primeiro nome do admin logado (cai em "Administrador" se não houver nome)
        String nome = principal == null ? null : usuarioRepository.findByUsername(principal.getName())
                .map(u -> u.getNome()).filter(n -> n != null && !n.isBlank()).map(n -> n.trim().split("\\s+")[0]).orElse(null);
        model.addAttribute("adminNome", nome == null ? "Administrador" : nome);
        // Vendas dos últimos 12 meses (pedidos pagos), do mais antigo para o atual
        // shortcut: carrega os pedidos pagos do último ano na memória; trocar por agregação no banco se passar de alguns milhares
        java.time.YearMonth atual = java.time.YearMonth.now();
        java.time.YearMonth inicio = atual.minusMonths(11);
        var pagos = pedidoRepository.findAllByCriadoEmGreaterThanEqualAndStatusNotIn(inicio.atDay(1).atStartOfDay(), NAO_PAGOS);
        long[] qtd = new long[12];
        BigDecimal[] fat = new BigDecimal[12];
        java.util.Arrays.fill(fat, BigDecimal.ZERO);
        for (var p : pagos) {
            if (p.getCriadoEm() == null) continue;
            int i = (int) inicio.until(java.time.YearMonth.from(p.getCriadoEm()), java.time.temporal.ChronoUnit.MONTHS);
            if (i < 0 || i > 11) continue;
            qtd[i]++;
            if (p.getTotal() != null) fat[i] = fat[i].add(p.getTotal());
        }
        BigDecimal maior = java.util.Arrays.stream(fat).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        List<Mes> meses = new java.util.ArrayList<>();
        for (int i = 0; i < 12; i++) {
            int altura = maior.signum() == 0 ? 0 : fat[i].multiply(BigDecimal.valueOf(100)).divide(maior, 0, java.math.RoundingMode.HALF_UP).intValue();
            meses.add(new Mes(MESES[inicio.plusMonths(i).getMonthValue() - 1], qtd[i], fat[i], altura));
        }
        model.addAttribute("meses", meses);
        model.addAttribute("sparkPedidos", sparkline(meses.stream().map(Mes::pedidos).toList()));
        model.addAttribute("sparkFaturamento", sparkline(meses.stream().map(Mes::faturamento).toList()));
        // Produtos ativos por categoria (barras de progresso relativas à maior)
        var porCategoria = new java.util.EnumMap<caveira.model.Categoria, Long>(caveira.model.Categoria.class);
        for (var p : produtoRepository.findAll()) {
            if (p.isStatus() && p.getCategoria() != null) porCategoria.merge(p.getCategoria(), 1L, Long::sum);
        }
        long maiorCat = porCategoria.values().stream().mapToLong(Long::longValue).max().orElse(0);
        model.addAttribute("categorias", porCategoria.entrySet().stream()
                .map(e -> new Barra(e.getKey().getRotulo(), e.getValue(), (int) (e.getValue() * 100 / Math.max(1, maiorCat)))).toList());

        // Tudo contado no banco: a tela não carrega mais o histórico inteiro de pedidos
        model.addAttribute("totalPedidos", pedidoRepository.count());
        model.addAttribute("pedidosAbertos", pedidoRepository.countByStatusIn(EM_ABERTO));
        model.addAttribute("pedidosPagos", pedidoRepository.countByStatusNotIn(NAO_PAGOS));
        model.addAttribute("totalClientes", usuarioRepository.count());
        model.addAttribute("totalProdutos", produtoRepository.count());
        model.addAttribute("produtosAtivos", produtoRepository.countByStatusTrue());
        model.addAttribute("faturamento", pedidoRepository.somarTotalExceto(NAO_PAGOS));
        model.addAttribute("pedidosRecentes", pedidoRepository.findTop6ByOrderByCriadoEmDescIdDesc());
        // Cupons e parcerias: só com a chave geral ligada em Configurações
        boolean cuponsLigados = cupomService != null && cupomService.ligado();
        model.addAttribute("cuponsLigados", cuponsLigados);
        if (cuponsLigados) {
            var relatorio = cupomService.relatorio(null, null);
            model.addAttribute("metricasCupons", relatorio);
            model.addAttribute("cuponsVendas", relatorio.stream().map(r -> r.vendas()).reduce(BigDecimal.ZERO, BigDecimal::add));
            model.addAttribute("cuponsUsos", relatorio.stream().mapToLong(r -> r.usos()).sum());
            model.addAttribute("cuponsDesconto", relatorio.stream().map(r -> r.descontoConcedido()).reduce(BigDecimal.ZERO, BigDecimal::add));
        }
        // Conciliação: estornos que ainda não foram confirmados pelo Asaas (ou que falharam e exigem ação manual)
        model.addAttribute("estornosPendentes",
                pedidoRepository.findAllByEstornoStatusIsNotNullAndEstornoStatusNotOrderByCriadoEmDescIdDesc("CONFIRMADO"));
        model.addAttribute("avaliacoesPendentes", avaliacaoService == null ? 0L : avaliacaoService.totalPendentes());
        model.addAttribute("orcamentosNovos", orcamentoService == null ? 0L : orcamentoService.totalNovos());
        model.addAttribute("filamentosAcabando", filamentoService == null ? 0L : filamentoService.totalAcabando());
        // Alerta de estoque: tamanhos esgotados ou quase (produtos ativos)
        var baixo = produtoService.estoqueBaixo(LIMITE_ESTOQUE_BAIXO);
        model.addAttribute("estoqueBaixo", baixo.stream().limit(12).toList());
        model.addAttribute("estoqueBaixoTotal", baixo.size());
        model.addAttribute("limiteEstoqueBaixo", LIMITE_ESTOQUE_BAIXO);
        return "admin/dashboard";
    }
}
