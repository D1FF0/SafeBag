package cl.diego.safebag.model;

public class Maleta extends Equipaje implements Asegurable {
    private String tamano;
    private boolean tieneRuedas;

    public Maleta() {
    }

    public Maleta(String codigo, String descripcion, double peso, int horasCustodia, String estado, Cliente cliente, String tamano, boolean tieneRuedas) {
        super(codigo, descripcion, peso, horasCustodia, estado, cliente);
        this.tamano = tamano;
        this.tieneRuedas = tieneRuedas;
    }

    @Override
    public double calcularCosto() {
        double tarifaHora = "Grande".equalsIgnoreCase(tamano) ? 2000.0 : 1500.0;
        return tarifaHora * getHorasCustodia();
    }

    @Override
    public double calcularMontoSeguro() {
        return 50000.0;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        this.tamano = tamano;
    }

    public boolean isTieneRuedas() {
        return tieneRuedas;
    }

    public void setTieneRuedas(boolean tieneRuedas) {
        this.tieneRuedas = tieneRuedas;
    }
}