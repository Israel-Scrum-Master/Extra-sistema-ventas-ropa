package com.ventas.model;

/**
 * Modelo: DetalleVenta
 * Representa una línea (producto + cantidad) dentro de una venta.
 */
public class DetalleVenta {

    private int    id;
    private int    ventaId;
    private Producto producto;
    private int    cantidad;
    private double precioUnitario;
    private double subtotal;

    // ── Constructores ──────────────────────────────────────────
    public DetalleVenta() {}

    public DetalleVenta(Producto producto, int cantidad) {
        this.producto       = producto;
        this.cantidad       = cantidad;
        this.precioUnitario = producto.getPrecio();
        this.subtotal       = precioUnitario * cantidad;
    }

    // ── Getters / Setters ──────────────────────────────────────
    public int getId()                         { return id; }
    public void setId(int id)                  { this.id = id; }

    public int getVentaId()                    { return ventaId; }
    public void setVentaId(int ventaId)        { this.ventaId = ventaId; }

    public Producto getProducto()              { return producto; }
    public void setProducto(Producto producto) {
        this.producto       = producto;
        this.precioUnitario = producto.getPrecio();
        recalcularSubtotal();
    }

    public int getCantidad()                   { return cantidad; }
    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
        recalcularSubtotal();
    }

    public double getPrecioUnitario()          { return precioUnitario; }

    public double getSubtotal()                { return subtotal; }

    // ── Lógica interna ─────────────────────────────────────────
    private void recalcularSubtotal() {
        this.subtotal = this.precioUnitario * this.cantidad;
    }
}
