package bibliotecadm;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;

// ============================================================
// COMPONENTE: Selector de fecha visual (mini-calendario)
// ============================================================
class SelectorFecha extends JPanel {

    private JLabel  lblFecha;
    private JButton btnCalendario;
    private Calendar fechaActual;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public SelectorFecha(LocalDate fechaInicial) {
        setLayout(new BorderLayout(4, 0));
        setOpaque(false);
        fechaActual = Calendar.getInstance();
        fechaActual.set(fechaInicial.getYear(), fechaInicial.getMonthValue() - 1, fechaInicial.getDayOfMonth());

        lblFecha = new JLabel(fechaInicial.format(FMT));
        lblFecha.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblFecha.setForeground(MenuPrincipalFrame.C_TEXTO);
        lblFecha.setBackground(MenuPrincipalFrame.C_CAMPO);
        lblFecha.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MenuPrincipalFrame.C_CAMPO_BORDE),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        lblFecha.setOpaque(true);

        btnCalendario = new JButton("📅");
        btnCalendario.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        btnCalendario.setBackground(MenuPrincipalFrame.C_HEADER);
        btnCalendario.setForeground(Color.black);
        btnCalendario.setFocusPainted(false);
        btnCalendario.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCalendario.setPreferredSize(new Dimension(38, 30));
        btnCalendario.setBorder(BorderFactory.createEmptyBorder());

        add(lblFecha,     BorderLayout.CENTER);
        add(btnCalendario, BorderLayout.EAST);

        btnCalendario.addActionListener(e -> mostrarCalendario());
    }

    private void mostrarCalendario() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Seleccionar fecha", true);
        dlg.setSize(300, 300);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(Color.white);

        JPanel pnlNav = new JPanel(new BorderLayout());
        pnlNav.setBackground(MenuPrincipalFrame.C_HEADER);
        pnlNav.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        JButton btnAnt = new JButton("◀");
        JButton btnSig = new JButton("▶");
        for (JButton b : new JButton[]{btnAnt, btnSig}) {
            b.setBackground(MenuPrincipalFrame.C_HEADER);
            b.setForeground(Color.black);
            b.setFocusPainted(false);
            b.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
            b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        }

        JLabel lblMesAno = new JLabel("", SwingConstants.CENTER);
        lblMesAno.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMesAno.setForeground(Color.white);
        pnlNav.add(btnAnt,    BorderLayout.WEST);
        pnlNav.add(lblMesAno, BorderLayout.CENTER);
        pnlNav.add(btnSig,    BorderLayout.EAST);
        dlg.add(pnlNav, BorderLayout.NORTH);

        JPanel pnlDias = new JPanel(new GridLayout(7, 7, 2, 2));
        pnlDias.setBackground(Color.white);
        pnlDias.setBorder(BorderFactory.createEmptyBorder(6, 10, 10, 10));

        Runnable pintar = () -> {
            pnlDias.removeAll();
            String[] nd = {"Lu","Ma","Mi","Ju","Vi","Sa","Do"};
            for (String n : nd) {
                JLabel ld = new JLabel(n, SwingConstants.CENTER);
                ld.setFont(new Font("Segoe UI", Font.BOLD, 10));
                ld.setForeground(MenuPrincipalFrame.C_HEADER);
                pnlDias.add(ld);
            }
            String[] meses = {"Enero","Febrero","Marzo","Abril","Mayo","Junio",
                              "Julio","Agosto","Septiembre","Octubre","Noviembre","Diciembre"};
            lblMesAno.setText(meses[fechaActual.get(Calendar.MONTH)] + " " + fechaActual.get(Calendar.YEAR));

            Calendar tmp = (Calendar) fechaActual.clone();
            tmp.set(Calendar.DAY_OF_MONTH, 1);
            int pDia = tmp.get(Calendar.DAY_OF_WEEK);
            int offset = (pDia == Calendar.SUNDAY) ? 6 : pDia - 2;
            for (int i = 0; i < offset; i++) pnlDias.add(new JLabel(""));

            int max = tmp.getActualMaximum(Calendar.DAY_OF_MONTH);
            for (int d = 1; d <= max; d++) {
                final int dia = d;
                JButton btnD = new JButton(String.valueOf(d));
                btnD.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                btnD.setFocusPainted(false);
                btnD.setBorder(BorderFactory.createLineBorder(new Color(210, 220, 240)));
                btnD.setBackground(Color.black);
                btnD.setForeground(MenuPrincipalFrame.C_TEXTO);
                btnD.setCursor(new Cursor(Cursor.HAND_CURSOR));
                btnD.addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { btnD.setBackground(new Color(200, 220, 255)); }
                    public void mouseExited(MouseEvent e)  { btnD.setBackground(Color.WHITE); }
                });
                btnD.addActionListener(ev -> {
                    fechaActual.set(Calendar.DAY_OF_MONTH, dia);
                    lblFecha.setText(String.format("%02d/%02d/%04d",
                        fechaActual.get(Calendar.DAY_OF_MONTH),
                        fechaActual.get(Calendar.MONTH) + 1,
                        fechaActual.get(Calendar.YEAR)));
                    dlg.dispose();
                });
                pnlDias.add(btnD);
            }
            pnlDias.revalidate();
            pnlDias.repaint();
        };

        btnAnt.addActionListener(e -> { fechaActual.add(Calendar.MONTH, -1); pintar.run(); });
        btnSig.addActionListener(e -> { fechaActual.add(Calendar.MONTH,  1); pintar.run(); });

        dlg.add(pnlDias, BorderLayout.CENTER);
        pintar.run();
        dlg.setVisible(true);
    }

    public String getFecha() { return lblFecha.getText(); }

    public void setEditable(boolean editable) {
        btnCalendario.setEnabled(editable);
        lblFecha.setBackground(editable ? MenuPrincipalFrame.C_CAMPO : new Color(225, 230, 242));
    }
}

