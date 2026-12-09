package br.com.oltmap.controller;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class MainController {

    @FXML private Label tituloPagina;
    @FXML private StackPane areaConteudo;
    @FXML private Button botaoDashboard;
    @FXML private Button botaoEquipamentos;
    @FXML private Button botaoMonitoramento;
    @FXML private Button botaoUsuarios;

    @FXML
    public void initialize() {
        abrirDashboard();
    }

    @FXML
    private void abrirDashboard() {
        carregarTela("Dashboard", "/fxml/dashboard.fxml", botaoDashboard);
    }

    @FXML
    private void abrirEquipamentos() {
        carregarTela("Roteadores", "/fxml/equipamentos.fxml", botaoEquipamentos);
    }

    @FXML
    private void abrirMonitoramento() {
        carregarTela("Monitoramento", "/fxml/monitoramento.fxml", botaoMonitoramento);
    }

    @FXML
    private void abrirUsuarios() {
        carregarTela("Usuários RB", "/fxml/usuarios.fxml", botaoUsuarios);
    }

    private void carregarTela(String titulo, String caminho, Button botaoAtivo) {
        try {
            var recurso = getClass().getResource(caminho);

            if (recurso == null) {
                throw new IOException("FXML não encontrado: " + caminho);
            }

            FXMLLoader loader = new FXMLLoader(recurso);
            Node tela = loader.load();

            areaConteudo.getChildren().setAll(tela);
            tituloPagina.setText(titulo);
            atualizarBotaoAtivo(botaoAtivo);

        } catch (Exception e) {
            System.err.println("Erro ao carregar a tela: " + titulo);
            System.err.println("Arquivo FXML: " + caminho);
            e.printStackTrace();
            tituloPagina.setText("Erro ao carregar: " + titulo);
        }
    }

    private void atualizarBotaoAtivo(Button botaoAtivo) {
        Button[] botoes = {
            botaoDashboard,
            botaoEquipamentos,
            botaoMonitoramento,
            botaoUsuarios
        };

        for (Button botao : botoes) {
            if (botao != null) {
                botao.getStyleClass().remove("navigation-button-active");
            }
        }

        if (botaoAtivo != null
                && !botaoAtivo.getStyleClass().contains("navigation-button-active")) {
            botaoAtivo.getStyleClass().add("navigation-button-active");
        }
    }
}
