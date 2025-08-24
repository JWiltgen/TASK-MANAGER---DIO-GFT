
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import service.BoardService;
import model.Board;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import model.Coluna;
import model.Card;
import service.CardService;
import java.util.List;
import java.sql.SQLException;


public class MainUI extends Application {
    private BoardService boardService = new BoardService();

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Task Manager Board");
        showMainMenu(primaryStage);
    }

    private void showMainMenu(Stage stage) {
        Label label = new Label("Bem-vindo ao Task Manager!");
        Button btnBoards = new Button("Ver Boards");
        Button btnSair = new Button("Sair");
        btnSair.setOnAction(e -> stage.close());
        btnBoards.setOnAction(e -> showBoardsScreen(stage));
        VBox vbox = new VBox(15, label, btnBoards, btnSair);
        vbox.setAlignment(Pos.CENTER);
        vbox.setPadding(new Insets(30));
        stage.setScene(new Scene(vbox, 400, 250));
        stage.show();
    }

    private void showBoardsScreen(Stage stage) {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(20));
        vbox.setAlignment(Pos.TOP_CENTER);
        Label lbl = new Label("Boards cadastrados:");
        ListView<String> listView = new ListView<>();
        try {
            List<Board> boards = boardService.listarBoards();
            for (Board b : boards) {
                listView.getItems().add(b.getId() + ": " + b.getNome());
            }
        } catch (SQLException ex) {
            listView.getItems().add("Erro ao carregar boards: " + ex.getMessage());
        }
        Button btnNovo = new Button("Novo Board");
        Button btnVoltar = new Button("Voltar");
        Button btnSelecionar = new Button("Selecionar Board");
        btnVoltar.setOnAction(e -> showMainMenu(stage));
        btnNovo.setOnAction(e -> showNovoBoardDialog(stage, listView));
        btnSelecionar.setOnAction(e -> {
            String selected = listView.getSelectionModel().getSelectedItem();
            if (selected != null && selected.contains(":")) {
                int boardId = Integer.parseInt(selected.split(":")[0].trim());
                try {
                    Board board = boardService.buscarBoardPorId(boardId);
                    if (board != null) {
                        showBoardDetailScreen(stage, board);
                    }
                } catch (SQLException ex) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Erro ao buscar board: " + ex.getMessage());
                    alert.showAndWait();
                }
            }
        });
        HBox hbox = new HBox(10, btnNovo, btnSelecionar, btnVoltar);
        hbox.setAlignment(Pos.CENTER);
        vbox.getChildren().addAll(lbl, listView, hbox);
        stage.setScene(new Scene(vbox, 480, 370));
    }


    private void showBoardDetailScreen(Stage stage, Board board) {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(20));
        vbox.setAlignment(Pos.TOP_LEFT);
        Label lbl = new Label("Board: " + board.getNome());
        vbox.getChildren().add(lbl);
        ComboBox<String> cbColunas = new ComboBox<>();
        try (Connection conn = db.DatabaseManager.getConnection()) {
            String sqlColunas = "SELECT id, nome, ordem, tipo FROM coluna WHERE board_id = ? ORDER BY ordem";
            PreparedStatement ps = conn.prepareStatement(sqlColunas);
            ps.setInt(1, board.getId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int colunaId = rs.getInt("id");
                String nomeColuna = rs.getString("nome");
                int ordem = rs.getInt("ordem");
                String tipo = rs.getString("tipo");
                cbColunas.getItems().add(colunaId + ": " + nomeColuna);
                Label lblCol = new Label("Coluna: " + nomeColuna + " (Ordem: " + ordem + ", Tipo: " + tipo + ")");
                vbox.getChildren().add(lblCol);
                // Listar cards da coluna
                String sqlCards = "SELECT id, titulo, descricao, data_criacao, bloqueado, motivo_bloqueio FROM card WHERE coluna_id = ?";
                PreparedStatement psCard = conn.prepareStatement(sqlCards);
                psCard.setInt(1, colunaId);
                ResultSet rsCard = psCard.executeQuery();
                boolean temCard = false;
                while (rsCard.next()) {
                    temCard = true;
                    int cardId = rsCard.getInt("id");
                    String cardInfo = "  Card ID: " + cardId +
                            " | Título: " + rsCard.getString("titulo") +
                            " | Bloqueado: " + rsCard.getBoolean("bloqueado") +
                            (rsCard.getBoolean("bloqueado") ? " | Motivo: " + rsCard.getString("motivo_bloqueio") : "") +
                            " | Criado em: " + rsCard.getTimestamp("data_criacao") +
                            "\n    Descrição: " + rsCard.getString("descricao");
                    Label lblCard = new Label(cardInfo);
                    HBox hboxCardActions = new HBox(5);
                    hboxCardActions.setAlignment(Pos.CENTER_LEFT);
                    Button btnMover = new Button("Mover");
                    Button btnBloquear = new Button("Bloquear");
                    Button btnDesbloquear = new Button("Desbloquear");
                    Button btnCancelar = new Button("Cancelar");
                    // Mover card
                    if (rsCard.getBoolean("bloqueado")) {
                        btnMover.setDisable(true);
                    } else {
                        btnMover.setOnAction(ev -> showMoverCardDialog(stage, board, cardId));
                    }
                    // Bloquear card
                    btnBloquear.setOnAction(ev -> showMotivoDialog("Bloquear Card", motivo -> {
                        try { new CardService().bloquearCard(cardId, motivo); showBoardDetailScreen(stage, board); } catch (Exception ex) { showError(ex); }
                    }));
                    // Desbloquear card
                    btnDesbloquear.setOnAction(ev -> showMotivoDialog("Desbloquear Card", motivo -> {
                        try { new CardService().desbloquearCard(cardId, motivo); showBoardDetailScreen(stage, board); } catch (Exception ex) { showError(ex); }
                    }));
                    // Cancelar card
                    btnCancelar.setOnAction(ev -> showMotivoDialog("Cancelar Card", motivo -> {
                        try { new CardService().cancelarCard(cardId, motivo); showBoardDetailScreen(stage, board); } catch (Exception ex) { showError(ex); }
                    }));
                    hboxCardActions.getChildren().addAll(btnMover, btnBloquear, btnDesbloquear, btnCancelar);
                    VBox cardBox = new VBox(lblCard, hboxCardActions);
                    cardBox.setPadding(new Insets(0,0,5,20));
                    vbox.getChildren().add(cardBox);
                }
                if (!temCard) {
                    Label lblSemCard = new Label("  (Sem cards nesta coluna)");
                    vbox.getChildren().add(lblSemCard);
                }
            }
        } catch (Exception ex) {
            vbox.getChildren().add(new Label("Erro ao carregar colunas/cards: " + ex.getMessage()));
        }
        HBox hboxCard = new HBox(10);
        hboxCard.setAlignment(Pos.CENTER_LEFT);
        Label lblNovaCol = new Label("Coluna destino:");
        TextField tfTitulo = new TextField();
        tfTitulo.setPromptText("Título do card");
        TextField tfDesc = new TextField();
        tfDesc.setPromptText("Descrição do card");
        Button btnCriarCard = new Button("Criar Card");
        hboxCard.getChildren().addAll(lblNovaCol, cbColunas, tfTitulo, tfDesc, btnCriarCard);
        vbox.getChildren().add(hboxCard);
        CardService cardService = new CardService();
        btnCriarCard.setOnAction(ev -> {
            String colSel = cbColunas.getValue();
            if (colSel != null && colSel.contains(":")) {
                int colunaId = Integer.parseInt(colSel.split(":")[0].trim());
                String titulo = tfTitulo.getText().trim();
                String desc = tfDesc.getText().trim();
                if (!titulo.isEmpty()) {
                    try {
                        cardService.criarCard(titulo, desc, colunaId);
                        showBoardDetailScreen(stage, board); // Refresh
                    } catch (Exception ex) {
                        Alert alert = new Alert(Alert.AlertType.ERROR, "Erro ao criar card: " + ex.getMessage());
                        alert.showAndWait();
                    }
                }
            }
        });
        Button btnVoltar = new Button("Voltar");
        btnVoltar.setOnAction(e -> showBoardsScreen(stage));
        vbox.getChildren().add(btnVoltar);
        stage.setScene(new Scene(vbox, 800, 550));
    }

    // Diálogo para mover card
    private void showMoverCardDialog(Stage stage, Board board, int cardId) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Mover Card");
        dialog.setHeaderText("Selecione a coluna destino:");
        ComboBox<String> cbColunas = new ComboBox<>();
        try (Connection conn = db.DatabaseManager.getConnection()) {
            String sql = "SELECT id, nome FROM coluna WHERE board_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, board.getId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                cbColunas.getItems().add(rs.getInt("id") + ": " + rs.getString("nome"));
            }
        } catch (Exception ex) {
            showError(ex);
        }
        dialog.getDialogPane().setContent(cbColunas);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(btn -> btn);
        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                String colSel = cbColunas.getValue();
                if (colSel != null && colSel.contains(":")) {
                    int colunaId = Integer.parseInt(colSel.split(":")[0].trim());
                    try {
                        new CardService().moverCardParaColuna(cardId, colunaId);
                        showBoardDetailScreen(stage, board);
                    } catch (Exception ex) {
                        showError(ex);
                    }
                }
            }
        });
    }

    // Diálogo para motivo (bloquear, desbloquear, cancelar)
    private void showMotivoDialog(String title, java.util.function.Consumer<String> onOk) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText("Informe o motivo:");
        TextField tfMotivo = new TextField();
        dialog.getDialogPane().setContent(tfMotivo);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(btn -> btn);
        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                onOk.accept(tfMotivo.getText());
            }
        });
    }

    private void showError(Exception ex) {
        Alert alert = new Alert(Alert.AlertType.ERROR, "Erro: " + ex.getMessage());
        alert.showAndWait();
    }

    private void showNovoBoardDialog(Stage stage, ListView<String> listView) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Novo Board");
        dialog.setHeaderText("Criar novo board");
        Label lblNome = new Label("Nome do board:");
        TextField tfNome = new TextField();
        dialog.getDialogPane().setContent(new VBox(10, lblNome, tfNome));
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(btn -> btn);
        dialog.showAndWait().ifPresent(result -> {
            if (result == ButtonType.OK) {
                String nome = tfNome.getText().trim();
                if (!nome.isEmpty()) {
                    try {
                        // Cria board com colunas padrão
                        boardService.criarBoardComColunas(nome, "A Fazer", "Concluído", "Cancelado", java.util.Arrays.asList("Em andamento"));
                        listView.getItems().clear();
                        for (Board b : boardService.listarBoards()) {
                            listView.getItems().add(b.getId() + ": " + b.getNome());
                        }
                    } catch (SQLException ex) {
                        Alert alert = new Alert(Alert.AlertType.ERROR, "Erro ao criar board: " + ex.getMessage());
                        alert.showAndWait();
                    }
                }
            }
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}
