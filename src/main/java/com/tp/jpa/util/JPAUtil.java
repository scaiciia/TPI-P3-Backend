package com.tp.jpa.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Mantiene una única EntityManagerFactory para toda la aplicación.
 * Se cierra al salir del menú principal llamando a {@link #close()}.
 */
public final class JPAUtil {

    private static final EntityManagerFactory EMF = crearFactory();

    private JPAUtil() {
    }

    private static EntityManagerFactory crearFactory() {
        try {
            return Persistence.createEntityManagerFactory("JPA_DB");
        } catch (Throwable ex) {
            System.err.println("La creación inicial de EntityManagerFactory falló: " + ex.getMessage());
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static EntityManager getEntityManager() {
        return EMF.createEntityManager();
    }

    public static void close() {
        if (EMF.isOpen()) {
            EMF.close();
        }
    }

    /**
     * Alias conservado para compatibilidad con entregas anteriores.
     */
    public static void shutdown() {
        close();
    }
}