// ============================================================
// RF10 · RF12 · RF13 — Registro de Préstamos
// ============================================================
class RegistroPrestamoFrame extends JFrame {

    private JTextField    txtCodigo, txtUsuario, txtDocumento, txtTelefono;
    private SelectorFecha sfPrestamo, sfDevolucion;
    private JButton       btnPrest, btnVolver;
    private JLabel        lblInfoLibro;

    private final GestorDatos        datos;
    private final MenuPrincipalFrame menu;

    public RegistroPrestamoFrame(MenuPrincipalFrame menu) {
        this.menu  = menu;
        this.datos = GestorDatos.getInstance();
        initComponents();
    }

    private void initComponents() {
        setTitle("SBI - Registrar Préstamo");
        setSize(560, 540);
        setMinimumSize(new Dimension(460, 460));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);

        JPanel pnlMain = new JPanel(new BorderLayout());
        pnlMain.setBackground(MenuPrincipalFrame.C_FONDO);
        setContentPane(pnlMain);

        // Header
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(30, 130, 80));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        JLabel tit = new JLabel("🔄  Registro de Préstamo");
        tit.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tit.setForeground(Color.white);
        JLabel rf = new JLabel("RF10 · RF12 · RF13");
        rf.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        rf.setForeground(new Color(180, 230, 190));
        rf.setHorizontalAlignment(SwingConstants.RIGHT);
        pnlHeader.add(tit, BorderLayout.WEST);
        pnlHeader.add(rf,  BorderLayout.EAST);
        pnlMain.add(pnlHeader, BorderLayout.NORTH);

        // Formulario
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBackground(Color.white);
        pnlForm.setBorder(BorderFactory.createEmptyBorder(16, 30, 10, 30));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(7, 6, 7, 6);

        // Código del libro
        g.gridx = 0; g.gridy = 0; g.weightx = 0.38; pnlForm.add(lbl("Código del Libro:"), g);
        txtCodigo = campoEditable();
        g.gridx = 1; g.weightx = 0.62; pnlForm.add(txtCodigo, g);

        // Info auto-detectada del libro
        g.gridx = 0; g.gridy = 1; g.gridwidth = 2; g.weightx = 1.0;
        lblInfoLibro = new JLabel("  Ingrese el código para verificar el libro");
        lblInfoLibro.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblInfoLibro.setForeground(new Color(120, 120, 130));
        lblInfoLibro.setBackground(new Color(240, 245, 240));
        lblInfoLibro.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 220, 200)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        lblInfoLibro.setOpaque(true);
        pnlForm.add(lblInfoLibro, g);
        g.gridwidth = 1;

        // Usuario
        g.gridx = 0; g.gridy = 2; g.weightx = 0.38; pnlForm.add(lbl("Nombre del Usuario:"), g);
        txtUsuario = campoEditable();
        g.gridx = 1; g.weightx = 0.62; pnlForm.add(txtUsuario, g);

        // Documento
        g.gridx = 0; g.gridy = 3; g.weightx = 0.38; pnlForm.add(lbl("No. Documento:"), g);
        txtDocumento = campoEditable();
        g.gridx = 1; g.weightx = 0.62; pnlForm.add(txtDocumento, g);

        // Teléfono
        g.gridx = 0; g.gridy = 4; g.weightx = 0.38; pnlForm.add(lbl("Teléfono:"), g);
        txtTelefono = campoEditable();
        g.gridx = 1; g.weightx = 0.62; pnlForm.add(txtTelefono, g);

        // Fecha préstamo
        g.gridx = 0; g.gridy = 5; g.weightx = 0.38; pnlForm.add(lbl("Fecha de Préstamo:"), g);
        sfPrestamo = new SelectorFecha(LocalDate.now());
        g.gridx = 1; g.weightx = 0.62; pnlForm.add(sfPrestamo, g);

        // Fecha devolución
        g.gridx = 0; g.gridy = 6; g.weightx = 0.38; pnlForm.add(lbl("Fecha de Devolución:"), g);
        sfDevolucion = new SelectorFecha(LocalDate.now().plusDays(15));
        g.gridx = 1; g.weightx = 0.62; pnlForm.add(sfDevolucion, g);

        pnlMain.add(pnlForm, BorderLayout.CENTER);

        // Footer
        JPanel pnlFooter = new JPanel(new BorderLayout());
        pnlFooter.setBackground(MenuPrincipalFrame.C_FONDO);
        pnlFooter.setBorder(BorderFactory.createEmptyBorder(8, 30, 14, 30));

        JLabel lblNota = new JLabel("⚠  El libro quedará bloqueado automáticamente al confirmar (RF13)");
        lblNota.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        lblNota.setForeground(new Color(140, 90, 0));

        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        pnlBtns.setOpaque(false);
        btnPrest  = crearBoton("Registrar Préstamo", new Color(30, 130, 80));
        btnVolver = crearBoton("🏠 Volver",           MenuPrincipalFrame.C_HEADER);
        pnlBtns.add(btnPrest);
        pnlBtns.add(btnVolver);

        pnlFooter.add(lblNota, BorderLayout.NORTH);
        pnlFooter.add(pnlBtns, BorderLayout.CENTER);
        pnlMain.add(pnlFooter, BorderLayout.SOUTH);

        // Verificar libro en tiempo real
        txtCodigo.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) { verificarLibro(); }
        });

        btnPrest.addActionListener(e  -> registrarPrestamo());
        btnVolver.addActionListener(e -> { menu.setVisible(true); dispose(); });
    }

    private void verificarLibro() {
        String cod = txtCodigo.getText().trim();
        if (cod.isEmpty()) {
            lblInfoLibro.setText("  Ingrese el código para verificar el libro");
            lblInfoLibro.setForeground(new Color(120, 120, 130));
            lblInfoLibro.setBackground(new Color(240, 245, 240));
            return;
        }
        GestorDatos.Libro l = datos.buscarLibroPorCodigo(cod);
        if (l == null) {
            lblInfoLibro.setText("  ✗  Libro no encontrado");
            lblInfoLibro.setForeground(new Color(180, 40, 40));
            lblInfoLibro.setBackground(new Color(255, 240, 240));
        } else if (datos.ejemplaresDisponibles(l.codigo) == 0) {
            lblInfoLibro.setText("  ⚠  \"" + l.titulo + "\" — Sin ejemplares disponibles");
            lblInfoLibro.setForeground(new Color(150, 80, 0));
            lblInfoLibro.setBackground(new Color(255, 248, 230));
        } else {
            int disp = datos.ejemplaresDisponibles(l.codigo);
            lblInfoLibro.setText("  ✓  \"" + l.titulo + "\"  —  " + l.autor
                + "  —  " + disp + " ej. disponible(s)  —  " + l.ubicacion);
            lblInfoLibro.setForeground(new Color(20, 110, 50));
            lblInfoLibro.setBackground(new Color(230, 248, 235));
        }
    }

    private void registrarPrestamo() {
        String cod = txtCodigo.getText().trim();
        String usu = txtUsuario.getText().trim();
        if (cod.isEmpty() || usu.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Código del libro y nombre del usuario son obligatorios.",
                "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        GestorDatos.Libro libro = datos.buscarLibroPorCodigo(cod);
        if (libro == null) {
            JOptionPane.showMessageDialog(this, "No existe ningún libro con código: " + cod,
                "Libro no encontrado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (datos.ejemplaresDisponibles(cod) == 0) {
            JOptionPane.showMessageDialog(this,
                "El libro \"" + libro.titulo + "\" no tiene ejemplares disponibles.",
                "Sin disponibilidad", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = datos.generarIdPrestamo();
        datos.agregarPrestamo(new GestorDatos.Prestamo(
            id, cod, libro.titulo, usu,
            txtDocumento.getText().trim(),
            txtTelefono.getText().trim(),
            sfPrestamo.getFecha(),
            sfDevolucion.getFecha(),
            "Activo"));

        // Mostrar el ID claramente al usuario para que pueda usarlo en devoluciones
        JOptionPane.showMessageDialog(this,
            "✅  Préstamo registrado exitosamente.\n\n"
            + "📋  ID del préstamo:  " + id + "\n"
            + "📖  Libro:            " + libro.titulo + "\n"
            + "👤  Usuario:          " + usu + "\n"
            + "📅  Devolver antes:   " + sfDevolucion.getFecha() + "\n\n"
            + "⚠   Guarde el ID para realizar la devolución.",
            "Préstamo Registrado — ID: " + id,
            JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    private JLabel lbl(String t) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l.setForeground(MenuPrincipalFrame.C_TEXTO);
        return l;
    }
    private JTextField campoEditable() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tf.setBackground(Color.white);
        tf.setForeground(MenuPrincipalFrame.C_TEXTO);
        tf.setBorder(BorderFactory.createLineBorder(MenuPrincipalFrame.C_CAMPO_BORDE));
        return tf;
    }
    private JButton crearBoton(String t, Color c) {
        JButton b = new JButton(t);
        b.setBackground(c); b.setForeground(Color.black);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setPreferredSize(new Dimension(185, 36));
        b.setFocusPainted(false); b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }
}

// ============================================================
// RF11 — Devolución: solo pide ID, rellena automáticamente
// ============================================================
class DevolucionFrame extends JFrame {

    private JTextField    txtIdPrestamo;
    private JLabel        lblLibro, lblUsuario, lblFecha, lblEjemplares;
    private JButton       btnBuscar, btnDevolver, btnVolver;

    private final GestorDatos        datos;
    private final MenuPrincipalFrame menu;
    private GestorDatos.Prestamo     prestamoActual = null;

    public DevolucionFrame(MenuPrincipalFrame menu) {
        this.menu  = menu;
        this.datos = GestorDatos.getInstance();
        initComponents();
    }

    private void initComponents() {
        setTitle("SBI - Registro de Devolución");
        setSize(520, 440);
        setMinimumSize(new Dimension(420, 380));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);

        JPanel pnlMain = new JPanel(new BorderLayout());
        pnlMain.setBackground(MenuPrincipalFrame.C_FONDO);
        setContentPane(pnlMain);

        // Header
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(100, 60, 180));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        JLabel tit = new JLabel("↩  Devolución de Libro");
        tit.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tit.setForeground(Color.WHITE);
        JLabel rf = new JLabel("RF11");
        rf.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        rf.setForeground(new Color(210, 195, 255));
        rf.setHorizontalAlignment(SwingConstants.RIGHT);
        pnlHeader.add(tit, BorderLayout.WEST);
        pnlHeader.add(rf,  BorderLayout.EAST);
        pnlMain.add(pnlHeader, BorderLayout.NORTH);

        JPanel pnlCentro = new JPanel(new GridBagLayout());
        pnlCentro.setBackground(Color.white);
        pnlCentro.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(9, 6, 9, 6);

        // Fila: ID del préstamo + botón buscar
        g.gridx = 0; g.gridy = 0; g.weightx = 0.38;
        JLabel lblId = new JLabel("ID del Préstamo:");
        lblId.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblId.setForeground(new Color(100, 60, 180));
        pnlCentro.add(lblId, g);

        JPanel pnlBusqId = new JPanel(new BorderLayout(6, 0));
        pnlBusqId.setOpaque(false);
        txtIdPrestamo = new JTextField();
        txtIdPrestamo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtIdPrestamo.setBackground(Color.WHITE);
        txtIdPrestamo.setForeground(MenuPrincipalFrame.C_TEXTO);
        txtIdPrestamo.setBorder(BorderFactory.createLineBorder(new Color(100, 60, 180)));
        btnBuscar = new JButton("Buscar");
        btnBuscar.setBackground(new Color(100, 60, 180));
        btnBuscar.setForeground(Color.black);
        btnBuscar.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnBuscar.setPreferredSize(new Dimension(82, 32));
        btnBuscar.setFocusPainted(false);
        btnBuscar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        pnlBusqId.add(txtIdPrestamo, BorderLayout.CENTER);
        pnlBusqId.add(btnBuscar,     BorderLayout.EAST);
        g.gridx = 1; g.weightx = 0.62;
        pnlCentro.add(pnlBusqId, g);

        // Separador
        g.gridx = 0; g.gridy = 1; g.gridwidth = 2;
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(210, 200, 240));
        pnlCentro.add(sep, g);
        g.gridwidth = 1;

        // Info auto-completada
        String[] kLabels = {"Libro:", "Usuario:", "Fecha devolución:", "Ej. disponibles:"};
        JLabel[] vals = {
            lblLibro      = infoLbl("—"),
            lblUsuario    = infoLbl("—"),
            lblFecha      = infoLbl("—"),
            lblEjemplares = infoLbl("—")
        };
        for (int i = 0; i < kLabels.length; i++) {
            g.gridx = 0; g.gridy = 2 + i; g.weightx = 0.38;
            JLabel k = new JLabel(kLabels[i]);
            k.setFont(new Font("Segoe UI", Font.BOLD, 11));
            k.setForeground(new Color(100, 60, 180));
            pnlCentro.add(k, g);
            g.gridx = 1; g.weightx = 0.62;
            pnlCentro.add(vals[i], g);
        }

        pnlMain.add(pnlCentro, BorderLayout.CENTER);

        // Botones
        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 12));
        pnlBtns.setBackground(MenuPrincipalFrame.C_FONDO);

        btnDevolver = new JButton("✅  Confirmar Devolución");
        btnDevolver.setBackground(new Color(100, 60, 180));
        btnDevolver.setForeground(Color.WHITE);
        btnDevolver.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDevolver.setPreferredSize(new Dimension(210, 36));
        btnDevolver.setFocusPainted(false);
        btnDevolver.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDevolver.setEnabled(false);

        btnVolver = new JButton("🏠 Volver");
        btnVolver.setBackground(MenuPrincipalFrame.C_HEADER);
        btnVolver.setForeground(Color.black);
        btnVolver.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnVolver.setPreferredSize(new Dimension(120, 36));
        btnVolver.setFocusPainted(false);
        btnVolver.setCursor(new Cursor(Cursor.HAND_CURSOR));

        pnlBtns.add(btnDevolver);
        pnlBtns.add(btnVolver);
        pnlMain.add(pnlBtns, BorderLayout.SOUTH);

        // Eventos
        btnBuscar.addActionListener(e -> buscarPrestamo());
        txtIdPrestamo.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) buscarPrestamo();
            }
        });
        btnDevolver.addActionListener(e -> confirmarDevolucion());
        btnVolver.addActionListener(e   -> { menu.setVisible(true); dispose(); });
    }

    private JLabel infoLbl(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(MenuPrincipalFrame.C_TEXTO);
        l.setBackground(MenuPrincipalFrame.C_CAMPO);
        l.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MenuPrincipalFrame.C_CAMPO_BORDE),
            BorderFactory.createEmptyBorder(3, 8, 3, 8)));
        l.setOpaque(true);
        return l;
    }

    private void buscarPrestamo() {
        String id = txtIdPrestamo.getText().trim().toUpperCase();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese el ID del préstamo.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        prestamoActual = datos.buscarPrestamoPorId(id);
        if (prestamoActual == null || !prestamoActual.estado.equals("Activo")) {
            lblLibro.setText("No se encontró un préstamo activo con ID: " + id);
            lblLibro.setForeground(new Color(180, 40, 40));
            lblUsuario.setText("—"); lblFecha.setText("—"); lblEjemplares.setText("—");
            btnDevolver.setEnabled(false);
            prestamoActual = null;
        } else {
            GestorDatos.Libro libro = datos.buscarLibroPorCodigo(prestamoActual.codigoLibro);
            int dispActual = (libro != null) ? datos.ejemplaresDisponibles(libro.codigo) : 0;
            int dispTras   = dispActual + 1;

            lblLibro.setText(prestamoActual.titulo);
            lblLibro.setForeground(new Color(20, 110, 50));
            lblUsuario.setText(prestamoActual.usuario);
            lblFecha.setText(prestamoActual.fechaDevolucion);
            lblEjemplares.setText(dispActual + " disponible(s) → " + dispTras + " tras la devolución");
            lblEjemplares.setForeground(MenuPrincipalFrame.C_TEXTO);
            btnDevolver.setEnabled(true);
        }
    }

    private void confirmarDevolucion() {
        if (prestamoActual == null) return;
        String titulo = prestamoActual.titulo;
        datos.registrarDevolucion(prestamoActual.id);
        JOptionPane.showMessageDialog(this,
            "✅  Devolución registrada correctamente.\n\n"
            + "📖  Libro:   " + titulo + "\n"
            + "👤  Usuario: " + prestamoActual.usuario + "\n\n"
            + "El libro vuelve a estar disponible.",
            "Devolución Exitosa", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}

// ============================================================
// RF14 · RF15 · RF16 — Consultas
// Muestra ID del préstamo en las filas de préstamos activos e historial
// ============================================================
class ConsultasReportesFrame extends JFrame {

    private DefaultTableModel modelo;
    private JTable            tabla;
    private JScrollPane       scroll;

    private final GestorDatos        datos;
    private final MenuPrincipalFrame menu;

    public ConsultasReportesFrame(MenuPrincipalFrame menu) {
        this.menu  = menu;
        this.datos = GestorDatos.getInstance();
        initComponents();
        cargarDatos("Todos");
    }

    private void initComponents() {
        setTitle("SBI - Consultas");
        setSize(860, 540);
        setMinimumSize(new Dimension(640, 420));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);

        JPanel pnlMain = new JPanel(new BorderLayout());
        pnlMain.setBackground(MenuPrincipalFrame.C_FONDO);
        setContentPane(pnlMain);

        // Header
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(MenuPrincipalFrame.C_HEADER);
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(11, 20, 11, 20));
        JLabel t = new JLabel("📋  Consultas del Sistema");
        t.setFont(new Font("Segoe UI", Font.BOLD, 15));
        t.setForeground(Color.WHITE);
        JLabel rf = new JLabel("RF14 · RF15 · RF16");
        rf.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        rf.setForeground(new Color(180, 210, 255));
        rf.setHorizontalAlignment(SwingConstants.RIGHT);
        pnlHeader.add(t, BorderLayout.WEST);
        pnlHeader.add(rf, BorderLayout.EAST);

        JPanel pnlFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        pnlFiltros.setBackground(MenuPrincipalFrame.C_FONDO);
        pnlFiltros.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));
        String[] filtros = {"📚 Todos los libros","🔄 Préstamos Activos","📅 Solo Disponibles","📖 Historial Completo"};
        for (String f : filtros) {
            JButton btn = new JButton(f);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            btn.setBackground(Color.black);
            btn.setForeground(MenuPrincipalFrame.C_HEADER);
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setBorder(BorderFactory.createLineBorder(MenuPrincipalFrame.C_CAMPO_BORDE));
            btn.addActionListener(e -> cargarDatos(e.getActionCommand()));
            pnlFiltros.add(btn);
        }
        JButton btnVolver = new JButton("🏠 Volver");
        btnVolver.setBackground(MenuPrincipalFrame.C_HEADER);
        btnVolver.setForeground(Color.black);
        btnVolver.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnVolver.setFocusPainted(false);
        btnVolver.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVolver.addActionListener(e -> { menu.setVisible(true); dispose(); });
        pnlFiltros.add(btnVolver);

        JPanel pnlNorte = new JPanel(new BorderLayout());
        pnlNorte.add(pnlHeader,  BorderLayout.NORTH);
        pnlNorte.add(pnlFiltros, BorderLayout.SOUTH);
        pnlMain.add(pnlNorte, BorderLayout.NORTH);

        // Tabla con columnas base — se redefinen según filtro
        modelo = new DefaultTableModel(new String[]{}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabla.setRowHeight(26);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setSelectionBackground(new Color(200, 220, 255));

        JTableHeader enc = tabla.getTableHeader();
        enc.setBackground(MenuPrincipalFrame.C_HEADER);
        enc.setForeground(Color.black);
        enc.setFont(new Font("Segoe UI", Font.BOLD, 11));
        enc.setPreferredSize(new Dimension(0, 28));
        enc.setReorderingAllowed(false);

        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(238, 244, 255));
                    setForeground(MenuPrincipalFrame.C_TEXTO);
                }
                return this;
            }
        });

        scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(MenuPrincipalFrame.C_CAMPO_BORDE));
        pnlMain.add(scroll, BorderLayout.CENTER);

        // Nota de ayuda sobre el ID
        JLabel lblNota = new JLabel(
            "  💡  En las vistas de préstamos el ID aparece en la primera columna — úselo para registrar devoluciones.");
        lblNota.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        lblNota.setForeground(new Color(80, 80, 120));
        lblNota.setBackground(new Color(235, 238, 255));
        lblNota.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        lblNota.setOpaque(true);
        pnlMain.add(lblNota, BorderLayout.SOUTH);
    }

    private void cargarDatos(String filtro) {
        modelo.setColumnCount(0);
        modelo.setRowCount(0);

        if (filtro.contains("Activos")) {
            // Columnas con ID visible
            for (String c : new String[]{"ID Préstamo","Código","Título","Usuario","F. Préstamo","F. Devolución","Estado"})
                modelo.addColumn(c);
            for (GestorDatos.Prestamo p : datos.getPrestamosActivos())
                modelo.addRow(new Object[]{p.id, p.codigoLibro, p.titulo, p.usuario, p.fechaPrestamo, p.fechaDevolucion, p.estado});

        } else if (filtro.contains("Disponibles")) {
            for (String c : new String[]{"Código","Título","Categoría","Ubicación","Ej. Total","Ej. Disponibles","Estado"})
                modelo.addColumn(c);
            for (GestorDatos.Libro l : datos.getLibros()) {
                int total = parsearEjemplares(l.ejemplares);
                int disp  = datos.ejemplaresDisponibles(l.codigo);
                modelo.addRow(new Object[]{l.codigo, l.titulo, l.categoria, l.ubicacion,
                    total, disp, disp > 0 ? "✅ Disponible" : "🔴 Sin ejemplares"});
            }

        } else if (filtro.contains("Historial")) {
            // Columnas con ID visible
            for (String c : new String[]{"ID Préstamo","Código","Título","Usuario","F. Préstamo","F. Devolución","Estado"})
                modelo.addColumn(c);
            for (GestorDatos.Prestamo p : datos.getPrestamos())
                modelo.addRow(new Object[]{p.id, p.codigoLibro, p.titulo, p.usuario, p.fechaPrestamo, p.fechaDevolucion, p.estado});

        } else {
            // Todos los libros
            for (String c : new String[]{"Código","Título","Autor","Categoría","Ubicación","Ej. Total","Ej. Disp.","Estado"})
                modelo.addColumn(c);
            for (GestorDatos.Libro l : datos.getLibros()) {
                int total = parsearEjemplares(l.ejemplares);
                int disp  = datos.ejemplaresDisponibles(l.codigo);
                modelo.addRow(new Object[]{l.codigo, l.titulo, l.autor, l.categoria,
                    l.ubicacion, total, disp, disp > 0 ? "Disponible" : "Prestado"});
            }
        }
    }

    private int parsearEjemplares(String ej) {
        try { return Integer.parseInt(ej); } catch (NumberFormatException e) { return 1; }
    }
}

