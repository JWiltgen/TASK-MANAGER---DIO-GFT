package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static Connection conn;

    public static Connection getConnection() throws SQLException {
        if (conn == null || conn.isClosed()) {
            String url = System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/task_manager");
            String user = System.getenv().getOrDefault("DB_USER", "root");
            String pass = System.getenv().getOrDefault("DB_PASS", "MusashiMiyamoto");
            conn = DriverManager.getConnection(url, user, pass);
        }
        return conn;
    }

    public static void criarTabelas() throws SQLException {
        Statement stmt = getConnection().createStatement();
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS board (id INT AUTO_INCREMENT PRIMARY KEY, nome VARCHAR(100) NOT NULL)");
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS coluna (id INT AUTO_INCREMENT PRIMARY KEY, nome VARCHAR(100) NOT NULL, ordem INT NOT NULL, tipo VARCHAR(20) NOT NULL, board_id INT, FOREIGN KEY (board_id) REFERENCES board(id) ON DELETE CASCADE)");
        stmt.executeUpdate("CREATE TABLE IF NOT EXISTS card (id INT AUTO_INCREMENT PRIMARY KEY, titulo VARCHAR(100) NOT NULL, descricao TEXT, data_criacao DATETIME, bloqueado BOOLEAN, motivo_bloqueio TEXT, coluna_id INT, FOREIGN KEY (coluna_id) REFERENCES coluna(id) ON DELETE CASCADE)");
        stmt.close();
    }

    public static void close() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            System.out.println("Erro ao fechar conexão: " + e.getMessage());
        }
    }
}
