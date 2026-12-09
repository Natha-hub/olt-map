
package br.com.oltmap.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "usuarios_rb")
public class UsuarioRB {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String nomeUsuario;

    @Column(nullable = false, length = 30)
    private String perfilPermissao;

    @Column(length = 255)
    private String descricao;

    @Column(nullable = false)
    private boolean ativo = true;

    @OneToMany(
            mappedBy = "usuario",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("id ASC")
    private List<AcessoUsuarioRB> acessos = new ArrayList<>();

    public UsuarioRB() {
    }

    public UsuarioRB(String nomeUsuario, String perfilPermissao) {
        this.nomeUsuario = nomeUsuario;
        this.perfilPermissao = perfilPermissao;
    }

    public void adicionarAcesso(AcessoUsuarioRB acesso) {
        if (acesso == null) {
            return;
        }

        acessos.add(acesso);
        acesso.setUsuario(this);
    }

    public void removerAcesso(AcessoUsuarioRB acesso) {
        if (acesso == null) {
            return;
        }

        acessos.remove(acesso);
        acesso.setUsuario(null);
    }

    public Long getId() {
        return id;
    }

    public String getNomeUsuario() {
        return nomeUsuario;
    }

    public void setNomeUsuario(String nomeUsuario) {
        this.nomeUsuario = nomeUsuario;
    }

    public String getPerfilPermissao() {
        return perfilPermissao;
    }

    public void setPerfilPermissao(String perfilPermissao) {
        this.perfilPermissao = perfilPermissao;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public List<AcessoUsuarioRB> getAcessos() {
        return acessos;
    }

    public void setAcessos(List<AcessoUsuarioRB> acessos) {
        this.acessos = acessos;
    }
}
