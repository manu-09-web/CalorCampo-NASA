package calorcampo.estructuras;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Pila (Stack) generica implementada con nodos enlazados. LIFO: Last-In, First-Out.
 * push, pop y peek son O(1) porque solo se toca el nodo de la cima.
 * Se puede recorrer de la cima hacia el fondo (del mas reciente al mas antiguo).
 */
public class Pila<T> implements Iterable<T> {

    private static class Nodo<T> {
        final T dato;
        final Nodo<T> siguiente;

        Nodo(T dato, Nodo<T> siguiente) {
            this.dato = dato;
            this.siguiente = siguiente;
        }
    }

    private Nodo<T> cima;
    private int tamanio;

    /** Apila un elemento en la cima. O(1) */
    public void push(T dato) {
        cima = new Nodo<>(dato, cima);
        tamanio++;
    }

    /** Desapila y regresa el elemento de la cima. O(1) */
    public T pop() {
        if (estaVacia()) throw new NoSuchElementException("La pila esta vacia");
        T dato = cima.dato;
        cima = cima.siguiente;
        tamanio--;
        return dato;
    }

    /** Consulta la cima sin quitarla. O(1) */
    public T peek() {
        if (estaVacia()) throw new NoSuchElementException("La pila esta vacia");
        return cima.dato;
    }

    public boolean estaVacia() {
        return cima == null;
    }

    public int tamanio() {
        return tamanio;
    }

    public void vaciar() {
        cima = null;
        tamanio = 0;
    }

    /** Recorre de la cima (mas reciente) al fondo (mas antiguo) sin modificar la pila. */
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Nodo<T> actual = cima;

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
