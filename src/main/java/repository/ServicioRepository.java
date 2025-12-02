package repository;

import models.Servicio;
import java.sql.SQLException;
import java.util.List;

public interface ServicioRepository {
    List<Servicio> listar() throws SQLException;
    Servicio porId(int id) throws SQLException;
    // Metodos opcionales para CRUD en caso de necesitar
    void guardar(Servicio servicio) throws SQLException;
    void eliminar(int id) throws SQLException;
}