package inventario;

import java.awt.*;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import javax.swing.*;

/** Prueba de integración de la interfaz con datos ficticios. Requiere pantalla. */
public final class PruebasInterfaz {
    private static Component buscar(Container raiz,String nombre) {
        for(Component c:raiz.getComponents()) { if(nombre.equals(c.getName())) return c; if(c instanceof Container cont) { Component r=buscar(cont,nombre); if(r!=null) return r; } } return null;
    }
    private static void campo(VentanaInventario v,String n,String valor) { ((JTextField)buscar(v,n)).setText(valor); }
    private static void click(VentanaInventario v,String n) { ((JButton)buscar(v,n)).doClick(); }
    private static void check(boolean ok,String caso) { if(!ok) throw new AssertionError(caso); System.out.println("OK GUI: "+caso); }
    private static void captura(VentanaInventario v,Path ruta) throws Exception { Thread.sleep(300); Toolkit.getDefaultToolkit().sync(); ImageIO.write(new Robot().createScreenCapture(v.getBounds()),"png",ruta.toFile()); }
    public static void main(String[] args) throws Exception {
        UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        VentanaInventario[] ref=new VentanaInventario[1];
        SwingUtilities.invokeAndWait(()->{ref[0]=new VentanaInventario(Main.datosDemo(),null,true);ref[0].setVisible(true);});
        VentanaInventario v=ref[0]; JTable t=(JTable)buscar(v,"tabla");
        try {
            if(args.length>0) captura(v,Path.of(args[0],"01-inventario.png"));
            SwingUtilities.invokeAndWait(()->{check(t.getRowCount()==8,"Inicio con 8 productos de demostración"); click(v,"Bajo stock"); check(t.getRowCount()==3,"Filtro bajo stock");});
            if(args.length>0) captura(v,Path.of(args[0],"02-bajo-stock.png"));
            SwingUtilities.invokeAndWait(()->{
                click(v,"Ver todos"); campo(v,"codigo","P009"); campo(v,"nombre","Galletas"); campo(v,"precio","2,90"); campo(v,"stock","7"); campo(v,"categoria","Snacks"); click(v,"Registrar"); check(t.getRowCount()==9,"Registro desde formulario");
                campo(v,"consulta","P009"); click(v,"Buscar"); check(t.getRowCount()==1 && t.getValueAt(0,1).equals("Galletas"),"Búsqueda por código"); t.setRowSelectionInterval(0,0); campo(v,"stock","2"); click(v,"Actualizar stock"); check(t.getValueAt(0,3).equals(2),"Actualización desde formulario");
                t.setRowSelectionInterval(0,0);
                Timer timer=new Timer(200,e->{for(Window w:Window.getWindows()) if(w instanceof JDialog d && d.isShowing()) { for(Component c:d.getContentPane().getComponents()) if(c instanceof JOptionPane op) op.setValue(JOptionPane.YES_OPTION); }}); timer.setRepeats(true); timer.start(); try { click(v,"Eliminar"); } finally {timer.stop();} check(t.getRowCount()==0,"Eliminación con confirmación");
                click(v,"Ver todos"); ((JComboBox<?>)buscar(v,"tipoBusqueda")).setSelectedIndex(1); campo(v,"consulta","arroz"); click(v,"Buscar"); check(t.getRowCount()==1,"Búsqueda por nombre"); click(v,"Ver todos"); ((JComboBox<?>)buscar(v,"criterio")).setSelectedIndex(2); click(v,"Ordenar"); check(t.getValueAt(0,1).equals("Agua mineral"),"Orden por precio");
            });
            if(args.length>0) captura(v,Path.of(args[0],"03-orden-precio.png"));
        } finally { SwingUtilities.invokeAndWait(v::dispose); }
    }
}
