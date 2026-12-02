package calorcampo.estructuras;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Lista simplemente enlazada generica con referencia a la cabeza y a la cola.
 *  - agregarAlFinal / agregarAlInicio / eliminarPrimero : O(1)
 *  - obtener(i)                                       : O(n) (hay que recorrer nodos)
 * Ideal para guardar secuencias que crecen dia por dia sin saber su tamanio final
 * (como una racha de dias secos), porque no hay que redimensionar ni copiar arreglos.
 */
public class ListaEnlazada<T> implements Iterable<T> {

    private static class Nodo<T> {
        final T dato;
        Nodo<T> siguiente;

        Nodo(T dato) {
            this.dato = dato;
        }
    }

    private Nodo<T> cabeza;
    private Nodo<T> cola;
    private int tamanio;

    public void agregarAlFinal(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            cola.siguiente = nuevo;
        }
        cola = nuevo;
        tamanio++;
    }

    public void agregarAlInicio(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        nuevo.siguiente = cabeza;
        cabeza = nuevo;
        if (cola == null) cola = nuevo;
        tamanio++;
    }

    public T eliminarPrimero() {
        if (cabeza == null) throw new NoSuchElementException("La lista esta vacia");
        T dato = cabeza.dato;
        cabeza = cabeza.siguiente;
        if (cabeza == null) cola = null;
        tamanio--;
        return dato;
    }

    public T obtener(int indice) {
        if (indice < 0 || indice >= tamanio) throw new IndexOutOfBoundsException("Indice " + indice);
        Nodo<T> actual = cabeza;
        for (int i = 0; i < indice; i++) {
            actual = actual.siguiente;
        }
        return actual.dato;
    }

    public T primero() {
        if (cabeza == null) throw new NoSuchElementException("La lista esta vacia");
        return cabeza.dato;
    }

    public T ultimo() {
        if (cola == null) throw new NoSuchElementException("La lista esta vacia");
        return cola.dato;
    }

    public int tamanio() {
        return tamanio;
    }

    public boolean estaVacia() {
        return tamanio == 0;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Nodo<T> actual = cabeza;

            @Override
            public boolean hasNext() {
                return actual != null;
            }

            @Override
            public T next() {
                if (actual == null) throw new NoSuchElementException();
                T dato = actual.dato;
                actual = actual.siguiente;
                return dato;
            }
        };
    }
}