// ============================================================
// RF17 · RF18 — Gestión de Categorías con botón Volver
// ============================================================
class GestionCategoriasFrame extends JFrame {

    private DefaultListModel<String> listModel;
    private JTextField               txtNueva;
    private JButton                  btnAgregar, btnEliminar, btnVolver;
    private JList<String>            lista;

    private final GestorDatos        datos;
    private final MenuPrincipalFrame menu;

    public GestionCategoriasFrame(MenuPrincipalFrame menu) {
        this.menu  = menu;
        this.datos = GestorDatos.getInstance();
        initComponents();
    }

    private void initComponents() {
        setTitle("SBI - Gestión de Categorías");
        setSize(440, 460);
        setMinimumSize(new Dimension(360, 380));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);

        JPanel pnlMain = new JPanel(new BorderLayout());
        pnlMain.setBackground(Color.WHITE);
        setContentPane(pnlMain);

        // Header
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(180, 100, 20));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        JLabel t = new JLabel("🏷  Categorías de Libros");
        t.setFont(new Font("Segoe UI", Font.BOLD, 15));
        t.setForeground(Color.WHITE);
        JLabel rf = new JLabel("RF17 · RF18");
        rf.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        rf.setForeground(new Color(240, 200, 160));
        rf.setHorizontalAlignment(SwingConstants.RIGHT);
        pnlHeader.add(t, BorderLayout.WEST);
        pnlHeader.add(rf, BorderLayout.EAST);

        JPanel pnlAgregar = new JPanel(new BorderLayout(8, 0));
        pnlAgregar.setBackground(Color.WHITE);
        pnlAgregar.setBorder(BorderFactory.createEmptyBorder(12, 16, 8, 16));
        JLabel lblNueva = new JLabel("Nueva categoría:");
        lblNueva.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        txtNueva = new JTextField();
        txtNueva.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        txtNueva.setBackground(MenuPrincipalFrame.C_CAMPO);
        txtNueva.setForeground(MenuPrincipalFrame.C_TEXTO);
        txtNueva.setBorder(BorderFactory.createLineBorder(MenuPrincipalFrame.C_CAMPO_BORDE));
        btnAgregar = new JButton("+ Agregar");
        btnAgregar.setBackground(MenuPrincipalFrame.C_VERDE);
        btnAgregar.setForeground(Color.black);
        btnAgregar.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnAgregar.setPreferredSize(new Dimension(100, 30));
        btnAgregar.setFocusPainted(false);
        btnAgregar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        pnlAgregar.add(lblNueva,   BorderLayout.WEST);
        pnlAgregar.add(txtNueva,   BorderLayout.CENTER);
        pnlAgregar.add(btnAgregar, BorderLayout.EAST);

        JPanel pnlNorte = new JPanel(new BorderLayout());
        pnlNorte.add(pnlHeader,  BorderLayout.NORTH);
        pnlNorte.add(pnlAgregar, BorderLayout.SOUTH);
        pnlMain.add(pnlNorte, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        for (String c : datos.getCategorias()) listModel.addElement(c);
        lista = new JList<>(listModel);
        lista.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lista.setBackground(MenuPrincipalFrame.C_CAMPO);
        lista.setForeground(MenuPrincipalFrame.C_TEXTO);
        lista.setSelectionBackground(new Color(200, 220, 255));
        JScrollPane sc = new JScrollPane(lista);
        sc.setBorder(BorderFactory.createLineBorder(MenuPrincipalFrame.C_CAMPO_BORDE));
        pnlMain.add(sc, BorderLayout.CENTER);

        JPanel pnlSur = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        pnlSur.setBackground(Color.WHITE);
        btnEliminar = new JButton("🗑  Eliminar seleccionada");
        btnEliminar.setBackground(MenuPrincipalFrame.C_ROJO);
        btnEliminar.setForeground(Color.black);
        btnEliminar.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnEliminar.setFocusPainted(false);
        btnEliminar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVolver = new JButton("🏠 Volver");
        btnVolver.setBackground(MenuPrincipalFrame.C_HEADER);
        btnVolver.setForeground(Color.black);
        btnVolver.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnVolver.setFocusPainted(false);
        btnVolver.setCursor(new Cursor(Cursor.HAND_CURSOR));
        pnlSur.add(btnEliminar);
        pnlSur.add(btnVolver);
        pnlMain.add(pnlSur, BorderLayout.SOUTH);

        btnAgregar.addActionListener(e -> {
            String n = txtNueva.getText().trim();
            if (n.isEmpty()) return;
            if (datos.getCategorias().contains(n)) {
                JOptionPane.showMessageDialog(this, "Esa categoría ya existe.", "Duplicada", JOptionPane.WARNING_MESSAGE);
                return;
            }
            datos.agregarCategoria(n);
            listModel.addElement(n);
            txtNueva.setText("");
        });
        btnEliminar.addActionListener(e -> {
            int idx = lista.getSelectedIndex();
            if (idx >= 0) { datos.eliminarCategoria(idx); listModel.remove(idx); }
            else JOptionPane.showMessageDialog(this, "Seleccione una categoría para eliminar.");
        });
        btnVolver.addActionListener(e -> { menu.setVisible(true); dispose(); });
    }
}

