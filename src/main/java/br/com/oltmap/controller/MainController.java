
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
        carregarTela("Roteadores", "/fxml/equipamentos.fxml");
    }

    @FXML
    private void abrirMonitoramento() {
        carregarTela("Monitoramento", "/fxml/monitoramento.fxml");
    }

    private void carregarTela(String titulo, String caminho) {

        try {
            // Verifica se o arquivo FXML existe
            var recurso = getClass().getResource(caminho);

            if (recurso == null) {
                throw new IOException(
                    "FXML não encontrado: " + caminho
                );
            }

            // Carrega a tela
            FXMLLoader loader = new FXMLLoader(recurso);

            Node tela = loader.load();

            // Atualiza o conteúdo principal
            areaConteudo.getChildren().setAll(tela);

            // Atualiza o título da página
            tituloPagina.setText(titulo);

        } catch (Exception e) {

            System.err.println(
                "Erro ao carregar a tela: " + titulo
            );

            System.err.println(
                "Arquivo FXML: " + caminho
            );

            e.printStackTrace();

            tituloPagina.setText(
                "Erro ao carregar: " + titulo
            );
        }
    }
}
