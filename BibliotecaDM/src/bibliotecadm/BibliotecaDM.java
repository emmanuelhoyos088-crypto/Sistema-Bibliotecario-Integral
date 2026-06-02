package bibliotecadm;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║       Sistema Bibliotecario Integral (SBI)                  ║
 * ║       Universidad Cooperativa de Colombia - Montería        ║
 * ║       Clase principal - Punto de entrada del sistema        ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * REQUERIMIENTOS FUNCIONALES IMPLEMENTADOS:
 * ─────────────────────────────────────────
 *  RF01 - Registrar libros               → GestionLibrosFrame
 *  RF02 - Modificar libros               → GestionLibrosFrame
 *  RF03 - Eliminar libros                → GestionLibrosFrame (botón)
 *  RF04 - Consultar libros               → GestionLibrosFrame
 *  RF05 - Registrar ejemplares           → GestionLibrosFrame (campo)
 *  RF06 - Disponibilidad de ejemplares   → DisponibilidadFrame
 *  RF10 - Registrar préstamo             → RegistroPrestamoFrame
 *  RF11 - Registrar devolución           → DevolucionFrame
 *  RF12 - Fecha de préstamo automática   → RegistroPrestamoFrame
 *  RF13 - Bloqueo automático al prestar  → RegistroPrestamoFrame
 *  RF14 - Consultar préstamos activos    → ConsultasReportesFrame
 *  RF15 - Historial de préstamos         → HistorialPrestamosFrame
 *  RF16 - Ver libros disponibles         → ConsultasReportesFrame
 *  RF17 - Gestionar categorías           → GestionCategoriasFrame
 *  RF18 - Ubicación del libro            → GestionLibrosFrame (campo)
 *  RF19 - Generar reportes básicos       → ReportesFrame
 *  RF20 - Búsqueda avanzada de libros    → BuscadorLibrosFrame
 *  RF28 - Mapa de ubicación biblioteca   → UbicacionLibroFrame
 */
public class BibliotecaDM {

    public static void main(String[] args) {
        // Look and Feel nativo del sistema operativo
        try {
            javax.swing.UIManager.setLookAndFeel(
                javax.swing.UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception ex) {
            System.out.println("LookAndFeel no disponible, usando el default.");
        }

        // Lanzar la ventana de login en el hilo de eventos de Swing
        javax.swing.SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
