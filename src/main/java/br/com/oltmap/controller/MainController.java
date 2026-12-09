
package br.com.oltmap.controller;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class MainController {

    @FXML
    private Label tituloPagina;

    @FXML
    private StackPane areaConteudo;

    @FXML
    public void initialize() {
        abrirDashboard();
    }

    @FXML
    private void abrirDashboard() {
        carregarTela("Dashboard", "/fxml/dashboard.fxml");
    }

    @FXML
    private void abrirEquipamentos() {
        carregarTela("Equipamentos", "/fxml/equipamentos.fxml");
    }

    @FXML
    private void abrirVlans() {
        carregarTela("VLANs", "/fxml/vlans.fxml");
    }

    @FXML
    private void abrirMonitoramento() {
        carregarTela("Monitoramento de Roteadores", "/fxml/monitoramento.fxml");
    }

    @FXML
    private void abrirMapa() {
        carregarTela("Mapa da Rede", "/fxml/mapa.fxml");
    }

    private void carregarTela(String titulo, String caminho) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(caminho)
            );

            Node tela = loader.load();

            areaConteudo.getChildren().setAll(tela);
            tituloPagina.setText(titulo);

        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
            tituloPagina.setText("Erro ao carregar: " + titulo);
        }
    }
}
