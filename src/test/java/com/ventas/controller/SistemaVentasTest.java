package com.ventas.controller;

import com.ventas.model.DetalleVenta;
import com.ventas.model.Producto;
import com.ventas.model.Venta;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas Unitarias – Sistema de Ventas de Ropa
 *
 * Cubre los tres escenarios requeridos:
 *   CP-01  Caso correcto  (registro exitoso)
 *   CP-02  Caso incorrecto (datos inválidos)
 *   CP-03  Caso límite    (valores extremos)
 */
@DisplayName("Pruebas del Sistema de Ventas de Ropa")
class SistemaVentasTest {

    private ProductoController productoCtrl;
    private VentaController    ventaCtrl;

    @BeforeEach
    void setUp() {
        productoCtrl = new ProductoController();
        ventaCtrl    = new VentaController();
    }

    // ══════════════════════════════════════════════════════════
    //  CP-01 CASOS CORRECTOS
    // ══════════════════════════════════════════════════════════

    @Nested
    @DisplayName("CP-01 │ Casos correctos (datos válidos)")
    class CasosCorrectos {

        @Test
        @DisplayName("Producto con datos completos y precio positivo → sin error")
        void registroProductoValido() {
            String resultado = productoCtrl.validar(
                "Playera Básica",
                "Algodón 100 %, cuello redondo",
                "199.99",
                "50"
            );
            assertNull(resultado, "No debe haber error con datos correctos");
        }

        @Test
        @DisplayName("Precio entero (sin decimales) también es válido")
        void precioEnteroEsValido() {
            String resultado = productoCtrl.validar(
                "Jeans Slim",
                "Mezclilla azul oscuro",
                "699",
                "30"
            );
            assertNull(resultado);
        }

        @Test
        @DisplayName("Cantidad de 1 unidad con stock suficiente → válida")
        void cantidadMinimaValida() {
            String resultado = ventaCtrl.validarCantidad("1", 10);
            assertNull(resultado);
        }

        @Test
        @DisplayName("Venta con al menos un detalle → sin error de validación")
        void ventaConDetalleEsValida() {
            Producto p   = new Producto(1, "Vestido", "Floral", 549.00, 5);
            Venta venta  = new Venta();
            venta.agregarDetalle(new DetalleVenta(p, 2));

            String resultado = ventaCtrl.validarVenta(venta);
            assertNull(resultado);
        }

        @Test
        @DisplayName("Cálculo correcto: subtotal, IVA 16 % y total")
        void calculoTotalesVenta() {
            Producto p  = new Producto(1, "Sudadera", "Hoodie", 450.00, 20);
            Venta venta = new Venta();
            venta.agregarDetalle(new DetalleVenta(p, 2));   // 900.00

            assertEquals(900.00, venta.getSubtotal(), 0.001, "Subtotal incorrecto");
            assertEquals(144.00, venta.getIva(),      0.001, "IVA incorrecto");
            assertEquals(1044.00, venta.getTotal(),   0.001, "Total incorrecto");
        }
    }

    // ══════════════════════════════════════════════════════════
    //  CP-02 CASOS INCORRECTOS
    // ══════════════════════════════════════════════════════════

    @Nested
    @DisplayName("CP-02 │ Casos incorrectos (datos inválidos)")
    class CasosIncorrectos {

        @Test
        @DisplayName("Nombre vacío → error de campo obligatorio")
        void nombreVacioEsInvalido() {
            String resultado = productoCtrl.validar("", "Desc", "100", "5");
            assertNotNull(resultado);
            assertTrue(resultado.toLowerCase().contains("nombre"));
        }

        @Test
        @DisplayName("Descripción vacía → error de campo obligatorio")
        void descripcionVaciaEsInvalida() {
            String resultado = productoCtrl.validar("Playera", "", "100", "5");
            assertNotNull(resultado);
            assertTrue(resultado.toLowerCase().contains("descripci"));
        }

        @Test
        @DisplayName("Precio con texto → error numérico")
        void precioTextoEsInvalido() {
            String resultado = productoCtrl.validar("Playera", "Desc", "abc", "5");
            assertNotNull(resultado);
            assertTrue(resultado.toLowerCase().contains("num") ||
                       resultado.toLowerCase().contains("precio"));
        }

