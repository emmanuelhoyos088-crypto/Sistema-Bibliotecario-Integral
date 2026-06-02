package bibliotecadm;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class ReportesFrame extends JFrame {

    private JPanel            pnlHeader, pnlTarjetas, pnlGrafico, pnlTabla, pnlFooter;
    private JButton           btnPrestados, btnDisponibles, btnVencer, btnExportar, btnCerrar;
    private JLabel            lblTitReporte;
    private JTable            tablaReporte;
    private DefaultTableModel modeloTabla;
    private JScrollPane       scrollTabla;
    private final GestorDatos datos = GestorDatos.getInstance();

    public ReportesFrame() {
        initComponents();
        cargarReportePrestados();
    }

    private void initComponents() {
        setTitle("SBI - Reportes y Estadísticas");
        setSize(860, 640);
        setMinimumSize(new Dimension(680, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);

        JPanel pnlMain = new JPanel(new BorderLayout());
        pnlMain.setBackground(new Color(240, 244, 250));
        setContentPane(pnlMain);

        pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(40, 110, 60));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        JPanel pnlHT = new JPanel(); pnlHT.setOpaque(false);
        pnlHT.setLayout(new BoxLayout(pnlHT, BoxLayout.Y_AXIS));
        JLabel lblTit = new JLabel("📊  Reportes y Estadísticas del Sistema");
        lblTit.setFont(new Font("Segoe UI", Font.BOLD, 17)); lblTit.setForeground(Color.WHITE);
        JLabel lblSub = new JLabel("Visualiza el estado actual de la biblioteca");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11)); lblSub.setForeground(new Color(180, 230, 190));
        pnlHT.add(lblTit); pnlHT.add(Box.createVerticalStrut(3)); pnlHT.add(lblSub);
        JLabel lblRF = new JLabel("RF19");
        lblRF.setFont(new Font("Segoe UI", Font.BOLD, 10)); lblRF.setForeground(new Color(150, 230, 170));
        lblRF.setHorizontalAlignment(SwingConstants.RIGHT);
        pnlHeader.add(pnlHT, BorderLayout.WEST); pnlHeader.add(lblRF, BorderLayout.EAST);

        pnlTarjetas = new JPanel(new GridLayout(1, 4, 10, 0));
        pnlTarjetas.setBackground(new Color(240, 244, 250));
        pnlTarjetas.setBorder(BorderFactory.createEmptyBorder(12, 14, 6, 14));
        pnlTarjetas.setPreferredSize(new Dimension(0, 100));
        actualizarTarjetas();

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        pnlBotones.setBackground(new Color(240, 244, 250));
        pnlBotones.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        btnPrestados   = crearBotonFiltro("🔄 Libros Prestados",   new Color(180, 120, 20));
        btnDisponibles = crearBotonFiltro("✅ Libros Disponibles", new Color(40, 140, 80));
        btnVencer      = crearBotonFiltro("⚠ Préstamos Activos",  new Color(180, 50, 50));
        btnExportar    = crearBotonFiltro("💾 Exportar Reporte",   new Color(60, 100, 180));
        pnlBotones.add(btnPrestados); pnlBotones.add(btnDisponibles);
        pnlBotones.add(btnVencer); pnlBotones.add(btnExportar);

        JPanel pnlNorte = new JPanel(new BorderLayout());
        pnlNorte.add(pnlHeader, BorderLayout.NORTH);
        pnlNorte.add(pnlTarjetas, BorderLayout.CENTER);
        pnlNorte.add(pnlBotones, BorderLayout.SOUTH);
        pnlMain.add(pnlNorte, BorderLayout.NORTH);

        JPanel pnlCentro = new JPanel(new BorderLayout());
        pnlCentro.setBackground(new Color(240, 244, 250));
        pnlMain.add(pnlCentro, BorderLayout.CENTER);

        lblTitReporte = new JLabel("📋  Reporte: Libros Prestados");
        lblTitReporte.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitReporte.setForeground(new Color(40, 60, 120));
        lblTitReporte.setBorder(BorderFactory.createEmptyBorder(6, 16, 4, 0));
        pnlCentro.add(lblTitReporte, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerSize(5); split.setDividerLocation(0.72);
        split.setResizeWeight(0.72);
        split.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        pnlCentro.add(split, BorderLayout.CENTER);

        modeloTabla = new DefaultTableModel(new String[]{}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaReporte = new JTable(modeloTabla);
        tablaReporte.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaReporte.setRowHeight(26); tablaReporte.setShowGrid(false);
        tablaReporte.setIntercellSpacing(new Dimension(0, 0));
        tablaReporte.setSelectionBackground(new Color(195, 225, 200));

        JTableHeader enc = tablaReporte.getTableHeader();
        enc.setBackground(new Color(40, 110, 60)); enc.setForeground(Color.black);
        enc.setFont(new Font("Segoe UI", Font.BOLD, 12));
        enc.setPreferredSize(new Dimension(0, 30)); enc.setReorderingAllowed(false);

        tablaReporte.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) setBackground(row % 2 == 0 ? Color.WHITE : new Color(240, 248, 242));
                return this;
            }
        });

        scrollTabla = new JScrollPane(tablaReporte);
        scrollTabla.setBorder(BorderFactory.createLineBorder(new Color(200, 215, 235)));
        split.setLeftComponent(scrollTabla);

        pnlGrafico = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dibujarGrafico((Graphics2D) g);
            }
        };
        pnlGrafico.setBackground(Color.WHITE);
        pnlGrafico.setBorder(BorderFactory.createLineBorder(new Color(200, 215, 235)));
        split.setRightComponent(pnlGrafico);

        pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setBackground(new Color(210, 230, 215));
        pnlFooter.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        JLabel lblFoot = new JLabel("SBI © Universidad Cooperativa de Colombia | RF19 - Reportes");
        lblFoot.setFont(new Font("Segoe UI", Font.PLAIN, 10)); lblFoot.setForeground(new Color(80, 110, 90));
        btnCerrar = new JButton("volver");
        btnCerrar.setBackground(new Color(180, 50, 50)); btnCerrar.setForeground(Color.BLACK);
        btnCerrar.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnCerrar.setPreferredSize(new Dimension(100, 28));
        btnCerrar.setFocusPainted(false); btnCerrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCerrar.setBorder(BorderFactory.createEmptyBorder());
        pnlFooter.add(lblFoot, BorderLayout.WEST); pnlFooter.add(btnCerrar, BorderLayout.EAST);
        pnlMain.add(pnlFooter, BorderLayout.SOUTH);

        btnPrestados.addActionListener(e   -> cargarReportePrestados());
        btnDisponibles.addActionListener(e -> cargarReporteDisponibles());
        btnVencer.addActionListener(e      -> cargarReporteActivos());
        btnExportar.addActionListener(e    -> JOptionPane.showMessageDialog(this,
            "Reporte exportado correctamente.\nArchivo: reporte_SBI.csv","Exportar",JOptionPane.INFORMATION_MESSAGE));
        btnCerrar.addActionListener(e -> dispose());
    }

    private void actualizarTarjetas() {
        pnlTarjetas.removeAll();
        pnlTarjetas.add(crearTarjeta("📚 Total Libros",  String.valueOf(datos.getTotalLibros()),      new Color(60, 100, 180)));
        pnlTarjetas.add(crearTarjeta("✅ Disponibles",   String.valueOf(datos.getTotalDisponibles()),  new Color(40, 140, 80)));
        pnlTarjetas.add(crearTarjeta("🔄 Prestados",     String.valueOf(datos.getTotalPrestados()),    new Color(180, 120, 20)));
        pnlTarjetas.add(crearTarjeta("⚠ Activos",       String.valueOf(datos.getTotalPorVencer()),    new Color(180, 50, 50)));
        pnlTarjetas.revalidate(); pnlTarjetas.repaint();
    }

    private JPanel crearTarjeta(String titulo, String valor, Color color) {
        JPanel card = new JPanel(new GridBagLayout()); card.setBackground(color);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0; g.insets = new Insets(0,0,2,0);
        JLabel v = new JLabel(valor); v.setFont(new Font("Segoe UI", Font.BOLD, 28)); v.setForeground(Color.WHITE);
        card.add(v, g); g.gridy = 1;
        JLabel t = new JLabel(titulo); t.setFont(new Font("Segoe UI", Font.PLAIN, 10)); t.setForeground(new Color(220, 235, 255));
        card.add(t, g);
        return card;
    }

    private JButton crearBotonFiltro(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setBackground(color); btn.setForeground(Color.BLACK);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11)); btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        return btn;
    }

    private void cargarReportePrestados() {
        actualizarTarjetas();
        lblTitReporte.setText("📋  Reporte: Libros Prestados Actualmente");
        modeloTabla.setColumnCount(0); modeloTabla.setRowCount(0);
        for (String c : new String[]{"Código","Título","Usuario","F. Préstamo","F. Devolución"}) modeloTabla.addColumn(c);
        for (GestorDatos.Prestamo p : datos.getPrestamosActivos())
            modeloTabla.addRow(new Object[]{p.codigoLibro, p.titulo, p.usuario, p.fechaPrestamo, p.fechaDevolucion});
        pnlGrafico.repaint();
    }

    private void cargarReporteDisponibles() {
        actualizarTarjetas();
        lblTitReporte.setText("📋  Reporte: Libros Disponibles en Inventario");
        modeloTabla.setColumnCount(0); modeloTabla.setRowCount(0);
        for (String c : new String[]{"Código","Título","Categoría","Ubicación","Ej. Libres"}) modeloTabla.addColumn(c);
        for (GestorDatos.Libro l : datos.getLibrosDisponibles())
            modeloTabla.addRow(new Object[]{l.codigo, l.titulo, l.categoria, l.ubicacion, l.ejemplares});
        pnlGrafico.repaint();
    }

    private void cargarReporteActivos() {
        actualizarTarjetas();
        lblTitReporte.setText("📋  Reporte: Todos los Préstamos Activos");
        modeloTabla.setColumnCount(0); modeloTabla.setRowCount(0);
        for (String c : new String[]{"ID","Código","Título","Usuario","F. Vencimiento"}) modeloTabla.addColumn(c);
        for (GestorDatos.Prestamo p : datos.getPrestamosActivos())
            modeloTabla.addRow(new Object[]{p.id, p.codigoLibro, p.titulo, p.usuario, p.fechaDevolucion});
        pnlGrafico.repaint();
    }

    private void dibujarGrafico(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int W = pnlGrafico.getWidth(), H = pnlGrafico.getHeight();
        int base = H - 40, maxVal = Math.max(datos.getTotalLibros(), 1);
        int margen = 20;
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2.setColor(new Color(40, 60, 80));
        String titulo = "Estado del Inventario";
        int tw = g2.getFontMetrics().stringWidth(titulo);
        g2.drawString(titulo, (W - tw) / 2, 20);
        int[]    valores = {datos.getTotalDisponibles(), datos.getTotalPrestados(), datos.getTotalPorVencer()};
        String[] etiq    = {"Disp.", "Prest.", "Activos"};
        Color[]  colores = {new Color(40,140,80), new Color(180,120,20), new Color(180,50,50)};
        int zona = W - margen * 2, anchoB = (int)(zona / 5.5);
        int espacio = (zona - anchoB * 3) / 4, inicioX = margen + espacio;
        for (int i = 0; i < 3; i++) {
            int altBarra = (int)((double) valores[i] / maxVal * (base - 35));
            int x = inicioX + i * (anchoB + espacio), y = base - altBarra;
            g2.setColor(new Color(0,0,0,30)); g2.fillRoundRect(x+3, y+3, anchoB, altBarra, 8, 8);
            g2.setColor(colores[i]); g2.fillRoundRect(x, y, anchoB, altBarra, 8, 8);
            g2.setColor(new Color(40,40,60)); g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            String sv = String.valueOf(valores[i]);
            int sw = g2.getFontMetrics().stringWidth(sv);
            g2.drawString(sv, x + (anchoB - sw) / 2, y - 6);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10)); g2.setColor(new Color(80,80,100));
            int ew = g2.getFontMetrics().stringWidth(etiq[i]);
            g2.drawString(etiq[i], x + (anchoB - ew) / 2, base + 16);
        }
        g2.setColor(new Color(180,190,210)); g2.setStroke(new BasicStroke(1.5f));
        g2.drawLine(margen, base, W - margen, base);
    }
}