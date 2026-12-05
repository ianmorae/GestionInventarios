public class Grafo {

    //Clase estructura: grafo ponderado y no dirigido que representa el mapa de ubicaciones.
    //Se implementa con listas de adyacencia: los vértices forman una lista enlazada y cada vértice
    //tiene su propia lista enlazada de aristas. Los pesos son distancias en kilómetros; son estáticos
    //y valen igual en ambas direcciones, por lo que cada conexión se guarda como dos aristas (ida y vuelta).

    //Atributos.
    private NodoVertice primerVertice;
    private int cantidadVertices;
    private int cantidadAristas; //Cada conexión cuenta una sola vez (no una por dirección).

    //Constructor.

    //Crea un grafo vacío.
    public Grafo() {
        this.primerVertice = null;
        this.cantidadVertices = 0;
        this.cantidadAristas = 0;
    }

    //Getters.
    public NodoVertice getPrimerVertice() {
        return primerVertice;
    }

    public int getCantidadVertices() {
        return cantidadVertices;
    }

    public int getCantidadAristas() {
        return cantidadAristas;
    }

    //Métodos de consulta.

    //Busca un vértice por el nombre de su ubicación (sin importar mayúsculas). Retorna null si no existe.
    public NodoVertice buscarVertice(String ubicacion) {
        NodoVertice nodoTemp = primerVertice;
        while (nodoTemp != null && !nodoTemp.getUbicacion().equalsIgnoreCase(ubicacion)) {
            nodoTemp = nodoTemp.getSiguiente();
        }
        return nodoTemp;
    }

    //Retorna true si existe un vértice con esa ubicación.
    public boolean existeVertice(String ubicacion) {
        return buscarVertice(ubicacion) != null;
    }

    //Busca la arista que va de un vértice a otro. Retorna null si no están conectados directamente.
    private NodoArista buscarArista(NodoVertice origen, NodoVertice destino) {
        NodoArista aristaTemp = origen.getPrimeraArista();
        while (aristaTemp != null && aristaTemp.getDestino() != destino) {
            aristaTemp = aristaTemp.getSiguiente();
        }
        return aristaTemp;
    }

    //Retorna true si las dos ubicaciones existen y están unidas directamente por una arista.
    public boolean existeArista(String ubicacionA, String ubicacionB) {
        NodoVertice a = buscarVertice(ubicacionA);
        NodoVertice b = buscarVertice(ubicacionB);
        return a != null && b != null && buscarArista(a, b) != null;
    }

    //Métodos de inserción.

    //Inserta un nuevo vértice al final de la lista de vértices.
    //Retorna false si la ubicación ya existe o si el nombre viene vacío.
    public boolean insertarVertice(String ubicacion) {
        if (ubicacion == null || ubicacion.trim().isEmpty() || existeVertice(ubicacion.trim())) {
            return false;
        }
        NodoVertice nuevoVertice = new NodoVertice(ubicacion.trim());
        if (primerVertice == null) {
            primerVertice = nuevoVertice;
        } else {
            NodoVertice nodoTemp = primerVertice;
            while (nodoTemp.getSiguiente() != null) {
                nodoTemp = nodoTemp.getSiguiente();
            }
            nodoTemp.setSiguiente(nuevoVertice);
        }
        cantidadVertices++;
        return true;
    }

    //Inserta una arista no dirigida entre dos ubicaciones, con la distancia indicada (en km).
    //Retorna false si alguna ubicación no existe, si son la misma, si la distancia no es mayor a 0
    //(o es infinita) o si ya hay una arista entre ellas.
    public boolean insertarArista(String ubicacionA, String ubicacionB, double peso) {
        NodoVertice a = buscarVertice(ubicacionA);
        NodoVertice b = buscarVertice(ubicacionB);
        if (a == null || b == null || a == b || peso <= 0 || Double.isInfinite(peso) || buscarArista(a, b) != null) {
            return false;
        }
        agregarAristaAlFinal(a, new NodoArista(b, peso));
        agregarAristaAlFinal(b, new NodoArista(a, peso)); //Misma distancia en la otra dirección.
        cantidadAristas++;
        return true;
    }

    //Agrega una arista al final de la lista de aristas de un vértice.
    private void agregarAristaAlFinal(NodoVertice vertice, NodoArista nuevaArista) {
        if (vertice.getPrimeraArista() == null) {
            vertice.setPrimeraArista(nuevaArista);
            return;
        }
        NodoArista aristaTemp = vertice.getPrimeraArista();
        while (aristaTemp.getSiguiente() != null) {
            aristaTemp = aristaTemp.getSiguiente();
        }
        aristaTemp.setSiguiente(nuevaArista);
    }

    //Algoritmo de Dijkstra.

    //Calcula el camino más corto entre dos ubicaciones con el algoritmo de Dijkstra.
    //Retorna la Ruta (camino y distancia total), o null si alguna ubicación no existe
    //o si no hay ningún camino que las una (están desconectadas).
    public Ruta calcularRutaMasCorta(String ubicacionOrigen, String ubicacionDestino) {
        NodoVertice origen = buscarVertice(ubicacionOrigen);
        NodoVertice destino = buscarVertice(ubicacionDestino);
        if (origen == null || destino == null) {
            return null;
        }

        //Se copian los vértices a un arreglo para poder identificarlos por posición.
        NodoVertice[] vertices = new NodoVertice[cantidadVertices];
        NodoVertice nodoTemp = primerVertice;
        for (int i = 0; i < cantidadVertices; i++) {
            vertices[i] = nodoTemp;
            nodoTemp = nodoTemp.getSiguiente();
        }
        int indiceOrigen = buscarIndice(vertices, origen);
        int indiceDestino = buscarIndice(vertices, destino);

        //distancia[i]: mejor distancia conocida desde el origen hasta el vértice i.
        //previo[i]: vértice anterior a i en el mejor camino conocido (-1 si aún no hay).
        double[] distancia = new double[cantidadVertices];
        int[] previo = new int[cantidadVertices];
        boolean[] visitado = new boolean[cantidadVertices];
        for (int i = 0; i < cantidadVertices; i++) {
            distancia[i] = Double.POSITIVE_INFINITY;
            previo[i] = -1;
        }
        distancia[indiceOrigen] = 0;

        for (int paso = 0; paso < cantidadVertices; paso++) {
            //Se elige el vértice no visitado con la menor distancia conocida.
            int actual = -1;
            for (int i = 0; i < cantidadVertices; i++) {
                if (!visitado[i] && distancia[i] != Double.POSITIVE_INFINITY
                        && (actual == -1 || distancia[i] < distancia[actual])) {
                    actual = i;
                }
            }
            //Si no queda ninguno alcanzable, el resto del grafo está desconectado del origen.
            if (actual == -1) {
                break;
            }
            visitado[actual] = true;
            if (actual == indiceDestino) {
                break; //Ya se encontró la distancia mínima al destino.
            }
            //Se relajan las aristas que salen del vértice elegido.
            NodoArista aristaTemp = vertices[actual].getPrimeraArista();
            while (aristaTemp != null) {
                int vecino = buscarIndice(vertices, aristaTemp.getDestino());
                double nuevaDistancia = distancia[actual] + aristaTemp.getPeso();
                if (!visitado[vecino] && nuevaDistancia < distancia[vecino]) {
                    distancia[vecino] = nuevaDistancia;
                    previo[vecino] = actual;
                }
                aristaTemp = aristaTemp.getSiguiente();
            }
        }

        if (distancia[indiceDestino] == Double.POSITIVE_INFINITY) {
            return null; //No existe camino.
        }

        //Se reconstruye el camino yendo del destino hacia el origen a través de previo[].
        int longitud = 0;
        for (int i = indiceDestino; i != -1; i = previo[i]) {
            longitud++;
        }
        String[] camino = new String[longitud];
        int posicion = longitud - 1;
        for (int i = indiceDestino; i != -1; i = previo[i]) {
            camino[posicion] = vertices[i].getUbicacion();
            posicion--;
        }
        return new Ruta(camino, distancia[indiceDestino]);
    }

    //Retorna true si existe al menos un camino entre las dos ubicaciones.
    public boolean estanConectadas(String ubicacionA, String ubicacionB) {
        return calcularRutaMasCorta(ubicacionA, ubicacionB) != null;
    }

    //Retorna la posición del vértice dentro del arreglo (usa igualdad de referencia).
    private int buscarIndice(NodoVertice[] vertices, NodoVertice buscado) {
        for (int i = 0; i < vertices.length; i++) {
            if (vertices[i] == buscado) {
                return i;
            }
        }
        return -1;
    }

    //Métodos de recorrido.

    //Imprime solo los nombres de las ubicaciones del mapa.
    public void mostrarUbicaciones() {
        if (primerVertice == null) {
            System.out.println("El mapa no tiene ubicaciones.");
            return;
        }
        NodoVertice nodoTemp = primerVertice;
        int posicion = 1;
        while (nodoTemp != null) {
            System.out.println("   " + posicion + ". " + nodoTemp.getUbicacion());
            nodoTemp = nodoTemp.getSiguiente();
            posicion++;
        }
    }

    //Imprime cada ubicación con las ubicaciones a las que está conectada y la distancia de cada conexión.
    public void mostrarMapa() {
        if (primerVertice == null) {
            System.out.println("El mapa no tiene ubicaciones.");
            return;
        }
        NodoVertice nodoTemp = primerVertice;
        while (nodoTemp != null) {
            String conexiones = "";
            NodoArista aristaTemp = nodoTemp.getPrimeraArista();
            while (aristaTemp != null) {
                if (!conexiones.isEmpty()) {
                    conexiones += ", ";
                }
                conexiones += String.format("%s (%.1f km)", aristaTemp.getDestino().getUbicacion(), aristaTemp.getPeso());
                aristaTemp = aristaTemp.getSiguiente();
            }
            if (conexiones.isEmpty()) {
                conexiones = "(sin conexiones)";
            }
            System.out.println("- " + nodoTemp.getUbicacion() + ": " + conexiones);
            nodoTemp = nodoTemp.getSiguiente();
        }
    }
}
