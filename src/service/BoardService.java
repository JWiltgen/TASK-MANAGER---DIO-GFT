package service;

import db.DatabaseManager;
import model.Board;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BoardService {
    public int criarBoardComColunas(String nomeBoard, String nomeInicial, String nomeFinal, String nomeCancel, java.util.List<String> pendentes) throws SQLException {
        int boardId = -1;
        String sqlBoard = "INSERT INTO board (nome) VALUES (?)";
        try (Connection conn = db.DatabaseManager.getConnection();
             PreparedStatement psBoard = conn.prepareStatement(sqlBoard, Statement.RETURN_GENERATED_KEYS)) {
            psBoard.setString(1, nomeBoard);
            psBoard.executeUpdate();
            try (ResultSet rs = psBoard.getGeneratedKeys()) {
                if (rs.next()) {
                    boardId = rs.getInt(1);
                }
            }
        }
        if (boardId == -1) return -1;
        int ordem = 1;
        String sqlCol = "INSERT INTO coluna (nome, ordem, tipo, board_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = db.DatabaseManager.getConnection();
             PreparedStatement psCol = conn.prepareStatement(sqlCol)) {
            // Coluna inicial
            psCol.setString(1, nomeInicial);
            psCol.setInt(2, ordem++);
            psCol.setString(3, "inicial");
            psCol.setInt(4, boardId);
            psCol.executeUpdate();
            // Colunas pendentes
            for (String pend : pendentes) {
                psCol.setString(1, pend);
                psCol.setInt(2, ordem++);
                psCol.setString(3, "pendente");
                psCol.setInt(4, boardId);
                psCol.executeUpdate();
            }
            // Coluna final
            psCol.setString(1, nomeFinal);
            psCol.setInt(2, ordem++);
            psCol.setString(3, "final");
            psCol.setInt(4, boardId);
            psCol.executeUpdate();
            // Coluna de cancelamento
            psCol.setString(1, nomeCancel);
            psCol.setInt(2, ordem);
            psCol.setString(3, "cancelamento");
            psCol.setInt(4, boardId);
            psCol.executeUpdate();
        }
        return boardId;
    }

    public List<Board> listarBoards() throws SQLException {
        List<Board> boards = new ArrayList<>();
        String sql = "SELECT id, nome FROM board";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                boards.add(new Board(rs.getInt("id"), rs.getString("nome")));
            }
        }
        return boards;
    }

    public Board buscarBoardPorId(int id) throws SQLException {
        String sql = "SELECT id, nome FROM board WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Board(rs.getInt("id"), rs.getString("nome"));
                }
            }
        }
        return null;
    }

    public void excluirBoard(int id) throws SQLException {
        String sql = "DELETE FROM board WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void criarCard(String titulo, String descricao, int colunaId) {
    // Método não implementado
        throw new UnsupportedOperationException("Unimplemented method 'criarCard'");
    }
}
