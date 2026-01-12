import javax.swing.*;

public class Administrador {

    private JButton gestionDeUsuariosButton;
    protected JPanel panel1;
    private JButton resportesYEstadisitcasButton;
    private JButton cerrarSesionButton;

    public Administrador() {

        // abrir gestion de usuarios
        gestionDeUsuariosButton.addActionListener(e -> {
            JFrame frame = new JFrame("gestion de usuarios");
            frame.setContentPane(new Gestion_Usuarios().panel1);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(600, 400);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            cerrarVentanaActual();
        });

        // abrir reportes
        resportesYEstadisitcasButton.addActionListener(e -> {
            JFrame frame = new JFrame("reportes y estadisticas");
            frame.setContentPane(new Reportes().panel1);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(700, 400);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            cerrarVentanaActual();
        });

        // cerrar sesion y volver al login
        cerrarSesionButton.addActionListener(e -> {
            JFrame frame = new JFrame("login");
            frame.setContentPane(new Login().panel1);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(400, 300);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            cerrarVentanaActual();
        });
    }

    private void cerrarVentanaActual() {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(panel1);
        if (frame != null) {
            frame.dispose();
        }
    }

    // main para probar directamente el menu admin
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("menu administrador");
            frame.setContentPane(new Administrador().panel1);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(400, 300);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
