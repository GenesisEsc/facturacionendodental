package repository;

import models.DetalleFactura;
import models.Producto;
import models.Servicio;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

/*
 * Implementación del repositorio para gestionar los detalles (ítems) de la factura.
 * Se encarga de guardar la lista de productos/servicios y de recuperarlos.
 */
public class DetalleFacturaRepositoryImpl implements DetalleFacturaRepository {

    // Usamos 'final' para asegurar que la conexión no cambie una vez inyectada
    private final Connection conn;

    // Inyección de dependencia: Recibimos la conexión abierta desde el Service/Filtro
    // para mantener la integridad de la transacción.
    public DetalleFacturaRepositoryImpl(Connection conn) {
        this.conn = conn;
    }

    /*
     * Guarda una lista completa de detalles en la base de datos.
     * Utiliza 'Batch Processing' (procesamiento por lotes) para eficiencia:
     * en lugar de hacer 10 inserts individuales, envía 1 paquete con 10 inserts.
     */
    @Override
    public void guardar(int idFactura, List<DetalleFactura> detalles) throws SQLException {
        String sql = "INSERT INTO detalles_factura (id_factura, id_servicio, id_producto, tipo_item, cantidad, precio_unitario, subtotal_item, diente_o_zona) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            // Recorremos cada ítem que estaba en la tabla de facturación del JSP
            for (DetalleFactura d : detalles) {

                // 1. Vinculamos con el ID de la factura padre
                stmt.setInt(1, idFactura);

                // 2. Lógica para diferenciar Servicio vs Producto
                // Si el objeto Servicio existe y tiene ID, lo guardamos. Si no, mandamos NULL a la BDD.
                if (d.getServicio() != null && d.getServicio().getIdServicio() > 0) {
                    stmt.setInt(2, d.getServicio().getIdServicio());
                } else {
                    stmt.setNull(2, Types.INTEGER);
                }

                // Lo mismo para Producto. Solo uno de los dos (2 o 3) debería tener valor.
                if (d.getProducto() != null && d.getProducto().getIdProducto() > 0) {
                    stmt.setInt(3, d.getProducto().getIdProducto());
                } else {
                    stmt.setNull(3, Types.INTEGER);
                }

                // 3. Guardamos el resto de datos operativos
                stmt.setString(4, d.getTipoItem()); // Guardamos el texto "Servicio" o "Producto"
                stmt.setInt(5, d.getCantidad());
                stmt.setBigDecimal(6, d.getPrecioUnitario());
                stmt.setBigDecimal(7, d.getSubtotalItem());

                // 4. Guardamos la zona dental (puede ser null si es un producto genérico)
                if (d.getDienteOZona() != null) {
                    stmt.setString(8, d.getDienteOZona());
                } else {
                    stmt.setNull(8, Types.VARCHAR);
                }

                // Agregamos esta fila al "paquete" (batch)
                stmt.addBatch();
            }

            // Ejecutamos todas las inserciones de una sola vez
            stmt.executeBatch();
        }
    }

    /*
     * Recupera todos los items de una factura específica.
     * Útil para re-imprimir una factura o ver el historial.
     */
    @Override
    public List<DetalleFactura> listarPorFactura(int idFactura) throws SQLException {
        // Usamos LEFT JOIN para traer los nombres de los servicios/productos en la misma consulta
        // Así evitamos tener que hacer consultas extra por cada fila.
        String sql = "SELECT df.*, s.nombre AS s_nombre, p.nombre AS p_nombre FROM detalles_factura df " +
                "LEFT JOIN servicios s ON df.id_servicio = s.id_servicio " +
                "LEFT JOIN productos p ON df.id_producto = p.id_producto " +
                "WHERE df.id_factura = ?";

        List<DetalleFactura> lista = new ArrayList<>();

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idFactura);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    DetalleFactura d = new DetalleFactura();
                    // Mapeamos los datos básicos de la tabla detalle
                    d.setIdDetalle(rs.getInt("id_detalle"));
                    d.setTipoItem(rs.getString("tipo_item"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
                    d.setSubtotalItem(rs.getBigDecimal("subtotal_item"));
                    d.setDienteOZona(rs.getString("diente_o_zona"));

                    // Lógica para reconstruir el objeto Servicio si existe en esta fila
                    int idServ = rs.getInt("id_servicio");
                    if (!rs.wasNull()) { // Si id_servicio NO es null en la BDD
                        Servicio s = new Servicio();
                        s.setIdServicio(idServ);
                        s.setNombre(rs.getString("s_nombre")); // Asignamos el nombre que trajimos con el JOIN
                        d.setServicio(s);
                    }

                    // Lógica para reconstruir el objeto Producto si existe
                    int idProd = rs.getInt("id_producto");
                    if (!rs.wasNull()) { // Si id_producto NO es null
                        Producto p = new Producto();
                        p.setIdProducto(idProd);
                        p.setNombre(rs.getString("p_nombre")); // Asignamos el nombre
                        d.setProducto(p);
                    }

                    lista.add(d);
                }
            }
        }
        return lista;
    }
}