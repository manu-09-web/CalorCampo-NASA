package calorcampo.estructuras;

/**
 * Arbol Binario de Busqueda (BST) con clave String (orden alfabetico, sin distinguir mayusculas).
 * A la izquierda van las claves menores y a la derecha las mayores.
 *  - insertar / buscar : O(log n) en promedio, O(n) si el arbol se degenera.
 *  - recorridos        : O(n)
 * Recorridos:
 *  - In-Order   (izq, raiz, der) -> listado ALFABETICO.
 *  - Pre-Order  (raiz, izq, der) -> sirve para dibujar/copiar el arbol.
 *  - Post-Order (izq, der, raiz) -> primero los hijos y al final el padre: sirve para
 *                                   calcular totales "de abajo hacia arriba".
 */
public class ArbolBST<V> {

    /** Accion que se ejecuta al visitar cada nodo durante un recorrido. */
    public interface Visitante<V> {
        void visitar(String clave, V valor, int nivel);
    }

    private static class Nodo<V> {
        final String clave;
        V valor;
        Nodo<V> izquierdo;
        Nodo<V> derecho;

        Nodo(String clave, V valor) {
            this.clave = clave;
            this.valor = valor;
        }
    }

    private Nodo<V> raiz;
    private int tamanio;
    private int comparacionesUltimaBusqueda;

    /** Inserta la clave; si ya existe, reemplaza su valor. */
    public void insertar(String clave, V valor) {
        raiz = insertar(raiz, clave, valor);
    }

    private Nodo<V> insertar(Nodo<V> nodo, String clave, V valor) {
        if (nodo == null) {
            tamanio++;
            return new Nodo<>(clave, valor);
        }
        int cmp = clave.compareToIgnoreCase(nodo.clave);
        if (cmp < 0) {
            nodo.izquierdo = insertar(nodo.izquierdo, clave, valor);
        } else if (cmp > 0) {
            nodo.derecho = insertar(nodo.derecho, clave, valor);
        } else {
            nodo.valor = valor;
        }
        return nodo;
    }

    /** Busca una clave bajando por el arbol. Regresa null si no existe. */
    public V buscar(String clave) {
        comparacionesUltimaBusqueda = 0;
        Nodo<V> actual = raiz;
        while (actual != null) {
            comparacionesUltimaBusqueda++;
            int cmp = clave.compareToIgnoreCase(actual.clave);
            if (cmp == 0) return actual.valor;
            actual = (cmp < 0) ? actual.izquierdo : actual.derecho;
        }
        return null;
    }

    public int getComparacionesUltimaBusqueda() {
        return comparacionesUltimaBusqueda;
    }

    public int tamanio() {
        return tamanio;
    }

    public boolean estaVacio() {
        return raiz == null;
    }

    public int altura() {
        return altura(raiz);
    }

    private int altura(Nodo<V> nodo) {
        if (nodo == null) return 0;
        return 1 + Math.max(altura(nodo.izquierdo), altura(nodo.derecho));
    }

    // ------------------------------------------------------------------ recorridos

    public void inOrder(Visitante<V> v) {
        inOrder(raiz, v, 0);
    }

    private void inOrder(Nodo<V> nodo, Visitante<V> v, int nivel) {
        if (nodo == null) return;
        inOrder(nodo.izquierdo, v, nivel + 1);
        v.visitar(nodo.clave, nodo.valor, nivel);
        inOrder(nodo.derecho, v, nivel + 1);
    }

    public void preOrder(Visitante<V> v) {
        preOrder(raiz, v, 0);
    }

    private void preOrder(Nodo<V> nodo, Visitante<V> v, int nivel) {
        if (nodo == null) return;
        v.visitar(nodo.clave, nodo.valor, nivel);
        preOrder(nodo.izquierdo, v, nivel + 1);
        preOrder(nodo.derecho, v, nivel + 1);
    }

    public void postOrder(Visitante<V> v) {
        postOrder(raiz, v, 0);
    }

    private void postOrder(Nodo<V> nodo, Visitante<V> v, int nivel) {
        if (nodo == null) return;
        postOrder(nodo.izquierdo, v, nivel + 1);
        postOrder(nodo.derecho, v, nivel + 1);
        v.visitar(nodo.clave, nodo.valor, nivel);
    }

    /** Dibuja el arbol de lado: la raiz a la izquierda, el subarbol derecho arriba. */
    public String dibujar() {
        StringBuilder sb = new StringBuilder();
        dibujar(raiz, "", sb);
        return sb.toString();
    }

    private void dibujar(Nodo<V> nodo, String sangria, StringBuilder sb) {
        if (nodo == null) return;
        dibujar(nodo.derecho, sangria + "            ", sb);
        sb.append(sangria).append("|-- ").append(nodo.clave).append('\n');
        dibujar(nodo.izquierdo, sangria + "            ", sb);
    }
}
