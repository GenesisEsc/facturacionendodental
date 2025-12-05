package repository;

import models.DetalleFactura;
import java.sql.SQLException;
import java.util.List;

public interface DetalleFacturaRepository {
    void guardar(int idFactura, List<DetalleFactura> detalles) throws SQLException;
    List<DetalleFactura> listarPorFactura(int idFactura) throws SQLException;
}
