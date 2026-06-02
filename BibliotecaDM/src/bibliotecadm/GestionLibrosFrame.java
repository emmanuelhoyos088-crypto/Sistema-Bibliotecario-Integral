package bibliotecadm;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class GestionLibrosFrame extends JFrame {

    // ── Componentes ───────────────────────────────────────────────────────────
    private JTextField        txtCodigo, txtTitulo, txtAutor, txtEjemplares, txtBuscar;
    private JComboBox<String> cbCategoria, cbUbicacion;
    private JButton           btnAgregar, btnGuardar, btnModificar, btnConfirmarMod,
                              btnEliminar, btnLimpiar, btnBuscar, btnVolver;
    private JTable            tablaLibros;
    private DefaultTableModel modeloTabla;
    private JPanel            pnlHeader, pnlIzq, pnlDer, pnlForm, pnlBotones, pnlBusqueda;
    private JScrollPane       scrollTabla;

    private final GestorDatos        datos;
    private final MenuPrincipalFrame menu;

    // Modo de edición:  "NINGUNO" | "AGREGAR" | "MODIFICAR"
    private String modo = "NINGUNO";

    public GestionLibrosFrame(MenuPrincipalFrame menu) {
        this.menu  = menu;
        this.datos = GestorDatos.getInstance();
        initComponents();
        setEstadoCampos(false);   // todo bloqueado al abrir
        refrescarTabla();
    }

    // =========================================================================
    // CONSTRUCCIÓN DE LA INTERFAZ
    // =========================================================================
    private void initComponents() {
        setTitle("SBI - Gestión de Libros");
        setSize(920, 640);
        setMinimumSize(new Dimension(720, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);

        JPanel pnlMain = new JPanel(new BorderLayout());
        pnlMain.setBackground(MenuPrincipalFrame.C_FONDO);
        setContentPane(pnlMain);

        // ── HEADER ────────────────────────────────────────────────────────────
        pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(MenuPrincipalFrame.C_HEADER);
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        JLabel lblH = new JLabel("📖  Gestión de Libros");
        lblH.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblH.setForeground(Color.WHITE);
        JLabel lblRF = new JLabel("RF01 · RF02 · RF03 · RF04 · RF05 · RF18");
        lblRF.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblRF.setForeground(new Color(180, 210, 255));
        lblRF.setHorizontalAlignment(SwingConstants.RIGHT);
        pnlHeader.add(lblH,  BorderLayout.WEST);
        pnlHeader.add(lblRF, BorderLayout.EAST);
        pnlMain.add(pnlHeader, BorderLayout.NORTH);

        // ── SPLIT ─────────────────────────────────────────────────────────────
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerSize(5);
        split.setDividerLocation(370);
        split.setResizeWeight(0.40);
        split.setBorder(BorderFactory.createEmptyBorder());
        pnlMain.add(split, BorderLayout.CENTER);

        // ── IZQ: Formulario ───────────────────────────────────────────────────
        pnlIzq = new JPanel(new BorderLayout());
        pnlIzq.setBackground(MenuPrincipalFrame.C_FONDO);
        pnlIzq.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 6));
        split.setLeftComponent(pnlIzq);

        pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBackground(Color.WHITE);
        pnlForm.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(MenuPrincipalFrame.C_CAMPO_BORDE),
            "Datos del Libro", 0, 0,
            new Font("Segoe UI", Font.BOLD, 11), MenuPrincipalFrame.C_HEADER));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 10, 6, 10);
        g.fill   = GridBagConstraints.HORIZONTAL;

        // Código
        g.gridx = 0; g.gridy = 0; g.weightx = 0.30; pnlForm.add(lbl("Código:"), g);
        txtCodigo = campo();
        g.gridx = 1; g.weightx = 0.70; pnlForm.add(txtCodigo, g);

        // Título
        g.gridx = 0; g.gridy = 1; g.weightx = 0.30; pnlForm.add(lbl("Título:"), g);
        txtTitulo = campo();
        g.gridx = 1; g.weightx = 0.70; pnlForm.add(txtTitulo, g);

        // Autor
        g.gridx = 0; g.gridy = 2; g.weightx = 0.30; pnlForm.add(lbl("Autor:"), g);
        txtAutor = campo();
        g.gridx = 1; g.weightx = 0.70; pnlForm.add(txtAutor, g);

        // Ejemplares
        g.gridx = 0; g.gridy = 3; g.weightx = 0.30; pnlForm.add(lbl("Ejemplares:"), g);
        txtEjemplares = campo();
        g.gridx = 1; g.weightx = 0.70; pnlForm.add(txtEjemplares, g);

        // Categoría
        g.gridx = 0; g.gridy = 4; g.weightx = 0.30; pnlForm.add(lbl("Categoría:"), g);
        cbCategoria = new JComboBox<>(datos.getCategoriasArray());
        estilizarCombo(cbCategoria);
        g.gridx = 1; g.weightx = 0.70; pnlForm.add(cbCategoria, g);

        // Ubicación — JComboBox con estanterías
        g.gridx = 0; g.gridy = 5; g.weightx = 0.30; pnlForm.add(lbl("Ubicación:"), g);
        cbUbicacion = new JComboBox<>(datos.getEstanteriasArray());
        estilizarCombo(cbUbicacion);
        g.gridx = 1; g.weightx = 0.70; pnlForm.add(cbUbicacion, g);

        pnlIzq.add(pnlForm, BorderLayout.CENTER);

        // ── Botones CRUD ──────────────────────────────────────────────────────
        // Distribución 3×2: Agregar | Guardar
        //                   Modificar | Confirmar
        //                   Eliminar | Limpiar
        //                   Volver   |
        pnlBotones = new JPanel(new GridLayout(4, 2, 8, 8));
        pnlBotones.setBackground(MenuPrincipalFrame.C_FONDO);
        pnlBotones.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        btnAgregar     = crearBoton("➕ Agregar Libro",  new Color(20,  110, 70));
        btnGuardar     = crearBoton("💾 Guardar",        MenuPrincipalFrame.C_VERDE);
        btnModificar   = crearBoton("✏  Modificar",      MenuPrincipalFrame.C_NARANJA);
        btnConfirmarMod= crearBoton("✅ Confirmar Mod.", new Color(160, 100, 10));
        btnEliminar    = crearBoton("🗑 Eliminar",        MenuPrincipalFrame.C_ROJO);
        btnLimpiar     = crearBoton("🔄 Limpiar",         MenuPrincipalFrame.C_GRIS);
        btnVolver      = crearBoton("🏠 Volver",          MenuPrincipalFrame.C_HEADER);

        pnlBotones.add(btnAgregar);      pnlBotones.add(btnGuardar);
        pnlBotones.add(btnModificar);    pnlBotones.add(btnConfirmarMod);
        pnlBotones.add(btnEliminar);     pnlBotones.add(btnLimpiar);
        pnlBotones.add(btnVolver);       pnlBotones.add(new JLabel("")); // celda vacía

        pnlIzq.add(pnlBotones, BorderLayout.SOUTH);

        // ── DER: Búsqueda + Tabla ─────────────────────────────────────────────
        pnlDer = new JPanel(new BorderLayout(0, 8));
        pnlDer.setBackground(MenuPrincipalFrame.C_FONDO);
        pnlDer.setBorder(BorderFactory.createEmptyBorder(10, 6, 10, 10));
        split.setRightComponent(pnlDer);

        pnlBusqueda = new JPanel(new BorderLayout(6, 0));
        pnlBusqueda.setBackground(MenuPrincipalFrame.C_FONDO);
        txtBuscar = new JTextField();
        txtBuscar.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        txtBuscar.setBackground(MenuPrincipalFrame.C_CAMPO);
        txtBuscar.setForeground(MenuPrincipalFrame.C_TEXTO);
        txtBuscar.setBorder(BorderFactory.createLineBorder(MenuPrincipalFrame.C_CAMPO_BORDE));
        btnBuscar = crearBoton("🔍 Buscar", MenuPrincipalFrame.C_HEADER);
        btnBuscar.setPreferredSize(new Dimension(100, 30));
        pnlBusqueda.add(lbl("Buscar:"),   BorderLayout.WEST);
        pnlBusqueda.add(txtBuscar,        BorderLayout.CENTER);
        pnlBusqueda.add(btnBuscar,        BorderLayout.EAST);
        pnlDer.add(pnlBusqueda, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(
            new String[]{"Código","Título","Autor","Categoría","Ubicación","Ej.","Estado"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaLibros = new JTable(modeloTabla);
        tablaLibros.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tablaLibros.setRowHeight(25);
        tablaLibros.setSelectionBackground(new Color(200, 220, 255));
        tablaLibros.setShowGrid(false);
        tablaLibros.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader enc = tablaLibros.getTableHeader();
        enc.setBackground(MenuPrincipalFrame.C_HEADER);
        enc.setForeground(Color.black);
        enc.setFont(new Font("Segoe UI", Font.BOLD, 11));
        enc.setPreferredSize(new Dimension(0, 28));
        enc.setReorderingAllowed(false);

        tablaLibros.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(238, 244, 255));
                    setForeground(MenuPrincipalFrame.C_TEXTO);
                    if (col == 6 && v != null) {
                        setForeground(v.toString().equals("Disponible")
                            ? new Color(20, 130, 60) : new Color(180, 40, 40));
                        setFont(getFont().deriveFont(Font.BOLD));
                    }
                }
                return this;
            }
        });

        scrollTabla = new JScrollPane(tablaLibros);
        scrollTabla.setBorder(BorderFactory.createLineBorder(MenuPrincipalFrame.C_CAMPO_BORDE));
        pnlDer.add(scrollTabla, BorderLayout.CENTER);

        // ── EVENTOS ───────────────────────────────────────────────────────────
        btnAgregar.addActionListener(e      -> activarModoAgregar());
        btnGuardar.addActionListener(e      -> guardarLibro());
        btnModificar.addActionListener(e    -> activarModoModificar());
        btnConfirmarMod.addActionListener(e -> confirmarModificacion());
        btnEliminar.addActionListener(e     -> eliminarLibro());
        btnLimpiar.addActionListener(e      -> limpiarFormulario());
        btnBuscar.addActionListener(e       -> buscarLibro());
        btnVolver.addActionListener(e       -> { menu.setVisible(true); dispose(); });
        txtBuscar.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) buscarLibro();
            }
        });
        tablaLibros.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { cargarFilaSeleccionada(); }
        });
    }

    // =========================================================================
    // CONTROL DE MODOS
    // =========================================================================

    /** Bloquea o desbloquea los campos del formulario según el modo activo */
    private void setEstadoCampos(boolean editable) {
        Color bg = editable ? Color.WHITE : new Color(225, 230, 242);
        for (JTextField tf : new JTextField[]{txtCodigo, txtTitulo, txtAutor, txtEjemplares}) {
            tf.setEditable(editable);
            tf.setBackground(bg);
        }
        cbCategoria.setEnabled(editable);
        cbUbicacion.setEnabled(editable);
        // En modo AGREGAR el código es editable; en MODIFICAR puede estar bloqueado si se quiere
        if (modo.equals("MODIFICAR")) {
            txtCodigo.setEditable(false);          // no se cambia el código al modificar
            txtCodigo.setBackground(new Color(225, 230, 242));
        }
        actualizarVisibilidadBotones();
    }

    /** Ajusta qué botones se ven según el modo actual */
    private void actualizarVisibilidadBotones() {
        boolean enAgregar    = modo.equals("AGREGAR");
        boolean enModificar  = modo.equals("MODIFICAR");
        boolean sinModo      = modo.equals("NINGUNO");

        btnAgregar.setEnabled(sinModo);
        btnGuardar.setEnabled(enAgregar);
        btnModificar.setEnabled(sinModo);
        btnConfirmarMod.setEnabled(enModificar);
        btnEliminar.setEnabled(sinModo);
        btnLimpiar.setEnabled(true); // siempre activo

        // Indicador visual del modo activo en el título del formulario
        String titulo;
        if (enAgregar)   titulo = "📝 Nuevo Libro — Complete los campos y presione Guardar";
        else if (enModificar) titulo = "✏  Modificando — Edite los campos y presione Confirmar";
        else              titulo = "Datos del Libro — Seleccione una acción";

        pnlForm.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(enAgregar
                ? new Color(20, 130, 80)
                : enModificar ? MenuPrincipalFrame.C_NARANJA : MenuPrincipalFrame.C_CAMPO_BORDE),
            titulo, 0, 0,
            new Font("Segoe UI", Font.BOLD, 11),
            enAgregar ? new Color(20, 130, 80)
                : enModificar ? MenuPrincipalFrame.C_NARANJA : MenuPrincipalFrame.C_HEADER));
        pnlForm.repaint();
    }

    private void activarModoAgregar() {
        modo = "AGREGAR";
        limpiarCamposSinReset();
        setEstadoCampos(true);
        txtCodigo.requestFocus();
    }

    private void activarModoModificar() {
        int fila = tablaLibros.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this,
                "Seleccione un libro de la tabla para modificar.",
                "Selección requerida", JOptionPane.WARNING_MESSAGE);
            return;
        }
        modo = "MODIFICAR";
        cargarFilaSeleccionada();
        setEstadoCampos(true);
        txtTitulo.requestFocus();
    }

    // =========================================================================
    // LÓGICA CRUD
    // =========================================================================
    private void guardarLibro() {
        String cod = txtCodigo.getText().trim();
        String tit = txtTitulo.getText().trim();
        if (cod.isEmpty() || tit.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Código y Título son obligatorios.",
                "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (datos.existeCodigo(cod)) {
            JOptionPane.showMessageDialog(this, "Ya existe un libro con código: " + cod,
                "Duplicado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String ej = txtEjemplares.getText().trim();
        datos.agregarLibro(new GestorDatos.Libro(
            cod, tit,
            txtAutor.getText().trim(),
            (String) cbCategoria.getSelectedItem(),
            (String) cbUbicacion.getSelectedItem(),
            ej.isEmpty() ? "1" : ej,
            "Disponible"));
        refrescarTabla();
        JOptionPane.showMessageDialog(this,
            "✅  Libro registrado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        limpiarFormulario();
    }

    private void confirmarModificacion() {
        int fila = tablaLibros.getSelectedRow();
        if (fila < 0 || fila >= datos.getLibros().size()) {
            JOptionPane.showMessageDialog(this, "Seleccione un libro para modificar.");
            limpiarFormulario();
            return;
        }
        String ej          = txtEjemplares.getText().trim();
        String estadoActual = datos.getLibros().get(fila).estado;
        // Mantener el código original (no se puede cambiar)
        String codigoOriginal = datos.getLibros().get(fila).codigo;
        datos.modificarLibro(fila, new GestorDatos.Libro(
            codigoOriginal,
            txtTitulo.getText().trim(),
            txtAutor.getText().trim(),
            (String) cbCategoria.getSelectedItem(),
            (String) cbUbicacion.getSelectedItem(),
            ej.isEmpty() ? "1" : ej,
            estadoActual));
        refrescarTabla();
        JOptionPane.showMessageDialog(this,
            "✅  Libro modificado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        limpiarFormulario();
    }

    private void eliminarLibro() {
        int fila = tablaLibros.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un libro para eliminar.");
            return;
        }
        GestorDatos.Libro l = datos.getLibros().get(fila);
        if (l.estado.equals("Prestado")) {
            JOptionPane.showMessageDialog(this,
                "No se puede eliminar \"" + l.titulo + "\" porque tiene préstamos activos.",
                "Operación no permitida", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int conf = JOptionPane.showConfirmDialog(this,
            "¿Eliminar el libro \"" + l.titulo + "\"?", "Confirmar",
            JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            datos.eliminarLibro(fila);
            refrescarTabla();
            limpiarFormulario();
        }
    }

    private void buscarLibro() {
        String b = txtBuscar.getText().trim();
        if (b.isEmpty()) { refrescarTabla(); return; }
        modeloTabla.setRowCount(0);
        for (GestorDatos.Libro l : datos.buscar(b)) modeloTabla.addRow(l.toFila());
        if (modeloTabla.getRowCount() == 0)
            JOptionPane.showMessageDialog(this,
                "Sin resultados para: \"" + b + "\"", "Búsqueda", JOptionPane.INFORMATION_MESSAGE);
    }

    // =========================================================================
    // HELPERS
    // =========================================================================
    public void refrescarTabla() {
        modeloTabla.setRowCount(0);
        for (GestorDatos.Libro l : datos.getLibros()) modeloTabla.addRow(l.toFila());
        String selCat = (String) cbCategoria.getSelectedItem();
        cbCategoria.removeAllItems();
        for (String c : datos.getCategorias()) cbCategoria.addItem(c);
        if (selCat != null) cbCategoria.setSelectedItem(selCat);
    }

    private void cargarFilaSeleccionada() {
        int fila = tablaLibros.getSelectedRow();
        if (fila >= 0 && fila < datos.getLibros().size()) {
            GestorDatos.Libro l = datos.getLibros().get(fila);
            txtCodigo.setText(l.codigo);
            txtTitulo.setText(l.titulo);
            txtAutor.setText(l.autor);
            cbCategoria.setSelectedItem(l.categoria);
            cbUbicacion.setSelectedItem(l.ubicacion);
            txtEjemplares.setText(l.ejemplares);
        }
    }

    /** Limpia campos sin resetear el modo (para uso interno) */
    private void limpiarCamposSinReset() {
        txtCodigo.setText(""); txtTitulo.setText(""); txtAutor.setText("");
        txtEjemplares.setText("");
        if (cbCategoria.getItemCount() > 0) cbCategoria.setSelectedIndex(0);
        if (cbUbicacion.getItemCount() > 0) cbUbicacion.setSelectedIndex(0);
    }

    /** Limpia todo y vuelve al modo NINGUNO (campos bloqueados) */
    private void limpiarFormulario() {
        modo = "NINGUNO";
        limpiarCamposSinReset();
        txtBuscar.setText("");
        tablaLibros.clearSelection();
        setEstadoCampos(false);
    }

    // ── Helpers de UI ─────────────────────────────────────────────────────────
    private JLabel lbl(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l.setForeground(MenuPrincipalFrame.C_TEXTO);
        return l;
    }

    private JTextField campo() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tf.setBackground(MenuPrincipalFrame.C_CAMPO);
        tf.setForeground(MenuPrincipalFrame.C_TEXTO);
        tf.setBorder(BorderFactory.createLineBorder(MenuPrincipalFrame.C_CAMPO_BORDE));
        return tf;
    }

    private void estilizarCombo(JComboBox<String> cb) {
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        cb.setBackground(MenuPrincipalFrame.C_CAMPO);
        cb.setForeground(MenuPrincipalFrame.C_TEXTO);
    }

    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setBackground(color);
        btn.setForeground(Color.black);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}