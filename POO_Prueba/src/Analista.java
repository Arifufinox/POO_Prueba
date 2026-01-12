import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Analista {
    protected JPanel panel1;
    private JButton registrarSolicitanteButton;
    private JButton verificarRequisitosButton;
    private JButton registrarExamenesButton;
    private JButton cerrarSesionButton;
    private JButton generarLicenciaButton;
    private JButton gestionDeTramitesButton;

    public Analista() {
        registrarSolicitanteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {JFrame frame = new JFrame("login");
                frame.setContentPane(new Registro_Solicitantes().panel1);
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(400, 300);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);

                cerrarVentanaActual();
            }
        });
        verificarRequisitosButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {JFrame frame = new JFrame("login");
                frame.setContentPane(new Verificacion_Requisitos().panel1);
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(400, 300);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);

                cerrarVentanaActual();
            }
        });
        registrarExamenesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {JFrame frame = new JFrame("login");
                frame.setContentPane(new Registro_Examenes().panel1);
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(400, 300);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);

                cerrarVentanaActual();
            }
        });
        gestionDeTramitesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {JFrame frame = new JFrame("login");
                frame.setContentPane(new Gestion_Tramites().panel1);
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(400, 300);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);

                cerrarVentanaActual();
            }
        });
        generarLicenciaButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {JFrame frame = new JFrame("login");
                frame.setContentPane(new Generacion_Licencia(1).panel1);
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(400, 300);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);

                cerrarVentanaActual();
            }
        });
        cerrarSesionButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                JFrame frame = new JFrame("login");
                frame.setContentPane(new Login().panel1);
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(400, 300);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);

                // cerrar ventana actual
                JFrame actual = (JFrame) SwingUtilities.getWindowAncestor(panel1);
                if (actual != null) {
                    actual.dispose();
                }
            }
        });

    }
    private void cerrarVentanaActual() {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(panel1);
        if (frame != null) {
            frame.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("menu administrador");
            frame.setContentPane(new Analista().panel1);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(400, 300);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
