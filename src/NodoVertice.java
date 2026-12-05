public class NodoVertice {

    //Clase nodo para el grafo de ubicaciones.
    //Cada vértice guarda el nombre de una ubicación, la lista de aristas que salen de él
    //y la referencia al siguiente vértice del grafo (los vértices también forman una lista enlazada).

    //Atributos.
    private String ubicacion;
    private NodoArista primeraArista;
    private NodoVertice siguiente;

    //Constructor.

    //Crea un vértice sin aristas y sin siguiente.
    public NodoVertice(String ubicacion) {
        this.ubicacion = ubicacion;
        this.primeraArista = null;
        this.siguiente = null;
    }

    //Getters y setters.
    public String getUbicacion() {
        return ubicacion;
    }

    public NodoArista getPrimeraArista() {
        return primeraArista;
    }

    public void setPrimeraArista(NodoArista primeraArista) {
        this.primeraArista = primeraArista;
    }

    public NodoVertice getSiguiente() {
        return siguiente;
    }

    public void setSiguiente(NodoVertice siguiente) {
        this.siguiente = siguiente;
    }

    @Override
    public String toString() {
        return ubicacion;
    }
}
