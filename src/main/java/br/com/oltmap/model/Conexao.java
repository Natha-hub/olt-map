
package br.com.oltmap.model;

import jakarta.persistence.*;

@Entity
@Table(name = "conexoes")
public class Conexao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipamento_origem_id", nullable = false)
    private Equipamento equipamentoOrigem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipamento_destino_id", nullable = false)
    private Equipamento equipamentoDestino;

    @Column(length = 50)
    private String portaOrigem;

    @Column(length = 50)
    private String portaDestino;

    @Column(length = 255)
    private String descricao;

    public Conexao() {
    }

    public Conexao(Equipamento equipamentoOrigem,
                   Equipamento equipamentoDestino,
                   String portaOrigem,
                   String portaDestino,
                   String descricao) {
        this.equipamentoOrigem = equipamentoOrigem;
        this.equipamentoDestino = equipamentoDestino;
        this.portaOrigem = portaOrigem;
        this.portaDestino = portaDestino;
        this.descricao = descricao;
    }

    public Long getId() {
        return id;
    }

    public Equipamento getEquipamentoOrigem() {
        return equipamentoOrigem;
    }

    public void setEquipamentoOrigem(Equipamento equipamentoOrigem) {
        this.equipamentoOrigem = equipamentoOrigem;
    }

    public Equipamento getEquipamentoDestino() {
        return equipamentoDestino;
    }

    public void setEquipamentoDestino(Equipamento equipamentoDestino) {
        this.equipamentoDestino = equipamentoDestino;
    }

    public String getPortaOrigem() {
        return portaOrigem;
    }

    public void setPortaOrigem(String portaOrigem) {
        this.portaOrigem = portaOrigem;
    }

    public String getPortaDestino() {
        return portaDestino;
    }

    public void setPortaDestino(String portaDestino) {
        this.portaDestino = portaDestino;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}
