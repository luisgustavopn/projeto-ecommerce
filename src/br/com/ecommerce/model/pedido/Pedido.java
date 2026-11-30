package br.com.ecommerce.model.pedido;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import br.com.ecommerce.exception.CupomInvalidoException;
import br.com.ecommerce.exception.EstoqueInsuficienteException;
import br.com.ecommerce.exception.TransicaoStatusInvalidaException;
import br.com.ecommerce.model.CupomDesconto;
import br.com.ecommerce.model.Endereco;
import br.com.ecommerce.model.pagamento.Pagamento;
import br.com.ecommerce.model.produto.Produto;
import br.com.ecommerce.model.produto.ProdutoDigital;
import br.com.ecommerce.model.usuario.Usuario;
import br.com.ecommerce.util.ObjetoSerializavel;

public class Pedido implements ObjetoSerializavel {

    private static final double REAIS_POR_PONTO = 10.0;
    private static final double VALOR_POR_PONTO = 1.0;

    private String id;
    private LocalDateTime dataCriacao;
    private Usuario usuario;
    private Endereco enderecoEntrega;
    private List<ItemPedido> itens;
    private CupomDesconto cupom;
    private Pagamento pagamento;
    private double valorFrete;
    private double valorDesconto;
    private double valorTotal;
    private StatusPedido status;
    private int pontosUsados;
    private int pontosGerados;

