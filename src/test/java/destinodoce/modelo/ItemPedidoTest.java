package destinodoce.modelo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ItemPedidoTest {

    private final Produto trufa =
            new Produto("Trufa", CategoriaProduto.TRUFA, "Chocolate", new BigDecimal("4.00"));

    @Test
    @DisplayName("calcula o subtotal certo")
    void calcularSubtotalMultiplicaPrecoPelaQuantidade() {
        ItemPedido item = new ItemPedido(trufa, 5);

        assertEquals(new BigDecimal("20.00"), item.calcularSubtotal());
    }

    @Test
    @DisplayName("preço não muda se o produto mudar depois")
    void precoUnitarioECopiadoNaCriacao() {
        ItemPedido item = new ItemPedido(trufa, 2);

        trufa.setPreco(new BigDecimal("9.99"));

        assertEquals(new BigDecimal("4.00"), item.getPrecoUnitario());
        assertEquals(new BigDecimal("8.00"), item.calcularSubtotal());
    }

    @Test
    @DisplayName("quantidade invalida da erro")
    void quantidadeInvalidaLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> new ItemPedido(trufa, 0));
        assertThrows(IllegalArgumentException.class, () -> new ItemPedido(trufa, -1));
    }

    @Test
    @DisplayName("preço invalido da erro")
    void precoUnitarioInvalidoLancaExcecao() {
        ItemPedido item = new ItemPedido(trufa, 1);

        assertThrows(IllegalArgumentException.class, () -> item.setPrecoUnitario(null));
        assertThrows(IllegalArgumentException.class, () -> item.setPrecoUnitario(new BigDecimal("-1.00")));
    }
}
