
package br.com.oltmap.controller;

import br.com.oltmap.model.Equipamento;
import br.com.oltmap.repository.EquipamentoRepository;

import java.util.Optional;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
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

    @FXML
    private TextField campoComunidadeSnmp;

    @FXML
    private TextField campoIndiceInterface;

    @FXML
    private TextField campoUsuarioSsh;

    @FXML
    private TableView<Equipamento> tabelaEquipamentos;

    @FXML
    private TableColumn<Equipamento, Long> colunaId;

    @FXML
    private TableColumn<Equipamento, String> colunaNome;

    @FXML
    private TableColumn<Equipamento, String> colunaModelo;

    @FXML
    private TableColumn<Equipamento, String> colunaIp;

    private final EquipamentoRepository repository =
            new EquipamentoRepository();

    @FXML
    public void initialize() {

        configurarTabela();

        tabelaEquipamentos.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, selecionado) -> {
                    preencherFormulario(selecionado);
                });

        carregarEquipamentos();

        System.out.println("Tela de roteadores carregada!");
    }

    private void configurarTabela() {

        colunaId.setCellValueFactory(
                new PropertyValueFactory<>("id")
        );

        colunaNome.setCellValueFactory(
                new PropertyValueFactory<>("nome")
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
                    "Não foi possível carregar os roteadores."
            );
        }
    }

    private void preencherFormulario(Equipamento equipamento) {

        if (equipamento == null) {
            return;
        }

        campoNome.setText(equipamento.getNome());
        campoModelo.setText(equipamento.getModelo());
        campoIp.setText(equipamento.getIpGerencia());
        campoDescricao.setText(equipamento.getDescricao());

        campoComunidadeSnmp.setText(
                equipamento.getComunidadeSnmp() == null
                        ? "rbmonitor"
                        : equipamento.getComunidadeSnmp()
        );

        campoIndiceInterface.setText(
                equipamento.getIndiceInterface() == null
                        ? "1"
                        : String.valueOf(equipamento.getIndiceInterface())
        );

        campoUsuarioSsh.setText(equipamento.getUsuarioSsh());
    }

    @FXML
    private void salvarEquipamento() {

        if (campoNome.getText() == null
                || campoNome.getText().isBlank()) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Campo obrigatório",
                    "Informe o nome do roteador."
            );

            return;
        }

        int indiceInterface;

        try {

            String indiceTexto = campoIndiceInterface.getText().trim();

            indiceInterface = indiceTexto.isBlank()
                    ? 1
                    : Integer.parseInt(indiceTexto);

            if (indiceInterface <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "ifIndex inválido",
                    "Informe um índice de interface numérico maior que zero."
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

            // Todos os equipamentos deste sistema são roteadores MikroTik.
            equipamento.setTipo("ROTEADOR");

            equipamento.setModelo(campoModelo.getText().trim());
            equipamento.setIpGerencia(campoIp.getText().trim());
            equipamento.setDescricao(campoDescricao.getText().trim());

            String comunidade = campoComunidadeSnmp.getText().trim();

            equipamento.setComunidadeSnmp(
                    comunidade.isBlank() ? "rbmonitor" : comunidade
            );

            equipamento.setIndiceInterface(indiceInterface);

            equipamento.setUsuarioSsh(campoUsuarioSsh.getText().trim());

            repository.salvar(equipamento);

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Sucesso",
                    selecionado == null
                            ? "Roteador cadastrado com sucesso."
                            : "Roteador atualizado com sucesso."
            );

            limparFormulario();
            carregarEquipamentos();

        } catch (Exception e) {

            e.printStackTrace();

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Erro ao salvar",
                    "Não foi possível salvar o roteador: " + e.getMessage()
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
                    "Nenhum roteador selecionado",
                    "Selecione um roteador na tabela."
            );

            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);

        confirmacao.setTitle("Confirmar exclusão");
        confirmacao.setHeaderText("Excluir roteador?");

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
                        "Não foi possível excluir o roteador. "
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
