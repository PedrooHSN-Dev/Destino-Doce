package destinodoce.servico;

import destinodoce.modelo.*;
import destinodoce.repositorio.PedidoRepositorio;
import destinodoce.util.JpaUtil;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PedidoServiceTest {

    private PedidoRepositorio pedidoRepositorio;
    private PedidoService service;
    private Produto trufa;
    private Cliente cliente;

    @BeforeAll
    static void iniciarBanco() {
        JpaUtil.iniciar("destinodoce-pu-teste");
    }

    @AfterAll
    static void encerrarBanco() {
        JpaUtil.encerrar();
    }

    @BeforeEach
    void prepararFixture() {
        pedidoRepositorio = new PedidoRepositorio();
        service = new PedidoService(pedidoRepositorio);

        trufa = new Produto("Trufa", CategoriaProduto.TRUFA, "Chocolate", new BigDecimal("4.00"));
        cliente = new Cliente("Cliente de teste", "62999990000", "Rua de teste, 1");

        EntityManager em = JpaUtil.getEntityManager();
        em.getTransaction().begin();
        em.persist(trufa);
        em.persist(cliente);
        em.getTransaction().commit();
        em.close();
    }

    @Test
    @DisplayName("pedido sem item é rejeitado")
    void pedidoSemItemEhRejeitado() {
        ValidacaoException erro = assertThrows(ValidacaoException.class, () -> service.criarPedido(
                TipoPedido.VENDA_IMEDIATA, null, List.of(),
                null, ModalidadeEntrega.RETIRADA, null));

        assertTrue(erro.getMessage().toLowerCase().contains("produto"));
    }

    @Test
    @DisplayName("encomenda sem cliente é rejeitada")
    void encomendaSemClienteEhRejeitada() {
        assertThrows(ValidacaoException.class, () -> service.criarPedido(
                TipoPedido.ENCOMENDA, null, List.of(new ItemPedido(trufa, 1)),
                LocalDate.now().plusDays(1), ModalidadeEntrega.ENTREGA, null));
    }

    @Test
    @DisplayName("encomenda sem data de entrega é rejeitada")
    void encomendaSemDataDeEntregaEhRejeitada() {
        assertThrows(ValidacaoException.class, () -> service.criarPedido(
                TipoPedido.ENCOMENDA, cliente, List.of(new ItemPedido(trufa, 1)),
                null, ModalidadeEntrega.ENTREGA, null));
    }

    @Test
    @DisplayName("pedido sem modalidade de entrega é rejeitado")
    void pedidoSemModalidadeEhRejeitado() {
        assertThrows(ValidacaoException.class, () -> service.criarPedido(
                TipoPedido.VENDA_IMEDIATA, null, List.of(new ItemPedido(trufa, 1)),
                null, null, null));
    }

    @Test
    @DisplayName("pedido válido é salvo com o total certo")
    void pedidoValidoEhPersistidoComTotalCorreto() {
        Pedido pedido = service.criarPedido(
                TipoPedido.VENDA_IMEDIATA, null, List.of(new ItemPedido(trufa, 3)),
                null, ModalidadeEntrega.RETIRADA, "sem observações");

        assertNotNull(pedido.getId());
        assertEquals(new BigDecimal("12.00"), pedido.calcularTotal());
        assertEquals(StatusPedido.PENDENTE, pedido.getStatus());
    }

    @Test
    @DisplayName("pagamento maior que o saldo é rejeitado")
    void pagamentoMaiorQueOSaldoEhRejeitado() {
        Pedido pedido = service.criarPedido(
                TipoPedido.VENDA_IMEDIATA, null, List.of(new ItemPedido(trufa, 1)),
                null, ModalidadeEntrega.RETIRADA, null);

        assertThrows(ValidacaoException.class, () ->
                service.registrarPagamento(pedido, FormaPagamento.INTEGRAL_NA_ENTREGA, new BigDecimal("999.00")));
    }

    @Test
    @DisplayName("pagamento válido reduz o saldo")
    void pagamentoValidoReduzSaldoPendente() {
        Pedido pedido = service.criarPedido(
                TipoPedido.VENDA_IMEDIATA, null, List.of(new ItemPedido(trufa, 5)),
                null, ModalidadeEntrega.RETIRADA, null);

        pedido = service.registrarPagamento(pedido, FormaPagamento.SINAL, new BigDecimal("8.00"));

        assertEquals(new BigDecimal("12.00"), pedido.calcularSaldoPendente());
    }

    @Test
    @DisplayName("status avança na sequência certa")
    void statusAvancaNaSequenciaEsperada() {
        Pedido pedido = service.criarPedido(
                TipoPedido.VENDA_IMEDIATA, null, List.of(new ItemPedido(trufa, 1)),
                null, ModalidadeEntrega.RETIRADA, null);

        pedido = service.alterarStatus(pedido, StatusPedido.EM_PRODUCAO);
        pedido = service.alterarStatus(pedido, StatusPedido.PRONTO);
        pedido = service.alterarStatus(pedido, StatusPedido.ENTREGUE);

        assertEquals(StatusPedido.ENTREGUE, pedido.getStatus());
    }

    @Test
    @DisplayName("pedido cancelado não pode ser reaberto")
    void pedidoCanceladoNaoPodeSerReaberto() {
        Pedido pedido = service.criarPedido(
                TipoPedido.VENDA_IMEDIATA, null, List.of(new ItemPedido(trufa, 1)),
                null, ModalidadeEntrega.RETIRADA, null);

        Pedido cancelado = service.alterarStatus(pedido, StatusPedido.CANCELADO);

        assertThrows(ValidacaoException.class, () -> service.alterarStatus(cancelado, StatusPedido.PENDENTE));
    }
}
