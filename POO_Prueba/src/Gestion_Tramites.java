import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class Gestion_Tramites {

    protected JPanel panel1;
    private JTable table1;
    private JButton regresarButton;

    private DefaultTableModel modelo;

    public Gestion_Tramites() {

        modelo = new DefaultTableModel();
        modelo.addColumn("id");
        modelo.addColumn("cedula");
        modelo.addColumn("nombre");
        modelo.addColumn("tipo");
        modelo.addColumn("fecha");
        modelo.addColumn("estado");

        table1.setModel(modelo);

        cargar_tramites();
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
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/poo",
                "root",
                "1234"
        );
    }

    private void cargar_tramites() {

        modelo.setRowCount(0);

        String sql = """
                select
                    t.id_tramite,
                    s.cedula,
                    s.nombre,
                    s.tipo_licencia,
                    s.fecha_solicitud,
                    t.estado
                from solicitantes s
                inner join tramites t
                on s.id_solicitante = t.id_solicitante
                """;

        try (Connection con = conectar();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                modelo.addRow(new Object[]{
                        rs.getInt("id_tramite"),
                        rs.getString("cedula"),
                        rs.getString("nombre"),
                        rs.getString("tipo_licencia"),
                        rs.getDate("fecha_solicitud"),
                        rs.getString("estado")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "error al cargar tramites\n" + e.getMessage(),
                    "error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // main para probar la ventana
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("gestion de tramites");
            frame.setContentPane(new Gestion_Tramites().panel1);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(800, 400);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
