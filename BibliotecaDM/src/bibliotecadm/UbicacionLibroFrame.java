package bibliotecadm;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class UbicacionLibroFrame extends JFrame {

    private JPanel     pnlHeader, pnlIzq, pnlBusqueda, pnlMapa, pnlInfo, pnlFooter, pnlLeyenda;
    private JTextField txtCodigo, txtTitulo;
    private JButton    btnConsultar, btnLimpiar, btnCerrar;
    private JLabel     lblUbicacion, lblEstante, lblFila, lblEstado;
    private JLabel     lblNombreLibro, lblAutorLibro, lblCategoriaLibro;
    private String     estanteResaltado = "";
    private final GestorDatos datos = GestorDatos.getInstance();

    public UbicacionLibroFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle("SBI - Ubicación de Libros en Biblioteca");
        setSize(860, 620);
        setMinimumSize(new Dimension(680, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);

        JPanel pnlMain = new JPanel(new BorderLayout());
        pnlMain.setBackground(new Color(240, 244, 250));
        setContentPane(pnlMain);

        pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(80, 40, 150));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        JPanel pnlHT = new JPanel(); pnlHT.setOpaque(false);
        pnlHT.setLayout(new BoxLayout(pnlHT, BoxLayout.Y_AXIS));
        JLabel lblTit = new JLabel("📍  Ubicación de Libros en la Biblioteca");
        lblTit.setFont(new Font("Segoe UI", Font.BOLD, 17)); lblTit.setForeground(Color.WHITE);
        JLabel lblSub = new JLabel("Consulta el estante y sección exacta donde se encuentra el libro");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11)); lblSub.setForeground(new Color(200, 180, 255));
        pnlHT.add(lblTit); pnlHT.add(Box.createVerticalStrut(3)); pnlHT.add(lblSub);
        JLabel lblRF = new JLabel("RF28");
        lblRF.setFont(new Font("Segoe UI", Font.BOLD, 10)); lblRF.setForeground(new Color(200, 180, 255));
        lblRF.setHorizontalAlignment(SwingConstants.RIGHT);
        pnlHeader.add(pnlHT, BorderLayout.WEST); pnlHeader.add(lblRF, BorderLayout.EAST);
        pnlMain.add(pnlHeader, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerSize(5); split.setDividerLocation(300);
        split.setResizeWeight(0.32);
        split.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        pnlMain.add(split, BorderLayout.CENTER);

        pnlIzq = new JPanel(new BorderLayout(0, 10));
        pnlIzq.setBackground(new Color(240, 244, 250));
        split.setLeftComponent(pnlIzq);

        pnlBusqueda = new JPanel(new GridBagLayout());
        pnlBusqueda.setBackground(Color.WHITE);
        pnlBusqueda.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 180, 230)),
            "Buscar libro", 0, 0, new Font("Segoe UI", Font.BOLD, 11), new Color(80, 40, 150)));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(7, 10, 7, 10);

        JLabel lblCod = new JLabel("Código:"); lblCod.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g.gridx = 0; g.gridy = 0; g.weightx = 0.3; pnlBusqueda.add(lblCod, g);
        txtCodigo = new JTextField(); txtCodigo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtCodigo.setBorder(BorderFactory.createLineBorder(new Color(180, 160, 210)));
        g.gridx = 1; g.gridy = 0; g.weightx = 0.7; pnlBusqueda.add(txtCodigo, g);

        JLabel lblTitLbl = new JLabel("Título:"); lblTitLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g.gridx = 0; g.gridy = 1; g.weightx = 0.3; pnlBusqueda.add(lblTitLbl, g);
        txtTitulo = new JTextField(); txtTitulo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtTitulo.setBorder(BorderFactory.createLineBorder(new Color(180, 160, 210)));
        g.gridx = 1; g.gridy = 1; g.weightx = 0.7; pnlBusqueda.add(txtTitulo, g);

        JPanel pnlBtns = new JPanel(new GridLayout(1, 2, 8, 0)); pnlBtns.setOpaque(false);
        btnConsultar = crearBoton("Consultar", new Color(80, 40, 150));
        btnLimpiar   = crearBoton("Limpiar",   new Color(130, 130, 140));
        pnlBtns.add(btnConsultar); pnlBtns.add(btnLimpiar);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2; g.weightx = 1.0;
        g.insets = new Insets(10, 10, 10, 10);
        pnlBusqueda.add(pnlBtns, g);
        pnlIzq.add(pnlBusqueda, BorderLayout.NORTH);

        pnlInfo = new JPanel(new GridBagLayout());
        pnlInfo.setBackground(Color.WHITE);
        pnlInfo.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 180, 230)),
            "Información del Libro", 0, 0, new Font("Segoe UI", Font.BOLD, 11), new Color(80, 40, 150)));

        GridBagConstraints gi = new GridBagConstraints();
        gi.fill = GridBagConstraints.HORIZONTAL; gi.insets = new Insets(5, 10, 5, 10);
        String[] lbsInfo = {"Título:","Autor:","Categoría:","Ubicación:","Estante:","Fila:","Estado:"};
        JLabel[] vals = {
            lblNombreLibro    = new JLabel("-"),
            lblAutorLibro     = new JLabel("-"),
            lblCategoriaLibro = new JLabel("-"),
            lblUbicacion      = new JLabel("-"),
            lblEstante        = new JLabel("-"),
            lblFila           = new JLabel("-"),
            lblEstado         = new JLabel("-")
        };
        for (int i = 0; i < lbsInfo.length; i++) {
            JLabel lbl = new JLabel(lbsInfo[i]);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11)); lbl.setForeground(new Color(80, 80, 110));
            gi.gridx = 0; gi.gridy = i; gi.weightx = 0.35; pnlInfo.add(lbl, gi);
            vals[i].setFont(new Font("Segoe UI", Font.PLAIN, 11)); vals[i].setForeground(new Color(40, 40, 80));
            gi.gridx = 1; gi.gridy = i; gi.weightx = 0.65; pnlInfo.add(vals[i], gi);
        }
        pnlIzq.add(pnlInfo, BorderLayout.CENTER);

        pnlLeyenda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pnlLeyenda.setBackground(new Color(240, 244, 250));
        pnlLeyenda.add(itemLeyenda(new Color(180, 210, 180), "Estante libre"));
        pnlLeyenda.add(itemLeyenda(new Color(255, 220, 50),  "Ubicación"));
        pnlIzq.add(pnlLeyenda, BorderLayout.SOUTH);

        pnlMapa = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dibujarMapa((Graphics2D) g);
            }
        };
        pnlMapa.setBackground(new Color(248, 246, 240));
        pnlMapa.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 180, 230)),
            "Mapa de la Biblioteca", 0, 0, new Font("Segoe UI", Font.BOLD, 11), new Color(80, 40, 150)));
        split.setRightComponent(pnlMapa);

        pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setBackground(new Color(220, 210, 240));
        pnlFooter.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        JLabel lblFoot = new JLabel("SBI © Universidad Cooperativa de Colombia | RF28 - Ubicación");
        lblFoot.setFont(new Font("Segoe UI", Font.PLAIN, 10)); lblFoot.setForeground(new Color(90, 70, 130));
        btnCerrar = crearBoton("volver", new Color(180, 50, 50));
        btnCerrar.setPreferredSize(new Dimension(100, 28));
        pnlFooter.add(lblFoot, BorderLayout.WEST); pnlFooter.add(btnCerrar, BorderLayout.EAST);
        pnlMain.add(pnlFooter, BorderLayout.SOUTH);

        btnConsultar.addActionListener(e -> consultarUbicacion());
        btnLimpiar.addActionListener(e   -> limpiarConsulta());
        btnCerrar.addActionListener(e    -> dispose());
        txtCodigo.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_ENTER) consultarUbicacion(); }
        });
    }

    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto); btn.setBackground(color); btn.setForeground(Color.black);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11)); btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return btn;
    }

    private JPanel itemLeyenda(Color color, String texto) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setBackground(new Color(240, 244, 250));
        JPanel cuad = new JPanel(); cuad.setBackground(color);
        cuad.setPreferredSize(new Dimension(14, 14));
        cuad.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        JLabel lbl = new JLabel(texto); lbl.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        p.add(cuad); p.add(lbl);
        return p;
    }

    private void consultarUbicacion() {
        String cod = txtCodigo.getText().trim().toUpperCase();
        String tit = txtTitulo.getText().trim().toLowerCase();

        // Buscar en los libros del GestorDatos
        GestorDatos.Libro encontrado = null;
        for (GestorDatos.Libro l : datos.getLibros()) {
            if ((!cod.isEmpty() && l.codigo.equalsIgnoreCase(cod)) ||
                (!tit.isEmpty() && l.titulo.toLowerCase().contains(tit))) {
                encontrado = l; break;
            }
        }

        if (encontrado == null) {
            JOptionPane.showMessageDialog(this, "No se encontró ningún libro con ese código o título.", "Sin resultados", JOptionPane.WARNING_MESSAGE);
            return;
        }

        lblNombreLibro.setText(encontrado.titulo);
        lblAutorLibro.setText(encontrado.autor);
        lblCategoriaLibro.setText(encontrado.categoria);
        lblUbicacion.setText(encontrado.ubicacion);

        // Extraer estante de la ubicación (ej: "Estante A-1" → "A")
        String ub = encontrado.ubicacion;
        String estante = "A"; // default
        String fila    = "1";
        if (ub.contains("Estante ") && ub.length() > 8) {
            String resto = ub.replace("Estante ", "").trim();
            if (resto.contains("-")) {
                estante = resto.split("-")[0].trim();
                fila    = resto.split("-")[1].trim();
            }
        }
        lblEstante.setText("Estante " + estante);
        lblFila.setText("Fila " + fila);
        boolean disp = encontrado.estado.equals("Disponible");
        lblEstado.setText(disp ? "✅ Disponible" : "🔴 Prestado");
        lblEstado.setForeground(disp ? new Color(20, 130, 60) : new Color(180, 40, 40));
        estanteResaltado = estante;
        pnlMapa.repaint();
    }

    private void limpiarConsulta() {
        txtCodigo.setText(""); txtTitulo.setText(""); estanteResaltado = "";
        lblNombreLibro.setText("-"); lblAutorLibro.setText("-"); lblCategoriaLibro.setText("-");
        lblUbicacion.setText("-"); lblEstante.setText("-"); lblFila.setText("-");
        lblEstado.setText("-"); lblEstado.setForeground(new Color(40, 40, 80));
        pnlMapa.repaint();
    }

    private void dibujarMapa(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int W = pnlMapa.getWidth(), H = pnlMapa.getHeight();
        g2.setColor(new Color(235, 230, 220)); g2.fillRect(10, 20, W - 20, H - 30);
        g2.setColor(new Color(120, 180, 120)); g2.fillRect(W / 2 - 35, H - 24, 70, 16);
        g2.setColor(new Color(40, 40, 40)); g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        int tw = g2.getFontMetrics().stringWidth("ENTRADA");
        g2.drawString("ENTRADA", W / 2 - tw / 2, H - 12);
        double escX = (W - 40) / 450.0, escY = (H - 70) / 340.0;
        Object[][] estantes = {
            {"A",  20,  20, 78, 200, "Ficción / Literatura"},
            {"B", 120,  20, 78, 200, "Ciencias"},
            {"C", 220,  20, 78, 200, "Tecnología"},
            {"D", 320,  20, 78, 200, "Historia / Arte"},
            {"E", 320, 236, 78,  80, "Reserva"}
        };
        for (Object[] est : estantes) {
            String nombre = est[0].toString();
            int ex = (int)(20 + (int)est[1] * escX), ey = (int)(30 + (int)est[2] * escY);
            int ew = (int)((int)est[3] * escX),       eh = (int)((int)est[4] * escY);
            boolean res = nombre.equals(estanteResaltado);
            g2.setColor(new Color(0,0,0,38)); g2.fillRoundRect(ex+3, ey+3, ew, eh, 10, 10);
            g2.setColor(res ? new Color(255, 220, 50) : new Color(180, 210, 180));
            g2.fillRoundRect(ex, ey, ew, eh, 10, 10);
            g2.setColor(res ? new Color(180, 130, 0) : new Color(100, 140, 100));
            g2.setStroke(new BasicStroke(res ? 3f : 1.5f));
            g2.drawRoundRect(ex, ey, ew, eh, 10, 10);
            g2.setStroke(new BasicStroke(1f));
            g2.setColor(new Color(0,0,0,25));
            for (int dv = 1; dv < 4; dv++) { int dy = ey + (eh / 4) * dv; g2.drawLine(ex+5, dy, ex+ew-5, dy); }
            g2.setFont(new Font("Segoe UI", Font.BOLD, Math.max(10, (int)(13 * escX))));
            g2.setColor(res ? new Color(100,60,0) : new Color(40,80,40));
            g2.drawString("Est. " + nombre, ex + 5, ey + 19);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(7, (int)(8 * escX))));
            g2.setColor(new Color(60,80,60));
            String[] ps = est[5].toString().split(" / ");
            for (int pi = 0; pi < ps.length; pi++) g2.drawString(ps[pi], ex+4, ey+eh-12+pi*11);
            if (res) {
                int px = ex + ew/2 - 7, py = ey + eh/2 - 7;
                g2.setColor(new Color(220, 50, 50)); g2.fillOval(px, py, 14, 14);
                g2.setColor(Color.WHITE); g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
                g2.drawString("◉", px+3, py+11);
            }
        }
        int mx = (int)(20 + 60 * escX), my = (int)(50 + 216 * escY);
        int mw = (int)(108 * escX),     mh = (int)(50 * escY);
        g2.setColor(new Color(160, 120, 80)); g2.fillRoundRect(mx, my, mw, mh, 8, 8);
        g2.setColor(new Color(100, 70, 40)); g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(mx, my, mw, mh, 8, 8);
        g2.setColor(new Color(250, 240, 220));
        g2.setFont(new Font("Segoe UI", Font.BOLD, Math.max(8, (int)(9 * escX))));
        g2.drawString("Mesa", mx + mw/2 - 16, my + mh/2 - 4);
        g2.drawString("Bibliotecario", mx + 4, my + mh/2 + 10);
    }
}