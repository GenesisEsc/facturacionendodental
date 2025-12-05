package services;

import models.Factura;
import models.DetalleFactura;
import repository.FacturaRepository;
import repository.FacturaRepositoryImpl;
import repository.DetalleFacturaRepository;
import repository.DetalleFacturaRepositoryImpl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class FacturaServiceImpl implements FacturaService {

    private static final BigDecimal TASA_IVA = new BigDecimal("0.15");

    private final FacturaRepository facturaRepo;
    private final DetalleFacturaRepository detalleRepo;

    public FacturaServiceImpl(Connection conn) {
        this.facturaRepo = new FacturaRepositoryImpl(conn);
        this.detalleRepo = new DetalleFacturaRepositoryImpl(conn);
    }

    @Override
    public List<Factura> listar() {
        try {
            return facturaRepo.listar();
        } catch (SQLException e) {
            throw new ServiceJdbcException("Error al listar facturas", e);
        }
    }

    @Override
    public Optional<Factura> porId(int id) {
        try {
            Factura f = facturaRepo.porId(id);
            if (f != null) {
                // AGREGAMOS ESTO: Cargar los detalles para que salgan en el PDF
                List<DetalleFactura> detalles = detalleRepo.listarPorFactura(id);
                f.setDetalles(detalles);
                return Optional.of(f);
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new ServiceJdbcException("Error al obtener factura", e);
        }
    }

    @Override
    public void calcularTotales(Factura factura) {
        BigDecimal subtotal = BigDecimal.ZERO;

        if (factura.getDetalles() != null) {
            for (DetalleFactura d : factura.getDetalles()) {

                // calcular subtotal del item
                if (d.getSubtotalItem() == null) {
                    BigDecimal cantidad = new BigDecimal(d.getCantidad());
                    BigDecimal sub = d.getPrecioUnitario().multiply(cantidad)
                            .setScale(2, RoundingMode.HALF_UP);
                    d.setSubtotalItem(sub);
                }

                subtotal = subtotal.add(d.getSubtotalItem());
            }
        }

        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal iva = subtotal.multiply(TASA_IVA).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(iva).setScale(2, RoundingMode.HALF_UP);

        factura.setSubtotal(subtotal);
        factura.setMontoIva(iva);
        factura.setTotalPagar(total);
    }

    @Override
    public int guardar(Factura factura) {
        try {
            // 1. Calcular totales antes de guardar
            calcularTotales(factura);

            // 2. Guardar factura (esto devuelve idFactura)
            int idFactura = facturaRepo.guardar(factura);

            // 3. Guardar detalles (usando ese id)
            if (factura.getDetalles() != null && !factura.getDetalles().isEmpty()) {
                detalleRepo.guardar(idFactura, factura.getDetalles());
            }

            // 4. return idFactura → para PDF, redirecciones, etc.
            return idFactura;

        } catch (SQLException e) {
            throw new ServiceJdbcException("Error al guardar factura: " + e.getMessage(), e);
        }
    }
}
