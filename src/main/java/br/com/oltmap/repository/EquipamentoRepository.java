
package br.com.oltmap.repository;

import br.com.oltmap.model.Equipamento;
import br.com.oltmap.persistencia.JPAUtil;
import jakarta.persistence.EntityManager;
import java.util.List;

public class EquipamentoRepository {

    public Equipamento salvar(Equipamento equipamento) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            Equipamento salvo;

            if (equipamento.getId() == null) {
                em.persist(equipamento);
                salvo = equipamento;
            } else {
                salvo = em.merge(equipamento);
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

    public List<Equipamento> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT e FROM Equipamento e ORDER BY e.nome",
                    Equipamento.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public Equipamento buscarPorId(Long id) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.find(Equipamento.class, id);
        } finally {
            em.close();
        }
    }

    public void excluir(Long id) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            Equipamento equipamento = em.find(Equipamento.class, id);

            if (equipamento != null) {
                em.remove(equipamento);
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
