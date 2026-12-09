
package br.com.oltmap.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "acessos_usuario_rb",
        uniqueConstraints = {
            @UniqueConstraint(
                    name = "uk_usuario_equipamento",
                    columnNames = {"usuario_id", "equipamento_id"}
            )
        }
)
public class AcessoUsuarioRB {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private UsuarioRB usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipamento_id", nullable = false)
    private Equipamento equipamento;

    @Column(nullable = false, length = 20)
    private String status = "PENDENTE";

    @Column(length = 500)
    private String mensagem;

    @Column
    private LocalDateTime atualizadoEm;

    public AcessoUsuarioRB() {
    }

    public AcessoUsuarioRB(Equipamento equipamento) {
        this.equipamento = equipamento;
        this.status = "PENDENTE";
    }

    @PrePersist
    @PreUpdate
    public void atualizarData() {
        this.atualizadoEm = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public UsuarioRB getUsuario() {
        return usuario;
    }

    public void setUsuario(UsuarioRB usuario) {
        this.usuario = usuario;
    }

    public Equipamento getEquipamento() {
        return equipamento;
    }

    public void setEquipamento(Equipamento equipamento) {
        this.equipamento = equipamento;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public void setAtualizadoEm(LocalDateTime atualizadoEm) {
        this.atualizadoEm = atualizadoEm;
    }
}
