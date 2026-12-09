package br.com.oltmap.repository;

import br.com.oltmap.model.AcessoUsuarioRB;
import br.com.oltmap.model.Equipamento;
import br.com.oltmap.model.UsuarioRB;
import br.com.oltmap.persistencia.JPAUtil;

import jakarta.persistence.EntityManager;
import java.util.ArrayList;
import java.util.List;

public class UsuarioRBRepository {

    public UsuarioRB salvarComRoteadores(UsuarioRB usuario, List<Long> idsRoteadores) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            UsuarioRB gerenciado;
            if (usuario.getId() == null) {
                gerenciado = usuario;
            } else {
                gerenciado = em.find(UsuarioRB.class, usuario.getId());
                if (gerenciado == null) {
                    throw new IllegalArgumentException("Usuário não encontrado.");
                }
                gerenciado.setNomeUsuario(usuario.getNomeUsuario());
                gerenciado.setPerfilPermissao(usuario.getPerfilPermissao());
                gerenciado.setDescricao(usuario.getDescricao());
                gerenciado.setAtivo(usuario.isAtivo());
            }

            // Remove os vínculos antigos; o orphanRemoval exclui os registros anteriores.
            for (AcessoUsuarioRB acesso : new ArrayList<>(gerenciado.getAcessos())) {
                gerenciado.removerAcesso(acesso);
            }

            for (Long equipamentoId : idsRoteadores) {
                Equipamento equipamento = em.find(Equipamento.class, equipamentoId);
                if (equipamento == null) {
                    throw new IllegalArgumentException(
                            "Roteador não encontrado: " + equipamentoId
                    );
                }
                gerenciado.adicionarAcesso(new AcessoUsuarioRB(equipamento));
            }

            if (gerenciado.getId() == null) {
                em.persist(gerenciado);
            }

            em.getTransaction().commit();
            return gerenciado;

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public List<UsuarioRB> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT DISTINCT u "
                    + "FROM UsuarioRB u "
                    + "LEFT JOIN FETCH u.acessos a "
                    + "LEFT JOIN FETCH a.equipamento "
                    + "ORDER BY u.nomeUsuario",
                    UsuarioRB.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public UsuarioRB buscarPorId(Long id) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            List<UsuarioRB> resultados = em.createQuery(
                    "SELECT DISTINCT u "
                    + "FROM UsuarioRB u "
                    + "LEFT JOIN FETCH u.acessos a "
                    + "LEFT JOIN FETCH a.equipamento "
                    + "WHERE u.id = :id",
                    UsuarioRB.class
            ).setParameter("id", id).getResultList();

            return resultados.isEmpty() ? null : resultados.get(0);
        } finally {
            em.close();
        }
    }

    public UsuarioRB buscarPorNome(String nomeUsuario) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            List<UsuarioRB> resultados = em.createQuery(
                    "SELECT u FROM UsuarioRB u "
                    + "WHERE LOWER(u.nomeUsuario) = LOWER(:nome)",
                    UsuarioRB.class
            ).setParameter("nome", nomeUsuario).getResultList();

            return resultados.isEmpty() ? null : resultados.get(0);
        } finally {
            em.close();
        }
    }

    public void atualizarStatusAcesso(Long acessoId, String status, String mensagem) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();

            AcessoUsuarioRB acesso = em.find(AcessoUsuarioRB.class, acessoId);
            if (acesso == null) {
                throw new IllegalArgumentException("Acesso não encontrado: " + acessoId);
            }

            acesso.setStatus(status);
            acesso.setMensagem(mensagem);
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

    public void excluir(Long id) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            em.getTransaction().begin();
            UsuarioRB usuario = em.find(UsuarioRB.class, id);
            if (usuario != null) {
                em.remove(usuario);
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
