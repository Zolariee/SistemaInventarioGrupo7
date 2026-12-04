package inventario;

import java.math.BigDecimal;
import java.nio.file.Path;
import javax.swing.*;

public final class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignored) {}
            boolean demo = java.util.Arrays.asList(args).contains("--demo");
            AlmacenArchivo archivo = demo ? null : new AlmacenArchivo(Path.of(System.getProperty("user.home"), ".inventario-grupo7", "productos.tsv"));
            try {
                Inventario inventario = demo ? datosDemo() : archivo.cargar();
                new VentanaInventario(inventario, archivo, demo).setVisible(true);
            } catch (java.io.IOException e) {
                JOptionPane.showMessageDialog(null, "No se pudo cargar el inventario. No se modificó el archivo.\n" + e.getMessage(), "Error de lectura", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
    static Inventario datosDemo() {
        Inventario i = new Inventario();
        String[][] datos = {{"P001","Arroz","4.50","25","Abarrotes"},{"P002","Azúcar","3.80","18","Abarrotes"},{"P003","Aceite","8.50","3","Abarrotes"},{"P004","Leche","4.20","20","Lácteos"},{"P005","Fideos","2.50","25","Abarrotes"},{"P006","Atún","6.50","2","Conservas"},{"P007","Agua mineral","2.00","12","Bebidas"},{"P008","Jabón","3.50","0","Limpieza"}};
        for (String[] p : datos) i.registrar(new Producto(p[0], p[1], new BigDecimal(p[2]), Integer.parseInt(p[3]), p[4]));
        return i;
    }
}
