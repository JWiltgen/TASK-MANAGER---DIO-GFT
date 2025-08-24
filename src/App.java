
import java.sql.*;
import java.util.*;
import db.DatabaseManager;
import service.BoardService;
import service.CardService;

public class App {
    private static Connection conn;

    public static void main(String[] args) {
        try {
            conn = DatabaseManager.getConnection();
            DatabaseManager.criarTabelas();
            menuPrincipal();
        } catch (SQLException e) {
            System.out.println("Erro ao conectar ao banco de dados: " + e.getMessage());
        }
    }

    // Menu principal
    private static void menuPrincipal() throws SQLException {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n--- MENU PRINCIPAL ---");
            System.out.println("1 - Criar novo board");
            System.out.println("2 - Selecionar board");
            System.out.println("3 - Excluir boards");
            System.out.println("4 - Ver boards");
            System.out.println("5 - Sair");
            System.out.print("Escolha uma opção: ");
            String op = sc.nextLine();
            switch (op) {
                case "1":
                    criarNovoBoard(sc);
                    break;
                case "2":
                    selecionarBoard(sc);
                    break;
                case "3":
                    excluirBoards(sc);
                    break;
                case "4":
                    verBoards();
                    break;
                case "5":
                    System.out.println("Saindo...");
                    DatabaseManager.close();
                    return;
                default:
                    System.out.println("Opção inválida!");
            }
        }
    }

    // Lista todos os boards cadastrados
    private static void verBoards() {
        try {
            BoardService boardService = new BoardService();
            List<model.Board> boards = boardService.listarBoards();
            if (boards.isEmpty()) {
                System.out.println("Nenhum board cadastrado.");
            } else {
                System.out.println("\n--- LISTA DE BOARDS ---");
                for (model.Board b : boards) {
                    System.out.println("ID: " + b.getId() + " | Nome: " + b.getNome());
                }
            }
        } catch (Exception e) {
            System.out.println("Erro ao listar boards: " + e.getMessage());
        }
    }

    private static void criarNovoBoard(Scanner sc) throws SQLException {
        System.out.println("\n--- CRIAR NOVO BOARD ---");
        System.out.print("Nome do board: ");
        String nomeBoard = sc.nextLine();
        System.out.print("Nome da coluna INICIAL (ex: A Fazer): ");
        String nomeInicial = sc.nextLine();
        System.out.print("Nome da coluna FINAL (ex: Concluído): ");
        String nomeFinal = sc.nextLine();
        System.out.print("Nome da coluna CANCELAMENTO (ex: Cancelado): ");
        String nomeCancel = sc.nextLine();
        java.util.List<String> pendentes = new java.util.ArrayList<>();
        while (true) {
            System.out.print("Adicionar coluna PENDENTE? (s/n): ");
            String resp = sc.nextLine();
            if (resp.equalsIgnoreCase("s")) {
                System.out.print("Nome da coluna pendente: ");
                pendentes.add(sc.nextLine());
            } else {
                break;
            }
        }
        service.BoardService boardService = new service.BoardService();
        int boardId = boardService.criarBoardComColunas(nomeBoard, nomeInicial, nomeFinal, nomeCancel, pendentes);
        if (boardId == -1) {
            System.out.println("Erro ao criar o board.");
        } else {
            System.out.println("Board e colunas criados com sucesso!");
        }
    }

    private static void selecionarBoard(Scanner sc) throws SQLException {
        service.BoardService boardService = new service.BoardService();
        System.out.println("\n--- SELECIONAR BOARD ---");
        java.util.List<model.Board> boards = boardService.listarBoards();
        if (boards.isEmpty()) {
            System.out.println("Nenhum board cadastrado.");
            return;
        }
        for (int i = 0; i < boards.size(); i++) {
            System.out.printf("%d - %s\n", i + 1, boards.get(i).getNome());
        }
        System.out.print("Escolha o número do board: ");
        String input = sc.nextLine();
        int escolha;
        try {
            escolha = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Opção inválida.");
            return;
        }
        if (escolha < 1 || escolha > boards.size()) {
            System.out.println("Opção inválida.");
            return;
        }
        model.Board boardSelecionado = boardService.buscarBoardPorId(boards.get(escolha - 1).getId());
        if (boardSelecionado == null) {
            System.out.println("Board não encontrado.");
            return;
        }
        System.out.println("Board selecionado: " + boardSelecionado.getNome());
        menuBoardSelecionado(sc, boardSelecionado);
    }

    // Menu de manipulação do board selecionado
    private static void menuBoardSelecionado(Scanner sc, model.Board board) throws SQLException {
        service.CardService cardService = new service.CardService();
        while (true) {
            System.out.println("\n--- MENU DO BOARD: " + board.getNome() + " ---");
            System.out.println("1 - Exibir informações do board");
            System.out.println("2 - Criar um card");
            System.out.println("3 - Mover card para próxima coluna");
            System.out.println("4 - Cancelar um card");
            System.out.println("5 - Bloquear um card");
            System.out.println("6 - Desbloquear um card");
            System.out.println("7 - Fechar board");
            System.out.print("Escolha uma opção: ");
            String op = sc.nextLine();
            try {
                switch (op) {
                    case "1":
                        exibirInformacoesDoBoard(board);
                        break;
                    case "2":
                        criarCardNoBoard(sc, board, cardService);
                        break;
                    case "3":
                        moverCardNoBoard(sc, board, cardService);
                        break;
                    case "4":
                        cancelarCardNoBoard(sc, cardService);
                        break;
                    case "5":
                        bloquearCardNoBoard(sc, cardService);
                        break;
                    case "6":
                        desbloquearCardNoBoard(sc, cardService);
                        break;
                    case "7":
                        System.out.println("Fechando board...");
                        return;
                    default:
                        System.out.println("Opção inválida!");
                }
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }


    // Exibe informações do board: colunas e cards
    private static void exibirInformacoesDoBoard(model.Board board) throws SQLException {
        System.out.println("\n--- INFORMAÇÕES DO BOARD: " + board.getNome() + " ---");
        String sqlColunas = "SELECT id, nome, ordem, tipo FROM coluna WHERE board_id = ? ORDER BY ordem";
        try (Connection conn = db.DatabaseManager.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sqlColunas)) {
            ps.setInt(1, board.getId());
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int colunaId = rs.getInt("id");
                    String nomeColuna = rs.getString("nome");
                    int ordem = rs.getInt("ordem");
                    String tipo = rs.getString("tipo");
                    System.out.println("\nColuna: " + nomeColuna + " (ID: " + colunaId + ", Ordem: " + ordem + ", Tipo: " + tipo + ")");
                    String sqlCards = "SELECT id, titulo, descricao, data_criacao, bloqueado, motivo_bloqueio FROM card WHERE coluna_id = ?";
                    try (java.sql.PreparedStatement psCard = conn.prepareStatement(sqlCards)) {
                        psCard.setInt(1, colunaId);
                        try (java.sql.ResultSet rsCard = psCard.executeQuery()) {
                            boolean temCard = false;
                            while (rsCard.next()) {
                                temCard = true;
                                System.out.println("  Card ID: " + rsCard.getInt("id") +
                                        " | Título: " + rsCard.getString("titulo") +
                                        " | Bloqueado: " + rsCard.getBoolean("bloqueado") +
                                        (rsCard.getBoolean("bloqueado") ? " | Motivo: " + rsCard.getString("motivo_bloqueio") : "") +
                                        " | Criado em: " + rsCard.getTimestamp("data_criacao") +
                                        "\n    Descrição: " + rsCard.getString("descricao"));
                            }
                            if (!temCard) {
                                System.out.println("  (Sem cards nesta coluna)");
                            }
                        }
                    }
                }
            }
        }
    }

    // Cria um card no board
    private static void criarCardNoBoard(Scanner sc, model.Board board, service.CardService cardService) throws SQLException {
        System.out.print("Título do card: ");
        String titulo = sc.nextLine();
        System.out.print("Descrição do card: ");
        String descricao = sc.nextLine();
        System.out.print("ID da coluna inicial: ");
        int colunaId = Integer.parseInt(sc.nextLine());
        cardService.criarCard(titulo, descricao, colunaId);
        System.out.println("Card criado com sucesso!");
    }

    // Move um card para outra coluna
    private static void moverCardNoBoard(Scanner sc, model.Board board, service.CardService cardService) throws SQLException {
        System.out.print("ID do card a mover: ");
        int cardId = Integer.parseInt(sc.nextLine());
        System.out.print("ID da nova coluna: ");
        int novaColunaId = Integer.parseInt(sc.nextLine());
        cardService.moverCardParaColuna(cardId, novaColunaId);
        System.out.println("Card movido com sucesso!");
    }

    // Cancela um card
    private static void cancelarCardNoBoard(Scanner sc, service.CardService cardService) throws SQLException {
        System.out.print("ID do card a cancelar: ");
        int cardId = Integer.parseInt(sc.nextLine());
        System.out.print("Motivo do cancelamento: ");
        String motivo = sc.nextLine();
        cardService.cancelarCard(cardId, motivo);
        System.out.println("Card cancelado com sucesso!");
    }

    // Bloqueia um card
    private static void bloquearCardNoBoard(Scanner sc, service.CardService cardService) throws SQLException {
        System.out.print("ID do card a bloquear: ");
        int cardId = Integer.parseInt(sc.nextLine());
        System.out.print("Motivo do bloqueio: ");
        String motivo = sc.nextLine();
        cardService.bloquearCard(cardId, motivo);
        System.out.println("Card bloqueado com sucesso!");
    }

    // Desbloqueia um card
    private static void desbloquearCardNoBoard(Scanner sc, service.CardService cardService) throws SQLException {
        System.out.print("ID do card a desbloquear: ");
        int cardId = Integer.parseInt(sc.nextLine());
        System.out.print("Motivo do desbloqueio: ");
        String motivo = sc.nextLine();
        cardService.desbloquearCard(cardId, motivo);
        System.out.println("Card desbloqueado com sucesso!");
    }

    private static void excluirBoards(Scanner sc) throws SQLException {
        BoardService boardService = new BoardService();
        List<model.Board> boards = boardService.listarBoards();
        if (boards.isEmpty()) {
            System.out.println("Nenhum board cadastrado.");
            return;
        }
        System.out.println("\n--- EXCLUIR BOARD ---");
        for (model.Board b : boards) {
            System.out.println("ID: " + b.getId() + " | Nome: " + b.getNome());
        }
        System.out.print("Digite o ID do board a excluir: ");
        String input = sc.nextLine();
        int id;
        try {
            id = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("ID inválido.");
            return;
        }
        model.Board board = boardService.buscarBoardPorId(id);
        if (board == null) {
            System.out.println("Board não encontrado.");
            return;
        }
        boardService.excluirBoard(id);
        System.out.println("Board excluído com sucesso!");
    }

}