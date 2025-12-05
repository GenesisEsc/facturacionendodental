package models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class Factura {
    private int idFactura;
    private LocalDateTime fechaEmision;
    private String identificacionCliente;
    private String nombreClienteFactura;
    private String direccionCliente;
    private BigDecimal subtotal;
    private BigDecimal montoIva;
    private BigDecimal totalPagar;
    private String metodoPago;
    private Cita cita; // Relación: La factura pertenece a una Cita
    private List<DetalleFactura> detalles; // + getters/setters


    public Factura() {
    }

    public Factura(int idFactura, LocalDateTime fechaEmision, String identificacionCliente, String nombreClienteFactura, String direccionCliente, BigDecimal subtotal, BigDecimal montoIva, BigDecimal totalPagar, String metodoPago, Cita cita) {
        this.idFactura = idFactura;
        this.fechaEmision = fechaEmision;
        this.identificacionCliente = identificacionCliente;
        this.nombreClienteFactura = nombreClienteFactura;
        this.direccionCliente = direccionCliente;
        this.subtotal = subtotal;
        this.montoIva = montoIva;
        this.totalPagar = totalPagar;
        this.metodoPago = metodoPago;
        this.cita = cita;
    }

    // Getters y Setters
    public int getIdFactura() { return idFactura; }
    public void setIdFactura(int idFactura) { this.idFactura = idFactura; }

    public LocalDateTime getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDateTime fechaEmision) { this.fechaEmision = fechaEmision; }

    public String getIdentificacionCliente() { return identificacionCliente; }
    public void setIdentificacionCliente(String identificacionCliente) { this.identificacionCliente = identificacionCliente; }

    public String getNombreClienteFactura() { return nombreClienteFactura; }
    public void setNombreClienteFactura(String nombreClienteFactura) { this.nombreClienteFactura = nombreClienteFactura; }

    public String getDireccionCliente() { return direccionCliente; }
    public void setDireccionCliente(String direccionCliente) { this.direccionCliente = direccionCliente; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public BigDecimal getMontoIva() { return montoIva; }
    public void setMontoIva(BigDecimal montoIva) { this.montoIva = montoIva; }

    public BigDecimal getTotalPagar() { return totalPagar; }
    public void setTotalPagar(BigDecimal totalPagar) { this.totalPagar = totalPagar; }

    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }

    public Cita getCita() { return cita; }
    public void setCita(Cita cita) { this.cita = cita; }

    //agrego una lista para almacenar los objetos detallefactura
    public List<DetalleFactura> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleFactura> detalles) {
        this.detalles = detalles;
    }

}