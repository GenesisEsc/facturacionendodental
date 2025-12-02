package repository;

import models.Factura;
import models.Cita; // Necesario para la relación
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FacturaRepositoryImpl implements FacturaRepository {

    private Connection conn;

    public FacturaRepositoryImpl(Connection conn) {
        this.conn = conn;
    }

    @Override
    public List<Factura> listar() throws SQLException {
        List<Factura> facturas = new ArrayList<>();
        // Unimos con la tabla citas para traer información si fuera necesario
        String sql = "SELECT f.*, c.motivo FROM facturas f LEFT JOIN citas c ON f.id_cita = c.id_cita ORDER BY f.fecha_emision DESC";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                facturas.add(crearFactura(rs));
            }
        }
        return facturas;
    }

    @Override
    public Factura porId(int id) throws SQLException {
        Factura factura = null;
        String sql = "SELECT * FROM facturas WHERE id_factura = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    factura = crearFactura(rs);
                }
            }
        }
        return factura;
    }

    @Override
    public void guardar(Factura factura) throws SQLException {
        String sqlInsertFactura = "INSERT INTO facturas (id_cita, fecha_emision, identificacion_cliente, nombre_cliente_factura, direccion_cliente, subtotal, monto_iva, total_pagar, metodo_pago) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        // Usaremos DetalleFacturaRepositoryImpl para insertar detalles usando la misma conexión/tx
        boolean oldAutoCommit = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false); // inicio tx

            try (PreparedStatement stmt = conn.prepareStatement(sqlInsertFactura, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, factura.getCita().getIdCita());
                stmt.setTimestamp(2, Timestamp.valueOf(factura.getFechaEmision()));
                stmt.setString(3, factura.getIdentificacionCliente());
                stmt.setString(4, factura.getNombreClienteFactura());
                stmt.setString(5, factura.getDireccionCliente());
                stmt.setBigDecimal(6, factura.getSubtotal());
                stmt.setBigDecimal(7, factura.getMontoIva());
                stmt.setBigDecimal(8, factura.getTotalPagar());
                stmt.setString(9, factura.getMetodoPago());
                stmt.executeUpdate();

                try (ResultSet rsKeys = stmt.getGeneratedKeys()) {
                    if (rsKeys.next()) {
                        int generatedId = rsKeys.getInt(1);
                        factura.setIdFactura(generatedId);
                    } else {
                        throw new SQLException("No se obtuvo id generado para la factura.");
                    }
                }
            }

            // Insertar detalles si vienen
            if (factura instanceof models.Factura) {
                // Aquí asumimos que el Service ya llenó factura con lista de detalles en memory.
                // Si añades un campo List<DetalleFactura> en Factura, úsalo. Sino pasa la lista por parámetro.
            }

            // Si tienes la lista de detalles dentro de Factura (recomiendo):
            // DetalleFacturaRepositoryImpl detalleRepo = new DetalleFacturaRepositoryImpl(conn);
            // detalleRepo.guardar(factura.getDetalles());

            conn.commit();
        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(oldAutoCommit);
        }
    }


    private Factura crearFactura(ResultSet rs) throws SQLException {
        Factura f = new Factura();
        f.setIdFactura(rs.getInt("id_factura"));
        f.setFechaEmision(rs.getTimestamp("fecha_emision").toLocalDateTime());
        f.setIdentificacionCliente(rs.getString("identificacion_cliente"));
        f.setNombreClienteFactura(rs.getString("nombre_cliente_factura"));
        f.setDireccionCliente(rs.getString("direccion_cliente"));
        f.setSubtotal(rs.getBigDecimal("subtotal"));
        f.setMontoIva(rs.getBigDecimal("monto_iva"));
        f.setTotalPagar(rs.getBigDecimal("total_pagar"));
        f.setMetodoPago(rs.getString("metodo_pago"));

        // Mapeo simple de la cita (solo el ID para referencia)
        Cita c = new Cita();
        c.setIdCita(rs.getInt("id_cita"));
        f.setCita(c);

        return f;
    }
}