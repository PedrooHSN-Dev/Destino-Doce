package destinodoce.modelo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PedidoTest {

    private Produto trufa;
    private Produto bolo;
    private Produto cone;
    private Pedido pedido;

    @BeforeEach
    void montarPedidoComTresItens() {
        trufa = new Produto("Trufa", CategoriaProduto.TRUFA, "Chocolate", new BigDecimal("4.00"));
        bolo = new Produto("Bolo no pote", CategoriaProduto.BOLO_NO_POTE, "Morango", new BigDecimal("12.00"));
        cone = new Produto("Cone", CategoriaProduto.CONE, "Doce de leite", new BigDecimal("10.00"));

        pedido = new Pedido(TipoPedido.ENCOMENDA);
        pedido.adicionarItem(new ItemPedido(trufa, 5));
        pedido.adicionarItem(new ItemPedido(bolo, 2));
        pedido.adicionarItem(new ItemPedido(cone, 1));
    }

    @Test
    @DisplayName("soma certo o total do pedido")
    void calcularTotalSomaOsSubtotais() {
        assertEquals(new BigDecimal("54.00"), pedido.calcularTotal());
    }

    @Test
    @DisplayName("status inicial é pendente")
    void statusInicialEhPendente() {
        assertEquals(StatusPedido.PENDENTE, pedido.getStatus());
    }

    @Test
    @DisplayName("remover item atualiza o total")
    void removerItemAtualizaOTotal() {
        ItemPedido itemDoBolo = pedido.getItens().stream()
                .filter(i -> i.getProduto() == bolo)
                .findFirst()
                .orElseThrow();

        pedido.removerItem(itemDoBolo);

        assertEquals(2, pedido.getItens().size());
        assertEquals(new BigDecimal("30.00"), pedido.calcularTotal());
    }

    @Test
    @DisplayName("soma certo o valor pago")
    void calcularValorPagoSomaOsPagamentos() {
        pedido.adicionarPagamento(new Pagamento(FormaPagamento.SINAL, new BigDecimal("20.00")));
        pedido.adicionarPagamento(new Pagamento(FormaPagamento.RESTANTE_NA_ENTREGA, new BigDecimal("10.00")));

        assertEquals(new BigDecimal("30.00"), pedido.calcularValorPago());
    }

    @Test
    @DisplayName("saldo pendente é o total menos o pago")
    void calcularSaldoPendenteEhTotalMenosPago() {
        pedido.adicionarPagamento(new Pagamento(FormaPagamento.SINAL, new BigDecimal("20.00")));

        assertEquals(new BigDecimal("34.00"), pedido.calcularSaldoPendente());
    }

    @Test
    @DisplayName("saldo zera quando paga tudo")
    void saldoPendenteZeradoQuandoPagoIntegralmente() {
        pedido.adicionarPagamento(new Pagamento(FormaPagamento.INTEGRAL_ANTECIPADO, new BigDecimal("54.00")));

        assertEquals(0, pedido.calcularSaldoPendente().compareTo(BigDecimal.ZERO));
    }

    @Test
    @DisplayName("listas retornadas não podem ser alteradas direto")
    void listasRetornadasSaoImutaveis() {
        assertThrows(UnsupportedOperationException.class,
                () -> pedido.getItens().add(new ItemPedido(trufa, 1)));
        assertThrows(UnsupportedOperationException.class,
                () -> pedido.getPagamentos().add(new Pagamento(FormaPagamento.SINAL, BigDecimal.TEN)));
    }

    @Test
    @DisplayName("adicionar item vincula ele ao pedido")
    void adicionarItemVinculaOPedidoAoItem() {
        ItemPedido novoItem = new ItemPedido(cone, 3);
        pedido.adicionarItem(novoItem);

        assertSame(pedido, novoItem.getPedido());
    }
}
