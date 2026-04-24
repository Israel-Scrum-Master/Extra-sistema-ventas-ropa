package com.ventas.controller;

import com.ventas.database.DatabaseConnection;
import com.ventas.model.Producto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador: Producto
 * Contiene la lógica de negocio y el acceso a datos para productos.
 */
public class ProductoController {

    // ══════════════════════════════════════════════════════════
    //  VALIDACIONES
    // ══════════════════════════════════════════════════════════

    /**
     * Valida los datos de un producto antes de guardarlos.
     *
     * @return null si todo es válido, o un mensaje de error.
     */
    public String validar(String nombre, String descripcion, String precioStr, String stockStr) {

        // Campos vacíos
        if (nombre == null || nombre.trim().isEmpty())
            return "El nombre del producto no puede estar vacío.";
        if (descripcion == null || descripcion.trim().isEmpty())
            return "La descripción no puede estar vacía.";
        if (precioStr == null || precioStr.trim().isEmpty())
            return "El precio no puede estar vacío.";
        if (stockStr == null || stockStr.trim().isEmpty())
            return "El stock no puede estar vacío.";

        // Precio numérico y positivo
        double precio;
        try {
            precio = Double.parseDouble(precioStr.trim());
        } catch (NumberFormatException e) {
            return "El precio debe ser un valor numérico (ej. 199.99).";
        }
        if (precio <= 0)
            return "El precio debe ser mayor a 0.";
        if (precio > 999_999.99)
            return "El precio excede el límite permitido (999,999.99).";

        // Stock entero y no negativo
        int stock;
        try {
            stock = Integer.parseInt(stockStr.trim());
        } catch (NumberFormatException e) {
            return "El stock debe ser un número entero.";
        }
        if (stock < 0)
            return "El stock no puede ser negativo.";
        if (stock > 99_999)
            return "El stock excede el límite permitido (99,999).";

        return null; // sin errores
    }

    // ══════════════════════════════════════════════════════════
    //  CRUD
    // ══════════════════════════════════════════════════════════

    /** Registra un nuevo producto y devuelve el id asignado. */
    public int registrar(Producto p) throws SQLException {
        String sql = "INSERT INTO productos (nombre, descripcion, precio, stock) "
           + "VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, p.getNombre().trim());
            ps.setString(2, p.getDescripcion().trim());
            ps.setDouble(3, p.getPrecio());
            ps.setInt(4, p.getStock());

            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                p.setId(id);
                return id;
            }
        }
        return -1;
    }

    /** Devuelve todos los productos ordenados por nombre. */
    public List<Producto> listarTodos() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, descripcion, precio, stock "
                   + "FROM productos ORDER BY nombre";

        try (Connection con = DatabaseConnection.getInstance().getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /** Busca un producto por id. */
    public Producto buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nombre, descripcion, precio, stock "
                   + "FROM productos WHERE id = ?";

        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        }
        return null;
    }

    /** Descuenta unidades del stock tras una venta. */
    public boolean descontarStock(int productoId, int cantidad) throws SQLException {
        String sql = "UPDATE productos SET stock = stock - ? "
                   + "WHERE id = ? AND stock >= ?";

        try (Connection con = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cantidad);
            ps.setInt(2, productoId);
            ps.setInt(3, cantidad);
            return ps.executeUpdate() > 0;
        }
    }

    // ── Helper ────────────────────────────────────────────────
    private Producto mapear(ResultSet rs) throws SQLException {
        return new Producto(
            rs.getInt("id"),
            rs.getString("nombre"),
            rs.getString("descripcion"),
            rs.getDouble("precio"),
            rs.getInt("stock")
        );
    }
}
