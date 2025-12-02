package services;

import models.Servicio;
import repository.ServicioRepository;
import repository.ServicioRepositoryImpl;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ServicioServiceImpl implements ServicioService {

    private ServicioRepository repository;

    public ServicioServiceImpl(Connection conn) {
        this.repository = new ServicioRepositoryImpl(conn);
    }

    @Override
    public List<Servicio> listar() {
        try {
            return repository.listar();
        } catch (SQLException e) {
            throw new ServiceJdbcException("Error al listar servicios: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Servicio> porId(int id) {
        try {
            return Optional.ofNullable(repository.porId(id));
        } catch (SQLException e) {
            throw new ServiceJdbcException("Error al buscar servicio por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public void guardar(Servicio servicio) {
        try {
            repository.guardar(servicio);
        } catch (SQLException e) {
            throw new ServiceJdbcException("Error al guardar servicio: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) {
        try {
            repository.eliminar(id);
        } catch (SQLException e) {
            throw new ServiceJdbcException("Error al eliminar servicio: " + e.getMessage(), e);
        }
    }
}