package cl.duoc.BrumaAustral.model;

import java.util.List;

public class Capsula extends Cafe implements Comportamiento{
    private int cantidadCapsulas;
    private String compatibilidad;
    public static final List<String>  TIPOSCAPSULA= List.of("Nespresso", "Dolce Gusto", "Compostable Pro");
    public Capsula(String nombreCafe, String origen, int intensidad, int cantidadCapsulas, String compatibilidad) {
        super(nombreCafe, origen, intensidad);
        this.setCantidadCapsulas(cantidadCapsulas);
        this.setCompatibilidad(compatibilidad);
    }

    public int getCantidadCapsulas() {

        return cantidadCapsulas;
    }

    public void setCantidadCapsulas(int cantidadCapsulas) {
        if (cantidadCapsulas < 1 || cantidadCapsulas > 15) {
            throw new IllegalArgumentException("la cantidad de capsulas esta fuera de rango");
        }
        this.cantidadCapsulas = cantidadCapsulas;
    }

    public String getCompatibilidad() {
        return compatibilidad;
    }

    public void setCompatibilidad(String compatibilidad) {
        if (compatibilidad != null) {
            boolean existe = TIPOSCAPSULA.contains(compatibilidad);
            if (!existe) {
                throw new IllegalArgumentException("El tipo de compatibilidad es invalido");
            }
            else {
                this.compatibilidad = compatibilidad;
            }
        }
        else {
            throw new IllegalArgumentException("El tipo de compatibilidad del cafe es vacio=NULL");
        }
    }
    //Cápsulas: $6.200 por caja, más $1.800 por caja si es Compostable Pro o $900 por caja si es Dolce Gusto (Nespresso sin recargo).
    @Override
    public int valorCalculado() {
        if (getCompatibilidad().equals("Nespresso")) {
            return (getCantidadCapsulas()*6200);
        }
        else if (getCompatibilidad().equals("Dolce Gusto")) {
            return (getCantidadCapsulas()*(6200+900));
        }
        else return (getCantidadCapsulas()*(6200+1800));
    }

    @Override
    public String etiquetado() {
        return "ETIQUETA: Café " + getNombreCafe() + " de " + getOrigen()
                + ". compatibilidad " + getCompatibilidad() + ". cantidad de capsulas: " + getCantidadCapsulas() + "-10 uds. c/u";
    }
    // aqui voy a aplicar la logica de que cada caja demore 3 min
    @Override
    public int estimacionPreparacion() {
        return cantidadCapsulas*3;
    }


}
