package com.ventas.controller;

import com.ventas.database.DatabaseConnection;
import com.ventas.model.DetalleVenta;
import com.ventas.model.Producto;
import com.ventas.model.Venta;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador: Venta
 * Gestiona el registro y consulta de ventas con transacciones SQL.
 */
public class VentaController {

    private final ProductoController productoCtrl = new ProductoController();

    // ══════════════════════════════════════════════════════════
    //  VALIDACIONES
    // ══════════════════════════════════════════════════════════

    /**
     * Valida que la cantidad ingresada sea un entero positivo
     * y que haya stock suficiente.
     *
     * @return null si es válido, o un mensaje de error.
     */
    public String validarCantidad(String cantidadStr, int stockDisponible) {
        if (cantidadStr == null || cantidadStr.trim().isEmpty())
            return "La cantidad no puede estar vacía.";

        int cantidad;
        try {
            cantidad = Integer.parseInt(cantidadStr.trim());
        } catch (NumberFormatException e) {
            return "La cantidad debe ser un número entero.";
        }
        if (cantidad <= 0)
            return "La cantidad debe ser mayor a 0.";
        if (cantidad > stockDisponible)
            return "Stock insuficiente. Disponible: " + stockDisponible;
        if (cantidad > 9_999)
            return "La cantidad excede el límite permitido por línea (9,999).";

        return null;
    }

    /** Verifica que la venta tenga al menos un producto. */
    public String validarVenta(Venta venta) {
        if (venta == null || venta.getDetalles().isEmpty())
            return "Debe agregar al menos un producto a la venta.";
        return null;
    }

    // ══════════════════════════════════════════════════════════
    //  REGISTRO (usa transacción)
    // ══════════════════════════════════════════════════════════

    /**
     * Persiste la venta completa:
     *  1) Inserta encabezado en ventas
     *  2) Inserta cada línea en detalle_ventas
     *  3) Descuenta stock de cada producto
     * Todo dentro de una transacción; hace rollback si hay error.
     */
    

    public int registrarVenta(Venta venta) throws SQLException {
    Connection con = DatabaseConnection.getInstance().getConnection();
    con.setAutoCommit(false);

    try {
        int ventaId = insertarEncabezado(con, venta);
        venta.setId(ventaId);

        for (DetalleVenta det : venta.getDetalles()) {
            insertarDetalle(con, ventaId, det);

            // Descontar stock directamente aquí sin usar ProductoController
            String sqlStock = "UPDATE productos SET stock = stock - ? WHERE id = ? AND stock >= ?";
            PreparedStatement psStock = con.prepareStatement(sqlStock);
            psStock.setInt(1, det.getCantidad());
            psStock.setInt(2, det.getProducto().getId());
            psStock.setInt(3, det.getCantidad());
            psStock.executeUpdate();
        }

        con.commit();
        return ventaId;

    } catch (SQLException e) {
        con.rollback();
        throw e;
    } finally {
        con.setAutoCommit(true);
    }
}

    // ══════════════════════════════════════════════════════════
    //  CONSULTAS
    // ══════════════════════════════════════════════════════════

    /** Devuelve todas las ventas (sin detalles) ordenadas por fecha desc. */
    public List<Venta> listarVentas() throws SQLException {
        List<Venta> lista = new ArrayList<>();
        String sql = "SELECT id, fecha, subtotal, iva, total FROM ventas ORDER BY fecha DESC";

        try (Connection con = DatabaseConnection.getInstance().getConnection();
             Statement st  = con.createStatement();
             ResultSet rs  = st.executeQuery(sql)) {

            while (rs.next()) {
                Venta v = new Venta();
                v.setId(rs.getInt("id"));
                v.setFecha(rs.getTimestamp("fecha").toLocalDateTime());
                v.setSubtotal(rs.getDouble("subtotal"));
                v.setIva(rs.getDouble("iva"));
                v.setTotal(rs.getDouble("total"));
                lista.add(v);
            }
        }
        return lista;
    }

    /** Devuelve el detalle completo de una venta (con productos). */
    public Venta obtenerVentaConDetalle(int ventaId) throws SQLException {
        String sqlV = "SELECT id, fecha, subtotal, iva, total FROM ventas WHERE id = ?";
        String sqlD = "SELECT dv.id, dv.cantidad, dv.precio_unit, dv.subtotal, "
                    + "p.id AS pid, p.nombre, p.descripcion, p.precio, p.stock "
                    + "FROM detalle_ventas dv "
                    + "JOIN productos p ON p.id = dv.producto_id "
                    + "WHERE dv.venta_id = ?";

        Venta venta = null;

        try (Connection con = DatabaseConnection.getInstance().getConnection()) {

            // Encabezado
            try (PreparedStatement ps = con.prepareStatement(sqlV)) {
                ps.setInt(1, ventaId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    venta = new Venta();
                    venta.setId(rs.getInt("id"));
                    venta.setFecha(rs.getTimestamp("fecha").toLocalDateTime());
                    venta.setSubtotal(rs.getDouble("subtotal"));
                    venta.setIva(rs.getDouble("iva"));
                    venta.setTotal(rs.getDouble("total"));
                }
            }

            if (venta == null) return null;

            // Detalles
            List<DetalleVenta> detalles = new ArrayList<>();
            try (PreparedStatement ps = con.prepareStatement(sqlD)) {
                ps.setInt(1, ventaId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    Producto p = new Producto(
                        rs.getInt("pid"),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        rs.getDouble("precio"),
                        rs.getInt("stock")
                    );
                    DetalleVenta det = new DetalleVenta(p, rs.getInt("cantidad"));
                    det.setId(rs.getInt("id"));
                    det.setVentaId(ventaId);
                    detalles.add(det);
                }
            }
            venta.setDetalles(detalles);
        }
        return venta;
    }

    // ── Helpers privados ──────────────────────────────────────
    private int insertarEncabezado(Connection con, Venta venta) throws SQLException {
    String sql = "INSERT INTO ventas (subtotal, iva, total) VALUES (?,?,?)";
    PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
    ps.setDouble(1, venta.getSubtotal());
    ps.setDouble(2, venta.getIva());
    ps.setDouble(3, venta.getTotal());
    ps.executeUpdate();
    ResultSet rs = ps.getGeneratedKeys();
    if (rs.next()) return rs.getInt(1);
    throw new SQLException("No se pudo insertar el encabezado de venta.");
}


    private void insertarDetalle(Connection con, int ventaId, DetalleVenta det) throws SQLException {
        String sql = "INSERT INTO detalle_ventas (venta_id, producto_id, cantidad, precio_unit, subtotal) "
                   + "VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, ventaId);
            ps.setInt(2, det.getProducto().getId());
            ps.setInt(3, det.getCantidad());
            ps.setDouble(4, det.getPrecioUnitario());
            ps.setDouble(5, det.getSubtotal());
            ps.executeUpdate();
        }
    }
}
