package com.ventas.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Modelo: Venta
 * Encabezado de una transacción de venta con su lista de detalles.
 */
public class Venta {

    public static final double TASA_IVA = 0.16; // 16 % IVA México

    private int id;
    private LocalDateTime fecha;
    private List<DetalleVenta> detalles;
    private double subtotal;
    private double iva;
    private double total;

    // ── Constructores ──────────────────────────────────────────
    public Venta() {
        this.fecha    = LocalDateTime.now();
        this.detalles = new ArrayList<>();
    }

    // ── Gestión de detalles ────────────────────────────────────
    public void agregarDetalle(DetalleVenta detalle) {
        detalles.add(detalle);
        calcularTotales();
    }

    public void calcularTotales() {
        subtotal = detalles.stream()
                           .mapToDouble(DetalleVenta::getSubtotal)
                           .sum();
        iva   = subtotal * TASA_IVA;
        total = subtotal + iva;
    }

    // ── Getters / Setters ──────────────────────────────────────
    public int getId()                           { return id; }
    public void setId(int id)                    { this.id = id; }

    public LocalDateTime getFecha()              { return fecha; }
    public void setFecha(LocalDateTime fecha)    { this.fecha = fecha; }

    public List<DetalleVenta> getDetalles()      { return detalles; }
    public void setDetalles(List<DetalleVenta> detalles) {
        this.detalles = detalles;
        calcularTotales();
    }

    public double getSubtotal()  { return subtotal; }
    public double getIva()       { return iva; }
    public double getTotal()     { return total; }

    // Para reconstrucción desde BD
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    public void setIva(double iva)           { this.iva = iva; }
    public void setTotal(double total)       { this.total = total; }
}
