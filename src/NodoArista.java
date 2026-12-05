public class NodoArista {

    //Clase nodo para la lista de adyacencia del grafo.
    //Representa una conexión (arista) desde un vértice hacia un vértice destino, con su peso (distancia en km).
    //El último atributo es de la misma clase y representa la siguiente arista del mismo vértice de origen.

    //Atributos.
    private NodoVertice destino;
    private double peso;
    private NodoArista siguiente;

    //Constructor.

    //Crea una arista hacia el destino con el peso indicado. Al crearse no apunta a otra arista.
    public NodoArista(NodoVertice destino, double peso) {
        this.destino = destino;
        this.peso = peso;
        this.siguiente = null;
    }

    //Getters y setters.
    public NodoVertice getDestino() {
        return destino;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public NodoArista getSiguiente() {
        return siguiente;
    }

    public void setSiguiente(NodoArista siguiente) {
        this.siguiente = siguiente;
    }
}
