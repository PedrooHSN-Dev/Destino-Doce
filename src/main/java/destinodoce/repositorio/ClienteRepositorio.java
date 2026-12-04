package destinodoce.repositorio;

import destinodoce.modelo.Cliente;
import destinodoce.util.JpaUtil;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class ClienteRepositorio {

    public Cliente salvar(Cliente cliente) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (cliente.getId() == null) {
                em.persist(cliente);
            } else {
                cliente = em.merge(cliente);
            }
            em.getTransaction().commit();
            return cliente;
        } catch (RuntimeException e) {
            rollbackSeAtivo(em);
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Cliente> buscarPorId(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Cliente.class, id));
        } finally {
            em.close();
        }
    }

    public List<Cliente> listarTodos() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("select c from Cliente c order by c.nome", Cliente.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Cliente> pesquisarPorNome(String trechoDoNome) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            String termo = "%" + trechoDoNome.toLowerCase() + "%";
            return em.createQuery(
                            "select c from Cliente c where lower(c.nome) like :termo order by c.nome",
                            Cliente.class)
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
            Cliente cliente = em.find(Cliente.class, id);
            if (cliente != null) {
                em.remove(cliente);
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
