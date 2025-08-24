package service;

import db.DatabaseManager;
import java.sql.*;

public class CardService {
	public void criarCard(String titulo, String descricao, int colunaId) throws SQLException {
		String sql = "INSERT INTO card (titulo, descricao, data_criacao, bloqueado, motivo_bloqueio, coluna_id) VALUES (?, ?, NOW(), false, NULL, ?)";
		try (Connection conn = DatabaseManager.getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, titulo);
			ps.setString(2, descricao);
			ps.setInt(3, colunaId);
			ps.executeUpdate();
		}
	}

	public void moverCardParaColuna(int cardId, int novaColunaId) throws SQLException {
		String sql = "UPDATE card SET coluna_id = ? WHERE id = ?";
		try (Connection conn = DatabaseManager.getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, novaColunaId);
			ps.setInt(2, cardId);
			ps.executeUpdate();
		}
	}

	public void cancelarCard(int cardId, String motivo) throws SQLException {
		String sql = "UPDATE card SET bloqueado = true, motivo_bloqueio = ? WHERE id = ?";
		try (Connection conn = DatabaseManager.getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, motivo);
			ps.setInt(2, cardId);
			ps.executeUpdate();
		}
	}

	public void bloquearCard(int cardId, String motivo) throws SQLException {
		String sql = "UPDATE card SET bloqueado = true, motivo_bloqueio = ? WHERE id = ?";
		try (Connection conn = DatabaseManager.getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, motivo);
			ps.setInt(2, cardId);
			ps.executeUpdate();
		}
	}

	public void desbloquearCard(int cardId, String motivo) throws SQLException {
		String sql = "UPDATE card SET bloqueado = false, motivo_bloqueio = ? WHERE id = ?";
		try (Connection conn = DatabaseManager.getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, motivo);
			ps.setInt(2, cardId);
			ps.executeUpdate();
		}
	}
}
