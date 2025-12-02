package repository;

import models.Factura;

import java.sql.SQLException;
import java.util.List;

public interface FacturaRepository {
    List<Factura> listar() throws SQLException;
    Factura porId(int id) throws SQLException;
    void guardar(Factura factura) throws SQLException; //insertar
    //void eliminar(int id) throws SQLException; //opcional si se permite eliminar la factura
}
