package destinodoce.repositorio;

import destinodoce.modelo.Pedido;
import destinodoce.modelo.StatusPedido;
import destinodoce.modelo.TipoPedido;
import destinodoce.util.JpaUtil;
import jakarta.persistence.EntityManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class PedidoRepositorio {

    public Pedido salvar(Pedido pedido) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (pedido.getId() == null) {
                em.persist(pedido);
            } else {
                pedido = em.merge(pedido);
            }
            em.getTransaction().commit();
            return pedido;
        } catch (RuntimeException e) {
            rollbackSeAtivo(em);
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Pedido> buscarPorId(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {

            List<Pedido> resultado = em.createQuery(
                            "select distinct p from Pedido p "
                                    + "left join fetch p.itens i left join fetch i.produto "
                                    + "left join fetch p.cliente "
                                    + "where p.id = :id",
                            Pedido.class)
                    .setParameter("id", id)
                    .getResultList();
            if (resultado.isEmpty()) {
                return Optional.empty();
            }
            em.createQuery(
                            "select distinct p from Pedido p "
                                    + "left join fetch p.pagamentos "
                                    + "where p.id = :id",
                            Pedido.class)
                    .setParameter("id", id)
                    .getResultList();
            return resultado.stream().findFirst();
        } finally {
            em.close();
        }
    }

    public List<Pedido> listarTodos() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "select distinct p from Pedido p left join fetch p.cliente left join fetch p.itens order by p.data desc",
                            Pedido.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Pedido> listarComSaldoPendente() {
        EntityManager em = JpaUtil.getEntityManager();
        try {

            List<Pedido> naoCancelados = em.createQuery(
                            "select distinct p from Pedido p "
                                    + "left join fetch p.itens i left join fetch i.produto "
                                    + "left join fetch p.cliente "
                                    + "where p.status <> destinodoce.modelo.StatusPedido.CANCELADO "
                                    + "order by p.data desc",
                            Pedido.class)
                    .getResultList();
            if (!naoCancelados.isEmpty()) {
                em.createQuery(
                                "select distinct p from Pedido p "
                                        + "left join fetch p.pagamentos "
                                        + "where p.status <> destinodoce.modelo.StatusPedido.CANCELADO",
                                Pedido.class)
                        .getResultList();
            }
            return naoCancelados.stream()
                    .filter(p -> p.calcularSaldoPendente().signum() > 0)
                    .toList();
        } finally {
            em.close();
        }
    }

    public List<Pedido> listarPorStatus(StatusPedido status) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "select distinct p from Pedido p left join fetch p.cliente left join fetch p.itens "
                                    + "where p.status = :status order by p.data desc",
                            Pedido.class)
                    .setParameter("status", status)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Pedido> listarPorTipo(TipoPedido tipo) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "select distinct p from Pedido p left join fetch p.cliente left join fetch p.itens "
                                    + "where p.tipo = :tipo order by p.data desc",
                            Pedido.class)
                    .setParameter("tipo", tipo)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Pedido> pesquisarPorNomeCliente(String trechoDoNome) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            String termo = "%" + trechoDoNome.toLowerCase() + "%";
            return em.createQuery(
                            "select distinct p from Pedido p left join fetch p.cliente c left join fetch p.itens "
                                    + "where lower(c.nome) like :termo order by p.data desc",
                            Pedido.class)
                    .setParameter("termo", termo)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public java.math.BigDecimal totalVendidoNoPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            java.math.BigDecimal total = em.createQuery(
                            "select coalesce(sum(i.quantidade * i.precoUnitario), 0) "
                                    + "from ItemPedido i "
                                    + "where i.pedido.data between :inicio and :fim "
                                    + "and i.pedido.status <> destinodoce.modelo.StatusPedido.CANCELADO",
                            java.math.BigDecimal.class)
                    .setParameter("inicio", inicio)
                    .setParameter("fim", fim)
                    .getSingleResult();
            return total;
        } finally {
            em.close();
        }
    }

    public List<Object[]> produtosMaisVendidos() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "select i.produto, sum(i.quantidade) as totalVendido "
                                    + "from ItemPedido i "
                                    + "where i.pedido.status <> destinodoce.modelo.StatusPedido.CANCELADO "
                                    + "group by i.produto "
                                    + "order by totalVendido desc",
                            Object[].class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public java.math.BigDecimal totalRecebidoNoPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "select coalesce(sum(pg.valor), 0) from Pagamento pg "
                                    + "where pg.data between :inicio and :fim",
                            java.math.BigDecimal.class)
                    .setParameter("inicio", inicio)
                    .setParameter("fim", fim)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    public void excluir(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Pedido pedido = em.find(Pedido.class, id);
            if (pedido != null) {
                em.remove(pedido);
            }
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            rollbackSeAtivo(em);
            throw e;
        } finally {
            em.close();
        }
    }

    private void rollbackSeAtivo(EntityManager em) {
        if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
        }
    }
}
