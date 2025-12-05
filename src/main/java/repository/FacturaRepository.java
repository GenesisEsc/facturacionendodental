package repository;

import models.Factura;

import java.sql.SQLException;
import java.util.List;

public interface FacturaRepository {
    List<Factura> listar() throws SQLException;
    Factura porId(int id) throws SQLException;

    int guardar(Factura factura) throws SQLException;
}


