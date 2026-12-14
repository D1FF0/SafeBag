package cl.diego.safebag.model;

public class Especial extends Equipaje implements Asegurable {
    private String categoria;
    private boolean esFragil;

    public Especial() {
    }

    public Especial(String codigo, String descripcion, double peso, int horasCustodia, String estado, Cliente cliente, String categoria, boolean esFragil) {
        super(codigo, descripcion, peso, horasCustodia, estado, cliente);
        this.categoria = categoria;
        this.esFragil = esFragil;
    }

    @Override
    public double calcularCosto() {
        double base = 2000.0 * getHorasCustodia();
        return esFragil ? base + 3000.0 : base;
    }

    @Override
    public double calcularMontoSeguro() {
        return 80000.0;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public boolean isEsFragil() {
        return esFragil;
    }

    public void setEsFragil(boolean esFragil) {
        this.esFragil = esFragil;
    }
}