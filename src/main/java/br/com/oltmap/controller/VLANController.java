
package br.com.oltmap.controller;

import br.com.oltmap.model.VLAN;
import br.com.oltmap.repository.VLANRepository;

import java.util.Optional;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class VLANController {

    @FXML
    private TextField campoNumero;

    @FXML
    private TextField campoDescricao;

    @FXML
    private TableView<VLAN> tabelaVlans;

    @FXML
    private TableColumn<VLAN, Long> colunaId;

    @FXML
    private TableColumn<VLAN, Integer> colunaNumero;

    @FXML
    private TableColumn<VLAN, String> colunaDescricao;

    private final VLANRepository repository = new VLANRepository();

    @FXML
    public void initialize() {

        configurarTabela();

        tabelaVlans.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, selecionada) -> {
                    preencherFormulario(selecionada);
                });

        carregarVlans();

        System.out.println("Tela de VLANs carregada!");
    }

    private void configurarTabela() {

        colunaId.setCellValueFactory(
                new PropertyValueFactory<>("id")
        );

        colunaNumero.setCellValueFactory(
                new PropertyValueFactory<>("numero")
        );

        colunaDescricao.setCellValueFactory(
                new PropertyValueFactory<>("descricao")
        );
    }

    private void carregarVlans() {

        try {
            ObservableList<VLAN> vlans =
                    FXCollections.observableArrayList(
                            repository.listarTodas()
                    );

            tabelaVlans.setItems(vlans);

        } catch (Exception e) {
            e.printStackTrace();

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Erro",
                    "Não foi possível carregar as VLANs."
            );
        }
    }

    private void preencherFormulario(VLAN vlan) {

        if (vlan == null) {
            return;
        }

        campoNumero.setText(
                String.valueOf(vlan.getNumero())
        );

        campoDescricao.setText(vlan.getDescricao());
    }

    @FXML
    private void salvarVLAN() {

        if (campoNumero.getText().isBlank()) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Campo obrigatório",
                    "Informe o número da VLAN."
            );
            return;
        }

        int numero;

        try {
            numero = Integer.parseInt(campoNumero.getText().trim());

        } catch (NumberFormatException e) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Número inválido",
                    "O número da VLAN deve ser um valor inteiro."
            );
            return;
        }

        if (numero < 1 || numero > 4094) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "VLAN inválida",
                    "Informe um número entre 1 e 4094."
            );
            return;
        }

        try {

            VLAN selecionada =
                    tabelaVlans.getSelectionModel().getSelectedItem();

            VLAN vlan;

            if (selecionada == null) {
                vlan = new VLAN();
            } else {
                vlan = selecionada;
            }

            vlan.setNumero(numero);
            vlan.setDescricao(campoDescricao.getText().trim());

            repository.salvar(vlan);

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Sucesso",
                    selecionada == null
                            ? "VLAN cadastrada com sucesso."
                            : "VLAN atualizada com sucesso."
            );

            limparFormulario();
            carregarVlans();

        } catch (Exception e) {

            e.printStackTrace();

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Erro ao salvar",
                    "Não foi possível salvar a VLAN."
            );
        }
    }

    @FXML
    private void excluirVLAN() {

        VLAN selecionada =
                tabelaVlans.getSelectionModel().getSelectedItem();

        if (selecionada == null) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Nenhuma VLAN selecionada",
                    "Selecione uma VLAN na tabela."
            );
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacao.setTitle("Confirmar exclusão");
        confirmacao.setHeaderText("Excluir VLAN?");
        confirmacao.setContentText(
                "Deseja realmente excluir a VLAN "
                + selecionada.getNumero() + "?"
        );

        Optional<ButtonType> resultado = confirmacao.showAndWait();

        if (resultado.isPresent()
                && resultado.get() == ButtonType.OK) {

            try {

                repository.excluir(selecionada.getId());

                limparFormulario();
                carregarVlans();

            } catch (Exception e) {

                e.printStackTrace();

                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "Erro ao excluir",
                        "Não foi possível excluir a VLAN. "
                        + "Verifique se ela está associada a equipamentos."
                );
            }
        }
    }

    @FXML
    private void limparFormulario() {

        tabelaVlans.getSelectionModel().clearSelection();

        campoNumero.clear();
        campoDescricao.clear();
    }

    private void mostrarAlerta(
            Alert.AlertType tipo,
            String titulo,
            String mensagem) {

        Alert alerta = new Alert(tipo);

        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);

        alerta.showAndWait();
    }
}
