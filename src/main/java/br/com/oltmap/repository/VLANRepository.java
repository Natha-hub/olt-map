
package br.com.oltmap.repository;

import br.com.oltmap.model.VLAN;
import br.com.oltmap.persistencia.JPAUtil;
import jakarta.persistence.EntityManager;
import java.util.List;

public class VLANRepository {

    public VLAN salvar(VLAN vlan) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            VLAN salvo;

            if (vlan.getId() == null) {
                em.persist(vlan);
                salvo = vlan;
            } else {
                salvo = em.merge(vlan);
            }

            em.getTransaction().commit();
            return salvo;

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public List<VLAN> listarTodas() {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT v FROM VLAN v ORDER BY v.numero",
                    VLAN.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public VLAN buscarPorId(Long id) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.find(VLAN.class, id);
        } finally {
            em.close();
        }
    }

    public void excluir(Long id) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            VLAN vlan = em.find(VLAN.class, id);

            if (vlan != null) {
                em.remove(vlan);
            }

            em.getTransaction().commit();

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}
