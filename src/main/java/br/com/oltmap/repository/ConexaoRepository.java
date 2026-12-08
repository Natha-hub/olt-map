package br.com.oltmap.repository;

import br.com.oltmap.model.Conexao;
import br.com.oltmap.persistencia.JPAUtil;
import jakarta.persistence.EntityManager;
import java.util.List;

public class ConexaoRepository {

    public void salvar(Conexao conexao) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();
            em.persist(conexao);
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

    
public List<Conexao> listarTodas() {
    EntityManager em = JPAUtil.getEntityManager();

    try {
        return em.createQuery(
                "SELECT c FROM Conexao c "
                + "JOIN FETCH c.equipamentoOrigem "
                + "JOIN FETCH c.equipamentoDestino",
                Conexao.class
        ).getResultList();

    } finally {
        em.close();
    }
}


    public void excluir(Long id) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            Conexao conexao = em.find(Conexao.class, id);

            if (conexao != null) {
                em.remove(conexao);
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