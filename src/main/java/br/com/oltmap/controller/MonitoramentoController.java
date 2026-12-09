
package br.com.oltmap.controller;

import br.com.oltmap.model.Equipamento;
import br.com.oltmap.model.EstadoMonitoramento;
import br.com.oltmap.repository.EquipamentoRepository;
import br.com.oltmap.service.IcmpService;
import br.com.oltmap.service.SnmpService;
import java.util.List;
import java.util.concurrent.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class MonitoramentoController {

    @FXML private TableView<EstadoMonitoramento> tabela;
    @FXML private TableColumn<EstadoMonitoramento, String> colNome, colIp, colStatus, colInterface, colDetalhe;
    @FXML private TableColumn<EstadoMonitoramento, Number> colLatencia, colRx, colTx;
    @FXML private Label resumo;
    @FXML private Button botaoAtualizar;

    private final EquipamentoRepository repo = new EquipamentoRepository();
    private final IcmpService icmp = new IcmpService();
    private final SnmpService snmp = new SnmpService();

    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "monitoramento-rede");
        t.setDaemon(true);
        return t;
    });

    @FXML
    public void initialize() {
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colIp.setCellValueFactory(new PropertyValueFactory<>("ip"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colLatencia.setCellValueFactory(new PropertyValueFactory<>("latenciaMs"));
        colInterface.setCellValueFactory(new PropertyValueFactory<>("interfaceNome"));
        colRx.setCellValueFactory(new PropertyValueFactory<>("entradaMbps"));
        colTx.setCellValueFactory(new PropertyValueFactory<>("saidaMbps"));
        colDetalhe.setCellValueFactory(new PropertyValueFactory<>("detalhe"));

        atualizar();
    }

    @FXML
    private void atualizar() {
        botaoAtualizar.setDisable(true);

        executor.submit(() -> {
            try {
                List<Equipamento> roteadores = repo.listarTodos().stream()
                    .filter(e -> "ROTEADOR".equalsIgnoreCase(e.getTipo())
                              || "ROUTER".equalsIgnoreCase(e.getTipo()))
                    .toList();

                var estados = FXCollections.<EstadoMonitoramento>observableArrayList();
                int online = 0;

                for (Equipamento e : roteadores) {

                    if (e.getIpGerencia() == null || e.getIpGerencia().isBlank()) {
                        estados.add(new EstadoMonitoramento(
                            e.getNome(), "—", "SEM IP", -1, "—", 0, 0,
                            "Cadastre o IP de gerência"
                        ));
                        continue;
                    }

                    var ping = icmp.testar(e.getIpGerencia(), 1200);

                    if (!ping.online()) {
                        estados.add(new EstadoMonitoramento(
                            e.getNome(), e.getIpGerencia(), "OFFLINE", -1, "—", 0, 0,
                            "ICMP sem resposta"
                        ));
                        continue;
                    }

                    online++;

                    try {
                        var s = snmp.consultar(e);

                        estados.add(new EstadoMonitoramento(
                            e.getNome(),
                            e.getIpGerencia(),
                            "ONLINE",
                            ping.latenciaMs(),
                            s.interfaceNome(),
                            s.entradaMbps(),
                            s.saidaMbps(),
                            "ifOperStatus: " + s.statusInterface()
                        ));

                    } catch (Exception ex) {
                        estados.add(new EstadoMonitoramento(
                            e.getNome(),
                            e.getIpGerencia(),
                            "ONLINE",
                            ping.latenciaMs(),
                            "SNMP indisponível",
                            0,
                            0,
                            ex.getMessage()
                        ));
                    }
                }

                final int qtdOnline = online;

                Platform.runLater(() -> {
                    tabela.setItems(estados);

                    resumo.setText(
                        "Roteadores: " + roteadores.size()
                        + "   |   Online: " + qtdOnline
                        + "   |   Offline/sem resposta: " + (roteadores.size() - qtdOnline)
                    );

                    botaoAtualizar.setDisable(false);
                });

            } catch (Exception ex) {
                Platform.runLater(() -> {
                    resumo.setText("Falha ao consultar banco: " + ex.getMessage());
                    botaoAtualizar.setDisable(false);
                });
            }
        });
    }

    @FXML
    private void abrirSsh() {
        EstadoMonitoramento selecionado = tabela.getSelectionModel().getSelectedItem();

        if (selecionado == null) {
            alerta("Selecione um roteador na tabela.");
            return;
        }

        try {
            Equipamento e = repo.listarTodos().stream()
                .filter(x -> x.getNome().equals(selecionado.getNome())
                          && x.getIpGerencia() != null
                          && x.getIpGerencia().equals(selecionado.getIp()))
                .findFirst()
                .orElseThrow();

            if (e.getUsuarioSsh() == null || e.getUsuarioSsh().isBlank()) {
                alerta("Cadastre o usuário SSH em Equipamentos antes de abrir a conexão.");
                return;
            }

            int porta = e.getPortaSsh() <= 0 ? 22 : e.getPortaSsh();

            new ProcessBuilder(
                "cmd.exe", "/c", "start", "cmd.exe", "/k",
                "ssh", "-p", String.valueOf(porta),
                e.getUsuarioSsh() + "@" + e.getIpGerencia()
            ).start();

        } catch (Exception ex) {
            alerta("Não foi possível abrir o SSH: " + ex.getMessage());
        }
    }

    private void alerta(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
