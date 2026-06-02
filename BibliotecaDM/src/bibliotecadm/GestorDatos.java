package bibliotecadm;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * GestorDatos — conectado a MySQL.
 * Todos los datos se leen y escriben directamente en la base de datos.
 * Las estanterías se mantienen en memoria (son fijas del sistema).
 */
public class GestorDatos {

    // ── Singleton ─────────────────────────────────────────────────────────────
    private static GestorDatos instancia;

    public static GestorDatos getInstance() {
        if (instancia == null) instancia = new GestorDatos();
        return instancia;
    }

    // ── Estructuras internas ──────────────────────────────────────────────────
    public static class Libro {
        public String codigo, titulo, autor, categoria, ubicacion, ejemplares, estado;

        public Libro(String codigo, String titulo, String autor,
                     String categoria, String ubicacion, String ejemplares, String estado) {
            this.codigo     = codigo;
            this.titulo     = titulo;
            this.autor      = autor;
            this.categoria  = categoria;
            this.ubicacion  = ubicacion;
            this.ejemplares = ejemplares;
            this.estado     = estado;
        }

        public Object[] toFila() {
            return new Object[]{codigo, titulo, autor, categoria, ubicacion, ejemplares, estado};
        }
    }

    public static class Prestamo {
        public String id, codigoLibro, titulo, usuario, documento, telefono,
                      fechaPrestamo, fechaDevolucion, estado;

        public Prestamo(String id, String codigoLibro, String titulo,
                        String usuario, String documento, String telefono,
                        String fechaPrestamo, String fechaDevolucion, String estado) {
            this.id              = id;
            this.codigoLibro     = codigoLibro;
            this.titulo          = titulo;
            this.usuario         = usuario;
            this.documento       = documento;
            this.telefono        = telefono;
            this.fechaPrestamo   = fechaPrestamo;
            this.fechaDevolucion = fechaDevolucion;
            this.estado          = estado;
        }
    }

    // ── Estanterías en memoria (son fijas, no cambian) ────────────────────────
    private final List<String> estanterias = new ArrayList<>();