    public Pedido(String id, Usuario usuario, Endereco entrega, List<ItemPedido> itens) {
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("O ID do pedido não pode ser vazio.");
        }
        if (usuario == null) {
            throw new IllegalArgumentException("O usuário não pode ser nulo.");
        }
        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("O pedido precisa ter pelo menos um item.");
        }

        this.id = id;
        this.usuario = usuario;
        this.itens = new ArrayList<>(itens);

        if (!isSomenteDigital() && entrega == null) {
            throw new IllegalArgumentException("O endereço de entrega é obrigatório para produtos físicos.");
        }

        this.enderecoEntrega = entrega;
        this.dataCriacao = LocalDateTime.now();
        this.status = StatusPedido.AGUARDANDO_PAGAMENTO;
        this.valorDesconto = 0;
        this.pontosUsados = 0;
        this.pontosGerados = 0;

        calcularValores();
    }

    public Pedido(String id, LocalDateTime dataCriacao, Usuario usuario, Endereco entrega,
                  List<ItemPedido> itens, double valorFrete, double valorDesconto,
                  double valorTotal, StatusPedido status) {
        this.id = id;
        this.dataCriacao = dataCriacao;
        this.usuario = usuario;
        this.enderecoEntrega = entrega;
        this.itens = new ArrayList<>(itens);
        this.valorFrete = valorFrete;
        this.valorDesconto = valorDesconto;
        this.valorTotal = valorTotal;
        this.status = status;
    }

    private void calcularValores() {
        double subtotal = 0;
        double frete = 0;

        for (ItemPedido item : itens) {
            subtotal += item.calcularSubtotal();
            if (!item.getProduto().isEntregaImediata()) {
                frete += item.getProduto().calcularFrete(enderecoEntrega) * item.getQuantidade();
            }
        }

        this.valorFrete = frete;
        this.valorTotal = (subtotal - valorDesconto) + valorFrete;
    }

    private double calcularSubtotalItens() {
        double subtotal = 0;
        for (ItemPedido item : itens) {
            subtotal += item.calcularSubtotal();
        }
        return subtotal;
    }

    public boolean isSomenteDigital() {
        for (ItemPedido item : itens) {
            if (!item.getProduto().isEntregaImediata()) {
                return false;
            }
        }
        return true;
    }

    public void aplicarCupom(CupomDesconto cupom) {
        if (status != StatusPedido.AGUARDANDO_PAGAMENTO) {
            throw new TransicaoStatusInvalidaException("Só é possível aplicar cupom antes do pagamento.");
        }
        if (cupom == null) {
            throw new CupomInvalidoException("Cupom não pode ser nulo.");
        }
        if (this.cupom != null) {
            throw new TransicaoStatusInvalidaException("Este pedido já possui um cupom aplicado.");
        }

        double subtotal = calcularSubtotalItens();
        double desconto = cupom.aplicarDesconto(subtotal);

        cupom.registrarUso();
        this.cupom = cupom;
        this.valorDesconto += desconto;
        this.valorTotal = (subtotal + valorFrete) - this.valorDesconto;
        if (this.valorTotal < 0) {
            this.valorTotal = 0;
        }
    }

    public void aplicarPontosFidelidade(int pontos) {
        if (status != StatusPedido.AGUARDANDO_PAGAMENTO) {
            throw new TransicaoStatusInvalidaException("Só é possível usar pontos de fidelidade antes do pagamento.");
        }
        if (pontos <= 0) {
            throw new IllegalArgumentException("A quantidade de pontos deve ser maior que zero.");
        }
        if (usuario.getPontosFidelidades() < pontos) {
            throw new IllegalArgumentException("Saldo de pontos insuficiente. Disponível: " + usuario.getPontosFidelidades());
        }

        double descontoPontos = pontos * VALOR_POR_PONTO;
        if (descontoPontos > valorTotal) {
            throw new IllegalArgumentException("O desconto em pontos não pode ser maior que o valor do pedido.");
        }

        usuario.resgatarPontosFidelidade(pontos);
        this.pontosUsados += pontos;
        this.valorDesconto += descontoPontos;
        this.valorTotal -= descontoPontos;
    }

    public void confirmarPagamento(Pagamento metodo) {
        if (status != StatusPedido.AGUARDANDO_PAGAMENTO) {
            throw new TransicaoStatusInvalidaException("O pedido não está aguardando pagamento.");
        }
        if (metodo == null) {
            throw new IllegalArgumentException("O método de pagamento não pode ser nulo.");
        }

        for (ItemPedido item : itens) {
            Produto p = item.getProduto();
            if (!p.getAtivo()) {
                throw new IllegalArgumentException("O produto " + p.getNome() + " está inativo.");
            }
            if (p.getEstoque() < item.getQuantidade()) {
                throw new EstoqueInsuficienteException("Estoque insuficiente para o produto " + p.getNome());
            }
        }

        double valorFinal = metodo.calcularValorFinal(valorTotal);
        if (valorFinal > 0) {
            boolean pago = metodo.processar(valorFinal);
            if (!pago) {
                throw new IllegalStateException("Pagamento não foi aprovado.");
            }
        }

        for (ItemPedido item : itens) {
            item.getProduto().baixarEstoque(item.getQuantidade());
        }

        this.pagamento = metodo;
        this.valorTotal = valorFinal;
        this.status = StatusPedido.PAGO;

        // Gera 1 ponto a cada R$ 10 efetivamente pagos (já considerando descontos)
        int pontosGanhos = (int) (this.valorTotal / REAIS_POR_PONTO);
        if (pontosGanhos > 0) {
            usuario.adicionarPontosFidelidade(pontosGanhos);
            this.pontosGerados = pontosGanhos;
        }
    }

    public void avancarParaSeparacao() {
        if (status != StatusPedido.PAGO) {
            throw new TransicaoStatusInvalidaException("O pedido precisa estar PAGO para ir para separação.");
        }
        if (isSomenteDigital()) {
            throw new TransicaoStatusInvalidaException("Pedidos somente digitais possuem entrega imediata e não passam por separação.");
        }
        this.status = StatusPedido.EM_SEPARACAO;
    }

    public void despacharPedido() {
        if (status != StatusPedido.EM_SEPARACAO) {
            throw new TransicaoStatusInvalidaException("O pedido precisa estar EM_SEPARACAO para ser despachado.");
        }
        this.status = StatusPedido.ENVIADO;
    }

    public void confirmarEntrega() {
        if (isSomenteDigital()) {
            if (status != StatusPedido.PAGO) {
                throw new TransicaoStatusInvalidaException("Pedidos digitais precisam estar PAGO para confirmar entrega.");
            }
            for (ItemPedido item : itens) {
                if (item.getProduto() instanceof ProdutoDigital) {
                    ProdutoDigital digital = (ProdutoDigital) item.getProduto();
                    digital.setChaveLicenca(digital.gerarChaveAcesso());
                }
            }
        } else {
            if (status != StatusPedido.ENVIADO) {
                throw new TransicaoStatusInvalidaException("O pedido precisa estar ENVIADO para confirmar entrega.");
            }
        }
        this.status = StatusPedido.ENTREGUE;
    }

    public void cancelarPedido() {
        if (status == StatusPedido.ENVIADO || status == StatusPedido.ENTREGUE) {
            throw new TransicaoStatusInvalidaException("Não é possível cancelar um pedido já enviado ou entregue.");
        }
        if (status == StatusPedido.CANCELADO) {
            throw new TransicaoStatusInvalidaException("O pedido já está cancelado.");
        }

        if (pontosUsados > 0) {
            usuario.adicionarPontosFidelidade(pontosUsados);
            pontosUsados = 0;
        }

        if (status == StatusPedido.PAGO || status == StatusPedido.EM_SEPARACAO) {
            for (ItemPedido item : itens) {
                item.getProduto().reporEstoque(item.getQuantidade());
            }
            if (pontosGerados > 0) {
                usuario.resgatarPontosFidelidade(pontosGerados);
                pontosGerados = 0;
            }
        }

        this.status = StatusPedido.CANCELADO;
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Endereco getEnderecoEntrega() {
        return enderecoEntrega;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public CupomDesconto getCupom() {
        return cupom;
    }

    public Pagamento getPagamento() {
        return pagamento;
    }

    public double getValorFrete() {
        return valorFrete;
    }

    public double getValorDesconto() {
        return valorDesconto;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public int getPontosUsados() {
        return pontosUsados;
    }

    public int getPontosGerados() {
        return pontosGerados;
    }

    @Override
    public String formatarLinhaArquivo() {
        String cupomStr = (cupom != null) ? cupom.getCodigo() : "N/A";
        String cepStr = (enderecoEntrega != null) ? enderecoEntrega.getCep() : "DIGITAL";
        StringBuilder itensStr = new StringBuilder();
        for (int i = 0; i < itens.size(); i++) {
            itensStr.append(itens.get(i).getId());
            if (i < itens.size() - 1) {
                itensStr.append(",");
            }
        }
        return id + ";" + dataCriacao + ";" + usuario.getId() + ";" + cepStr + ";" + cupomStr
                + ";" + valorFrete + ";" + valorDesconto + ";" + valorTotal + ";" + status
                + ";" + itensStr.toString();
    }

    @Override
    public String toString() {
        return "Pedido " + id + " | Usuário: " + usuario.getNome()
                + " | Status: " + status
                + " | Frete: R$ " + valorFrete
                + " | Desconto: R$ " + valorDesconto
                + " | Total: R$ " + valorTotal;
    }
}