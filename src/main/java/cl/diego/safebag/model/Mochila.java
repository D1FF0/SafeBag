package cl.diego.safebag.model;

public class Mochila extends Equipaje {
    private boolean tieneCandado;
    private int compartimentos;

    public Mochila() {
    }

    public Mochila(String codigo, String descripcion, double peso, int horasCustodia, String estado, Cliente cliente, boolean tieneCandado, int compartimentos) {
        super(codigo, descripcion, peso, horasCustodia, estado, cliente);
        this.tieneCandado = tieneCandado;
        this.compartimentos = compartimentos;
    }

    @Override
    public double calcularCosto() {
        double tarifaHora = tieneCandado ? 800.0 : 1000.0;
        return tarifaHora * getHorasCustodia();
    }

    public boolean isTieneCandado() {
        return tieneCandado;
    }

    public void setTieneCandado(boolean tieneCandado) {
        this.tieneCandado = tieneCandado;
    }

    public int getCompartimentos() {
        return compartimentos;
    }

    public void setCompartimentos(int compartimentos) {
        this.compartimentos = compartimentos;
    }
}