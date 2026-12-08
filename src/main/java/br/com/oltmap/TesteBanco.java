package br.com.oltmap;

import br.com.oltmap.persistencia.JPAUtil;
import jakarta.persistence.EntityManager;

public class TesteBanco {

    public static void main(String[] args) {

        EntityManager em = null;

        try {
            em = JPAUtil.getEntityManager();

            System.out.println("Conexão com o banco realizada!");

            Long quantidade = em.createQuery(
                    "SELECT COUNT(e) FROM Equipamento e", Long.class
            ).getSingleResult();

            System.out.println("Equipamentos cadastrados: " + quantidade);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }

            JPAUtil.fechar();
        }
    }
}