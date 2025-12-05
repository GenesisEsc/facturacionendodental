package services;

import models.Cita;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface CitaService {
    List<Cita> listar();
    List<Cita> listarHoy();
    Optional<Cita> porId(int id);
    void agendarCita(Cita cita);
    List<Cita> listarPendientesDeFacturacion() throws SQLException;

}