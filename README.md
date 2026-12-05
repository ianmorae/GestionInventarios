# GestionInventarios: TechZone CR

Versión final (avance final) de la **Aplicación de gestión de inventarios** del curso **SOFT-10 Estructuras de Datos**, Universidad CENFOTEC.

Sistema de consola en Java para gestionar los productos de **TechZone CR**, una tienda ficticia de tecnología. Todas las estructuras de datos están implementadas desde cero:

- **Inventario de la tienda:** árbol binario de búsqueda (`ArbolProductos`), con el nombre del producto como llave.
- **Carrito de cada cliente:** lista enlazada simple (`ListaProductos`, del primer avance).
- **Clientes en espera:** cola de prioridad (`ColaClientes`).
- **Mapa de entregas:** grafo ponderado y no dirigido (`Grafo`) con listas de adyacencia; el camino más corto de entrega se calcula con el algoritmo de **Dijkstra**.

## Integrantes

| Integrante | Primer avance | Segundo avance | Avance final |
|---|---|---|---|
| Ian Aarón Mora Espinoza | Clases `Producto` y `Nodo`, estructura del proyecto, menú de consola (`Main`) | Clases `NodoArbol` y `ArbolProductos` (inventario), README | Clases `NodoVertice` y `NodoArista` (nodos del grafo), README |
| Ian Alberto Gómez Ramírez | Inserción, búsqueda y recorrido de `ListaProductos` | Clase `Cliente` y su carrito, costo total de `ListaProductos` | Clases `Grafo` (inserción y algoritmo de Dijkstra) y `Ruta` |
| Kendall Adolfo Segura Arias | Modificación, eliminación y reporte de costos de `ListaProductos` | Clases `NodoCliente` y `ColaClientes` (cola de prioridad) | Ubicación de `Cliente` y `Tienda`, mapa inicial, ruta de entrega en la factura |
| Luis Alonso Agüero Suárez | — | Clase `Tienda` (compra y factura) y menú del segundo avance (`Main`) | Menú del avance final (`Main`): mapa, conexiones y atención con ruta |

Las versiones anteriores quedan guardadas en los tags [`primer-avance`](https://github.com/ianmorae/GestionInventarios/tree/primer-avance) y [`segundo-avance`](https://github.com/ianmorae/GestionInventarios/tree/segundo-avance).

## Estructura del proyecto

```
GestionInventarios/
├── imagenes/                Imágenes de los productos
└── src/
    ├── Producto.java        Entidad: datos de cada producto
    ├── Nodo.java            Nodo de la lista enlazada (producto + siguiente)
    ├── ListaProductos.java  Lista enlazada simple; se usa como carrito de cada cliente
    ├── NodoArbol.java       Nodo del árbol (producto + hijo izquierdo y derecho)
    ├── ArbolProductos.java  Árbol binario de búsqueda; es el inventario de la tienda
    ├── Cliente.java         Entidad: nombre, prioridad (1 a 3) y carrito
    ├── NodoCliente.java     Nodo de la cola (cliente + siguiente)
    ├── ColaClientes.java    Cola de prioridad de clientes
    ├── NodoVertice.java     Vértice del grafo (ubicación + lista de aristas + siguiente vértice)
    ├── NodoArista.java      Arista del grafo (vértice destino + distancia en km + siguiente arista)
    ├── Grafo.java           Grafo ponderado no dirigido; inserción de vértices/aristas y Dijkstra
    ├── Ruta.java            Resultado de Dijkstra: camino (ubicaciones en orden) y distancia total
    ├── Tienda.java          Entidad: ubicación + inventario + cola de clientes + mapa + factura
    └── Main.java            Menú de consola y rutina main()
```

## Funcionalidades

- Insertar productos al inventario (árbol), con imagen opcional desde la carpeta `imagenes/`
- Mostrar el inventario en orden alfabético (recorrido inorden), buscar y eliminar productos
- Insertar un cliente en la cola: se elige su prioridad y se llena su carrito con productos del inventario
- Mostrar la cola de clientes, indicando quién será el siguiente en ser atendido
- Atender al siguiente cliente e imprimir su factura, con el costo total acumulado **y la ruta de entrega más corta (camino y distancia en km) entre la tienda y la ubicación del cliente**
- Insertar nuevas ubicaciones (vértices) y conexiones con su distancia (aristas) desde el menú, y mostrar el mapa completo

## Reglas de negocio

- **Prioridad:** 1 = cliente básico, 2 = afiliado, 3 = premium.
- **Orden de atención:** se atiende al cliente de mayor prioridad que esté en la cola; si hay empate, al que esté más cerca del frente (el que llegó primero).
- **Inventario y carrito:** al agregar un producto al carrito se guarda una copia con la cantidad elegida y esas unidades se descuentan del inventario (quedan reservadas para ese cliente). No se puede pedir más de lo disponible.
- **Mapa:** al arrancar ya trae 12 ubicaciones y 15 conexiones (la tienda está en San José). Las distancias son estáticas y valen igual en ambas direcciones.
- **Ubicación del cliente:** se pide al registrarlo. Si no existe en el mapa, se agrega automáticamente como vértice al entrar a la cola (queda desconectada hasta que se le inserte una conexión).
- **Verificación de conexión:** si la ubicación del siguiente cliente no tiene ningún camino hasta la tienda, no se le atiende y permanece en la cola, hasta que se agreguen las conexiones necesarias (opción 9).
- **Carrito vacío:** un cliente que no agregó ningún producto no entra a la cola.

## Cómo ejecutarlo

1. Clonar el repositorio:
   ```
   git clone https://github.com/ianmorae/GestionInventarios.git
   ```
2. Abrir la carpeta `GestionInventarios` en VSCode o IntelliJ.
3. Ejecutar `src/Main.java`.

Requiere Java 11 o superior. El programa debe ejecutarse desde la raíz del proyecto para que encuentre la carpeta `imagenes/`.
