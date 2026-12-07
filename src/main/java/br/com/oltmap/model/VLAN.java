
package br.com.oltmap.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "vlans")
public class VLAN {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer numero;

    @Column(length = 100)
    private String descricao;

    @ManyToMany(mappedBy = "vlans")
    private Set<Equipamento> equipamentos = new HashSet<>();

    public VLAN() {
    }

    public VLAN(Integer numero, String descricao) {
        this.numero = numero;
        this.descricao = descricao;
    }

    public Long getId() {
        return id;
    }

    public Integer getNumero() {
        return numero;
    }

    public void setNumero(Integer numero) {
        this.numero = numero;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Set<Equipamento> getEquipamentos() {
        return equipamentos;
    }
}
