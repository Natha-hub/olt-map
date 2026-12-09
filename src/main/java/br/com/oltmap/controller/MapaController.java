
package br.com.oltmap.controller;

import br.com.oltmap.model.Equipamento;
import br.com.oltmap.model.Conexao;
import br.com.oltmap.repository.EquipamentoRepository;
import br.com.oltmap.repository.ConexaoRepository;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;
import javafx.scene.paint.Color;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class MapaController {

    @FXML
    private Pane painelMapa;

    private final EquipamentoRepository equipamentoRepository =
            new EquipamentoRepository();

    private final ConexaoRepository conexaoRepository =
            new ConexaoRepository();

    private final Map<Long, double[]> posicoes = new HashMap<>();

    @FXML
    public void initialize() {
        carregarMapa();
    }

    private void carregarMapa() {

        painelMapa.getChildren().clear();
        posicoes.clear();

        List<Equipamento> equipamentos =
                equipamentoRepository.listarTodos();

        List<Conexao> conexoes =
                conexaoRepository.listarTodas();

        List<Equipamento> switches = equipamentos.stream()
                .filter(e -> "SWITCH".equalsIgnoreCase(e.getTipo()))
                .toList();

        List<Equipamento> olts = equipamentos.stream()
                .filter(e -> "OLT".equalsIgnoreCase(e.getTipo()))
                .toList();

        int quantidadeLinhas = Math.max(switches.size(), olts.size());

        painelMapa.setPrefHeight(
                Math.max(600, quantidadeLinhas * 150 + 150)
        );

        // Títulos das colunas
        adicionarTitulo("SWITCHES", 120, 30);
        adicionarTitulo("OLTs", 800, 30);

        // Posiciona os switches
        for (int i = 0; i < switches.size(); i++) {

            Equipamento equipamento = switches.get(i);

            double x = 100;
            double y = 100 + (i * 150);

            posicoes.put(equipamento.getId(),
                    new double[]{x + 125, y + 45});

            adicionarEquipamento(equipamento, x, y);
        }

        // Posiciona as OLTs
        for (int i = 0; i < olts.size(); i++) {

            Equipamento equipamento = olts.get(i);

            double x = 780;
            double y = 100 + (i * 150);

            posicoes.put(equipamento.getId(),
                    new double[]{x, y + 45});

            adicionarEquipamento(equipamento, x, y);
        }

        // Desenha as conexões
        for (Conexao conexao : conexoes) {
            adicionarConexao(conexao);
        }
    }

    private void adicionarTitulo(String texto, double x, double y) {

        Label titulo = new Label(texto);

        titulo.setLayoutX(x);
        titulo.setLayoutY(y);

        titulo.setStyle(
                "-fx-font-size: 17px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #334155;"
        );

        painelMapa.getChildren().add(titulo);
    }

    private void adicionarEquipamento(
            Equipamento equipamento,
            double x,
            double y) {

        VBox card = new VBox(7);

        card.setLayoutX(x);
        card.setLayoutY(y);

        card.setPrefSize(250, 90);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: #CBD5E1;" +
                "-fx-border-radius: 8;" +
                "-fx-padding: 12;"
        );

        Label nome = new Label(equipamento.getNome());
        nome.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #0F172A;"
        );

        Label tipo = new Label(equipamento.getTipo());
        tipo.setStyle("-fx-text-fill: #2563EB;");

        Label ip = new Label(
                equipamento.getIpGerencia() == null
                ? "Sem IP cadastrado"
                : equipamento.getIpGerencia()
        );

        ip.setStyle("-fx-text-fill: #64748B;");

        card.getChildren().addAll(nome, tipo, ip);

        painelMapa.getChildren().add(card);
    }

    private void adicionarConexao(Conexao conexao) {

        Equipamento origem = conexao.getEquipamentoOrigem();
        Equipamento destino = conexao.getEquipamentoDestino();

        if (origem == null || destino == null) {
            return;
        }

        double[] pontoOrigem = posicoes.get(origem.getId());
        double[] pontoDestino = posicoes.get(destino.getId());

        if (pontoOrigem == null || pontoDestino == null) {
            return;
        }

        Line linha = new Line(
                pontoOrigem[0],
                pontoOrigem[1],
                pontoDestino[0],
                pontoDestino[1]
        );

        linha.setStroke(Color.web("#64748B"));
        linha.setStrokeWidth(2);

        // Adiciona a linha antes dos cards
        painelMapa.getChildren().add(0, linha);

        String portaOrigem = conexao.getPortaOrigem() == null
                ? "?"
                : conexao.getPortaOrigem();

        String portaDestino = conexao.getPortaDestino() == null
                ? "?"
                : conexao.getPortaDestino();

        Label portas = new Label(
                portaOrigem + " → " + portaDestino
        );

        portas.setLayoutX(
                (pontoOrigem[0] + pontoDestino[0]) / 2 - 45
        );

        portas.setLayoutY(
                (pontoOrigem[1] + pontoDestino[1]) / 2 - 15
        );

        portas.setStyle(
                "-fx-background-color: #E2E8F0;" +
                "-fx-padding: 4 7 4 7;" +
                "-fx-background-radius: 5;" +
                "-fx-font-size: 11px;" +
                "-fx-text-fill: #334155;"
        );

        painelMapa.getChildren().add(portas);
    }
}