// ============================================================
// RF06 · RF16 — Disponibilidad corregida: usa ejemplaresPrestados()
// ============================================================
class DisponibilidadFrame extends JFrame {

    private JTable            tbl;
    private DefaultTableModel mod;
    private JScrollPane       scroll;

    private final GestorDatos        datos;
    private final MenuPrincipalFrame menu;

    public DisponibilidadFrame(MenuPrincipalFrame menu) {
        this.menu  = menu;
        this.datos = GestorDatos.getInstance();
        initComponents();
    }

    private void initComponents() {
        setTitle("SBI - Disponibilidad de Libros");
        setSize(780, 480);
        setMinimumSize(new Dimension(580, 380));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);

        JPanel pnlMain = new JPanel(new BorderLayout());
        pnlMain.setBackground(MenuPrincipalFrame.C_FONDO);
        setContentPane(pnlMain);

        // Header
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(20, 120, 120));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        JLabel t = new JLabel("👁  Disponibilidad de Libros");
        t.setFont(new Font("Segoe UI", Font.BOLD, 15));
        t.setForeground(Color.white);
        JLabel rf = new JLabel("RF06 · RF16");
        rf.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        rf.setForeground(new Color(170, 230, 230));
        rf.setHorizontalAlignment(SwingConstants.RIGHT);
        pnlHeader.add(t, BorderLayout.WEST);
        pnlHeader.add(rf, BorderLayout.EAST);
        pnlMain.add(pnlHeader, BorderLayout.NORTH);

        // Columnas actualizadas con lógica correcta
        mod = new DefaultTableModel(
            new String[]{"Código","Título","Ej. Total","Ej. Prestados","Ej. Disponibles","Estado"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        // ── LÓGICA CORREGIDA ──────────────────────────────────────────────────
        // Ya no usamos libro.estado directamente.
        // Usamos datos.ejemplaresPrestados() y datos.ejemplaresDisponibles()
        // que cuentan los préstamos activos reales por libro.
        for (GestorDatos.Libro l : datos.getLibros()) {
            int total    = parsearEjemplares(l.ejemplares);
            int prestados = datos.ejemplaresPrestados(l.codigo);
            int disp     = datos.ejemplaresDisponibles(l.codigo);
            // Solo "Sin ejemplares" cuando disp == 0; si disp > 0 es "Disponible"
            String estadoTexto = disp > 0 ? "✅ Disponible" : "🔴 Sin ejemplares";
            mod.addRow(new Object[]{
                l.codigo, l.titulo,
                String.valueOf(total),
                String.valueOf(prestados),
                String.valueOf(disp),
                estadoTexto
            });
        }

        tbl = new JTable(mod);
        tbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tbl.setRowHeight(26);
        tbl.setShowGrid(false);
        tbl.setIntercellSpacing(new Dimension(0, 0));
        tbl.setSelectionBackground(new Color(200, 235, 235));

        JTableHeader enc = tbl.getTableHeader();
        enc.setBackground(new Color(20, 120, 120));
        enc.setForeground(Color.black);
        enc.setFont(new Font("Segoe UI", Font.BOLD, 11));
        enc.setPreferredSize(new Dimension(0, 28));

        tbl.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(235, 248, 248));
                    setForeground(MenuPrincipalFrame.C_TEXTO);
                    if (col == 5 && v != null) {
                        setForeground(v.toString().contains("✅") ? new Color(20, 130, 60) : new Color(180, 40, 40));
                        setFont(getFont().deriveFont(Font.BOLD));
                    }
                    // Colorear columna Ej. Disponibles en verde/rojo
                    if (col == 4 && v != null) {
                        int n = 0;
                        try { n = Integer.parseInt(v.toString()); } catch (NumberFormatException ex) {}
                        setForeground(n > 0 ? new Color(20, 130, 60) : new Color(180, 40, 40));
                        setFont(getFont().deriveFont(Font.BOLD));
                    }
                }
                return this;
            }
        });

        scroll = new JScrollPane(tbl);
        scroll.setBorder(BorderFactory.createLineBorder(MenuPrincipalFrame.C_CAMPO_BORDE));
        pnlMain.add(scroll, BorderLayout.CENTER);

        // Footer con Volver
        JPanel pnlSur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 8));
        pnlSur.setBackground(MenuPrincipalFrame.C_FONDO);
        JButton btnVolver = new JButton("🏠 Volver");
        btnVolver.setBackground(MenuPrincipalFrame.C_HEADER);
        btnVolver.setForeground(Color.black);
        btnVolver.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnVolver.setFocusPainted(false);
        btnVolver.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVolver.addActionListener(e -> { menu.setVisible(true); dispose(); });
        pnlSur.add(btnVolver);
        pnlMain.add(pnlSur, BorderLayout.SOUTH);
    }

    private int parsearEjemplares(String ej) {
        try { return Integer.parseInt(ej); } catch (NumberFormatException e) { return 1; }
    }
}

