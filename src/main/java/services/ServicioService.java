package services;

import models.Servicio;
import java.util.List;
import java.util.Optional;

public interface ServicioService {
    List<Servicio> listar();
    Optional<Servicio> porId(int id);
    void guardar(Servicio servicio);
    void eliminar(int id);
}