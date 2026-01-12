import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.FileWriter;
import java.sql.*;

public class Reportes {

    protected JPanel panel1;
    private JTable table1;
    private JButton buscarButton;
    private JButton verDetalleButton;
    private JButton exportarButton;
    private JButton regresarButton;

    private DefaultTableModel modelo;

    public Reportes() {

        modelo = new DefaultTableModel();
        modelo.addColumn("id");
        modelo.addColumn("cedula");
        modelo.addColumn("nombre");
        modelo.addColumn("tipo licencia");
        modelo.addColumn("fecha");
        modelo.addColumn("estado");

        table1.setModel(modelo);

        buscarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cargar_reportes();
            }
        });

        verDetalleButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ver_detalle();
            }
        });

        exportarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exportar_csv();
            }
        });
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

    // cargar reporte general
    private void cargar_reportes() {

        modelo.setRowCount(0);

        String sql = """
                select
                    t.id_tramite,
                    s.cedula,
                    s.nombre,
                    s.tipo_licencia,
                    t.fecha_inicio,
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
                        rs.getDate("fecha_inicio"),
                        rs.getString("estado")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ver detalle de tramite
    private void ver_detalle() {

        int fila = table1.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(null, "selecciona un registro");
            return;
        }

        int id_tramite = (int) modelo.getValueAt(fila, 0);

        String sql = """
                select
                    s.cedula,
                    s.nombre,
                    s.tipo_licencia,
                    t.estado,
                    l.numero_licencia,
                    l.fecha_emision,
                    l.fecha_vencimiento
                from solicitantes s
                inner join tramites t on s.id_solicitante = t.id_solicitante
                left join licencia l on t.id_tramite = l.id_tramite
                where t.id_tramite = ?
                """;

        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id_tramite);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String detalle =
                        "cedula: " + rs.getString("cedula") + "\n" +
                                "nombre: " + rs.getString("nombre") + "\n" +
                                "tipo licencia: " + rs.getString("tipo_licencia") + "\n" +
                                "estado: " + rs.getString("estado") + "\n" +
                                "numero licencia: " + rs.getString("numero_licencia") + "\n" +
                                "emision: " + rs.getString("fecha_emision") + "\n" +
                                "vencimiento: " + rs.getString("fecha_vencimiento");

                JOptionPane.showMessageDialog(null, detalle, "detalle del tramite", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }

    // exportar a csv
    private void exportar_csv() {

        try (FileWriter fw = new FileWriter("reporte_tramites.csv")) {

            for (int i = 0; i < modelo.getColumnCount(); i++) {
                fw.write(modelo.getColumnName(i) + ",");
            }
            fw.write("\n");

            for (int i = 0; i < modelo.getRowCount(); i++) {
                for (int j = 0; j < modelo.getColumnCount(); j++) {
                    fw.write(modelo.getValueAt(i, j).toString() + ",");
                }
                fw.write("\n");
            }

            JOptionPane.showMessageDialog(null, "reporte exportado correctamente");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }

    // main para pruebas
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("reportes");
            frame.setContentPane(new Reportes().panel1);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(900, 400);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