        @Test
        @DisplayName("Precio negativo → error de rango")
        void precioNegativoEsInvalido() {
            String resultado = productoCtrl.validar("Playera", "Desc", "-50", "5");
            assertNotNull(resultado);
        }

        @Test
        @DisplayName("Precio igual a cero → error de rango")
        void precioCeroEsInvalido() {
            String resultado = productoCtrl.validar("Playera", "Desc", "0", "5");
            assertNotNull(resultado);
        }

        @Test
        @DisplayName("Cantidad no numérica → error de validación")
        void cantidadTextoEsInvalida() {
            String resultado = ventaCtrl.validarCantidad("xyz", 10);
            assertNotNull(resultado);
        }

        @Test
        @DisplayName("Cantidad cero → error de rango")
        void cantidadCeroEsInvalida() {
            String resultado = ventaCtrl.validarCantidad("0", 10);
            assertNotNull(resultado);
        }

        @Test
        @DisplayName("Cantidad mayor al stock → error de stock insuficiente")
        void cantidadMayorAlStockEsInvalida() {
            String resultado = ventaCtrl.validarCantidad("100", 5);
            assertNotNull(resultado);
            assertTrue(resultado.toLowerCase().contains("stock"));
        }

        @Test
        @DisplayName("Venta vacía (sin productos) → error de validación")
        void ventaVaciaEsInvalida() {
            Venta venta = new Venta();
            String resultado = ventaCtrl.validarVenta(venta);
            assertNotNull(resultado);
        }

        @Test
        @DisplayName("Todos los campos nulos → error de campo vacío")
        void camposNulosInvalidos() {
            String resultado = productoCtrl.validar(null, null, null, null);
            assertNotNull(resultado);
        }
    }

    // ══════════════════════════════════════════════════════════
    //  CP-03 CASOS LÍMITE
    // ══════════════════════════════════════════════════════════

    @Nested
    @DisplayName("CP-03 │ Casos límite (valores extremos)")
    class CasosLimite {

        @Test
        @DisplayName("Precio máximo permitido (999,999.99) → válido")
        void precioMaximoPermitidoEsValido() {
            String resultado = productoCtrl.validar(
                "Producto Caro", "Desc", "999999.99", "1");
            assertNull(resultado);
        }

        @Test
        @DisplayName("Precio sobre el límite (1,000,000) → inválido")
        void precioSobreLimiteEsInvalido() {
            String resultado = productoCtrl.validar(
                "Producto", "Desc", "1000000", "1");
            assertNotNull(resultado);
        }

        @Test
        @DisplayName("Stock igual a 0 (sin inventario) → válido al registrar producto")
        void stockCeroEsValidoEnProducto() {
            String resultado = productoCtrl.validar(
                "Producto Agotado", "Sin stock", "299.00", "0");
            assertNull(resultado, "Stock 0 es un estado válido para un producto");
        }

        @Test
        @DisplayName("Stock negativo → inválido")
        void stockNegativoEsInvalido() {
            String resultado = productoCtrl.validar(
                "Producto", "Desc", "100", "-1");
            assertNotNull(resultado);
        }

        @Test
        @DisplayName("Cantidad igual al stock disponible → válido (límite exacto)")
        void cantidadIgualAlStockEsValida() {
            String resultado = ventaCtrl.validarCantidad("5", 5);
            assertNull(resultado, "Pedir exactamente el stock disponible es válido");
        }

        @Test
        @DisplayName("Precio mínimo positivo (0.01) → válido")
        void precioMinimoPositivoEsValido() {
            String resultado = productoCtrl.validar(
                "Artículo", "Muy barato", "0.01", "100");
            assertNull(resultado);
        }

        @Test
        @DisplayName("Venta con múltiples productos – totales consistentes")
        void ventaMultipleProductosCalculoConsistente() {
            Producto p1 = new Producto(1, "Playera", "-", 200.00, 10);
            Producto p2 = new Producto(2, "Pantalón", "-", 500.00, 5);

            Venta venta = new Venta();
            venta.agregarDetalle(new DetalleVenta(p1, 3));   // 600
            venta.agregarDetalle(new DetalleVenta(p2, 1));   // 500
            // subtotal = 1100, iva = 176, total = 1276

            assertEquals(1100.00, venta.getSubtotal(), 0.001);
            assertEquals(176.00,  venta.getIva(),      0.001);
            assertEquals(1276.00, venta.getTotal(),    0.001);
        }
    }
}
