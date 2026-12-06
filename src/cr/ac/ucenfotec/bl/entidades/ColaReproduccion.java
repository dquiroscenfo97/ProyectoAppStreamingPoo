package cr.ac.ucenfotec.bl.entidades;

import java.util.ArrayList;

public class ColaReproduccion {

    // Atributos
    private ArrayList<Cancion> colaDeCanciones;

    // Constructor
    public ColaReproduccion() {
        this.colaDeCanciones = new ArrayList<>();
    }

    // Operaciones
    public boolean agregarCancion(Cancion cancion) {
        if (cancion == null) {
            throw new IllegalArgumentException("No se puede agregar una canción nula a la cola de reproducción.");
        }
        colaDeCanciones.add(cancion); // Usamos add() para compatibilidad universal en Java
        return true;
    }

    public Cancion eliminarSiguiente() {
        if (estaVacia()) {
            return null;
        }
        return colaDeCanciones.remove(0); // remove(0) elimina y retorna el primer elemento
    }

    public Cancion peek() {
        if (estaVacia()) {
            return null;
        }
        return colaDeCanciones.get(0); // get(0) observa el primer elemento sin eliminarlo
    }

    public void limpiarCola() {
        colaDeCanciones.clear();
    }

    // Utilidades
    public boolean estaVacia() {
        return colaDeCanciones.isEmpty();
    }
}