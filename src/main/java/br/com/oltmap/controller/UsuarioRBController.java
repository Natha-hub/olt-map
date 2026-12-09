package br.com.oltmap.controller;

import br.com.oltmap.model.AcessoUsuarioRB;
import br.com.oltmap.model.Equipamento;
import br.com.oltmap.model.UsuarioRB;
import br.com.oltmap.repository.EquipamentoRepository;
import br.com.oltmap.repository.UsuarioRBRepository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

public class UsuarioRBController {

    @FXML private TextField campoNomeUsuario;
    @FXML private ComboBox<String> comboPerfil;
    @FXML private TextArea campoDescricao;
    @FXML private ListView<CheckBox> listaRoteadores;
    @FXML private TableView<UsuarioRB> tabelaUsuarios;
    @FXML private TableColumn<UsuarioRB, String> colunaNome;
    @FXML private TableColumn<UsuarioRB, String> colunaPerfil;
    @FXML private TableColumn<UsuarioRB, String> colunaRoteadores;
    @FXML private TableColumn<UsuarioRB, String> colunaStatus;
    @FXML private Label labelQuantidade;

    private final UsuarioRBRepository usuarioRepository = new UsuarioRBRepository();
    private final EquipamentoRepository equipamentoRepository = new EquipamentoRepository();

    private final ObservableList<UsuarioRB> usuarios =
            FXCollections.observableArrayList();

    private final List<CheckBox> caixasRoteadores = new ArrayList<>();

