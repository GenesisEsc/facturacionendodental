package models;

import java.math.BigDecimal;

public class DetalleFactura {
    private int idDetalle;
    private String tipoItem; // "SERVICIO" o "PRODUCTO"
    private int cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotalItem;
    private String dienteOZona;

    // Relaciones (Objetos en lugar de IDs)
    private Factura factura;
    private Servicio servicio;
    private Producto producto;

    public DetalleFactura() {
    }

    public DetalleFactura(int idDetalle, String tipoItem, int cantidad, BigDecimal precioUnitario, BigDecimal subtotalItem, String dienteOZona, Factura factura, Servicio servicio, Producto producto) {
        this.idDetalle = idDetalle;
        this.tipoItem = tipoItem;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.subtotalItem = subtotalItem;
        this.dienteOZona = dienteOZona;
        this.factura = factura;
        this.servicio = servicio;
        this.producto = producto;
    }

    // Getters y Setters
    public int getIdDetalle() { return idDetalle; }
    public void setIdDetalle(int idDetalle) { this.idDetalle = idDetalle; }

    public String getTipoItem() { return tipoItem; }
    public void setTipoItem(String tipoItem) { this.tipoItem = tipoItem; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }

    public BigDecimal getSubtotalItem() { return subtotalItem; }
    public void setSubtotalItem(BigDecimal subtotalItem) { this.subtotalItem = subtotalItem; }

    public String getDienteOZona() { return dienteOZona; }
    public void setDienteOZona(String dienteOZona) { this.dienteOZona = dienteOZona; }

    public Factura getFactura() { return factura; }
    public void setFactura(Factura factura) { this.factura = factura; }

    public Servicio getServicio() { return servicio; }
    public void setServicio(Servicio servicio) { this.servicio = servicio; }

    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }
}
