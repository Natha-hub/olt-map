
package br.com.oltmap.controller;

import br.com.oltmap.repository.EquipamentoRepository;
import br.com.oltmap.repository.ConexaoRepository;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class DashboardController {

    @FXML
    private Label totalEquipamentos;

    @FXML
    private Label totalConexoes;

    @FXML
    public void initialize() {
        carregarIndicadores();
    }

    private void carregarIndicadores() {
        try {
            EquipamentoRepository equipamentoRepo =
                    new EquipamentoRepository();

            ConexaoRepository conexaoRepo =
                    new ConexaoRepository();

            int equipamentos =
                    equipamentoRepo.listarTodos().size();

            int conexoes =
                    conexaoRepo.listarTodas().size();

            totalEquipamentos.setText(
                    String.valueOf(equipamentos)
            );

            totalConexoes.setText(
                    String.valueOf(conexoes)
            );

        } catch (Exception e) {
            e.printStackTrace();

            totalEquipamentos.setText("--");
            totalConexoes.setText("--");
        }
    }
}