    private GestorDatos() {
        // Las estanterías son fijas del sistema, no se guardan en BD
        estanterias.add("Estante A-1"); estanterias.add("Estante A-2"); estanterias.add("Estante A-3");
        estanterias.add("Estante B-1"); estanterias.add("Estante B-2"); estanterias.add("Estante B-3");
        estanterias.add("Estante C-1"); estanterias.add("Estante C-2"); estanterias.add("Estante C-3");
        estanterias.add("Estante D-1"); estanterias.add("Estante D-2"); estanterias.add("Estante D-3");
        estanterias.add("Estante E-1"); estanterias.add("Estante E-2"); estanterias.add("Estante E-3");

        // Forzar la conexión al iniciar para detectar errores temprano
        ConexionDB.getConexion();
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ESTANTERÍAS (en memoria, siempre igual)
    // ══════════════════════════════════════════════════════════════════════════
    public List<String> getEstanterias()      { return estanterias; }
    public String[]     getEstanteriasArray() { return estanterias.toArray(new String[0]); }

    // ══════════════════════════════════════════════════════════════════════════
    // LIBROS — CRUD completo con MySQL
    // ══════════════════════════════════════════════════════════════════════════

    /** Devuelve todos los libros de la tabla 'libros'. */
    public List<Libro> getLibros() {
        List<Libro> lista = new ArrayList<>();
        String sql = "SELECT codigo, titulo, autor, categoria, ubicacion, ejemplares, estado "
                   + "FROM libros ORDER BY codigo";
        try (Statement st = ConexionDB.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Libro(
                    rs.getString("codigo"),
                    rs.getString("titulo"),
                    rs.getString("autor"),
                    rs.getString("categoria"),
                    rs.getString("ubicacion"),
                    String.valueOf(rs.getInt("ejemplares")),
                    rs.getString("estado")
                ));
            }
        } catch (SQLException e) {
            System.err.println("getLibros() error: " + e.getMessage());
        }
        return lista;
    }

    /** Verifica si ya existe un libro con ese código. */
    public boolean existeCodigo(String codigo) {
        String sql = "SELECT COUNT(*) FROM libros WHERE codigo = ?";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigo.toUpperCase());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.err.println("existeCodigo() error: " + e.getMessage());
        }
        return false;
    }

    /** Inserta un libro nuevo en la base de datos. */
    public void agregarLibro(Libro l) {
        String sql = "INSERT INTO libros (codigo, titulo, autor, categoria, ubicacion, ejemplares, estado) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, l.codigo.toUpperCase());
            ps.setString(2, l.titulo);
            ps.setString(3, l.autor);
            ps.setString(4, l.categoria);
            ps.setString(5, l.ubicacion);
            ps.setInt   (6, parsearEjemplares(l.ejemplares));
            ps.setString(7, l.estado);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("agregarLibro() error: " + e.getMessage());
        }
    }

    /**
     * Modifica un libro existente usando el código como clave.
     * El índice de lista ya no aplica; se usa el código para identificarlo.
     */
    public void modificarLibro(int indice, Libro l) {
        // Obtenemos el código original del libro en esa posición
        List<Libro> lista = getLibros();
        if (indice < 0 || indice >= lista.size()) return;
        String codigoOriginal = lista.get(indice).codigo;

        String sql = "UPDATE libros SET titulo=?, autor=?, categoria=?, ubicacion=?, "
                   + "ejemplares=?, estado=? WHERE codigo=?";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, l.titulo);
            ps.setString(2, l.autor);
            ps.setString(3, l.categoria);
            ps.setString(4, l.ubicacion);
            ps.setInt   (5, parsearEjemplares(l.ejemplares));
            ps.setString(6, l.estado);
            ps.setString(7, codigoOriginal);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("modificarLibro() error: " + e.getMessage());
        }
    }

    /** Elimina un libro por su posición en la lista actual. */
    public void eliminarLibro(int indice) {
        List<Libro> lista = getLibros();
        if (indice < 0 || indice >= lista.size()) return;
        String codigo = lista.get(indice).codigo;

        String sql = "DELETE FROM libros WHERE codigo = ?";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("eliminarLibro() error: " + e.getMessage());
        }
    }

    /** Busca un libro por su código exacto. */
    public Libro buscarLibroPorCodigo(String codigo) {
        String sql = "SELECT codigo, titulo, autor, categoria, ubicacion, ejemplares, estado "
                   + "FROM libros WHERE codigo = ?";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigo.toUpperCase());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Libro(
                    rs.getString("codigo"),   rs.getString("titulo"),
                    rs.getString("autor"),    rs.getString("categoria"),
                    rs.getString("ubicacion"),String.valueOf(rs.getInt("ejemplares")),
                    rs.getString("estado")
                );
            }
        } catch (SQLException e) {
            System.err.println("buscarLibroPorCodigo() error: " + e.getMessage());
        }
        return null;
    }

    /** Busca libros por código, título o autor (búsqueda parcial). */
    public List<Libro> buscar(String termino) {
        List<Libro> lista = new ArrayList<>();
        String like = "%" + termino.toLowerCase() + "%";
        String sql = "SELECT codigo, titulo, autor, categoria, ubicacion, ejemplares, estado "
                   + "FROM libros WHERE LOWER(codigo) LIKE ? OR LOWER(titulo) LIKE ? OR LOWER(autor) LIKE ? "
                   + "ORDER BY codigo";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new Libro(
                    rs.getString("codigo"),   rs.getString("titulo"),
                    rs.getString("autor"),    rs.getString("categoria"),
                    rs.getString("ubicacion"),String.valueOf(rs.getInt("ejemplares")),
                    rs.getString("estado")
                ));
            }
        } catch (SQLException e) {
            System.err.println("buscar() error: " + e.getMessage());
        }
        return lista;
    }

    /** Devuelve todos los libros con al menos un ejemplar disponible. */
    public List<Libro> getLibrosDisponibles() {
        List<Libro> lista = new ArrayList<>();
        for (Libro l : getLibros())
            if (ejemplaresDisponibles(l.codigo) > 0) lista.add(l);
        return lista;
    }

    /** Devuelve todos los libros que tienen al menos un préstamo activo. */
    public List<Libro> getLibrosPrestados() {
        List<Libro> lista = new ArrayList<>();
        for (Libro l : getLibros())
            if (ejemplaresPrestados(l.codigo) > 0) lista.add(l);
        return lista;
    }

    // ── Lógica de ejemplares ──────────────────────────────────────────────────

    /**
     * Cuenta cuántos préstamos ACTIVOS tiene un libro en la BD.
     * Un libro con 3 ejemplares puede tener hasta 3 préstamos activos simultáneos.
     */
    public int ejemplaresPrestados(String codigoLibro) {
        String sql = "SELECT COUNT(*) FROM prestamos WHERE codigo_libro = ? AND estado = 'Activo'";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, codigoLibro.toUpperCase());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("ejemplaresPrestados() error: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Calcula cuántos ejemplares quedan libres.
     * disponibles = total_ejemplares - prestamos_activos
     */
    public int ejemplaresDisponibles(String codigoLibro) {
        Libro l = buscarLibroPorCodigo(codigoLibro);
        if (l == null) return 0;
        int total = parsearEjemplares(l.ejemplares);
        return Math.max(0, total - ejemplaresPrestados(codigoLibro));
    }

    /**
     * Recalcula y actualiza el campo 'estado' del libro en la BD.
     * "Prestado" si no quedan ejemplares libres.
     * "Disponible" si queda al menos uno.
     */
    public void actualizarEstadoLibro(String codigoLibro) {
        String nuevoEstado = (ejemplaresDisponibles(codigoLibro) == 0) ? "Prestado" : "Disponible";
        String sql = "UPDATE libros SET estado = ? WHERE codigo = ?";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setString(2, codigoLibro.toUpperCase());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("actualizarEstadoLibro() error: " + e.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // CATEGORÍAS — CRUD con MySQL
    // ══════════════════════════════════════════════════════════════════════════

    /** Devuelve todas las categorías ordenadas. */
    public List<String> getCategorias() {
        List<String> lista = new ArrayList<>();
        String sql = "SELECT nombre FROM categorias ORDER BY nombre";
        try (Statement st = ConexionDB.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(rs.getString("nombre"));
        } catch (SQLException e) {
            System.err.println("getCategorias() error: " + e.getMessage());
        }
        return lista;
    }

    public String[] getCategoriasArray() {
        return getCategorias().toArray(new String[0]);
    }

    /** Inserta una nueva categoría si no existe ya. */
    public void agregarCategoria(String nombre) {
        if (nombre == null || nombre.isBlank()) return;
        String sql = "INSERT IGNORE INTO categorias (nombre) VALUES (?)";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, nombre.trim());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("agregarCategoria() error: " + e.getMessage());
        }
    }

    /** Elimina la categoría en la posición indicada de la lista actual. */
    public void eliminarCategoria(int indice) {
        List<String> lista = getCategorias();
        if (indice < 0 || indice >= lista.size()) return;
        String nombre = lista.get(indice);
        String sql = "DELETE FROM categorias WHERE nombre = ?";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("eliminarCategoria() error: " + e.getMessage());
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // PRÉSTAMOS — CRUD con MySQL
    // ══════════════════════════════════════════════════════════════════════════

    /** Devuelve todos los préstamos ordenados por ID descendente (más recientes primero). */
    public List<Prestamo> getPrestamos() {
        List<Prestamo> lista = new ArrayList<>();
        String sql = "SELECT id, codigo_libro, titulo, usuario, documento, telefono, "
                   + "fecha_prestamo, fecha_devolucion, estado "
                   + "FROM prestamos ORDER BY id DESC";
        try (Statement st = ConexionDB.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Prestamo(
                    rs.getString("id"),              rs.getString("codigo_libro"),
                    rs.getString("titulo"),          rs.getString("usuario"),
                    rs.getString("documento"),       rs.getString("telefono"),
                    rs.getString("fecha_prestamo"),  rs.getString("fecha_devolucion"),
                    rs.getString("estado")
                ));
            }
        } catch (SQLException e) {
            System.err.println("getPrestamos() error: " + e.getMessage());
        }
        return lista;
    }

    /** Devuelve solo los préstamos con estado 'Activo'. */
    public List<Prestamo> getPrestamosActivos() {
        List<Prestamo> lista = new ArrayList<>();
        String sql = "SELECT id, codigo_libro, titulo, usuario, documento, telefono, "
                   + "fecha_prestamo, fecha_devolucion, estado "
                   + "FROM prestamos WHERE estado = 'Activo' ORDER BY id DESC";
        try (Statement st = ConexionDB.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Prestamo(
                    rs.getString("id"),              rs.getString("codigo_libro"),
                    rs.getString("titulo"),          rs.getString("usuario"),
                    rs.getString("documento"),       rs.getString("telefono"),
                    rs.getString("fecha_prestamo"),  rs.getString("fecha_devolucion"),
                    rs.getString("estado")
                ));
            }
        } catch (SQLException e) {
            System.err.println("getPrestamosActivos() error: " + e.getMessage());
        }
        return lista;
    }

    /** Busca un préstamo por su ID exacto. */
    public Prestamo buscarPrestamoPorId(String id) {
        String sql = "SELECT id, codigo_libro, titulo, usuario, documento, telefono, "
                   + "fecha_prestamo, fecha_devolucion, estado "
                   + "FROM prestamos WHERE id = ?";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, id.toUpperCase());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Prestamo(
                    rs.getString("id"),              rs.getString("codigo_libro"),
                    rs.getString("titulo"),          rs.getString("usuario"),
                    rs.getString("documento"),       rs.getString("telefono"),
                    rs.getString("fecha_prestamo"),  rs.getString("fecha_devolucion"),
                    rs.getString("estado")
                );
            }
        } catch (SQLException e) {
            System.err.println("buscarPrestamoPorId() error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Genera el siguiente ID de préstamo leyendo y actualizando
     * la tabla 'contador_prestamos' en la BD (persistente entre sesiones).
     */
    public String generarIdPrestamo() {
        String id = "P001";
        String sqlSelect = "SELECT siguiente FROM contador_prestamos WHERE id = 1";
        String sqlUpdate = "UPDATE contador_prestamos SET siguiente = siguiente + 1 WHERE id = 1";
        try {
            Statement st = ConexionDB.getConexion().createStatement();
            ResultSet rs = st.executeQuery(sqlSelect);
            if (rs.next()) {
                int siguiente = rs.getInt(1);
                id = "P" + String.format("%03d", siguiente);
                st.executeUpdate(sqlUpdate);
            }
        } catch (SQLException e) {
            System.err.println("generarIdPrestamo() error: " + e.getMessage());
        }
        return id;
    }

    /**
     * Inserta un préstamo nuevo en la BD y actualiza el estado del libro.
     */
    public void agregarPrestamo(Prestamo p) {
        String sql = "INSERT INTO prestamos "
                   + "(id, codigo_libro, titulo, usuario, documento, telefono, "
                   + "fecha_prestamo, fecha_devolucion, estado) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, p.id);
            ps.setString(2, p.codigoLibro.toUpperCase());
            ps.setString(3, p.titulo);
            ps.setString(4, p.usuario);
            ps.setString(5, p.documento);
            ps.setString(6, p.telefono);
            ps.setString(7, p.fechaPrestamo);
            ps.setString(8, p.fechaDevolucion);
            ps.setString(9, p.estado);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("agregarPrestamo() error: " + e.getMessage());
        }
        // Recalcular estado del libro en la BD
        actualizarEstadoLibro(p.codigoLibro);
    }

    /**
     * Marca un préstamo como 'Devuelto' en la BD y actualiza el estado del libro.
     */
    public void registrarDevolucion(String idPrestamo) {
        // Primero obtenemos el código del libro para actualizar su estado después
        Prestamo p = buscarPrestamoPorId(idPrestamo);
        if (p == null || !p.estado.equals("Activo")) return;

        String sql = "UPDATE prestamos SET estado = 'Devuelto' WHERE id = ? AND estado = 'Activo'";
        try (PreparedStatement ps = ConexionDB.getConexion().prepareStatement(sql)) {
            ps.setString(1, idPrestamo.toUpperCase());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("registrarDevolucion() error: " + e.getMessage());
        }
        // Recalcular estado del libro en la BD
        actualizarEstadoLibro(p.codigoLibro);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ESTADÍSTICAS — calculadas directamente desde la BD
    // ══════════════════════════════════════════════════════════════════════════

    public int getTotalLibros() {
        return contarFilas("SELECT COUNT(*) FROM libros");
    }

    public int getTotalDisponibles() {
        return contarFilas("SELECT COUNT(*) FROM libros WHERE estado = 'Disponible'");
    }

    public int getTotalPrestados() {
        return contarFilas("SELECT COUNT(*) FROM libros WHERE estado = 'Prestado'");
    }

    public int getTotalPorVencer() {
        return contarFilas("SELECT COUNT(*) FROM prestamos WHERE estado = 'Activo'");
    }

    // ── Método auxiliar ───────────────────────────────────────────────────────
    private int contarFilas(String sql) {
        try (Statement st = ConexionDB.getConexion().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("contarFilas() error: " + e.getMessage());
        }
        return 0;
    }

    private int parsearEjemplares(String ej) {
        try { return Integer.parseInt(ej); } catch (NumberFormatException e) { return 1; }
    }
}