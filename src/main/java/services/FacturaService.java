package services;

import models.Factura;
import java.util.List;
import java.util.Optional;

public interface FacturaService {
    List<Factura> listar();
    Optional<Factura> porId(int id);
    int guardar(Factura factura);
    void calcularTotales(Factura factura);
}
