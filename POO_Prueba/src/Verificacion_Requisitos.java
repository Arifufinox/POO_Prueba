import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class Verificacion_Requisitos {

    protected JPanel panel1;
    private JTable table1;
    private JButton aprobarButton;
    private JButton rechazarButton;
    private JButton regresarButton;

    private DefaultTableModel modelo;

    public Verificacion_Requisitos() {

        modelo = new DefaultTableModel() {
            @Override
            public Class<?> getColumnClass(int column) {
                if (column >= 1 && column <= 3) {
                    return Boolean.class; // checkboxes
                }
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column >= 1 && column <= 4;
            }
        };

        modelo.addColumn("id tramite");
        modelo.addColumn("certificado medico");
        modelo.addColumn("pago");
        modelo.addColumn("multas");
        modelo.addColumn("observaciones");

        table1.setModel(modelo);

        cargar_tramites_pendientes();

        aprobarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aprobar_requisitos();
            }
        });

        rechazarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                rechazar_requisitos();
            }
        });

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

    private void cargar_tramites_pendientes() {

        modelo.setRowCount(0);

        String sql = """
                select t.id_tramite
                from tramites t
                where t.estado = 'pendiente'
                """;

        try (Connection con = conectar();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                modelo.addRow(new Object[]{
                        rs.getInt("id_tramite"),
                        false,
                        false,
                        false,
                        ""
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "error al cargar tramites",
                    "error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aprobar_requisitos() {

        int fila = table1.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(null,
                    "seleccione un tramite",
                    "aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean certificado = (boolean) modelo.getValueAt(fila, 1);
        boolean pago = (boolean) modelo.getValueAt(fila, 2);
        boolean multas = (boolean) modelo.getValueAt(fila, 3);
        String observaciones = modelo.getValueAt(fila, 4).toString();
        int id_tramite = (int) modelo.getValueAt(fila, 0);

        if (!certificado || !pago || !multas) {
            JOptionPane.showMessageDialog(null,
                    "todos los requisitos deben estar aprobados",
                    "no aprobado",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection con = conectar()) {

            String sql1 = """
                    insert into verificacion_requisitos
                    (id_tramite, certificado_medico, pago, multas, observaciones, estado)
                    values (?, ?, ?, ?, ?, 'en_examenes')
                    """;

            PreparedStatement ps1 = con.prepareStatement(sql1);
            ps1.setInt(1, id_tramite);
            ps1.setBoolean(2, certificado);
            ps1.setBoolean(3, pago);
            ps1.setBoolean(4, multas);
            ps1.setString(5, observaciones);
            ps1.executeUpdate();

            String sql2 = "update tramites set estado = 'en_examenes' where id_tramite = ?";
            PreparedStatement ps2 = con.prepareStatement(sql2);
            ps2.setInt(1, id_tramite);
            ps2.executeUpdate();

            modelo.removeRow(fila);

            JOptionPane.showMessageDialog(null,
                    "requisitos aprobados",
                    "ok",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    e.getMessage(),
                    "error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void rechazar_requisitos() {

        int fila = table1.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(null,
                    "seleccione un tramite",
                    "aviso",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id_tramite = (int) modelo.getValueAt(fila, 0);
        String observaciones = modelo.getValueAt(fila, 4).toString();

        try (Connection con = conectar()) {

            String sql1 = """
                    insert into verificacion_requisitos
                    (id_tramite, certificado_medico, pago, multas, observaciones, estado)
                    values (?, false, false, false, ?, 'rechazado')
                    """;

            PreparedStatement ps1 = con.prepareStatement(sql1);
            ps1.setInt(1, id_tramite);
            ps1.setString(2, observaciones);
            ps1.executeUpdate();

            String sql2 = "update tramites set estado = 'rechazado' where id_tramite = ?";
            PreparedStatement ps2 = con.prepareStatement(sql2);
            ps2.setInt(1, id_tramite);
            ps2.executeUpdate();

            modelo.removeRow(fila);

            JOptionPane.showMessageDialog(null,
                    "tramite rechazado",
                    "ok",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    e.getMessage(),
                    "error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("registro solicitantes");
            frame.setContentPane(new Verificacion_Requisitos().panel1);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(800, 500);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
