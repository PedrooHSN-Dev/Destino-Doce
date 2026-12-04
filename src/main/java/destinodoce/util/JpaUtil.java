package destinodoce.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public final class JpaUtil {

    private static final String UNIDADE_PADRAO = "destinodoce-pu";

    private static EntityManagerFactory factory;

    private JpaUtil() {
    }

    public static void iniciar() {
        iniciar(UNIDADE_PADRAO);
    }

    public static void iniciar(String unidadePersistencia) {
        if (factory != null && factory.isOpen()) {
            return;
        }
        factory = Persistence.createEntityManagerFactory(unidadePersistencia);
    }

    public static EntityManager getEntityManager() {
        if (factory == null || !factory.isOpen()) {
            throw new IllegalStateException(
                    "JpaUtil não foi iniciado. Chame JpaUtil.iniciar() antes de usar o banco de dados.");
        }
        return factory.createEntityManager();
    }

    public static java.nio.file.Path getArquivoBanco() {
        return java.nio.file.Paths.get("dados", "destinodoce.mv.db");
    }

    public static void encerrar() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
    }
}
