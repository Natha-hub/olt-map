
package br.com.oltmap.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "equipamentos")
public class Equipamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 20)
    private String tipo;

    @Column(length = 100)
    private String modelo;

    @Column(length = 50)
    private String ipGerencia;

    @Column(length = 255)
    private String descricao;

    @Column(length = 100)
    private String comunidadeSnmp = "rbmonitor";

    private Integer portaSnmp = 161;

    private Integer indiceInterface = 1;

    @Column(length = 80)
    private String usuarioSsh;

    private Integer portaSsh = 22;

    @ManyToMany
    @JoinTable(
        name = "equipamento_vlan",
        joinColumns = @JoinColumn(name = "equipamento_id"),
        inverseJoinColumns = @JoinColumn(name = "vlan_id")
    )
    private Set<VLAN> vlans = new HashSet<>();

    public Equipamento() {
    }

    public Equipamento(String nome, String tipo, String modelo,
                       String ipGerencia, String descricao) {
        this.nome = nome;
        this.tipo = tipo;
        this.modelo = modelo;
        this.ipGerencia = ipGerencia;
        this.descricao = descricao;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getIpGerencia() {
        return ipGerencia;
    }

    public void setIpGerencia(String ipGerencia) {
        this.ipGerencia = ipGerencia;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getComunidadeSnmp() { return comunidadeSnmp; }
    public void setComunidadeSnmp(String v) { this.comunidadeSnmp = v; }
    public Integer getPortaSnmp() { return portaSnmp; }
    public void setPortaSnmp(Integer v) { this.portaSnmp = v; }
    public Integer getIndiceInterface() { return indiceInterface; }
    public void setIndiceInterface(Integer v) { this.indiceInterface = v; }
    public String getUsuarioSsh() { return usuarioSsh; }
    public void setUsuarioSsh(String v) { this.usuarioSsh = v; }
    public Integer getPortaSsh() { return portaSsh; }
    public void setPortaSsh(Integer v) { this.portaSsh = v; }

    public Set<VLAN> getVlans() {
        return vlans;
    }

    public void adicionarVlan(VLAN vlan) {
        this.vlans.add(vlan);
        vlan.getEquipamentos().add(this);
    }
}
