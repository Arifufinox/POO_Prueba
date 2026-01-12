import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class Gestion_Usuarios {

    protected JPanel panel1;
    private JTextField Nombre;
    private JTextField Cedula;
    private JTextField Username;
    private JTextField Contraseña;
    private JTextField Rol;
    private JTextField Estado;
    private JButton activarButton;
    private JButton guardarButton;
    private JButton actualizarButton;
    private JButton buscarButton;
    private JButton desactivarButton;
    private JButton limpiarButton;
    private JButton regresarButton;

    public Gestion_Usuarios() {

        guardarButton.addActionListener(e -> guardar_usuario());
        actualizarButton.addActionListener(e -> actualizar_usuario());
        buscarButton.addActionListener(e -> buscar_usuario());
        activarButton.addActionListener(e -> cambiar_estado("activo"));
        desactivarButton.addActionListener(e -> cambiar_estado("inactivo"));
        limpiarButton.addActionListener(e -> limpiar());
        regresarButton.addActionListener(e -> {

            JFrame frame = new JFrame("menu analista");
            frame.setContentPane(new Administrador().panel1);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(500, 350);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            JFrame actual = (JFrame) SwingUtilities.getWindowAncestor(panel1);
            if (actual != null) {
                actual.dispose();
            }
        });
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/poo",
                "root",
                "1234"
        );
    }

    // ================= GUARDAR =================
    private void guardar_usuario() {

        String sqlUsuarios = """
            insert into usuarios
            (nombre, cedula, username, contra, rol, estado)
            values (?, ?, ?, ?, ?, 'activo')
        """;

        String sqlAdmin = """
            insert into usuario_admin
            (id_usuario, nombre, cedula, rol, estado)
            values (?, ?, ?, ?, 'activo')
        """;

        try (Connection con = conectar()) {
            con.setAutoCommit(false);

            PreparedStatement psUser =
                    con.prepareStatement(sqlUsuarios, Statement.RETURN_GENERATED_KEYS);

            psUser.setString(1, Nombre.getText());
            psUser.setString(2, Cedula.getText());
            psUser.setString(3, Username.getText());
            psUser.setString(4, Contraseña.getText());
            psUser.setString(5, Rol.getText().toLowerCase());
            psUser.executeUpdate();

            ResultSet rs = psUser.getGeneratedKeys();
            rs.next();
            int id_usuario = rs.getInt(1);

            PreparedStatement psAdmin = con.prepareStatement(sqlAdmin);
            psAdmin.setInt(1, id_usuario);
            psAdmin.setString(2, Nombre.getText());
            psAdmin.setString(3, Cedula.getText());
            psAdmin.setString(4, Rol.getText().toLowerCase());
            psAdmin.executeUpdate();

            con.commit();
            JOptionPane.showMessageDialog(null, "usuario creado correctamente");
            limpiar();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ================= BUSCAR =================
    private void buscar_usuario() {

        if (Nombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "ingrese el nombre para buscar",
                    "campo requerido",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = """
        select
            nombre,
            cedula,
            username,
            rol,
            estado
        from usuarios
        where nombre like ?
    """;

        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + Nombre.getText().trim() + "%");
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Nombre.setText(rs.getString("nombre"));
                Cedula.setText(rs.getString("cedula"));
                Username.setText(rs.getString("username"));
                Rol.setText(rs.getString("rol"));
                Estado.setText(rs.getString("estado"));
            } else {
                JOptionPane.showMessageDialog(null,
                        "usuario no encontrado",
                        "resultado",
                        JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "error bd", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ================= ACTUALIZAR =================
    private void actualizar_usuario() {

        String sql = """
            update usuarios
            set nombre = ?, rol = ?
            where cedula = ?
        """;

        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, Nombre.getText());
            ps.setString(2, Rol.getText().toLowerCase());
            ps.setString(3, Cedula.getText());
            ps.executeUpdate();

            JOptionPane.showMessageDialog(null, "usuario actualizado");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }

    // ================= ESTADO =================
    private void cambiar_estado(String estado) {

        String sql = "update usuarios set estado=? where cedula=?";

        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, estado);
            ps.setString(2, Cedula.getText());
            ps.executeUpdate();

            Estado.setText(estado);
            JOptionPane.showMessageDialog(null, "estado actualizado");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }

    private void limpiar() {
        Nombre.setText("");
        Cedula.setText("");
        Username.setText("");
        Contraseña.setText("");
        Rol.setText("");
        Estado.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("gestion de usuarios");
            frame.setContentPane(new Gestion_Usuarios().panel1);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(600, 400);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
