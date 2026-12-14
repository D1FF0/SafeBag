package cl.diego.safebag.model;

public class Cliente {
    private String identificador; // RUT o Pasaporte
    private String nombre;
    private String telefono;

    public Cliente() {
    }

    public Cliente(String identificador, String nombre, String telefono) {
        this.identificador = identificador;
        this.nombre = nombre;
        this.telefono = telefono;
    }

    public String getIdentificador() {
        return identificador;
    }

    public void setIdentificador(String identificador) {
        this.identificador = identificador;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    @Override
    public String toString() {
        return nombre + " (" + identificador + ")";
    }
}