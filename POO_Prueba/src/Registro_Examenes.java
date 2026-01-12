import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class Registro_Examenes {

    protected JPanel panel1;
    private JTextField NotaTeorica;
    private JTextField NotaPractica;
    private JButton Guardar;
    private JButton Regresar;

    // id_tramite de prueba (normalmente viene de otra pantalla)
    private int id_tramite = 1;

    public Registro_Examenes() {

        Guardar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                guardar_resultado();
            }
        });

        Regresar.addActionListener(e -> {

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

    private void guardar_resultado() {

        double nota_teorica;
        double nota_practica;

        try {
            nota_teorica = Double.parseDouble(NotaTeorica.getText().trim());
            nota_practica = Double.parseDouble(NotaPractica.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null,
                    "ingrese notas validas",
                    "error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String estado;

        if (nota_teorica >= 14 && nota_practica >= 14) {
            estado = "APROBADO";
        } else {
            estado = "REPROBADO";
        }

        try (Connection con = conectar()) {

            // insertar examen
            String sql1 = """
                    insert into examenes
                    (id_tramite, nota_teorica, nota_practica, resultado)
                    values (?, ?, ?, ?)
                    """;

            PreparedStatement ps1 = con.prepareStatement(sql1);
            ps1.setInt(1, id_tramite);
            ps1.setDouble(2, nota_teorica);
            ps1.setDouble(3, nota_practica);
            ps1.setString(4, estado);
            ps1.executeUpdate();

            // actualizar estado del tramite
            String sql2 = "update tramites set estado = ? where id_tramite = ?";
            PreparedStatement ps2 = con.prepareStatement(sql2);
            ps2.setString(1, estado);
            ps2.setInt(2, id_tramite);
            ps2.executeUpdate();

            JOptionPane.showMessageDialog(null,
                    "resultado guardado: " + estado,
                    "ok",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    e.getMessage(),
                    "error bd",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("registro de examenes");
            frame.setContentPane(new Registro_Examenes().panel1);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(400, 250);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

}
