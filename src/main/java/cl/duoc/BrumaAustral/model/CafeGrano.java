package cl.duoc.BrumaAustral.model;

import java.util.List;

public class CafeGrano extends Cafe implements Comportamiento {
    private String nivelTueste;
    private int pesoEnGramos;
    public static final List<String>  TIPOSTUESTE= List.of("claro", "medio", "oscuro");
    public CafeGrano(String nombreCafe, String origen, int intensidad, String nivelTueste, int pesoEnGramos) {
        super(nombreCafe, origen, intensidad);
        this.setNivelTueste(nivelTueste);
        this.setPesoEnGramos(pesoEnGramos);
    }

    public String getNivelTueste() {
        return nivelTueste;
    }

    public void setNivelTueste(String nivelTueste) {
        if (nivelTueste != null) {
            boolean existe = TIPOSTUESTE.contains(nivelTueste);
            if (!existe) {
                throw new IllegalArgumentException("El tipo de tueste del cafe es invalido");
            }
            else {
                this.nivelTueste = nivelTueste;
            }
        }
        else {
            throw new IllegalArgumentException("El origen del cafe es vacio=NULL");
        }
    }

    public int getPesoEnGramos() {
        return pesoEnGramos;
    }

    public void setPesoEnGramos(int pesoEnGramos) {
        if (pesoEnGramos < 250 || pesoEnGramos > 5000) {
            throw new IllegalArgumentException("El peso esta fuera de rango");
        }
        this.pesoEnGramos = pesoEnGramos;
    }
    //Café en grano: $32 por gramo, más $1.500 si el tueste es oscuro o $1.000 si es claro (tueste medio sin recargo).
    @Override
    public int valorCalculado() {
        if (getNivelTueste().equals("oscuro")) {
            return (getPesoEnGramos()*32)+1500;
        }
        else if (getNivelTueste().equals("claro")) {
            return (getPesoEnGramos()*32)+1000;
        }
        else return getPesoEnGramos()*32;
    }
    // en el enunciado no especifica que debo poner en el etiquetado pero supongo que la descripcion
    @Override
    public String etiquetado() {
        return "ETIQUETA: Café " + getNombreCafe() + " de " + getOrigen() + ". Tueste " + getNivelTueste() +
                ". Peso: " + getPesoEnGramos() + "g." ;
    }
    // nuevamente no se especifica correctamente en el enunciado por lo que la logica la voy inventar
    // como (peso/100) * 3 osea que por cada 100 gramos se demore 3 min si no llega a cien por defecto demora 3 min
    @Override
    public int estimacionPreparacion() {
        if (getPesoEnGramos()>100){
            return (getPesoEnGramos()/100)*3;
        }
        return 3;
    }
    // voy a aplicar esta logica en el resto de tipos de cafe


}
