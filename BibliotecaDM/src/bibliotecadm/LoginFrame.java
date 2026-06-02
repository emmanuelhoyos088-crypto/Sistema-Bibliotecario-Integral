package bibliotecadm;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Pantalla de inicio de sesión del SBI.
 * Redimensionable — todo se escala con la ventana.
 */
public class LoginFrame extends JFrame {

    // ── Variables de componentes ──────────────────────────────────────────────
    private JTextField     txtUsuario;
    private JPasswordField txtContrasena;
    private JButton        btnIngresar, btnCancelar;
    private JLabel         lblTitulo, lblUsuario, lblContrasena;

    // ── Constructor ───────────────────────────────────────────────────────────
    public LoginFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle("SBI - Sistema Bibliotecario Integral");
        setSize(480, 380);
        setMinimumSize(new Dimension(400, 320));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        // ── RAÍZ ─────────────────────────────────────────────────────────────
        JPanel pnlMain = new JPanel(new BorderLayout());
        pnlMain.setBackground(new Color(240, 244, 252));
        setContentPane(pnlMain);

        // ── HEADER ────────────────────────────────────────────────────────────
        JPanel pnlHeader = new JPanel();
        pnlHeader.setLayout(new BoxLayout(pnlHeader, BoxLayout.Y_AXIS));
        pnlHeader.setBackground(new Color(30, 80, 150));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        lblTitulo = new JLabel("📚  Sistema Bibliotecario Integral");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Inicio de Sesión");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(190, 215, 255));
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        pnlHeader.add(lblTitulo);
        pnlHeader.add(Box.createVerticalStrut(5));
        pnlHeader.add(lblSub);
        pnlMain.add(pnlHeader, BorderLayout.NORTH);

        // ── CENTRO ───────────────────────────────────────────────────────────
        JPanel pnlCentro = new JPanel(new GridBagLayout());
        pnlCentro.setBackground(new Color(240, 244, 252));
        pnlCentro.setBorder(BorderFactory.createEmptyBorder(24, 50, 16, 50));
        pnlMain.add(pnlCentro, BorderLayout.CENTER);

        GridBagConstraints g = new GridBagConstraints();
        g.fill   = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(9, 6, 9, 6);

        // Separador
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; g.weightx = 1.0;
        pnlCentro.add(new JSeparator(), g);
        g.gridwidth = 1;

        // Usuario
        lblUsuario = new JLabel("Usuario:");
        lblUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g.gridx = 0; g.gridy = 1; g.weightx = 0.3;
        pnlCentro.add(lblUsuario, g);

        txtUsuario = new JTextField();
        txtUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtUsuario.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 200)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        g.gridx = 1; g.gridy = 1; g.weightx = 0.7;
        pnlCentro.add(txtUsuario, g);

        // Contraseña
        lblContrasena = new JLabel("Contraseña:");
        lblContrasena.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g.gridx = 0; g.gridy = 2; g.weightx = 0.3;
        pnlCentro.add(lblContrasena, g);

        txtContrasena = new JPasswordField();
        txtContrasena.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtContrasena.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 200)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        g.gridx = 1; g.gridy = 2; g.weightx = 0.7;
        pnlCentro.add(txtContrasena, g);

        // Botones
        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        pnlBotones.setOpaque(false);
        btnIngresar = crearBoton("Ingresar", new Color(30, 80, 150));
        btnCancelar = crearBoton("Cancelar", new Color(200, 60, 60));
        pnlBotones.add(btnIngresar);
        pnlBotones.add(btnCancelar);

        g.gridx = 0; g.gridy = 3; g.gridwidth = 2; g.weightx = 1.0;
        g.insets = new Insets(22, 6, 0, 6);
        pnlCentro.add(pnlBotones, g);

        // ── FOOTER ────────────────────────────────────────────────────────────
        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlFooter.setBackground(new Color(220, 228, 245));
        pnlFooter.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        JLabel lblFooter = new JLabel("© SBI — Universidad Cooperativa de Colombia");
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblFooter.setForeground(new Color(100, 110, 140));
        pnlFooter.add(lblFooter);
        pnlMain.add(pnlFooter, BorderLayout.SOUTH);

        // ── EVENTOS ───────────────────────────────────────────────────────────
        btnIngresar.addActionListener(e -> validarIngreso());
        btnCancelar.addActionListener(e -> System.exit(0));
        txtContrasena.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) validarIngreso();
            }
        });
    }

    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setBackground(color);
        btn.setForeground(Color.BLACK);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setPreferredSize(new Dimension(120, 36));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder());
        return btn;
    }

    private void validarIngreso() {
        String usuario = txtUsuario.getText().trim();
        String clave   = new String(txtContrasena.getPassword());
        if (usuario.equals("admin") && clave.equals("1234")) {
            new MenuPrincipalFrame().setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                "Usuario o contraseña incorrectos.\nVerifique sus credenciales e intente de nuevo.",
                "Error de autenticación", JOptionPane.ERROR_MESSAGE);
            txtContrasena.setText("");
            txtContrasena.requestFocus();
        }
    }
}