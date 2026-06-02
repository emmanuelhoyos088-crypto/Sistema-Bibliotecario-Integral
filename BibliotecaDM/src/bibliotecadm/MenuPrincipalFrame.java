package bibliotecadm;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MenuPrincipalFrame extends JFrame {

    private JPanel  pnlHeader, pnlModulos, pnlFooter;
    private JButton btnCerrarSesion;
    private JLabel  lblTitulo, lblBienvenida, lblFooter;

    // Paleta de colores consistente
    static final Color C_FONDO       = new Color(240, 244, 250);
    static final Color C_HEADER      = new Color(30, 80, 150);
    static final Color C_CAMPO       = new Color(235, 240, 252);
    static final Color C_CAMPO_BORDE = new Color(180, 200, 235);
    static final Color C_TEXTO       = new Color(30, 40, 70);
    static final Color C_VERDE       = new Color(30, 130, 80);
    static final Color C_NARANJA     = new Color(200, 130, 20);
    static final Color C_ROJO        = new Color(200, 60, 60);
    static final Color C_GRIS        = new Color(100, 100, 110);

    public MenuPrincipalFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle("SBI - Menú Principal");
        setSize(760, 560);
        setMinimumSize(new Dimension(600, 460));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel pnlMain = new JPanel(new BorderLayout());
        pnlMain.setBackground(C_FONDO);
        setContentPane(pnlMain);

        // ── HEADER ────────────────────────────────────────────────────────────
        pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(C_HEADER);
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));

        JPanel pnlHIzq = new JPanel();
        pnlHIzq.setOpaque(false);
        pnlHIzq.setLayout(new BoxLayout(pnlHIzq, BoxLayout.Y_AXIS));
        lblTitulo = new JLabel("📚  Sistema Bibliotecario Integral");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);
        lblBienvenida = new JLabel("Bienvenido, Bibliotecario");
        lblBienvenida.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblBienvenida.setForeground(new Color(200, 220, 255));
        pnlHIzq.add(lblTitulo);
        pnlHIzq.add(Box.createVerticalStrut(3));
        pnlHIzq.add(lblBienvenida);
        pnlHeader.add(pnlHIzq, BorderLayout.WEST);

        JLabel lblInst = new JLabel("Universidad Cooperativa de Colombia — Montería");
        lblInst.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        lblInst.setForeground(new Color(170, 200, 240));
        lblInst.setHorizontalAlignment(SwingConstants.RIGHT);
        pnlHeader.add(lblInst, BorderLayout.EAST);
        pnlMain.add(pnlHeader, BorderLayout.NORTH);

        // ── MÓDULOS ───────────────────────────────────────────────────────────
        String[][] modulos = {
            {"📖 Gestión de Libros",      "RF01 · RF02 · RF03 · RF04 · RF05"},
            {"🔄 Registrar Préstamo",      "RF10 · RF12 · RF13"},
            {"↩  Devolución",              "RF11"},
            {"👁  Disponibilidad",          "RF06 · RF16"},
            {"🏷  Categorías",              "RF17 · RF18"},
            {"📋 Consultas",               "RF14 · RF15 · RF16"},
            {"📊 Reportes",                "RF19"},
            {"🔍 Buscador Avanzado",       "RF20"},
            {"📍 Ubicación en Biblioteca", "RF28"}
        };

        pnlModulos = new JPanel(new GridLayout(3, 3, 14, 14));
        pnlModulos.setBackground(C_FONDO);
        pnlModulos.setBorder(BorderFactory.createEmptyBorder(18, 18, 10, 18));

        for (int i = 0; i < modulos.length; i++) {
            final int idx = i;
            JButton btn = crearBotonModulo(modulos[i][0], modulos[i][1]);
            btn.addActionListener(e -> abrirModulo(idx));
            pnlModulos.add(btn);
        }
        pnlMain.add(pnlModulos, BorderLayout.CENTER);

        // ── FOOTER ────────────────────────────────────────────────────────────
        pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setBackground(new Color(220, 228, 245));
        pnlFooter.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));

        lblFooter = new JLabel("© 2026 SBI — Universidad Cooperativa de Colombia | Montería");
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblFooter.setForeground(new Color(100, 110, 140));

        btnCerrarSesion = new JButton("🚪  Cerrar Sesión");
        btnCerrarSesion.setBackground(C_ROJO);
        btnCerrarSesion.setForeground(Color.black);
        btnCerrarSesion.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCerrarSesion.setPreferredSize(new Dimension(148, 34));
        btnCerrarSesion.setFocusPainted(false);
        btnCerrarSesion.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCerrarSesion.setBorder(BorderFactory.createEmptyBorder());

        pnlFooter.add(lblFooter,      BorderLayout.WEST);
        pnlFooter.add(btnCerrarSesion, BorderLayout.EAST);
        pnlMain.add(pnlFooter, BorderLayout.SOUTH);

        // ── EVENTOS ───────────────────────────────────────────────────────────
        btnCerrarSesion.addActionListener(e -> {
            int op = JOptionPane.showConfirmDialog(this,
                "¿Desea cerrar sesión?", "Cerrar Sesión",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (op == JOptionPane.YES_OPTION) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
    }

    /** Abre una ventana hija heredando el estado maximizado del menú */
    public void abrirVentanaHija(JFrame ventana) {
        if (getExtendedState() == JFrame.MAXIMIZED_BOTH) {
            ventana.setExtendedState(JFrame.MAXIMIZED_BOTH);
        }
        ventana.setVisible(true);
    }

    private JButton crearBotonModulo(String nombre, String rfs) {
        JButton btn = new JButton(
            "<html><center><b style='font-size:12px'>" + nombre + "</b>"
            + "<br><span style='color:#aaaaaa;font-size:9px'>" + rfs + "</span></center></html>"
        );
        btn.setBackground(Color.WHITE);
        btn.setForeground(C_HEADER);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createLineBorder(C_CAMPO_BORDE, 1));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(220, 235, 255)); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(Color.WHITE); }
        });
        return btn;
    }

    private void abrirModulo(int idx) {
        JFrame ventana = null;
        switch (idx) {
            case 0: ventana = new GestionLibrosFrame(this);     break;
            case 1: ventana = new RegistroPrestamoFrame(this);  break;
            case 2: ventana = new DevolucionFrame(this);        break;
            case 3: ventana = new DisponibilidadFrame(this);    break;
            case 4: ventana = new GestionCategoriasFrame(this); break;
            case 5: ventana = new ConsultasReportesFrame(this); break;
            case 6: ventana = new ReportesFrame();          break;
            case 7: ventana = new BuscadorLibrosFrame();    break;
            case 8: ventana = new UbicacionLibroFrame();    break;
        }
        if (ventana != null) abrirVentanaHija(ventana);
    }
}