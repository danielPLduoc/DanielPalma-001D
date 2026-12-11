package cl.duoc.BrumaAustral.model;

import java.io.Serializable;
import java.util.List;

public class CafeMolido extends Cafe implements Comportamiento{
    private int cantidadBolsas;
    private String tipoMolienda;
    public CafeMolido(String nombreCafe, String origen, int intensidad, int cantidadBolsas, String tipoMolienda) {
        super(nombreCafe, origen, intensidad);
        this.setCantidadBolsas(cantidadBolsas);
        this.setTipoMolienda(tipoMolienda);
    }

    public int getCantidadBolsas() {
        return cantidadBolsas;
    }

    public void setCantidadBolsas(int cantidadBolsas) {
        if (cantidadBolsas <1 || cantidadBolsas > 20) {
            throw new IllegalArgumentException("la cantidad de bolsas esta fuera de rango (1-20)");
        }
        this.cantidadBolsas = cantidadBolsas;
    }

    public String getTipoMolienda() {

        return tipoMolienda;
    }

    public void setTipoMolienda(String tipoMolienda) {
        if (tipoMolienda != null) {
            List<String> tipos = List.of("espresso", "filtrado", "prensa francesa", "moka");
            boolean existe = tipos.contains(tipoMolienda);
            if (!existe) {
                throw new IllegalArgumentException("El tipo de molienda es invalido");
            }
            else {
                this.tipoMolienda = tipoMolienda;
            }
        }
        else {
            throw new IllegalArgumentException("El tipo de molienda del cafe es vacio=NULL");
        }
    }
    //Café molido: $8.500 por bolsa, más $1.200 por bolsa si usa molienda espresso o $600 por bolsa si es moka (filtrado y prensa francesa sin
    //recargo).
    @Override
    public int valorCalculado() {
        if(tipoMolienda.equals("espresso")) {
            return cantidadBolsas*(8500+1200);
        }
        else if (tipoMolienda.equals("filtrado")) {
            return cantidadBolsas*8500;
        }
        else if (tipoMolienda.equals("prensa francesa")) {
            return cantidadBolsas*8500;
        }
        else return cantidadBolsas*(8500+600);
    }
    @Override
    public String etiquetado() {
        return "ETIQUETA: Café " + getNombreCafe() + " de " + getOrigen() + ". Tipo molienda " + getTipoMolienda() +
                ". Cantidad de bolsas: " + getCantidadBolsas() + "-250g. c/u";
    }
    // aqui vpy a aplicar la logica de que cada 1 bolsa se demore 2 min
    @Override
    public int estimacionPreparacion() {
        return cantidadBolsas*2;
    }


}
