package br.com.ecommerce.service;

/**
 * Cria e mantém as instâncias compartilhadas dos services durante a execução.
 */
public class ServiceContainer {

    private final ProdutoFisicoService produtoFisicoService;
    private final ProdutoDigitalService produtoDigitalService;
    private final ProdutoService produtoService;
    private final ItemPedidoService itemPedidoService;
    private final CarrinhoService carrinhoService;
    private final UsuarioService usuarioService;
    private final PedidoService pedidoService;
    private final PagamentoService pagamentoService;
    private final CupomDescontoService cupomDescontoService;
    private final AvaliacaoService avaliacaoService;

    public ServiceContainer() {
        produtoFisicoService = new ProdutoFisicoService();
        produtoDigitalService = new ProdutoDigitalService();
        produtoService = new ProdutoService(produtoDigitalService, produtoFisicoService);
        itemPedidoService = new ItemPedidoService(produtoService);
        carrinhoService = new CarrinhoService(itemPedidoService);
        usuarioService = new UsuarioService(carrinhoService);
        pedidoService = new PedidoService(usuarioService, itemPedidoService);
        pagamentoService = new PagamentoService();
        cupomDescontoService = new CupomDescontoService();
        avaliacaoService = new AvaliacaoService(pedidoService, usuarioService, produtoService);
    }

    public ProdutoFisicoService getProdutoFisicoService() { return produtoFisicoService; }
    public ProdutoDigitalService getProdutoDigitalService() { return produtoDigitalService; }
    public ProdutoService getProdutoService() { return produtoService; }
    public ItemPedidoService getItemPedidoService() { return itemPedidoService; }
    public CarrinhoService getCarrinhoService() { return carrinhoService; }
    public UsuarioService getUsuarioService() { return usuarioService; }
    public PedidoService getPedidoService() { return pedidoService; }
    public PagamentoService getPagamentoService() { return pagamentoService; }
    public CupomDescontoService getCupomDescontoService() { return cupomDescontoService; }
    public AvaliacaoService getAvaliacaoService() { return avaliacaoService; }
}
