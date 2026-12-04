package inventario;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/** Entidad del inventario. El código es único e inmutable. */
public final class Producto {
    private final String codigo, nombre, categoria;
    private final BigDecimal precio;
    private int stock;

    public Producto(String codigo, String nombre, BigDecimal precio, int stock, String categoria) {
        this.codigo = normalizarCodigo(codigo);
        this.nombre = requerido(nombre, "nombre");
        this.categoria = requerido(categoria, "categoría");
        if (precio == null || precio.signum() <= 0) throw new IllegalArgumentException("El precio debe ser mayor que cero.");
        try { this.precio = precio.setScale(2, RoundingMode.UNNECESSARY); }
        catch (ArithmeticException e) { throw new IllegalArgumentException("El precio admite hasta dos decimales."); }
        setStock(stock);
    }
    static String requerido(String valor, String campo) {
        if (valor == null || valor.isBlank()) throw new IllegalArgumentException("Ingrese " + campo + ".");
        return valor.strip();
    }
    public static String normalizarCodigo(String codigo) { return requerido(codigo, "código").toUpperCase(Locale.ROOT); }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public BigDecimal getPrecio() { return precio; }
    public int getStock() { return stock; }
    void setStock(int stock) {
        if (stock < 0) throw new IllegalArgumentException("El stock no puede ser negativo.");
        this.stock = stock;
    }
}
