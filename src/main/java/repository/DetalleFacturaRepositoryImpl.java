package repository;

import models.DetalleFactura;
import models.Producto;
import models.Servicio;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class DetalleFacturaRepositoryImpl implements DetalleFacturaRepository {

    private final Connection conn;

    public DetalleFacturaRepositoryImpl(Connection conn) {
        this.conn = conn;
    }

    // Inserta múltiples detalles (usa la misma conexión/tx que llama)
    @Override
    public void guardar(List<DetalleFactura> detalles) throws SQLException {
        String sql = "INSERT INTO detalles_factura (id_factura, id_servicio, id_producto, tipo_item, cantidad, precio_unitario, subtotal_item, diente_o_zona) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (DetalleFactura d : detalles) {
                stmt.setInt(1, d.getFactura().getIdFactura());
                if (d.getServicio() != null && d.getServicio().getIdServicio() > 0) {
                    stmt.setInt(2, d.getServicio().getIdServicio());
                } else {
                    stmt.setNull(2, Types.INTEGER);
                }
                if (d.getProducto() != null && d.getProducto().getIdProducto() > 0) {
                    stmt.setInt(3, d.getProducto().getIdProducto());
                } else {
                    stmt.setNull(3, Types.INTEGER);
                }
                stmt.setString(4, d.getTipoItem()); // "Servicio" o "Producto"
                stmt.setInt(5, d.getCantidad());
                stmt.setBigDecimal(6, d.getPrecioUnitario());
                stmt.setBigDecimal(7, d.getSubtotalItem());
                if (d.getDienteOZona() != null) stmt.setString(8, d.getDienteOZona());
                else stmt.setNull(8, Types.VARCHAR);
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    @Override
    public List<DetalleFactura> listarPorFactura(int idFactura) throws SQLException {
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
                    d.setIdDetalle(rs.getInt("id_detalle"));
                    d.setTipoItem(rs.getString("tipo_item"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
                    d.setSubtotalItem(rs.getBigDecimal("subtotal_item"));
                    d.setDienteOZona(rs.getString("diente_o_zona"));
                    // cargar objeto servicio/producto si existe (solo campos útiles)
                    int idServ = rs.getInt("id_servicio");
                    if (!rs.wasNull()) {
                        Servicio s = new Servicio();
                        s.setIdServicio(idServ);
                        s.setNombre(rs.getString("s_nombre"));
                        d.setServicio(s);
                    }
                    int idProd = rs.getInt("id_producto");
                    if (!rs.wasNull()) {
                        Producto p = new Producto();
                        p.setIdProducto(idProd);
                        p.setNombre(rs.getString("p_nombre"));
                        d.setProducto(p);
                    }
                    lista.add(d);
                }
            }
        }
        return lista;
    }
}
