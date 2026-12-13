package cl.duoc.BrumaAustral.model;

import java.util.List;
public abstract class Cafe {
    private String nombreCafe;
    private String origen;
    private int intensidad;
    // solo se pueden usar estos origenes segun el enunciado
    public static final List<String> ORIGENES = List.of("Colombia", "Brasil", "Etiopía", "Perú", "Guatemala");

    public Cafe(String nombreCafe, String origen, int intensidad) {
        this.setNombreCafe(nombreCafe);
        this.setOrigen(origen);
        this.setIntensidad(intensidad);
    }

    public String getNombreCafe() {
        return nombreCafe;
    }

    public void setNombreCafe(String nombreCafe) {
        if ((nombreCafe == null) || (nombreCafe.length() < 3) || (nombreCafe.length() > 60)) {
            throw new IllegalArgumentException("El nombre del cafe es invalido");
        }
        else {
            this.nombreCafe = nombreCafe;
        }
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        //, origen (Colombia, Brasil, Etiopía, Perú o Guatemala)
        if (origen != null) {
            boolean existe = ORIGENES.contains(origen);
            if (!existe) {
                throw new IllegalArgumentException("El origen del cafe es invalido");
            }
            else {
                this.origen = origen;
            }
        }
        else {
            throw new IllegalArgumentException("El origen del cafe es vacio=NULL");
        }

    }

    public int getIntensidad() {
        return intensidad;
    }

    public void setIntensidad(int intensidad) {
        if(intensidad < 1 || intensidad > 10) {
            throw new IllegalArgumentException("El intensidad del cafe esta fuera de rango");
        }
        else  {
            this.intensidad = intensidad;
        }
    }
    public abstract int valorCalculado();
    @Override
    public String toString() {
        return getClass().getSimpleName() + ": " + getNombreCafe() + " (" + getOrigen() + ") - $"
                + String.format("%,d", valorCalculado());
    }
}
