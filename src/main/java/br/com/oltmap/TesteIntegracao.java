package br.com.oltmap;

import br.com.oltmap.model.Equipamento;
import br.com.oltmap.model.VLAN;
import br.com.oltmap.model.Conexao;

import br.com.oltmap.repository.EquipamentoRepository;
import br.com.oltmap.repository.VLANRepository;
import br.com.oltmap.repository.ConexaoRepository;

import br.com.oltmap.persistencia.JPAUtil;

import java.util.List;

public class TesteIntegracao {

    public static void main(String[] args) {

        try {
            // 1. Instanciar os repositórios
            EquipamentoRepository equipamentoRepo =
                    new EquipamentoRepository();

            VLANRepository vlanRepo =
                    new VLANRepository();

            ConexaoRepository conexaoRepo =
                    new ConexaoRepository();

            // 2. Criar os equipamentos
            Equipamento switch1 = new Equipamento(
                    "SW-CORE-01",
                    "SWITCH",
                    "Cisco Catalyst",
                    "192.168.1.1",
                    "Switch principal da infraestrutura"
            );

            Equipamento olt1 = new Equipamento(
                    "OLT-CENTRO-01",
                    "OLT",
                    "Parks",
                    "192.168.1.2",
                    "OLT principal da rede GPON"
            );

            // 3. Salvar os equipamentos
            equipamentoRepo.salvar(switch1);
            equipamentoRepo.salvar(olt1);

            // 4. Criar e salvar uma VLAN
            VLAN vlan100 = new VLAN(
                    100,
                    "Gerenciamento"
            );

            vlanRepo.salvar(vlan100);

            // 5. Associar a VLAN aos equipamentos
            switch1.adicionarVlan(vlan100);
            olt1.adicionarVlan(vlan100);

            equipamentoRepo.salvar(switch1);
            equipamentoRepo.salvar(olt1);

            // 6. Criar conexão entre switch e OLT
            Conexao conexao = new Conexao(
                    switch1,
                    olt1,
                    "Gi0/1",
                    "GE1",
                    "Conexão principal entre switch e OLT"
            );

            conexaoRepo.salvar(conexao);

            // 7. Consultar equipamentos
            System.out.println("\n=== EQUIPAMENTOS ===");

            List<Equipamento> equipamentos =
                    equipamentoRepo.listarTodos();

            for (Equipamento equipamento : equipamentos) {
                System.out.println(
                        equipamento.getNome()
                        + " - " + equipamento.getTipo()
                );
            }

            // 8. Consultar VLANs
            System.out.println("\n=== VLANS ===");

            List<VLAN> vlans = vlanRepo.listarTodas();

            for (VLAN vlan : vlans) {
                System.out.println(
                        "VLAN " + vlan.getNumero()
                        + " - " + vlan.getDescricao()
                );
            }

            // 9. Consultar conexões
            System.out.println("\n=== CONEXOES ===");

            List<Conexao> conexoes =
                    conexaoRepo.listarTodas();

            for (Conexao c : conexoes) {
                System.out.println(
                        c.getEquipamentoOrigem().getNome()
                        + " -> "
                        + c.getEquipamentoDestino().getNome()
                );
            }

            System.out.println("\nTESTE CONCLUIDO!");

        } catch (Exception e) {
            e.printStackTrace();

        } finally {
            JPAUtil.fechar();
        }
    }
}