package bibliotecadm;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class BuscadorLibrosFrame extends JFrame {

    private JTextField        txtBusqueda;
    private JRadioButton      rbTitulo, rbAutor, rbCodigo;
    private ButtonGroup       grupoCriterios;
    private JButton           btnBuscar, btnLimpiar, btnCerrar;
    private JTable            tablaResultados;
    private DefaultTableModel modeloTabla;
    private JLabel            lblResultados, lblTotalEncontrados;
    private JComboBox<String> cbCategoria;
    private JCheckBox         chkSoloDisponibles;
    private final GestorDatos datos = GestorDatos.getInstance();

    public BuscadorLibrosFrame() {
        initComponents();
        cargarTodos();
    }

    private void initComponents() {
        setTitle("SBI - Buscador de Libros");
        setSize(820, 580);
        setMinimumSize(new Dimension(640, 460));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);

        JPanel pnlMain = new JPanel(new BorderLayout());
        pnlMain.setBackground(new Color(240, 244, 250));
        setContentPane(pnlMain);

        // Header
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(20, 90, 170));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        JPanel pnlHT = new JPanel(); pnlHT.setOpaque(false);
        pnlHT.setLayout(new BoxLayout(pnlHT, BoxLayout.Y_AXIS));
        JLabel lblTit = new JLabel("🔍  Buscador Avanzado de Libros");
        lblTit.setFont(new Font("Segoe UI", Font.BOLD, 17)); lblTit.setForeground(Color.WHITE);
        JLabel lblSub = new JLabel("Busca por título, autor o código único");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11)); lblSub.setForeground(new Color(180, 210, 255));
        pnlHT.add(lblTit); pnlHT.add(Box.createVerticalStrut(3)); pnlHT.add(lblSub);
        JLabel lblRF = new JLabel("RF20");
        lblRF.setFont(new Font("Segoe UI", Font.BOLD, 10)); lblRF.setForeground(new Color(150, 200, 255));
        lblRF.setHorizontalAlignment(SwingConstants.RIGHT);
        pnlHeader.add(pnlHT, BorderLayout.WEST); pnlHeader.add(lblRF, BorderLayout.EAST);

        // Búsqueda
        JPanel pnlBusqueda = new JPanel(new BorderLayout(6, 0));
        pnlBusqueda.setBackground(Color.WHITE);
        pnlBusqueda.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 225, 240)),
            BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        JLabel lblTerm = new JLabel("Término:"); lblTerm.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txtBusqueda = new JTextField(); txtBusqueda.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtBusqueda.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 200, 230)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        pnlBtns.setOpaque(false);
        btnBuscar  = crearBoton("Buscar",  new Color(20, 90, 170));
        btnLimpiar = crearBoton("Limpiar", new Color(120, 120, 130));
        btnCerrar  = crearBoton("Cerrar",  new Color(180, 50, 50));
        pnlBtns.add(btnBuscar); pnlBtns.add(btnLimpiar); pnlBtns.add(btnCerrar);
        pnlBusqueda.add(lblTerm, BorderLayout.WEST);
        pnlBusqueda.add(txtBusqueda, BorderLayout.CENTER);
        pnlBusqueda.add(pnlBtns, BorderLayout.EAST);

        // Criterios
        JPanel pnlCrit = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        pnlCrit.setBackground(new Color(230, 238, 250));
        pnlCrit.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 215, 235)));
        grupoCriterios = new ButtonGroup();
        rbTitulo = rb("Título", true); rbAutor = rb("Autor", false); rbCodigo = rb("Código", false);
        grupoCriterios.add(rbTitulo); grupoCriterios.add(rbAutor); grupoCriterios.add(rbCodigo);
        JLabel lblCrit = new JLabel("Buscar por:"); lblCrit.setFont(new Font("Segoe UI", Font.BOLD, 11)); lblCrit.setForeground(new Color(50, 70, 120));
        cbCategoria = new JComboBox<>(prepararCategorias());
        cbCategoria.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        chkSoloDisponibles = new JCheckBox("Solo disponibles");
        chkSoloDisponibles.setFont(new Font("Segoe UI", Font.PLAIN, 11)); chkSoloDisponibles.setOpaque(false);
        JLabel lblCat = new JLabel("Categoría:"); lblCat.setFont(new Font("Segoe UI", Font.BOLD, 11)); lblCat.setForeground(new Color(50, 70, 120));
        pnlCrit.add(lblCrit); pnlCrit.add(rbTitulo); pnlCrit.add(rbAutor); pnlCrit.add(rbCodigo);
        pnlCrit.add(new JSeparator(JSeparator.VERTICAL));
        pnlCrit.add(lblCat); pnlCrit.add(cbCategoria); pnlCrit.add(chkSoloDisponibles);

        // Etiquetas resultado
        JPanel pnlEtiq = new JPanel(new BorderLayout());
        pnlEtiq.setBackground(new Color(240, 244, 250));
        pnlEtiq.setBorder(BorderFactory.createEmptyBorder(6, 16, 4, 16));
        lblResultados = new JLabel("Resultados de búsqueda:");
        lblResultados.setFont(new Font("Segoe UI", Font.BOLD, 12)); lblResultados.setForeground(new Color(40, 60, 110));
        lblTotalEncontrados = new JLabel("Total: 0 libros");
        lblTotalEncontrados.setFont(new Font("Segoe UI", Font.PLAIN, 11)); lblTotalEncontrados.setForeground(new Color(100, 100, 120));
        lblTotalEncontrados.setHorizontalAlignment(SwingConstants.RIGHT);
        pnlEtiq.add(lblResultados, BorderLayout.WEST); pnlEtiq.add(lblTotalEncontrados, BorderLayout.EAST);

        JPanel pnlNorte = new JPanel(new BorderLayout());
        pnlNorte.add(pnlHeader, BorderLayout.NORTH);
        pnlNorte.add(pnlBusqueda, BorderLayout.CENTER);
        JPanel pnlSub = new JPanel(new BorderLayout());
        pnlSub.add(pnlCrit, BorderLayout.NORTH); pnlSub.add(pnlEtiq, BorderLayout.SOUTH);
        pnlNorte.add(pnlSub, BorderLayout.SOUTH);
        pnlMain.add(pnlNorte, BorderLayout.NORTH);

        // Tabla
        modeloTabla = new DefaultTableModel(
            new String[]{"Código","Título","Autor","Categoría","Ubicación","Ejemplares","Estado"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaResultados = new JTable(modeloTabla);
        tablaResultados.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablaResultados.setRowHeight(26); tablaResultados.setShowGrid(false);
        tablaResultados.setIntercellSpacing(new Dimension(0, 0));
        tablaResultados.setSelectionBackground(new Color(195, 220, 255));

        JTableHeader enc = tablaResultados.getTableHeader();
        enc.setBackground(new Color(20, 90, 170)); enc.setForeground(Color.black);
        enc.setFont(new Font("Segoe UI", Font.BOLD, 12));
        enc.setPreferredSize(new Dimension(0, 30)); enc.setReorderingAllowed(false);

        tablaResultados.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(240, 245, 255));
                    if (col == 6 && v != null) {
                        setForeground(v.toString().equals("Disponible") ? new Color(20,140,60) : new Color(190,50,50));
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else { setForeground(Color.BLACK); }
                }
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(tablaResultados);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200, 215, 235)));
        pnlMain.add(scroll, BorderLayout.CENTER);

        btnBuscar.addActionListener(e  -> ejecutarBusqueda());
        btnLimpiar.addActionListener(e -> limpiarBusqueda());
        btnCerrar.addActionListener(e  -> dispose());
        txtBusqueda.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_ENTER) ejecutarBusqueda(); }
        });
    }

    private String[] prepararCategorias() {
        java.util.List<String> cats = new java.util.ArrayList<>();
        cats.add("Todas");
        cats.addAll(datos.getCategorias());
        return cats.toArray(new String[0]);
    }

    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setBackground(color); btn.setForeground(Color.black);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(100, 32));
        btn.setFocusPainted(false); btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder());
        return btn;
    }

    private JRadioButton rb(String texto, boolean sel) {
        JRadioButton r = new JRadioButton(texto, sel);
        r.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        r.setBackground(new Color(230, 238, 250));
        return r;
    }

    private void ejecutarBusqueda() {
        String termino = txtBusqueda.getText().trim().toLowerCase();
        String catFiltro = (String) cbCategoria.getSelectedItem();
        boolean soloDisp = chkSoloDisponibles.isSelected();
        modeloTabla.setRowCount(0);
        int encontrados = 0;
        for (GestorDatos.Libro l : datos.getLibros()) {
            String val = rbTitulo.isSelected() ? l.titulo.toLowerCase()
                       : rbAutor.isSelected()  ? l.autor.toLowerCase()
                       : l.codigo.toLowerCase();
            boolean matchTerm = termino.isEmpty() || val.contains(termino);
            boolean matchCat  = catFiltro == null || catFiltro.equals("Todas") || l.categoria.equals(catFiltro);
            boolean matchDisp = !soloDisp || l.estado.equals("Disponible");
            if (matchTerm && matchCat && matchDisp) {
                modeloTabla.addRow(l.toFila()); encontrados++;
            }
        }
        lblTotalEncontrados.setText("Total: " + encontrados + " libro(s)");
        lblResultados.setText(encontrados > 0 ? "Resultados de búsqueda:" : "Sin resultados para: \"" + termino + "\"");
    }

    private void limpiarBusqueda() {
        txtBusqueda.setText(""); rbTitulo.setSelected(true);
        cbCategoria.setSelectedIndex(0); chkSoloDisponibles.setSelected(false);
        lblResultados.setText("Resultados de búsqueda:");
        cargarTodos(); txtBusqueda.requestFocus();
    }

    private void cargarTodos() {
        modeloTabla.setRowCount(0);
        for (GestorDatos.Libro l : datos.getLibros()) modeloTabla.addRow(l.toFila());
        lblTotalEncontrados.setText("Total: " + datos.getTotalLibros() + " libro(s)");
    }
}