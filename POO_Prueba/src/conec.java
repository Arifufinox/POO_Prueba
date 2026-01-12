import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class conec {

    private static final String URL = "jdbc:mysql://localhost:3306/poo";
    private static final String USUARIO = "root";
    private static final String PASSWORD = "1234";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }

    public static void main(String[] args) {
        try {
            Connection conn = getConnection();
            System.out.println("Conexión exitosa");
            conn.close();
        } catch (SQLException e) {
            System.out.println("Error de conexión:");
            System.out.println(e.getMessage());
        }
    }
}