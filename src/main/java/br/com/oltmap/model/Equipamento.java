
package br.com.oltmap.model;

import jakarta.persistence.*;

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

    // Configurações SNMP
    @Column(length = 100)
    private String comunidadeSnmp = "rbmonitor";

    @Column
    private int portaSnmp = 161;

    @Column
    private int indiceInterface = 1;

    // Configurações SSH
    @Column(length = 100)
    private String usuarioSsh;

    @Column
    private int portaSsh = 22;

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

    public String getComunidadeSnmp() {
        return comunidadeSnmp;
    }

    public void setComunidadeSnmp(String comunidadeSnmp) {
        this.comunidadeSnmp = comunidadeSnmp;
    }

    public int getPortaSnmp() {
        return portaSnmp;
    }

    public void setPortaSnmp(int portaSnmp) {
        this.portaSnmp = portaSnmp;
    }

    public int getIndiceInterface() {
        return indiceInterface;
    }

    public void setIndiceInterface(int indiceInterface) {
        this.indiceInterface = indiceInterface;
    }

    public String getUsuarioSsh() {
        return usuarioSsh;
    }

    public void setUsuarioSsh(String usuarioSsh) {
        this.usuarioSsh = usuarioSsh;
    }

    public int getPortaSsh() {
        return portaSsh;
    }

    public void setPortaSsh(int portaSsh) {
        this.portaSsh = portaSsh;
    }
}
