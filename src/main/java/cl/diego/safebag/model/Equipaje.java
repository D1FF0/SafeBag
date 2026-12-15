package cl.diego.safebag.model;

public abstract class Equipaje {
    private String codigo;
    private String descripcion;
    private double peso;
    private int horasCustodia;
    private String estado;
    private Cliente cliente;

    public Equipaje() {
    }

    public Equipaje(String codigo, String descripcion, double peso, int horasCustodia, String estado, Cliente cliente) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.peso = peso;
        this.horasCustodia = horasCustodia;
        this.estado = estado;
        this.cliente = cliente;
    }

    public abstract double calcularCosto();

    public double calcularCosto(double porcentajeDescuento) {
        double costoBase = calcularCosto();
        if (porcentajeDescuento <= 0) {
            return costoBase;
        }
        return costoBase - (costoBase * (porcentajeDescuento / 100.0));
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public int getHorasCustodia() {
        return horasCustodia;
    }

    public void setHorasCustodia(int horasCustodia) {
        this.horasCustodia = horasCustodia;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }
}