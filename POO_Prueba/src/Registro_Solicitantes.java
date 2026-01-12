import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Registro_Solicitantes {

    protected JPanel panel1;
    private JButton guardarButton;
    private JButton limpiarButton;
    private JButton regresarButton;
    private JTextField Cedula;
    private JTextField Nombre;
    private JTextField TipoLicencia;
    private JTextField FechaSolicitud;
    private JTable table1;
    private JButton eliminarButton;

    private DefaultTableModel modelo;

    public Registro_Solicitantes() {

        // fecha automatica
        FechaSolicitud.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        FechaSolicitud.setEditable(false);

        // modelo de la tabla
        modelo = new DefaultTableModel();
        modelo.addColumn("cedula");
        modelo.addColumn("nombre");
        modelo.addColumn("tipo licencia");
        modelo.addColumn("fecha solicitud");

        table1.setModel(modelo);

        // cargar datos al iniciar
        cargar_tabla();

        guardarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardar_solicitante();
            }
        });

        limpiarButton.addActionListener(e -> limpiar_campos());

        regresarButton.addActionListener(e -> {

            JFrame frame = new JFrame("menu analista");
            frame.setContentPane(new Analista().panel1);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(500, 350);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            JFrame actual = (JFrame) SwingUtilities.getWindowAncestor(panel1);
            if (actual != null) {
                actual.dispose();
            }
        });
        eliminarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                int fila = table1.getSelectedRow();

                if (fila == -1) {
                    JOptionPane.showMessageDialog(null,
                            "seleccione un registro de la tabla",
                            "aviso",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int confirmar = JOptionPane.showConfirmDialog(null,
                        "¿esta seguro de eliminar este registro?",
                        "confirmar",
                        JOptionPane.YES_NO_OPTION);

                if (confirmar != JOptionPane.YES_OPTION) {
                    return;
                }

                String cedula = modelo.getValueAt(fila, 0).toString();

                try (Connection con = conectar();
                     PreparedStatement ps = con.prepareStatement(
                             "delete from solicitantes where cedula = ?"
                     )) {

                    ps.setString(1, cedula);
                    ps.executeUpdate();

                    // eliminar de la tabla
                    modelo.removeRow(fila);

                    JOptionPane.showMessageDialog(null,
                            "registro eliminado correctamente",
                            "ok",
                            JOptionPane.INFORMATION_MESSAGE);

                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(null,
                            "error al eliminar\n" + ex.getMessage(),
                            "error",
                            JOptionPane.ERROR_MESSAGE);
                }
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

    private void guardar_solicitante() {

        String cedula = Cedula.getText().trim();
        String nombre = Nombre.getText().trim();
        String tipo = TipoLicencia.getText().trim();
        String fecha = FechaSolicitud.getText().trim();

        if (cedula.isEmpty() || nombre.isEmpty() || tipo.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "complete todos los campos",
                    "error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        Connection con = null;

        try {
            con = conectar();
            con.setAutoCommit(false);

            // insertar solicitante
            String sql1 = "insert into solicitantes (cedula, nombre, tipo_licencia, fecha_registro, fecha_solicitud) " +
                    "values (?, ?, ?, curdate(), ?)";
            PreparedStatement ps1 = con.prepareStatement(sql1, Statement.RETURN_GENERATED_KEYS);
            ps1.setString(1, cedula);
            ps1.setString(2, nombre);
            ps1.setString(3, tipo);
            ps1.setString(4, fecha);
            ps1.executeUpdate();

            ResultSet rs = ps1.getGeneratedKeys();
            int id_solicitante = 0;
            if (rs.next()) {
                id_solicitante = rs.getInt(1);
            }

            // insertar tramite
            String sql2 = "insert into tramites (id_solicitante, fecha_inicio) values (?, curdate())";
            PreparedStatement ps2 = con.prepareStatement(sql2);
            ps2.setInt(1, id_solicitante);
            ps2.executeUpdate();

            con.commit();

            // agregar fila a la tabla
            modelo.addRow(new Object[]{
                    cedula,
                    nombre,
                    tipo,
                    fecha
            });

            JOptionPane.showMessageDialog(null,
                    "registro guardado correctamente",
                    "ok",
                    JOptionPane.INFORMATION_MESSAGE);

            limpiar_campos();

        } catch (SQLException ex) {
            try {
                if (con != null) con.rollback();
            } catch (SQLException ignored) {}

            JOptionPane.showMessageDialog(null,
                    ex.getMessage(),
                    "error bd",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (con != null) con.close();
            } catch (SQLException ignored) {}
        }
    }

    private void cargar_tabla() {

        modelo.setRowCount(0);

        try (Connection con = conectar();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                     "select cedula, nombre, tipo_licencia, fecha_solicitud from solicitantes"
             )) {

            while (rs.next()) {
                modelo.addRow(new Object[]{
                        rs.getString("cedula"),
                        rs.getString("nombre"),
                        rs.getString("tipo_licencia"),
                        rs.getDate("fecha_solicitud")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "error al cargar tabla",
                    "error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiar_campos() {
        Cedula.setText("");
        Nombre.setText("");
        TipoLicencia.setText("");
        FechaSolicitud.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        Cedula.requestFocus();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("registro solicitantes");
            frame.setContentPane(new Registro_Solicitantes().panel1);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(800, 500);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
