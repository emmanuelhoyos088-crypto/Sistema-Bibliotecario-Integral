package bibliotecadm;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Clase que gestiona la conexión a la base de datos MySQL.
 * Singleton: una sola conexión para toda la aplicación.
 *
 * CONFIGURAR:
 *   - URL: cambiar 'localhost' y '3306' si tu MySQL está en otro host/puerto
 *   - USUARIO: tu usuario de MySQL (normalmente "root")
 *   - PASSWORD: tu contraseña de MySQL
 */
public class ConexionDB {

    // ── CONFIGURACIÓN — CAMBIA ESTOS 3 VALORES ────────────────────────────────
    private static final String URL      = "jdbc:mysql://localhost:3306/sbi_biblioteca"
                                         + "?useSSL=false&allowPublicKeyRetrieval=true"
                                         + "&useUnicode=true&characterEncoding=UTF-8"
                                         + "&serverTimezone=America/Bogota";
    private static final String USUARIO  = "root";       // ← tu usuario MySQL
    private static final String PASSWORD = "ABCDEfghi*123.@";       // ← tu contraseña MySQL
    // ─────────────────────────────────────────────────────────────────────────

    private static Connection conexion = null;

    /** Devuelve la conexión activa, creándola si no existe o está cerrada. */
    public static Connection getConexion() {
        try {
            if (conexion == null || conexion.isClosed()) {
                // Registrar el driver de MySQL
                Class.forName("com.mysql.cj.jdbc.Driver");
                conexion = DriverManager.getConnection(URL, USUARIO, PASSWORD);
                System.out.println("✅ Conexión a MySQL establecida correctamente.");
            }
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                "❌ Driver MySQL no encontrado.\n"
                + "Asegúrate de agregar el archivo mysql-connector-j-x.x.x.jar\n"
                + "en Libraries del proyecto NetBeans.\n\n"
                + "Detalle: " + e.getMessage(),
                "Error de Driver", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "❌ No se pudo conectar a MySQL.\n"
                + "Verifica que:\n"
                + "  1. MySQL esté encendido\n"
                + "  2. La base de datos 'sbi_biblioteca' exista\n"
                + "  3. El usuario y contraseña en ConexionDB.java sean correctos\n\n"
                + "Detalle: " + e.getMessage(),
                "Error de Conexión", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        return conexion;
    }

    /** Cierra la conexión al terminar la aplicación. */
    public static void cerrar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
                System.out.println("🔒 Conexion a MySQL cerrada.");
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar conexión: " + e.getMessage());
        }
    }
}
