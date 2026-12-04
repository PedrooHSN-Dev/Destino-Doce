package destinodoce.repositorio;

import destinodoce.modelo.CategoriaProduto;
import destinodoce.modelo.Produto;
import destinodoce.util.JpaUtil;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class ProdutoRepositorio {

    public Produto salvar(Produto produto) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (produto.getId() == null) {
                em.persist(produto);
            } else {
                produto = em.merge(produto);
            }
            em.getTransaction().commit();
            return produto;
        } catch (RuntimeException e) {
            rollbackSeAtivo(em);
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Produto> buscarPorId(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Produto.class, id));
        } finally {
            em.close();
        }
    }

    public long contarTodos() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("select count(p) from Produto p", Long.class).getSingleResult();
        } finally {
            em.close();
        }
    }

    public List<Produto> listarAtivos() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "select p from Produto p where p.ativo = true order by p.categoria, p.nome, p.sabor",
                            Produto.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Produto> listarTodos() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "select p from Produto p order by p.categoria, p.nome, p.sabor",
                            Produto.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Produto> listarPorCategoria(CategoriaProduto categoria) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                            "select p from Produto p where p.categoria = :categoria order by p.nome, p.sabor",
                            Produto.class)
                    .setParameter("categoria", categoria)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Produto> pesquisar(String termoDeBusca) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            String termo = "%" + termoDeBusca.toLowerCase() + "%";
            return em.createQuery(
                            "select p from Produto p "
                                    + "where lower(p.nome) like :termo or lower(p.sabor) like :termo "
                                    + "order by p.nome, p.sabor",
                            Produto.class)
                    .setParameter("termo", termo)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public void excluir(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Produto produto = em.find(Produto.class, id);
            if (produto != null) {
                em.remove(produto);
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
