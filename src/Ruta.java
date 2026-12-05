public class Ruta {

    //Clase entidad que representa el resultado de buscar un camino en el grafo:
    //la secuencia de ubicaciones por las que se pasa (en orden) y la distancia total recorrida.

    //Atributos.
    private String[] camino;
    private double distancia;

    //Constructor.
    public Ruta(String[] camino, double distancia) {
        this.camino = camino;
        this.distancia = distancia;
    }

    //Getters.
    public String[] getCamino() {
        return camino;
    }

    public double getDistancia() {
        return distancia;
    }

    //Retorna la cantidad de ubicaciones que tiene el camino (incluye origen y destino).
    public int getCantidadUbicaciones() {
        return camino.length;
    }

    //Retorna el camino en una sola línea, ej. "San José -> Cartago -> Paraíso".
    @Override
    public String toString() {
        String texto = "";
        for (int i = 0; i < camino.length; i++) {
            if (i > 0) {
                texto += " -> ";
            }
            texto += camino[i];
        }
        return texto;
    }
}
