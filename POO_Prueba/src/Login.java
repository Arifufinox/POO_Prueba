import javax.swing.*;
import java.sql.*;

public class Login {

    protected JPanel panel1;
    private JTextField textField1; // username
    private JPasswordField passwordField1;
    private JButton entrarButton;

    private int intentos = 0;
    private static final int max_intentos = 3;

    public Login() {

        entrarButton.addActionListener(e -> {

            String username = textField1.getText().trim();
            String contra = new String(passwordField1.getPassword()).trim();

            if (username.isEmpty() || contra.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "usuario y contraseña obligatorios",
                        "error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String rol = validar_login(username, contra);

            if (rol != null) {
                intentos = 0;

                JFrame frame;

                if (rol.equals("admin")) {
                    frame = new JFrame("menu administrador");
                    frame.setContentPane(new Administrador().panel1);

                } else if (rol.equals("analista")) {
                    frame = new JFrame("menu analista");
                    frame.setContentPane(new Analista().panel1);

                } else {
                    JOptionPane.showMessageDialog(null,
                            "rol no reconocido",
                            "error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(500, 350);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);

                // cerrar ventana login
                JFrame actual = (JFrame) SwingUtilities.getWindowAncestor(panel1);
                if (actual != null) {
                    actual.dispose();
                }

            } else {
                intentos++;

                if (intentos >= max_intentos) {
                    JOptionPane.showMessageDialog(null,
                            "demasiados intentos\nsistema bloqueado",
                            "bloqueo",
                            JOptionPane.ERROR_MESSAGE);
                    System.exit(0);
                }

                JOptionPane.showMessageDialog(null,
                        "credenciales incorrectas\nintentos restantes: " + (max_intentos - intentos),
                        "error",
                        JOptionPane.ERROR_MESSAGE);

                passwordField1.setText("");
                passwordField1.requestFocus();
            }
        });
    }

    private String validar_login(String username, String contra) {

        String url = "jdbc:mysql://localhost:3306/poo";
        String user = "root";
        String pass = "1234";

        String sql = """
            select rol
            from usuarios
            where username = ?
              and contra = ?
              and estado = 'activo'
        """;

        try (Connection conn = DriverManager.getConnection(url, user, pass);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, contra);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("rol");
            }

            return null;

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null,
                    "error bd:\n" + ex.getMessage(),
                    "error",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("login");
            frame.setContentPane(new Login().panel1);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(400, 300);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
