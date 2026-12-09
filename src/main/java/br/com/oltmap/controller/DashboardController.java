
package br.com.oltmap.controller;

import br.com.oltmap.repository.EquipamentoRepository;
import br.com.oltmap.repository.ConexaoRepository;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;

public class DashboardController {

    @FXML
    private Label totalEquipamentos;

    @FXML
    private Label totalConexoes;

    private final EquipamentoRepository equipamentoRepo =
            new EquipamentoRepository();

    private final ConexaoRepository conexaoRepo =
            new ConexaoRepository();

    @FXML
    public void initialize() {
        carregarIndicadores();
    }

    private void carregarIndicadores() {

        carregarTotalEquipamentos();

        carregarTotalConexoes();
    }

    private void carregarTotalEquipamentos() {

        try {
            int total = equipamentoRepo.listarTodos().size();

            totalEquipamentos.setText(String.valueOf(total));

            totalEquipamentos.setTooltip(null);

        } catch (Exception e) {

            totalEquipamentos.setText("ERRO");

            totalEquipamentos.setTooltip(
                    new Tooltip(e.getMessage())
            );

            System.err.println(
                    "ERRO AO CONSULTAR EQUIPAMENTOS:"
            );

            e.printStackTrace();
        }
    }

    private void carregarTotalConexoes() {

        try {
            int total = conexaoRepo.listarTodas().size();

            totalConexoes.setText(String.valueOf(total));

            totalConexoes.setTooltip(null);

        } catch (Exception e) {

            totalConexoes.setText("ERRO");

            totalConexoes.setTooltip(
                    new Tooltip(e.getMessage())
            );

            System.err.println(
                    "ERRO AO CONSULTAR CONEXOES:"
            );

            e.printStackTrace();
        }
    }
}
