package inventario;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Merge Sort estable: O(n log n) tiempo y O(n) memoria auxiliar. */
public final class Ordenamiento {
    public enum Criterio { NOMBRE, PRECIO, STOCK }
    private Ordenamiento() {}
    public static List<Producto> ordenar(List<Producto> entrada, Criterio criterio, boolean ascendente) {
        Comparator<Producto> comparador = switch (criterio) {
            case NOMBRE -> Comparator.comparing(Producto::getNombre, String.CASE_INSENSITIVE_ORDER);
            case PRECIO -> Comparator.comparing(Producto::getPrecio);
            case STOCK -> Comparator.comparingInt(Producto::getStock);
        };
        if (!ascendente) comparador = comparador.reversed();
        List<Producto> copia = new ArrayList<>(entrada);
        List<Producto> auxiliar = new ArrayList<>(copia);
        dividir(copia, auxiliar, 0, copia.size(), comparador);
        return copia;
    }
    private static void dividir(List<Producto> a, List<Producto> aux, int inicio, int fin, Comparator<Producto> cmp) {
        if (fin - inicio < 2) return;
        int medio = inicio + (fin - inicio) / 2;
        dividir(a, aux, inicio, medio, cmp);
        dividir(a, aux, medio, fin, cmp);
        for (int k = inicio; k < fin; k++) aux.set(k, a.get(k));
        int i = inicio, j = medio;
        for (int k = inicio; k < fin; k++) {
            if (i < medio && (j >= fin || cmp.compare(aux.get(i), aux.get(j)) <= 0)) a.set(k, aux.get(i++));
            else a.set(k, aux.get(j++));
        }
    }
}
