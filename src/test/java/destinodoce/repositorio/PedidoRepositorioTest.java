package destinodoce.repositorio;

import destinodoce.modelo.*;
import destinodoce.util.JpaUtil;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PedidoRepositorioTest {

    private PedidoRepositorio pedidoRepositorio;

    @BeforeAll
    static void iniciarBanco() {
        JpaUtil.iniciar("destinodoce-pu-teste");
    }

    @AfterAll
    static void encerrarBanco() {
        JpaUtil.encerrar();
    }

    @BeforeEach
    void prepararRepositorio() {
        pedidoRepositorio = new PedidoRepositorio();
    }

    private Pedido criarPedidoComItensEPagamento() {
        Produto trufa = new Produto("Trufa", CategoriaProduto.TRUFA, "Chocolate", new BigDecimal("4.00"));
        Cliente cliente = new Cliente("Fulano", "62999990000", "Rua X, 1");

        EntityManager em = JpaUtil.getEntityManager();
        em.getTransaction().begin();
        em.persist(trufa);
        em.persist(cliente);
        em.getTransaction().commit();
        em.close();

        Pedido pedido = new Pedido(TipoPedido.VENDA_IMEDIATA);
        pedido.setModalidadeEntrega(ModalidadeEntrega.RETIRADA);
        pedido.adicionarItem(new ItemPedido(trufa, 3));
        pedido.adicionarPagamento(new Pagamento(FormaPagamento.SINAL, new BigDecimal("5.00")));

        return pedidoRepositorio.salvar(pedido);
    }

    @Test
    @DisplayName("buscarPorId carrega itens e pagamentos juntos")
    void buscarPorIdCarregaItensEPagamentosJuntos() {
        Pedido salvo = criarPedidoComItensEPagamento();

        Pedido recarregado = pedidoRepositorio.buscarPorId(salvo.getId()).orElseThrow();

        assertEquals(1, recarregado.getItens().size());
        assertEquals(1, recarregado.getPagamentos().size());
        assertEquals(new BigDecimal("12.00"), recarregado.calcularTotal());
        assertEquals(new BigDecimal("5.00"), recarregado.calcularValorPago());
    }

    @Test
    @DisplayName("buscarPorId com id inexistente retorna vazio")
    void buscarPorIdComIdInexistenteRetornaVazio() {
        assertTrue(pedidoRepositorio.buscarPorId(-1L).isEmpty());
    }

    @Test
    @DisplayName("listarComSaldoPendente só traz pedido com saldo e não cancelado")
    void listarComSaldoPendenteFiltraCorretamente() {
        Pedido comSaldo = criarPedidoComItensEPagamento(); // total 12.00, pago 5.00 -> saldo 7.00

        Pedido pago = criarPedidoComItensEPagamento();
        pago.adicionarPagamento(new Pagamento(FormaPagamento.RESTANTE_NA_ENTREGA, new BigDecimal("7.00")));
        pedidoRepositorio.salvar(pago);

        var pendentes = pedidoRepositorio.listarComSaldoPendente();

        assertTrue(pendentes.stream().anyMatch(p -> p.getId().equals(comSaldo.getId())));
        assertTrue(pendentes.stream().noneMatch(p -> p.getId().equals(pago.getId())));
    }
}
