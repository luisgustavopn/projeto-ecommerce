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
import br.com.ecommerce.model.usuario.Cliente;

public class Pedido {

    private String id;
    private LocalDateTime dataCriacao;
    private Cliente cliente;
    private Endereco enderecoEntrega;
    private List<ItemPedido> itens;
    private CupomDesconto cupom;
    private Pagamento pagamento;
    private double valorFrete;
    private double valorDesconto;
    private double valorTotal;
    private StatusPedido status;

    public Pedido(String id, Cliente cliente, Endereco entrega, List<ItemPedido> itens) {
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("O ID do pedido não pode ser vazio.");
        }
        if (cliente == null) {
            throw new IllegalArgumentException("O cliente não pode ser nulo.");
        }
        if (entrega == null) {
            throw new IllegalArgumentException("O endereço de entrega não pode ser nulo.");
        }
        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("O pedido precisa ter pelo menos um item.");
        }

        this.id = id;
        this.cliente = cliente;
        this.enderecoEntrega = entrega;
        this.itens = new ArrayList<>(itens);
        this.dataCriacao = LocalDateTime.now();
        this.status = StatusPedido.AGUARDANDO_PAGAMENTO;
        this.valorDesconto = 0;

        calcularValores();
    }

    private void calcularValores() {
        double subtotal = 0;
        double frete = 0;

        for (ItemPedido item : itens) {
            subtotal += item.calcularSubtotal();
            frete += item.getProduto().calcularFrete(enderecoEntrega) * item.getQuantidade();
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

    public void aplicarCupom(CupomDesconto cupom) {
        if (status != StatusPedido.AGUARDANDO_PAGAMENTO) {
            throw new TransicaoStatusInvalidaException("Só é possível aplicar cupom antes do pagamento.");
        }
        if (cupom == null) {
            throw new CupomInvalidoException("Cupom não pode ser nulo.");
        }
        if (this.cupom != null) {
            throw new CupomInvalidoException("Este pedido já possui um cupom aplicado.");
        }

        double subtotal = calcularSubtotalItens();
        double desconto = cupom.aplicarDesconto(subtotal);

        cupom.registrarUso();
        this.cupom = cupom;
        this.valorDesconto = desconto;
        this.valorTotal = (subtotal - valorDesconto) + valorFrete;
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
        boolean pago = metodo.processar(valorFinal);

        if (!pago) {
            throw new IllegalStateException("Pagamento não foi aprovado.");
        }

        for (ItemPedido item : itens) {
            item.getProduto().baixarEstoque(item.getQuantidade());
        }

        this.pagamento = metodo;
        this.valorTotal = valorFinal;
        this.status = StatusPedido.PAGO;
    }

    public void avancarParaSeparacao() {
        if (status != StatusPedido.PAGO) {
            throw new TransicaoStatusInvalidaException("O pedido precisa estar PAGO para ir para separação.");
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
        if (status != StatusPedido.ENVIADO) {
            throw new TransicaoStatusInvalidaException("O pedido precisa estar ENVIADO para confirmar entrega.");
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

        if (status == StatusPedido.PAGO || status == StatusPedido.EM_SEPARACAO) {
            for (ItemPedido item : itens) {
                item.getProduto().reporEstoque(item.getQuantidade());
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

    public Cliente getCliente() {
        return cliente;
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

    @Override
    public String toString() {
        return "Pedido " + id + " | Cliente: " + cliente.getNome()
                + " | Status: " + status
                + " | Frete: R$ " + valorFrete
                + " | Desconto: R$ " + valorDesconto
                + " | Total: R$ " + valorTotal;
    }
}
