
package br.com.oltmap.controller;

import br.com.oltmap.model.Equipamento;
import br.com.oltmap.repository.ConexaoRepository;
import br.com.oltmap.repository.EquipamentoRepository;
import br.com.oltmap.repository.VLANRepository;
import java.util.List;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class DashboardController {

    @FXML
    private Label totalEquipamentos;

    @FXML
    private Label totalOlts;

    @FXML
    private Label totalSwitches;

    @FXML
    private Label totalVlans;

    @FXML
    private Label totalConexoes;

    @FXML
    public void initialize() {
        carregarIndicadores();
        System.out.println("Dashboard carregado!");
    }

    private void carregarIndicadores() {

        try {
            EquipamentoRepository equipamentoRepo =
                    new EquipamentoRepository();

            VLANRepository vlanRepo =
                    new VLANRepository();

            ConexaoRepository conexaoRepo =
                    new ConexaoRepository();

            List<Equipamento> equipamentos =
                    equipamentoRepo.listarTodos();

            long quantidadeOlts = equipamentos.stream()
                    .filter(e -> e.getTipo() != null)
                    .filter(e -> e.getTipo().equalsIgnoreCase("OLT"))
                    .count();

            long quantidadeSwitches = equipamentos.stream()
                    .filter(e -> e.getTipo() != null)
                    .filter(e -> e.getTipo().equalsIgnoreCase("SWITCH"))
                    .count();

            int quantidadeVlans = vlanRepo.listarTodas().size();

            int quantidadeConexoes = conexaoRepo.listarTodas().size();

            totalEquipamentos.setText(
                    String.valueOf(equipamentos.size())
            );

            totalOlts.setText(
                    String.valueOf(quantidadeOlts)
            );

            totalSwitches.setText(
                    String.valueOf(quantidadeSwitches)
            );

            totalVlans.setText(
                    String.valueOf(quantidadeVlans)
            );

            totalConexoes.setText(
                    String.valueOf(quantidadeConexoes)
            );

        } catch (Exception e) {
            e.printStackTrace();

            totalEquipamentos.setText("--");
            totalOlts.setText("--");
            totalSwitches.setText("--");
            totalVlans.setText("--");
            totalConexoes.setText("--");
        }
    }
}
