package inventario;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Mantiene la lista y el índice hash sincronizados. */
public final class Inventario {
    public static final int LIMITE_BAJO_STOCK = 5;
    private final ArrayList<Producto> productos = new ArrayList<>();
    private final HashMap<String, Producto> indice = new HashMap<>();

    public void registrar(Producto producto) {
        if (producto == null) throw new IllegalArgumentException("Producto inválido.");
        if (indice.containsKey(producto.getCodigo())) throw new IllegalArgumentException("El código ya existe.");
        productos.add(producto);
        indice.put(producto.getCodigo(), producto);
    }
    // Búsqueda exacta por código: O(1) promedio.
    public Optional<Producto> buscarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) return Optional.empty();
        return Optional.ofNullable(indice.get(Producto.normalizarCodigo(codigo)));
    }
    // Búsqueda secuencial por nombre parcial, sin distinguir mayúsculas: O(n).
    public List<Producto> buscarNombre(String nombre) {
        String texto = Producto.requerido(nombre, "nombre de búsqueda").toLowerCase(Locale.ROOT);
        List<Producto> resultado = new ArrayList<>();
        for (Producto p : productos) if (p.getNombre().toLowerCase(Locale.ROOT).contains(texto)) resultado.add(p);
        return resultado;
    }
    public void actualizarStock(String codigo, int stock) {
        buscarCodigo(codigo).orElseThrow(() -> new IllegalArgumentException("Producto no encontrado.")).setStock(stock);
    }
    public void eliminar(String codigo) {
        Producto p = buscarCodigo(codigo).orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));
        productos.remove(p);
        indice.remove(p.getCodigo());
    }
    public List<Producto> listar() { return new ArrayList<>(productos); }
    public List<Producto> bajoStock() {
        List<Producto> resultado = new ArrayList<>();
        for (Producto p : productos) if (p.getStock() <= LIMITE_BAJO_STOCK) resultado.add(p);
        return resultado;
    }
    public long unidades() { long total = 0; for (Producto p : productos) total += p.getStock(); return total; }
}
