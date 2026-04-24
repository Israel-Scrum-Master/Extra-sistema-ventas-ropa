package com.ventas.view;

import com.ventas.controller.ProductoController;
import com.ventas.controller.VentaController;
import com.ventas.model.DetalleVenta;
import com.ventas.model.Producto;
import com.ventas.model.Venta;
import com.ventas.database.DatabaseConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Vista principal – Swing
 * Organizada en pestañas:
 *   1. Catálogo de Productos
 *   2. Registrar Producto
 *   3. Nueva Venta
 *   4. Historial de Ventas
 */
public class MainView extends JFrame {

    // ── Colores corporativos ──────────────────────────────────
    private static final Color C_HEADER  = new Color(37, 99, 235);   // azul
    private static final Color C_BTN     = new Color(37, 99, 235);
    private static final Color C_BTN_OK  = new Color(22, 163, 74);   // verde
    private static final Color C_BTN_DEL = new Color(220, 38, 38);   // rojo
    private static final Color C_BG      = new Color(248, 250, 252);
    private static final Color C_WHITE   = Color.WHITE;

    // ── Controladores ─────────────────────────────────────────
    private final ProductoController productoCtrl = new ProductoController();
    private final VentaController    ventaCtrl    = new VentaController();

    // ── Estado de la venta en curso ───────────────────────────
    private final List<DetalleVenta> carritoActual = new ArrayList<>();
    private Venta ventaActual = new Venta();

    // ── Modelos de tabla ──────────────────────────────────────
    private DefaultTableModel modeloCatalogo;
    private DefaultTableModel modeloCarrito;
    private DefaultTableModel modeloHistorial;

    // ── Etiquetas de totales ──────────────────────────────────
    private JLabel lblSubtotal, lblIva, lblTotal;

    // ── Formateador de fecha ──────────────────────────────────
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ══════════════════════════════════════════════════════════
    public MainView() {
        setTitle("Sistema de Ventas de Ropa Israel R. C.");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1024, 680);
        setLocationRelativeTo(null);
        setBackground(C_BG);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(C_BG);
        root.add(crearHeader(), BorderLayout.NORTH);
        root.add(crearTabs(),   BorderLayout.CENTER);

        add(root);
        setVisible(true);

        cargarCatalogo();
        cargarHistorial();
    }


    

    // ══════════════════════════════════════════════════════════
    //  HEADER
    // ══════════════════════════════════════════════════════════
    private JPanel crearHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(C_HEADER);
        p.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel title = new JLabel("Sistema de Ventas de Ropa Israel R. C.");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(C_WHITE);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        

        JLabel sub = new JLabel("Arquitectura MVC  ·  MySQL");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(186, 212, 255));
        sub.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel left = new JPanel(new GridLayout(2, 1));
        left.setBackground(C_HEADER);
        left.add(title);
        left.add(sub);
        p.add(left, BorderLayout.CENTER);
        return p;
    }

    // ══════════════════════════════════════════════════════════
    //  TABS
    // ══════════════════════════════════════════════════════════
    private JTabbedPane crearTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(C_BG);
        Font fuenteConEmojis = new Font("Segoe UI Emoji", Font.PLAIN, 14);
    tabs.setFont(fuenteConEmojis);

        tabs.addTab("📦  Catálogo",           tabCatalogo());
        tabs.addTab("➕  Registrar Producto", tabRegistrarProducto());
        tabs.addTab("🛒  Nueva Venta",        tabNuevaVenta());
        tabs.addTab("📋  Historial",          tabHistorial());

        return tabs;
    }

    // ══════════════════════════════════════════════════════════
    //  TAB 1 – CATÁLOGO
    // ══════════════════════════════════════════════════════════

    private JPanel tabCatalogo() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(16, 16, 16, 16));
        p.setBackground(C_BG);

        String[] cols = {"ID", "Nombre", "Descripción", "Precio ($)", "Stock"};
        modeloCatalogo = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tabla = new JTable(modeloCatalogo);
        estilizarTabla(tabla);

        Font fEmoji = new Font("Segoe UI Emoji", Font.PLAIN, 12);
        
        JButton btnRefresh = boton("🔄  Actualizar", C_BTN);
