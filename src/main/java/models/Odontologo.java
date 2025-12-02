package models;

public class Odontologo {
    private int idOdontologo;
    private String especialidad;
    private String codigoMedico;
    private Usuario usuario; // Relación con la tabla Usuarios

    public Odontologo() {
    }

    public Odontologo(int idOdontologo, String especialidad, String codigoMedico, Usuario usuario) {
        this.idOdontologo = idOdontologo;
        this.especialidad = especialidad;
        this.codigoMedico = codigoMedico;
        this.usuario = usuario;
    }

    public int getIdOdontologo() { return idOdontologo; }
    public void setIdOdontologo(int idOdontologo) { this.idOdontologo = idOdontologo; }

    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    public String getCodigoMedico() { return codigoMedico; }
    public void setCodigoMedico(String codigoMedico) { this.codigoMedico = codigoMedico; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}
