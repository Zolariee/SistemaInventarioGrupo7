package inventario;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/** Persistencia local; codifica los campos de texto para evitar conflictos con separadores. */
public final class AlmacenArchivo {
    private final Path archivo;
    public AlmacenArchivo(Path archivo) { this.archivo = archivo.toAbsolutePath(); }
    private String codificar(String s) { return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8)); }
    private String decodificar(String s) { return new String(Base64.getDecoder().decode(s), StandardCharsets.UTF_8); }
    public Inventario cargar() throws IOException {
        Inventario inventario = new Inventario();
        if (!Files.exists(archivo)) return inventario;
        int numero = 0;
        for (String linea : Files.readAllLines(archivo, StandardCharsets.UTF_8)) {
            numero++;
            try {
                String[] c = linea.split("\t", -1);
                if (c.length != 5) throw new IllegalArgumentException("Número de campos incorrecto");
                inventario.registrar(new Producto(decodificar(c[0]), decodificar(c[1]), new BigDecimal(c[2]), Integer.parseInt(c[3]), decodificar(c[4])));
            } catch (IllegalArgumentException e) { throw new IOException("Archivo inválido en línea " + numero, e); }
        }
        return inventario;
    }
    public void guardar(Inventario inventario) throws IOException {
        Files.createDirectories(archivo.getParent());
        List<String> lineas = new ArrayList<>();
        for (Producto p : inventario.listar()) lineas.add(String.join("\t", codificar(p.getCodigo()), codificar(p.getNombre()), p.getPrecio().toPlainString(), Integer.toString(p.getStock()), codificar(p.getCategoria())));
        Path temporal = Files.createTempFile(archivo.getParent(), "inventario-", ".tmp");
        try {
            Files.write(temporal, lineas, StandardCharsets.UTF_8);
            try { Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException e) { Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(temporal); }
    }
}
