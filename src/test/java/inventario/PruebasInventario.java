package inventario;

import java.math.BigDecimal;
import java.nio.file.*;
import java.util.List;

/** Pruebas ejecutables sin bibliotecas externas. */
public final class PruebasInventario {
    private static int casos;
    private static void comprobar(boolean condicion, String caso) { if(!condicion) throw new AssertionError(caso); System.out.println("OK: " + caso); casos++; }
    private static void rechazar(Runnable r, String caso) { try { r.run(); } catch(IllegalArgumentException e) { comprobar(true,caso); return; } throw new AssertionError(caso); }
    private static Producto p(String c,String n,String precio,int stock) { return new Producto(c,n,new BigDecimal(precio),stock,"Abarrotes"); }
    public static void main(String[] args) throws Exception {
        Inventario i=new Inventario();
        comprobar(i.listar().isEmpty(),"Inventario inicial vacío");
        i.registrar(p("p1","Zanahoria","4.50",5)); i.registrar(p("P2","Arroz","2.00",8)); i.registrar(p("P3","Aceite","9.00",0)); i.registrar(p("P4","Arroz integral","2.00",6));
        comprobar(i.listar().size()==4,"Registro de cuatro productos");
        comprobar(i.buscarCodigo(" p1 ").orElseThrow().getNombre().equals("Zanahoria"),"Búsqueda hash normalizada");
        comprobar(i.buscarNombre("ARROZ").size()==2,"Búsqueda parcial por nombre");
        comprobar(i.buscarCodigo("P9").isEmpty() && i.buscarNombre("leche").isEmpty(),"Búsqueda sin resultados");
        rechazar(()->i.registrar(p("P1","Duplicado","1",1)),"Código duplicado rechazado");
        rechazar(()->p("","Nombre","1",1),"Código vacío rechazado");
        rechazar(()->p("P5"," ","1",1),"Nombre vacío rechazado");
        rechazar(()->new Producto("P5","X",BigDecimal.ONE,1," "),"Categoría vacía rechazada");
        rechazar(()->p("P5","X","-1",1),"Precio negativo rechazado");
        rechazar(()->p("P5","X","0",1),"Precio cero rechazado");
        rechazar(()->p("P5","X","1.234",1),"Precio con exceso de decimales rechazado");
        rechazar(()->p("P5","X","1",-1),"Stock negativo rechazado");
        comprobar(i.bajoStock().stream().map(Producto::getCodigo).toList().equals(List.of("P1","P3")),"Reporte incluye stock 5 y 0, excluye 6");
        comprobar(i.unidades()==19,"Total de unidades");
        for(Ordenamiento.Criterio c:Ordenamiento.Criterio.values()) for(boolean asc:new boolean[]{true,false}) {
            List<Producto> orden=Ordenamiento.ordenar(i.listar(),c,asc);
            boolean correcto=true;
            for(int j=1;j<orden.size();j++) { Producto a=orden.get(j-1), b=orden.get(j); int cmp=switch(c){case NOMBRE->a.getNombre().compareToIgnoreCase(b.getNombre());case PRECIO->a.getPrecio().compareTo(b.getPrecio());case STOCK->Integer.compare(a.getStock(),b.getStock());}; correcto &= asc?cmp<=0:cmp>=0; }
            comprobar(correcto && orden.size()==4,"Merge Sort "+c+" "+(asc?"ascendente":"descendente"));
        }
        comprobar(Ordenamiento.ordenar(i.listar(),Ordenamiento.Criterio.PRECIO,true).get(0).getCodigo().equals("P2"),"Merge Sort conserva orden de precios iguales");
        comprobar(i.listar().get(0).getCodigo().equals("P1"),"Ordenar no modifica lista original");
        i.actualizarStock("P2",3); comprobar(i.buscarCodigo("P2").orElseThrow().getStock()==3 && i.bajoStock().size()==3,"Actualización y reporte sincronizados");
        rechazar(()->i.actualizarStock("P2",-2),"Actualización negativa rechazada");
        rechazar(()->i.actualizarStock("P9",1),"Actualización de código inexistente rechazada");
        i.eliminar("P3"); comprobar(i.buscarCodigo("P3").isEmpty() && i.listar().size()==3,"Eliminación sincroniza lista e índice hash");
        rechazar(()->i.eliminar("P9"),"Eliminación inexistente rechazada");
        Path dir=Files.createTempDirectory("inventario-prueba-"); Path ruta=dir.resolve("productos.tsv"); AlmacenArchivo a=new AlmacenArchivo(ruta);
        try { comprobar(a.cargar().listar().isEmpty(),"Archivo ausente inicia vacío"); a.guardar(i); Inventario recuperado=a.cargar(); comprobar(recuperado.listar().size()==3 && recuperado.buscarCodigo("P2").orElseThrow().getStock()==3,"Persistencia y recuperación"); Files.writeString(ruta,"corrupto"); try { a.cargar(); throw new AssertionError("Archivo corrupto"); } catch(java.io.IOException e) { comprobar(true,"Archivo corrupto detectado"); } } finally { Files.deleteIfExists(ruta); Files.deleteIfExists(dir); }
        System.out.println("TOTAL: "+casos+" pruebas correctas.");
    }
}
