package pe.qhatu.modelo;

public class Rol {

    private int codRol;
    private String nomRol;
    private String descripcion;

    public Rol() {
    }

    public Rol(int codRol, String nomRol, String descripcion) {
        this.codRol = codRol;
        this.nomRol = nomRol;
        this.descripcion = descripcion;
    }

    public int getCodRol() {
        return codRol;
    }

    public void setCodRol(int codRol) {
        this.codRol = codRol;
    }

    public String getNomRol() {
        return nomRol;
    }

    public void setNomRol(String nomRol) {
        this.nomRol = nomRol;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}