import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.time.LocalDate;

public class Generacion_Licencia {

    protected JPanel panel1;
    private JTextField NumeroLicencia;
    private JTextField FechaEmision;
    private JTextField FechaVencimiento;
    private JButton generarButton;
    private JButton exportarPDFButton;
    private JButton regresarButton;

    private int id_tramite;

    public Generacion_Licencia(int id_tramite) {
        this.id_tramite = id_tramite;

        FechaEmision.setEditable(false);
        FechaVencimiento.setEditable(false);

        generarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generar_licencia();
            }
        });

        exportarPDFButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(null,
                        "exportar pdf no implementado aun",
                        "info",
                        JOptionPane.INFORMATION_MESSAGE);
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

    private void generar_licencia() {

        LocalDate emision = LocalDate.now();
        LocalDate vencimiento = emision.plusYears(5);

        String numero = "lic-" + id_tramite + "-" + System.currentTimeMillis();

        NumeroLicencia.setText(numero);
        FechaEmision.setText(emision.toString());
        FechaVencimiento.setText(vencimiento.toString());

        String sqlLicencia = """
                insert into licencia
                (id_tramite, numero_licencia, fecha_emision, fecha_vencimiento)
                values (?, ?, ?, ?)
                """;

        String sqlEstado = """
                update tramites
                set estado = 'LICENCIA_EMITIDA'
                where id_tramite = ?
                """;

        try (Connection con = conectar()) {

            con.setAutoCommit(false);

            PreparedStatement psLic = con.prepareStatement(sqlLicencia);
            psLic.setInt(1, id_tramite);
            psLic.setString(2, numero);
            psLic.setDate(3, Date.valueOf(emision));
            psLic.setDate(4, Date.valueOf(vencimiento));
            psLic.executeUpdate();

            PreparedStatement psEstado = con.prepareStatement(sqlEstado);
            psEstado.setInt(1, id_tramite);
            psEstado.executeUpdate();

            con.commit();

            JOptionPane.showMessageDialog(null,
                    "licencia generada correctamente",
                    "exito",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null,
                    "error al generar licencia\n" + ex.getMessage(),
                    "error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // main para pruebas
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("generacion de licencia");
            frame.setContentPane(new Generacion_Licencia(1).panel1);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(500, 300);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
