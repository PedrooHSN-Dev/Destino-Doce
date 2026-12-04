package destinodoce.servico;

import destinodoce.modelo.*;
import destinodoce.repositorio.PedidoRepositorio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class PedidoService {

    private final PedidoRepositorio pedidoRepositorio;

    public PedidoService() {
        this(new PedidoRepositorio());
    }

    public PedidoService(PedidoRepositorio pedidoRepositorio) {
        this.pedidoRepositorio = pedidoRepositorio;
    }

    public Pedido criarPedido(TipoPedido tipo,
                               Cliente cliente,
                               List<ItemPedido> itens,
                               LocalDate dataEntrega,
                               ModalidadeEntrega modalidadeEntrega,
                               String observacoes) {
        Objects.requireNonNull(tipo, "tipo é obrigatório");

        if (itens == null || itens.isEmpty()) {
            throw new ValidacaoException("O pedido precisa ter ao menos um produto.");
        }

        if (tipo == TipoPedido.ENCOMENDA && cliente == null) {
            throw new ValidacaoException("Toda encomenda precisa de um cliente vinculado.");
        }

        if (tipo == TipoPedido.ENCOMENDA && dataEntrega == null) {
            throw new ValidacaoException("A encomenda precisa de uma data prevista de entrega.");
        }

        if (modalidadeEntrega == null) {
            throw new ValidacaoException("Informe se o pedido será entregue ou retirado no estabelecimento.");
        }

        Pedido pedido = new Pedido(tipo);
        pedido.setCliente(cliente);
        pedido.setDataEntrega(dataEntrega);
        pedido.setModalidadeEntrega(modalidadeEntrega);
        pedido.setObservacoes(observacoes);
        for (ItemPedido item : itens) {
            pedido.adicionarItem(item);
        }

        pedido.calcularTotal();

        return pedidoRepositorio.salvar(pedido);
    }

    public Pedido registrarPagamento(Pedido pedido, FormaPagamento forma, BigDecimal valor) {
        Objects.requireNonNull(pedido, "pedido é obrigatório");

        BigDecimal saldoAntes = pedido.calcularSaldoPendente();
        if (valor.compareTo(saldoAntes) > 0) {
            throw new ValidacaoException(
                    "O pagamento de " + valor + " é maior que o saldo pendente de " + saldoAntes + ".");
        }

        pedido.adicionarPagamento(new Pagamento(forma, valor));
        return pedidoRepositorio.salvar(pedido);
    }

    public Pedido alterarStatus(Pedido pedido, StatusPedido novoStatus) {
        Objects.requireNonNull(pedido, "pedido é obrigatório");
        Objects.requireNonNull(novoStatus, "novo status é obrigatório");

        if (pedido.getStatus() == StatusPedido.CANCELADO && novoStatus != StatusPedido.CANCELADO) {
            throw new ValidacaoException("Um pedido cancelado não pode ser reaberto.");
        }

        pedido.setStatus(novoStatus);
        return pedidoRepositorio.salvar(pedido);
    }
}