btnRefresh.setFont(fEmoji); // Esto activa el icono
btnRefresh.addActionListener(e -> cargarCatalogo());

        p.add(new JScrollPane(tabla), BorderLayout.CENTER);
        p.add(btnRefresh, BorderLayout.SOUTH);
        return p;
    }

    // ══════════════════════════════════════════════════════════
    //  TAB 2 – REGISTRAR PRODUCTO
    // ══════════════════════════════════════════════════════════
    private JPanel tabRegistrarProducto() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(C_BG);
        p.setBorder(new EmptyBorder(20, 60, 20, 60));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        JTextField txtNombre      = campo();
        JTextField txtDescripcion = campo();
        JTextField txtPrecio      = campo();
        JTextField txtStock       = campo();
        JLabel     lblMsg         = new JLabel(" ");
        lblMsg.setFont(new Font("Segoe UI", Font.BOLD, 12));

        Object[][] filas = {
            {"Nombre del producto *", txtNombre},
            {"Descripción *",         txtDescripcion},
            {"Precio ($) *",          txtPrecio},
            {"Stock inicial *",       txtStock},
        };

        for (int i = 0; i < filas.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0.3;
            p.add(etiqueta((String) filas[i][0]), gbc);
            gbc.gridx = 1; gbc.weightx = 0.7;
            p.add((Component) filas[i][1], gbc);
        }


        JButton btnGuardar = boton("💾  Guardar Producto", C_BTN_OK);
    btnGuardar.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        btnGuardar.addActionListener(e -> {
            String error = productoCtrl.validar(
                txtNombre.getText(), txtDescripcion.getText(),
                txtPrecio.getText(), txtStock.getText()
            );
            if (error != null) {
                lblMsg.setForeground(C_BTN_DEL);
                lblMsg.setText("✗  " + error);
                return;
            }
            try {
                Producto prod = new Producto(
                    txtNombre.getText().trim(),
                    txtDescripcion.getText().trim(),
                    Double.parseDouble(txtPrecio.getText().trim()),
                    Integer.parseInt(txtStock.getText().trim())
                );
                int id = productoCtrl.registrar(prod);
                lblMsg.setForeground(C_BTN_OK);
                lblMsg.setText("✓  Producto registrado con ID " + id);
                txtNombre.setText(""); txtDescripcion.setText("");
                txtPrecio.setText(""); txtStock.setText("");
                cargarCatalogo();
            } catch (SQLException ex) {
                lblMsg.setForeground(C_BTN_DEL);
                lblMsg.setText("✗  Error BD: " + ex.getMessage());
            }
        });

        gbc.gridx = 0; gbc.gridy = filas.length; gbc.gridwidth = 2;
        p.add(btnGuardar, gbc);
        gbc.gridy = filas.length + 1;
        p.add(lblMsg, gbc);

        return p;
    }

    // ══════════════════════════════════════════════════════════
    //  TAB 3 – NUEVA VENTA
    // ══════════════════════════════════════════════════════════
    private JPanel tabNuevaVenta() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(C_BG);
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        // ── Formulario superior ───────────────────────────────
        JComboBox<String> cbProductos = new JComboBox<>();
        JTextField txtCantidad = campo();
        txtCantidad.setPreferredSize(new Dimension(80, 30));
        JLabel lblMsgVenta = new JLabel(" ");
        lblMsgVenta.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JButton btnCargar = boton("🔄", C_BTN);
        btnCargar.setPreferredSize(new Dimension(50, 30));
        btnCargar.addActionListener(e -> cargarComboProductos(cbProductos));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        form.setBackground(C_BG);
        form.add(etiqueta("Producto:"));
        form.add(cbProductos);
        form.add(btnCargar);
        form.add(etiqueta("Cantidad:"));
        form.add(txtCantidad);

        JButton btnAgregar = boton("➕  Agregar", C_BTN);
        form.add(btnAgregar);
        form.add(lblMsgVenta);

        // ── Tabla carrito ─────────────────────────────────────
        String[] colsC = {"Producto", "Cant.", "Precio Unit.", "Subtotal"};
        modeloCarrito = new DefaultTableModel(colsC, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tablaCarrito = new JTable(modeloCarrito);
        estilizarTabla(tablaCarrito);

        // ── Panel totales ─────────────────────────────────────
        lblSubtotal = new JLabel("$0.00");
        lblIva      = new JLabel("$0.00");
        lblTotal    = new JLabel("$0.00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotal.setForeground(C_BTN);

        JPanel totales = new JPanel(new GridLayout(3, 2, 6, 4));
        totales.setBackground(C_WHITE);
        totales.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)),
            new EmptyBorder(10, 16, 10, 16)));

        totales.add(etiqueta("Subtotal:")); totales.add(lblSubtotal);
        totales.add(etiqueta("IVA (16%):"));    totales.add(lblIva);
        totales.add(etiqueta("TOTAL:"));    totales.add(lblTotal);

        JButton btnConfirmar = boton("✔  Confirmar Venta", C_BTN_OK);
        JButton btnCancelar  = boton("✖  Cancelar",        C_BTN_DEL);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.setBackground(C_BG);
        botones.add(btnCancelar);
        botones.add(btnConfirmar);

        JPanel bottom = new JPanel(new BorderLayout(6, 6));
        bottom.setBackground(C_BG);
        bottom.add(totales, BorderLayout.CENTER);
        bottom.add(botones, BorderLayout.SOUTH);

        root.add(form,                       BorderLayout.NORTH);
        root.add(new JScrollPane(tablaCarrito), BorderLayout.CENTER);
        root.add(bottom,                     BorderLayout.SOUTH);

        // ── Listeners ─────────────────────────────────────────
        cargarComboProductos(cbProductos);

        btnAgregar.addActionListener(e -> {
            String sel = (String) cbProductos.getSelectedItem();
            if (sel == null) { lblMsgVenta.setText("Selecciona un producto."); return; }

            int prodId = Integer.parseInt(sel.split("\\|")[0].trim());
            try {
                Producto prod = productoCtrl.buscarPorId(prodId);
                if (prod == null) { lblMsgVenta.setText("Producto no encontrado."); return; }

                String err = ventaCtrl.validarCantidad(txtCantidad.getText(), prod.getStock());
                if (err != null) {
                    lblMsgVenta.setForeground(C_BTN_DEL);
                    lblMsgVenta.setText("✗ " + err);
                    return;
                }

                int cant = Integer.parseInt(txtCantidad.getText().trim());
                DetalleVenta det = new DetalleVenta(prod, cant);
                carritoActual.add(det);
                ventaActual.agregarDetalle(det);
                actualizarTablaCarrito();
                actualizarTotales();
                lblMsgVenta.setForeground(C_BTN_OK);
                lblMsgVenta.setText("✓ Producto agregado.");
                txtCantidad.setText("");
            } catch (SQLException ex) {
                lblMsgVenta.setForeground(C_BTN_DEL);
                lblMsgVenta.setText("✗ Error: " + ex.getMessage());
            }
        });

        btnConfirmar.addActionListener(e -> {
            String err = ventaCtrl.validarVenta(ventaActual);
            if (err != null) {
                JOptionPane.showMessageDialog(this, err, "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                int vid = ventaCtrl.registrarVenta(ventaActual);
                JOptionPane.showMessageDialog(this,
                    "✓ Venta #" + vid + " registrada.\nTotal: $" + String.format("%.2f", ventaActual.getTotal()),
                    "Venta Exitosa", JOptionPane.INFORMATION_MESSAGE);
                reiniciarVenta();
                actualizarTablaCarrito();
                actualizarTotales();
                cargarCatalogo();
                cargarHistorial();
                lblMsgVenta.setText(" ");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                    "Error al registrar venta: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancelar.addActionListener(e -> {
            if (carritoActual.isEmpty()) return;
            int ok = JOptionPane.showConfirmDialog(this,
                "¿Cancelar la venta en curso?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                reiniciarVenta();
                actualizarTablaCarrito();
                actualizarTotales();
                lblMsgVenta.setText(" ");
            }
        });

        return root;
    }

    // ══════════════════════════════════════════════════════════
    //  TAB 4 – HISTORIAL
    // ══════════════════════════════════════════════════════════
    private JPanel tabHistorial() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(16, 16, 16, 16));
        p.setBackground(C_BG);

        String[] cols = {"ID Venta", "Fecha", "Subtotal ($)", "IVA ($)", "Total ($)"};
        modeloHistorial = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tabla = new JTable(modeloHistorial);
        estilizarTabla(tabla);

        JButton btnRefresh = boton("🔄  Actualizar", C_BTN);
        btnRefresh.addActionListener(e -> cargarHistorial());

        p.add(new JScrollPane(tabla), BorderLayout.CENTER);
        p.add(btnRefresh, BorderLayout.SOUTH);
        return p;
    }

    // ══════════════════════════════════════════════════════════
    //  HELPERS DE DATOS
    // ══════════════════════════════════════════════════════════
    private void cargarCatalogo() {
        modeloCatalogo.setRowCount(0);
        try {
            for (Producto pr : productoCtrl.listarTodos()) {
                modeloCatalogo.addRow(new Object[]{
                    pr.getId(), pr.getNombre(), pr.getDescripcion(),
                    String.format("%.2f", pr.getPrecio()), pr.getStock()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando catálogo: " + e.getMessage());
        }
    }

    private void cargarHistorial() {
        modeloHistorial.setRowCount(0);
        try {
            for (Venta v : ventaCtrl.listarVentas()) {
                modeloHistorial.addRow(new Object[]{
                    v.getId(),
                    v.getFecha().format(FMT),
                    String.format("%.2f", v.getSubtotal()),
                    String.format("%.2f", v.getIva()),
                    String.format("%.2f", v.getTotal())
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error cargando historial: " + e.getMessage());
        }
    }

    private void cargarComboProductos(JComboBox<String> cb) {
        cb.removeAllItems();
        try {
            for (Producto pr : productoCtrl.listarTodos()) {
                cb.addItem(pr.getId() + " | " + pr.getNombre()
                    + "  ($" + String.format("%.2f", pr.getPrecio()) + ") Stock: " + pr.getStock());
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void actualizarTablaCarrito() {
        modeloCarrito.setRowCount(0);
        for (DetalleVenta d : carritoActual) {
            modeloCarrito.addRow(new Object[]{
                d.getProducto().getNombre(),
                d.getCantidad(),
                String.format("$%.2f", d.getPrecioUnitario()),
                String.format("$%.2f", d.getSubtotal())
            });
        }
    }

    private void actualizarTotales() {
        lblSubtotal.setText(String.format("$%.2f", ventaActual.getSubtotal()));
        lblIva.setText(String.format("$%.2f",      ventaActual.getIva()));
        lblTotal.setText(String.format("$%.2f",    ventaActual.getTotal()));
    }

    private void reiniciarVenta() {
        carritoActual.clear();
        ventaActual = new Venta();
    }

    // ══════════════════════════════════════════════════════════
    //  HELPERS DE UI
    // ══════════════════════════════════════════════════════════
    private void estilizarTabla(JTable t) {
        t.setRowHeight(26);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.setGridColor(new Color(226, 232, 240));
        t.setSelectionBackground(new Color(191, 219, 254));
        t.getTableHeader().setOpaque(false);
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                l.setBackground(new Color(0x059669));
                l.setForeground(Color.WHITE);
                l.setFont(new Font("Segoe UI", Font.BOLD, 12));
                l.setOpaque(true);
                return l;
            }
        });
    }

    private JButton boton(String texto, Color fondo) {
        JButton b = new JButton(texto);
        b.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        b.setBackground(fondo);
        b.setForeground(C_WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 18, 8, 18));
        return b;
    }

    private JTextField campo() {
        JTextField f = new JTextField(20);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)),
            new EmptyBorder(4, 8, 4, 8)));
        return f;
    }

    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }

    // ══════════════════════════════════════════════════════════
    //  ENTRY POINT
    // ══════════════════════════════════════════════════════════
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new MainView();
        });

        Runtime.getRuntime().addShutdownHook(new Thread(DatabaseConnection::closeConnection));
    }
}
