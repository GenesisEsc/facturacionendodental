package services;

import models.Factura;
import repository.FacturaRepository;
import repository.FacturaRepositoryImpl;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class FacturaServiceImpl implements FacturaService {
    // Constante del IVA
    private static final BigDecimal TASA_IVA = new BigDecimal("0.15");
    private FacturaRepository repository;

    public FacturaServiceImpl(Connection conn) {
        this.repository = new FacturaRepositoryImpl(conn);
    }

    @Override
    public List<Factura> listar() {
        try {
            return repository.listar();
        } catch (SQLException e) {
            throw new ServiceJdbcException("Error al listar facturas: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Factura> porId(int id) {
        try {
            return Optional.ofNullable(repository.porId(id));
        } catch (SQLException e) {
            throw new ServiceJdbcException("Error al buscar factura por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public void calcularTotales(Factura factura) {
        if (factura.getDetalles() == null || factura.getDetalles().isEmpty()) {
            factura.setSubtotal(BigDecimal.ZERO);
        } else {
            BigDecimal subtotal = BigDecimal.ZERO;
            for (models.DetalleFactura d : factura.getDetalles()) {
                if (d.getSubtotalItem() == null) {
                    // calcular subtotal_item = precio_unitario * cantidad
                    BigDecimal cantidad = new BigDecimal(d.getCantidad());
                    BigDecimal sub = d.getPrecioUnitario().multiply(cantidad).setScale(2, RoundingMode.HALF_UP);
                    d.setSubtotalItem(sub);
                }
                subtotal = subtotal.add(d.getSubtotalItem());
            }
            factura.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        }

        BigDecimal iva = factura.getSubtotal().multiply(TASA_IVA).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = factura.getSubtotal().add(iva).setScale(2, RoundingMode.HALF_UP);
        factura.setMontoIva(iva);
        factura.setTotalPagar(total);
    }


    @Override
    public void guardar(Factura factura) {
        // ---------------------------------------------------------
        // 1. VALIDACIONES BÁSICAS (Datos requeridos)
        // ---------------------------------------------------------

        // A. Validar objeto nulo
        if (factura == null) {
            throw new ServiceJdbcException("No se puede guardar una factura vacía.");
        }

        // B. Validar Asociación con Cita
        if (factura.getCita() == null || factura.getCita().getIdCita() <= 0) {
            throw new ServiceJdbcException("La factura debe estar asociada a una Cita válida.");
        }

        // C. Validar Datos del Cliente
        if (factura.getIdentificacionCliente() == null || factura.getIdentificacionCliente().trim().isEmpty()) {
            throw new ServiceJdbcException("La cédula o RUC del cliente es obligatoria.");
        }

        if (factura.getIdentificacionCliente().length() < 10) {
            throw new ServiceJdbcException("La identificación del cliente parece incorrecta (muy corta).");
        }

        if (factura.getNombreClienteFactura() == null || factura.getNombreClienteFactura().trim().isEmpty()) {
            throw new ServiceJdbcException("El nombre del cliente es obligatorio para la factura.");
        }

        // ---------------------------------------------------------
        // 2. CÁLCULO AUTOMÁTICO (Lógica de Negocio)
        // ---------------------------------------------------------

        // IMPORTANTE: Aquí llamamos al metodo de la interfaz
        // Esto sobrescribe cualquier valor incorrecto que pudiera venir del JSP
        calcularTotales(factura);

        // ---------------------------------------------------------
        // 3. VALIDACIÓN DE MONTOS (Post-Cálculo)
        // ---------------------------------------------------------

        // D. Validar que la factura no sea cero o negativa
        // Usamos BigDecimal.ZERO para mayor precisión
        if (factura.getTotalPagar() == null || factura.getTotalPagar().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ServiceJdbcException("El total a pagar debe ser mayor a $0.00. Verifique los items agregados.");
        }

        if (factura.getSubtotal() == null || factura.getSubtotal().compareTo(BigDecimal.ZERO) < 0) {
            throw new ServiceJdbcException("El subtotal no puede ser negativo.");
        }

        // E. Validar Metodo de Pago
        if (factura.getMetodoPago() == null || factura.getMetodoPago().trim().isEmpty()) {
            throw new ServiceJdbcException("Debe seleccionar un método de pago.");
        }

        // ---------------------------------------------------------
        // 4. PERSISTENCIA (Ir a la BDD)
        // ---------------------------------------------------------
        try {
            repository.guardar(factura);
        } catch (SQLException e) {
            // Manejo de errores específicos de SQL
            if (e.getMessage().contains("Duplicate entry")) {
                throw new ServiceJdbcException("Esta cita ya ha sido facturada anteriormente.");
            }
            throw new ServiceJdbcException("Error en base de datos al guardar factura: " + e.getMessage(), e);
        }
    }


}