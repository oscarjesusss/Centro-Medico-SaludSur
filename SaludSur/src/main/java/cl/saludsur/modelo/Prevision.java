package cl.saludsur.modelo;

import cl.saludsur.excepciones.DatoInvalidoException;


public enum Prevision {
    FONASA(1, "Fonasa", 40),
    ISAPRE(2, "Isapre", 25),
    PARTICULAR(3, "Particular", 0);

    private final int id;
    private final String nombre;
    private final int descuento; // porcentaje

    Prevision(int id, String nombre, int descuento) {
        this.id = id;
        this.nombre = nombre;
        this.descuento = descuento;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public int getDescuento() {
        return descuento;
    }

    public static Prevision desdeId(int id) throws DatoInvalidoException {
        for (Prevision p : values()) {
            if (p.id == id) {
                return p;
            }
        }
        throw new DatoInvalidoException("La prevision con id " + id + " no existe.");
    }

    @Override
    public String toString() {
        return nombre;
    }
}
