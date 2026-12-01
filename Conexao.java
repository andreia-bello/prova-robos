import java.sql.Connection;
import java.sql.DriverManager;

public abstract class Conexao {
    private static Connection conn;
    public static Connection getConnection() throws Exception {
        try {
            if (conn == null || conn.isClosed()) {
                conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/dw", "root", "");
            }
            return conn;
        } catch (Exception e) {
            throw new Exception("Conexão falhou");
        }
    }

    public static void closeConnect() {
        try {
            if (conn != null) {
                conn.close();
            }
        } catch (Exception e) {
            System.out.println("[LOG] Encerrar conexão apresentou erros.");
        }
    }
}