// ============================================================
// RF15 — Historial de Préstamos
// Muestra el ID claramente para facilitar devoluciones
// ============================================================
class HistorialPrestamosFrame extends JFrame {

    private JTable            tbl;
    private DefaultTableModel mod;
    private JTextField        txtFiltro;
    private JButton           btnFiltrar, btnVolver;
    private JScrollPane       scroll;

    private final GestorDatos        datos;
    private final MenuPrincipalFrame menu;

    public HistorialPrestamosFrame(MenuPrincipalFrame menu) {
        this.menu  = menu;
        this.datos = GestorDatos.getInstance();
        initComponents();
    }

    private void initComponents() {
        setTitle("SBI - Historial de Préstamos");
        setSize(860, 500);
        setMinimumSize(new Dimension(680, 400));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);

        JPanel pnlMain = new JPanel(new BorderLayout());
        pnlMain.setBackground(MenuPrincipalFrame.C_FONDO);
        setContentPane(pnlMain);

        // Header
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(60, 60, 150));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        JLabel t = new JLabel("📊  Historial de Préstamos");
        t.setFont(new Font("Segoe UI", Font.BOLD, 15));
        t.setForeground(Color.WHITE);
        JLabel rf = new JLabel("RF15");
        rf.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        rf.setForeground(new Color(190, 190, 255));
        rf.setHorizontalAlignment(SwingConstants.RIGHT);
        pnlHeader.add(t, BorderLayout.WEST);
        pnlHeader.add(rf, BorderLayout.EAST);

        JPanel pnlFiltro = new JPanel(new BorderLayout(8, 0));
        pnlFiltro.setBackground(MenuPrincipalFrame.C_FONDO);
        pnlFiltro.setBorder(BorderFactory.createEmptyBorder(10, 16, 8, 16));
        JLabel lblF = new JLabel("Filtrar (usuario o título):");
        lblF.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        txtFiltro = new JTextField();
        txtFiltro.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        txtFiltro.setBackground(MenuPrincipalFrame.C_CAMPO);
        txtFiltro.setForeground(MenuPrincipalFrame.C_TEXTO);
        txtFiltro.setBorder(BorderFactory.createLineBorder(MenuPrincipalFrame.C_CAMPO_BORDE));
        btnFiltrar = new JButton("Buscar");
        btnFiltrar.setBackground(new Color(60, 60, 150));
        btnFiltrar.setForeground(Color.WHITE);
        btnFiltrar.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnFiltrar.setPreferredSize(new Dimension(90, 28));
        btnFiltrar.setFocusPainted(false);
        btnFiltrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        pnlFiltro.add(lblF,       BorderLayout.WEST);
        pnlFiltro.add(txtFiltro,  BorderLayout.CENTER);
        pnlFiltro.add(btnFiltrar, BorderLayout.EAST);

        JPanel pnlNorte = new JPanel(new BorderLayout());
        pnlNorte.add(pnlHeader, BorderLayout.NORTH);
        pnlNorte.add(pnlFiltro, BorderLayout.SOUTH);
        pnlMain.add(pnlNorte, BorderLayout.NORTH);

        // Tabla — ID en primera columna siempre visible
        mod = new DefaultTableModel(
            new String[]{"ID Préstamo","Código","Título","Usuario","F. Préstamo","F. Devolución","Estado"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        cargarHistorial("");

        tbl = new JTable(mod);
        tbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tbl.setRowHeight(26);
        tbl.setShowGrid(false);
        tbl.setIntercellSpacing(new Dimension(0, 0));
        tbl.setSelectionBackground(new Color(210, 210, 255));

        // Anchos de columna
        tbl.getColumnModel().getColumn(0).setPreferredWidth(90);   // ID
        tbl.getColumnModel().getColumn(1).setPreferredWidth(65);   // Código
        tbl.getColumnModel().getColumn(2).setPreferredWidth(200);  // Título
        tbl.getColumnModel().getColumn(3).setPreferredWidth(120);  // Usuario
        tbl.getColumnModel().getColumn(4).setPreferredWidth(90);   // F. Préstamo
        tbl.getColumnModel().getColumn(5).setPreferredWidth(90);   // F. Devolución
        tbl.getColumnModel().getColumn(6).setPreferredWidth(80);   // Estado

        JTableHeader enc = tbl.getTableHeader();
        enc.setBackground(new Color(60, 60, 150));
        enc.setForeground(Color.black);
        enc.setFont(new Font("Segoe UI", Font.BOLD, 11));
        enc.setPreferredSize(new Dimension(0, 28));

        tbl.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(240, 240, 252));
                    setForeground(MenuPrincipalFrame.C_TEXTO);
                    // Columna ID — resaltada en azul oscuro
                    if (col == 0) {
                        setForeground(MenuPrincipalFrame.C_HEADER);
                        setFont(getFont().deriveFont(Font.BOLD));
                    }
                    // Columna Estado
                    if (col == 6 && v != null) {
                        setForeground(v.toString().equals("Activo") ? new Color(180, 100, 0) : new Color(20, 130, 60));
                        setFont(getFont().deriveFont(Font.BOLD));
                    }
                }
                return this;
            }
        });

        scroll = new JScrollPane(tbl);
        scroll.setBorder(BorderFactory.createLineBorder(MenuPrincipalFrame.C_CAMPO_BORDE));
        pnlMain.add(scroll, BorderLayout.CENTER);

        // Footer — nota de uso del ID + Volver
        JPanel pnlSur = new JPanel(new BorderLayout());
        pnlSur.setBackground(MenuPrincipalFrame.C_FONDO);

        JLabel lblNota = new JLabel(
            "  💡  El ID Préstamo (azul) se usa en el módulo Devolución para registrar la entrega del libro.");
        lblNota.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        lblNota.setForeground(new Color(60, 60, 150));
        lblNota.setBackground(new Color(238, 238, 255));
        lblNota.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        lblNota.setOpaque(true);

        btnVolver = new JButton("🏠 Volver");
        btnVolver.setBackground(MenuPrincipalFrame.C_HEADER);
        btnVolver.setForeground(Color.black);
        btnVolver.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnVolver.setFocusPainted(false);
        btnVolver.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVolver.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        btnVolver.addActionListener(e -> { menu.setVisible(true); dispose(); });

        JPanel pnlSurDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));
        pnlSurDer.setBackground(MenuPrincipalFrame.C_FONDO);
        pnlSurDer.add(btnVolver);

        pnlSur.add(lblNota,    BorderLayout.CENTER);
        pnlSur.add(pnlSurDer,  BorderLayout.EAST);
        pnlMain.add(pnlSur, BorderLayout.SOUTH);

        btnFiltrar.addActionListener(e -> cargarHistorial(txtFiltro.getText().trim()));
        txtFiltro.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) cargarHistorial(txtFiltro.getText().trim());
            }
        });
    }

    private void cargarHistorial(String filtro) {
        mod.setRowCount(0);
        String f = filtro.toLowerCase();
        for (GestorDatos.Prestamo p : datos.getPrestamos())
            if (f.isEmpty() || p.usuario.toLowerCase().contains(f) || p.titulo.toLowerCase().contains(f))
                mod.addRow(new Object[]{p.id, p.codigoLibro, p.titulo, p.usuario,
                    p.fechaPrestamo, p.fechaDevolucion, p.estado});
    }
}