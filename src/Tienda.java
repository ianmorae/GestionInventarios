import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Tienda {

    //Clase entidad que representa la tienda en línea.
    //Tiene el inventario de productos (un ArbolProductos), la cola de clientes por atender (una ColaClientes),
    //su propia ubicación y el mapa de ubicaciones (un Grafo) que se usa para calcular las rutas de entrega.

    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    //Atributos.
    private String nombre;
    private ArbolProductos inventario;
    private ColaClientes colaClientes;
    private String ubicacion; //Nombre de la ubicación de la tienda en el mapa (un vértice del Grafo).
    private Grafo mapa;

    //Constructor.

    //Crea una tienda con inventario y cola vacíos, y un mapa que ya trae ubicaciones y conexiones básicas.
    //La ubicación de la tienda se inserta como vértice del mapa.
    public Tienda(String nombre, String ubicacion) {
        this.nombre = nombre;
        this.ubicacion = ubicacion;
        this.inventario = new ArbolProductos();
        this.colaClientes = new ColaClientes();
        this.mapa = new Grafo();
        cargarMapaInicial();
    }

    //Inserta las ubicaciones y conexiones con las que arranca el programa (distancias aproximadas en km).
    private void cargarMapaInicial() {
        mapa.insertarVertice(ubicacion); //La tienda siempre es parte del mapa.
        String[] lugares = {"Escazú", "Santa Ana", "Desamparados", "Curridabat", "Tibás", "Heredia",
                "Alajuela", "Cartago", "Paraíso", "Moravia", "Puntarenas"};
        for (String lugar : lugares) {
            mapa.insertarVertice(lugar);
        }
        mapa.insertarArista(ubicacion, "Escazú", 6.0);
        mapa.insertarArista(ubicacion, "Desamparados", 5.0);
        mapa.insertarArista(ubicacion, "Curridabat", 6.0);
        mapa.insertarArista(ubicacion, "Tibás", 4.0);
        mapa.insertarArista(ubicacion, "Alajuela", 21.0);
        mapa.insertarArista("Escazú", "Santa Ana", 5.0);
        mapa.insertarArista("Santa Ana", "Alajuela", 16.0);
        mapa.insertarArista("Desamparados", "Curridabat", 7.0);
        mapa.insertarArista("Curridabat", "Cartago", 18.0);
        mapa.insertarArista("Cartago", "Paraíso", 8.0);
        mapa.insertarArista("Tibás", "Moravia", 3.0);
        mapa.insertarArista("Tibás", "Heredia", 10.0);
        mapa.insertarArista("Moravia", "Heredia", 12.0);
        mapa.insertarArista("Heredia", "Alajuela", 12.0);
        mapa.insertarArista("Alajuela", "Puntarenas", 85.0);
    }

    //Getters.
    public String getNombre() {
        return nombre;
    }

    public ArbolProductos getInventario() {
        return inventario;
    }

    public ColaClientes getColaClientes() {
        return colaClientes;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public Grafo getMapa() {
        return mapa;
    }

    //Métodos de inventario.

    //Inserta un producto en el inventario. Retorna false si ya existe uno con ese nombre.
    public boolean agregarProducto(Producto producto) {
        return inventario.insertar(producto);
    }

    //Busca un producto del inventario por nombre. Retorna null si no existe.
    public NodoArbol buscarProducto(String nombre) {
        return inventario.buscar(nombre);
    }

    //Elimina un producto del inventario. Retorna el producto eliminado o null si no existe.
    public Producto eliminarProducto(String nombre) {
        return inventario.eliminar(nombre);
    }

    //Métodos de compra.

    //Pasa al carrito del cliente la cantidad indicada de un producto del inventario.
    //En el carrito se guarda una copia del producto con la cantidad comprada, y esa cantidad se
    //descuenta del inventario (queda reservada para el cliente, aunque todavía no lo atiendan).
    //Retorna false si el producto no existe, la cantidad no es válida o no hay suficientes unidades.
    public boolean agregarAlCarrito(Cliente cliente, String nombreProducto, int cantidad) {
        NodoArbol nodo = inventario.buscar(nombreProducto);
        if (nodo == null || cantidad < 1) {
            return false;
        }
        Producto enInventario = nodo.getDato();
        if (cantidad > enInventario.getCantidad()) {
            return false;
        }
        Producto copia = new Producto(enInventario.getNombre(), enInventario.getPrecio(),
                enInventario.getCategoria(), enInventario.getFechaVencimiento(), cantidad);
        cliente.agregarAlCarrito(copia);
        enInventario.setCantidad(enInventario.getCantidad() - cantidad);
        return true;
    }

    //Métodos de la cola de clientes.

    //Agrega un cliente (con su carrito ya lleno) a la cola de atención.
    //Su ubicación se agrega automáticamente como vértice del mapa si todavía no existe.
    public void encolarCliente(Cliente cliente) {
        mapa.insertarVertice(cliente.getUbicacion()); //No hace nada si la ubicación ya estaba en el mapa.
        colaClientes.encolar(cliente);
    }

    //Retorna true si hay clientes esperando.
    public boolean hayClientes() {
        return !colaClientes.estaVacia();
    }

    //Calcula (con Dijkstra) el camino más corto entre la tienda y la ubicación del cliente.
    //Retorna null si la ubicación del cliente está desconectada de la tienda.
    public Ruta calcularRutaEntrega(Cliente cliente) {
        return mapa.calcularRutaMasCorta(ubicacion, cliente.getUbicacion());
    }

    //Retorna true si el siguiente cliente de la cola puede ser atendido, es decir,
    //si su ubicación está conectada con la de la tienda. Retorna false si no hay clientes.
    public boolean puedeAtenderSiguiente() {
        Cliente siguiente = colaClientes.verSiguiente();
        return siguiente != null && calcularRutaEntrega(siguiente) != null;
    }

    //Saca de la cola al cliente que le toca ser atendido (mayor prioridad; si hay empate, el más cercano al frente).
    //Retorna null si no hay clientes o si la ubicación del siguiente cliente está desconectada de la tienda
    //(en ese caso el cliente permanece en la cola).
    public Cliente atenderSiguienteCliente() {
        if (!puedeAtenderSiguiente()) {
            return null;
        }
        return colaClientes.desencolar();
    }

    //Imprime la factura asociada con el carrito del cliente, incluyendo su costo total acumulado
    //y la ruta de entrega más corta (con su distancia) desde la tienda hasta la ubicación del cliente.
    public void imprimirFactura(Cliente cliente, Ruta ruta) {
        System.out.println("\n======================================================================");
        System.out.println("                      FACTURA - " + nombre);
        System.out.println("======================================================================");
        System.out.println("Fecha:   " + LocalDateTime.now().format(FORMATO_FECHA_HORA));
        System.out.println("Cliente: " + cliente.getNombre());
        System.out.println("Tipo:    " + cliente.getTipoCliente() + " (prioridad " + cliente.getPrioridad() + ")");
        System.out.println("Ubicación del cliente: " + cliente.getUbicacion());
        System.out.println("----------------------------------------------------------------------");
        cliente.getCarrito().imprimirReporteCostos();
        System.out.println("----------------------------------------------------------------------");
        System.out.println("RUTA DE ENTREGA (camino más corto, Dijkstra)");
        if (ruta.getCantidadUbicaciones() == 1) {
            System.out.println("La ubicación del cliente es la misma de la tienda, no requiere traslado.");
        } else {
            System.out.println("Camino:    " + ruta);
        }
        System.out.println(String.format("Distancia: %.1f km", ruta.getDistancia()));
        System.out.println("======================================================================");
        System.out.println("               Gracias por su compra en " + nombre + ".");
    }
}
