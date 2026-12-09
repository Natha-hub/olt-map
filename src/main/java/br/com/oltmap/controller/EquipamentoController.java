
package br.com.oltmap.controller;

import br.com.oltmap.model.Equipamento;
import br.com.oltmap.repository.EquipamentoRepository;

import java.util.Optional;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class EquipamentoController {

    @FXML
    private TextField campoNome;

    @FXML
    private TextField campoModelo;

    @FXML
    private TextField campoIp;

    @FXML
    private TextArea campoDescricao;

    @FXML private TextField campoComunidadeSnmp;
    @FXML private TextField campoIndiceInterface;
    @FXML private TextField campoUsuarioSsh;

    @FXML
    private ComboBox<String> comboTipo;

    @FXML
    private TableView<Equipamento> tabelaEquipamentos;

    @FXML
    private TableColumn<Equipamento, Long> colunaId;

    @FXML
    private TableColumn<Equipamento, String> colunaNome;

    @FXML
    private TableColumn<Equipamento, String> colunaTipo;

    @FXML
    private TableColumn<Equipamento, String> colunaModelo;

    @FXML
    private TableColumn<Equipamento, String> colunaIp;

    private final EquipamentoRepository repository =
            new EquipamentoRepository();

    @FXML
    public void initialize() {

        comboTipo.setItems(
                FXCollections.observableArrayList("ROTEADOR", "OLT", "SWITCH")
        );

        configurarTabela();

        tabelaEquipamentos.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, selecionado) -> {
                    preencherFormulario(selecionado);
                });

        carregarEquipamentos();

        System.out.println("Tela de equipamentos carregada!");
    }

    private void configurarTabela() {

        colunaId.setCellValueFactory(
                new PropertyValueFactory<>("id")
        );

        colunaNome.setCellValueFactory(
                new PropertyValueFactory<>("nome")
        );

        colunaTipo.setCellValueFactory(
                new PropertyValueFactory<>("tipo")
        );

        colunaModelo.setCellValueFactory(
                new PropertyValueFactory<>("modelo")
        );

        colunaIp.setCellValueFactory(
                new PropertyValueFactory<>("ipGerencia")
        );
    }

    private void carregarEquipamentos() {

        try {
            ObservableList<Equipamento> equipamentos =
                    FXCollections.observableArrayList(
                            repository.listarTodos()
                    );

            tabelaEquipamentos.setItems(equipamentos);

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Erro",
                    "Não foi possível carregar os equipamentos."
            );
        }
    }

    private void preencherFormulario(Equipamento equipamento) {

        if (equipamento == null) {
            return;
        }

        campoNome.setText(equipamento.getNome());
        comboTipo.setValue(equipamento.getTipo());
        campoModelo.setText(equipamento.getModelo());
        campoIp.setText(equipamento.getIpGerencia());
        campoDescricao.setText(equipamento.getDescricao());
        campoComunidadeSnmp.setText(equipamento.getComunidadeSnmp());
        campoIndiceInterface.setText(String.valueOf(equipamento.getIndiceInterface()));
        campoUsuarioSsh.setText(equipamento.getUsuarioSsh());
    }

    @FXML
    private void salvarEquipamento() {

        if (campoNome.getText().isBlank()
                || comboTipo.getValue() == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Campos obrigatórios",
                    "Informe o nome e o tipo do equipamento."
            );

            return;
        }

        try {

            Equipamento selecionado =
                    tabelaEquipamentos.getSelectionModel()
                            .getSelectedItem();

            Equipamento equipamento;

            if (selecionado == null) {
                equipamento = new Equipamento();
            } else {
                equipamento = selecionado;
            }

            equipamento.setNome(campoNome.getText().trim());
            equipamento.setTipo(comboTipo.getValue());
            equipamento.setModelo(campoModelo.getText().trim());
            equipamento.setIpGerencia(campoIp.getText().trim());
            equipamento.setDescricao(campoDescricao.getText().trim());
            equipamento.setComunidadeSnmp(campoComunidadeSnmp.getText().trim().isBlank()
                    ? "rbmonitor" : campoComunidadeSnmp.getText().trim());
            equipamento.setIndiceInterface(Integer.parseInt(campoIndiceInterface.getText().trim()));
            equipamento.setUsuarioSsh(campoUsuarioSsh.getText().trim());

            repository.salvar(equipamento);

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Sucesso",
                    selecionado == null
                            ? "Equipamento cadastrado com sucesso."
                            : "Equipamento atualizado com sucesso."
            );

            limparFormulario();
            carregarEquipamentos();

        } catch (Exception e) {

            e.printStackTrace();

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Erro ao salvar",
                    "Não foi possível salvar o equipamento."
            );
        }
    }

    @FXML
    private void excluirEquipamento() {

        Equipamento selecionado =
                tabelaEquipamentos.getSelectionModel()
                        .getSelectedItem();

        if (selecionado == null) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Nenhum equipamento selecionado",
                    "Selecione um equipamento na tabela."
            );

            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacao.setTitle("Confirmar exclusão");
        confirmacao.setHeaderText("Excluir equipamento?");
        confirmacao.setContentText(
                "Deseja realmente excluir " + selecionado.getNome() + "?"
        );

        Optional<ButtonType> resultado = confirmacao.showAndWait();

        if (resultado.isPresent()
                && resultado.get() == ButtonType.OK) {

            try {

                repository.excluir(selecionado.getId());

                limparFormulario();
                carregarEquipamentos();

            } catch (Exception e) {

                e.printStackTrace();

                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "Erro ao excluir",
                        "Não foi possível excluir o equipamento. "
                        + "Verifique se existem conexões associadas a ele."
                );
            }
        }
    }

    @FXML
    private void limparFormulario() {

        tabelaEquipamentos.getSelectionModel().clearSelection();

        campoNome.clear();
        campoModelo.clear();
        campoIp.clear();
        campoDescricao.clear();
        campoComunidadeSnmp.setText("rbmonitor");
        campoIndiceInterface.setText("1");
        campoUsuarioSsh.clear();

        comboTipo.setValue(null);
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
