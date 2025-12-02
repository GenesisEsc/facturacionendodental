package repository;

import models.Servicio;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServicioRepositoryImpl implements ServicioRepository {

    private Connection conn;

    public ServicioRepositoryImpl(Connection conn) {
        this.conn = conn;
    }

    @Override
    public List<Servicio> listar() throws SQLException {
        List<Servicio> servicios = new ArrayList<>();
        // Ordenamos por nombre para que el Select se vea ordenado
        String sql = "SELECT * FROM servicios ORDER BY nombre";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                servicios.add(crearServicio(rs));
            }
        }
        return servicios;
    }

    @Override
    public Servicio porId(int id) throws SQLException {
        Servicio servicio = null;
        String sql = "SELECT * FROM servicios WHERE id_servicio = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    servicio = crearServicio(rs);
                }
            }
        }
        return servicio;
    }

    @Override
    public void guardar(Servicio servicio) throws SQLException {
        String sql;
        if (servicio.getIdServicio() > 0) {
            sql = "UPDATE servicios SET nombre=?, descripcion=?, precio_base=? WHERE id_servicio=?";
        } else {
            sql = "INSERT INTO servicios (nombre, descripcion, precio_base) VALUES (?, ?, ?)";
        }

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, servicio.getNombre());
            stmt.setString(2, servicio.getDescripcion());
            stmt.setBigDecimal(3, servicio.getPrecioBase());

            if (servicio.getIdServicio() > 0) {
                stmt.setInt(4, servicio.getIdServicio());
            }
            stmt.executeUpdate();
        }
    }

    @Override
    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM servicios WHERE id_servicio = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    private Servicio crearServicio(ResultSet rs) throws SQLException {
        Servicio s = new Servicio();
        s.setIdServicio(rs.getInt("id_servicio"));
        s.setNombre(rs.getString("nombre"));
        s.setDescripcion(rs.getString("descripcion"));
        s.setPrecioBase(rs.getBigDecimal("precio_base"));
        return s;
    }
}