    @FXML
    public void initialize() {
        configurarPerfis();
        configurarTabela();
        carregarRoteadores();
        carregarUsuarios();

        tabelaUsuarios.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, selecionado) -> preencherFormulario(selecionado));
    }

    private void configurarPerfis() {
        comboPerfil.setItems(FXCollections.observableArrayList(
                "LEITURA",
                "TECNICO_REDE",
                "ADMINISTRADOR"
        ));
    }

    private void configurarTabela() {
        colunaNome.setCellValueFactory(new PropertyValueFactory<>("nomeUsuario"));
        colunaPerfil.setCellValueFactory(new PropertyValueFactory<>("perfilPermissao"));

        colunaRoteadores.setCellValueFactory(celula -> {
            String nomes = celula.getValue().getAcessos().stream()
                    .map(AcessoUsuarioRB::getEquipamento)
                    .filter(e -> e != null)
                    .map(Equipamento::getNome)
                    .collect(Collectors.joining(", "));
            return new javafx.beans.property.SimpleStringProperty(nomes);
        });

        colunaStatus.setCellValueFactory(celula -> {
            boolean ativo = celula.getValue().isAtivo();
            return new javafx.beans.property.SimpleStringProperty(
                    ativo ? "Ativo" : "Inativo"
            );
        });

        tabelaUsuarios.setItems(usuarios);
    }

    private void carregarRoteadores() {
        try {
            List<Equipamento> equipamentos = equipamentoRepository.listarTodos();
            caixasRoteadores.clear();

            ObservableList<CheckBox> itens = FXCollections.observableArrayList();

            for (Equipamento equipamento : equipamentos) {
                CheckBox checkBox = new CheckBox(
                        equipamento.getNome() + " (" + equipamento.getIpGerencia() + ")"
                );
                checkBox.setUserData(equipamento.getId());
                caixasRoteadores.add(checkBox);
                itens.add(checkBox);
            }

            listaRoteadores.setItems(itens);
            listaRoteadores.setCellFactory(lv -> new javafx.scene.control.ListCell<>() {
                @Override
                protected void updateItem(CheckBox item, boolean vazio) {
                    super.updateItem(item, vazio);
                    setText(null);
                    setGraphic(vazio || item == null ? null : item);
                }
            });

            if (equipamentos.isEmpty()) {
                mostrarAlerta(Alert.AlertType.INFORMATION,
                        "Nenhum roteador cadastrado",
                        "Cadastre um roteador antes de criar um usuário RB.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta(Alert.AlertType.ERROR, "Erro",
                    "Não foi possível carregar os roteadores cadastrados.");
        }
    }

    private void carregarUsuarios() {
        try {
            usuarios.setAll(usuarioRepository.listarTodos());
            labelQuantidade.setText(
                    usuarios.size() + (usuarios.size() == 1 ? " usuário" : " usuários")
            );
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta(Alert.AlertType.ERROR, "Erro",
                    "Não foi possível carregar os usuários.");
        }
    }

    private void preencherFormulario(UsuarioRB usuario) {
        if (usuario == null) {
            return;
        }

        campoNomeUsuario.setText(usuario.getNomeUsuario());
        comboPerfil.setValue(usuario.getPerfilPermissao());
        campoDescricao.setText(usuario.getDescricao() == null ? "" : usuario.getDescricao());

        Set<Long> idsSelecionados = usuario.getAcessos().stream()
                .map(AcessoUsuarioRB::getEquipamento)
                .filter(e -> e != null)
                .map(Equipamento::getId)
                .collect(Collectors.toCollection(HashSet::new));

        for (CheckBox checkBox : caixasRoteadores) {
            Long id = (Long) checkBox.getUserData();
            checkBox.setSelected(idsSelecionados.contains(id));
        }
    }

    @FXML
    private void salvarUsuario() {
        String nome = campoNomeUsuario.getText() == null
                ? "" : campoNomeUsuario.getText().trim();
        String perfil = comboPerfil.getValue();

        if (nome.isBlank() || perfil == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos obrigatórios",
                    "Informe o nome de usuário e selecione um perfil.");
            return;
        }

        List<Long> idsRoteadores = caixasRoteadores.stream()
                .filter(CheckBox::isSelected)
                .map(cb -> (Long) cb.getUserData())
                .collect(Collectors.toList());

        if (idsRoteadores.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selecione roteadores",
                    "Selecione pelo menos um roteador para vincular ao usuário.");
            return;
        }

        UsuarioRB selecionado = tabelaUsuarios.getSelectionModel().getSelectedItem();

        try {
            UsuarioRB existente = usuarioRepository.buscarPorNome(nome);
            if (existente != null
                    && (selecionado == null || !existente.getId().equals(selecionado.getId()))) {
                mostrarAlerta(Alert.AlertType.WARNING, "Usuário já cadastrado",
                        "Já existe um usuário com esse nome.");
                return;
            }

            UsuarioRB usuario = selecionado == null
                    ? new UsuarioRB() : selecionado;

            usuario.setNomeUsuario(nome);
            usuario.setPerfilPermissao(perfil);
            usuario.setDescricao(campoDescricao.getText() == null
                    ? "" : campoDescricao.getText().trim());
            usuario.setAtivo(true);

            usuarioRepository.salvarComRoteadores(usuario, idsRoteadores);

            mostrarAlerta(Alert.AlertType.INFORMATION, "Sucesso",
                    selecionado == null
                            ? "Usuário cadastrado com sucesso."
                            : "Usuário atualizado com sucesso.");

            limparFormulario();
            carregarUsuarios();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta(Alert.AlertType.ERROR, "Erro ao salvar",
                    "Não foi possível salvar o usuário. Verifique os dados e tente novamente.");
        }
    }

    @FXML
    private void excluirUsuario() {
        UsuarioRB selecionado = tabelaUsuarios.getSelectionModel().getSelectedItem();

        if (selecionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Nenhum usuário selecionado",
                    "Selecione um usuário na tabela.");
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmar exclusão");
        confirmacao.setHeaderText("Excluir usuário?");
        confirmacao.setContentText(
                "Deseja realmente excluir o usuário " + selecionado.getNomeUsuario() + "?"
        );

        Optional<ButtonType> resultado = confirmacao.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                usuarioRepository.excluir(selecionado.getId());
                limparFormulario();
                carregarUsuarios();
            } catch (Exception e) {
                e.printStackTrace();
                mostrarAlerta(Alert.AlertType.ERROR, "Erro ao excluir",
                        "Não foi possível excluir o usuário.");
            }
        }
    }

    @FXML
    private void limparFormulario() {
        tabelaUsuarios.getSelectionModel().clearSelection();
        campoNomeUsuario.clear();
        comboPerfil.setValue(null);
        campoDescricao.clear();
        caixasRoteadores.forEach(cb -> cb.setSelected(false));
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }
}
