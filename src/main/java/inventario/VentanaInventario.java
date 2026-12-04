package inventario;

import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Interfaz gráfica; delega las operaciones a Inventario y Ordenamiento. */
public final class VentanaInventario extends JFrame {
    private static final Color FONDO = new Color(239,244,249), MARINO = new Color(20,43,67), AZUL = new Color(30,95,167), GRIS = new Color(85,103,123), ROJO = new Color(166,47,52), VERDE = new Color(16,110,91);
    private final Inventario inventario;
    private final AlmacenArchivo archivo;
    private final boolean demo;
    private boolean pendiente;
    private final JTextField codigo = campo("codigo"), nombre = campo("nombre"), precio = campo("precio"), stock = campo("stock"), categoria = campo("categoria"), consulta = campo("consulta");
    private final JComboBox<String> tipoBusqueda = new JComboBox<>(new String[]{"Código", "Nombre"});
    private final JComboBox<String> criterio = new JComboBox<>(new String[]{"Sin ordenar", "Nombre", "Precio", "Stock"});
    private final JComboBox<String> sentido = new JComboBox<>(new String[]{"Ascendente", "Descendente"});
    private final JLabel total = indicador(), unidades = indicador(), bajos = indicador(), estado = new JLabel("Listo."), tituloTabla = new JLabel("Todos los productos");
    private final DefaultTableModel modelo = new DefaultTableModel(new String[]{"Código", "Nombre", "Precio (S/)", "Stock", "Categoría", "Estado"}, 0) {
        @Override public boolean isCellEditable(int fila, int col) { return false; }
        @Override public Class<?> getColumnClass(int col) { return col == 2 ? BigDecimal.class : col == 3 ? Integer.class : String.class; }
    };
    private final JTable tabla = new JTable(modelo);
    private List<Producto> visibles = List.of();
    private String filtro = "todos", textoFiltro = "";

    public VentanaInventario(Inventario inventario, AlmacenArchivo archivo, boolean demo) {
        super("Inventario de tienda | Grupo 7");
        this.inventario = inventario; this.archivo = archivo; this.demo = demo;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() { @Override public void windowClosing(WindowEvent e) {
            if (!pendiente || JOptionPane.showConfirmDialog(VentanaInventario.this, "Hay cambios sin guardar. ¿Cerrar de todas formas?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) dispose();
        }});
        JPanel raiz = new JPanel(new BorderLayout(0, 14)); raiz.setBackground(FONDO); raiz.setBorder(new EmptyBorder(0, 0, 12, 0));
        raiz.add(cabecera(), BorderLayout.NORTH);
        JPanel centro = new JPanel(new BorderLayout(14,14)); centro.setOpaque(false); centro.setBorder(new EmptyBorder(0,18,0,18));
        JPanel indicadores = new JPanel(new GridLayout(1,3,12,0)); indicadores.setOpaque(false);
        indicadores.add(tarjeta("PRODUCTOS REGISTRADOS", total, AZUL)); indicadores.add(tarjeta("UNIDADES EN STOCK", unidades, MARINO)); indicadores.add(tarjeta("PRODUCTOS CON BAJO STOCK", bajos, ROJO));
        centro.add(indicadores, BorderLayout.NORTH);
        centro.add(formulario(), BorderLayout.WEST); centro.add(listado(), BorderLayout.CENTER);
        raiz.add(centro, BorderLayout.CENTER);
        JPanel pie = new JPanel(new BorderLayout()); pie.setOpaque(false); pie.setBorder(new EmptyBorder(0,20,0,20)); estado.setForeground(GRIS); pie.add(estado, BorderLayout.CENTER);
        JLabel nota = new JLabel(demo ? "MODO DEMOSTRACIÓN · No guarda cambios" : "Guardado local automático · Grupo 7"); nota.setForeground(GRIS); pie.add(nota, BorderLayout.EAST); raiz.add(pie, BorderLayout.SOUTH);
        setContentPane(raiz); setMinimumSize(new Dimension(990,720)); setSize(1160,740); setLocationRelativeTo(null); refrescar();
    }
    private static JTextField campo(String id) { JTextField t = new JTextField(); t.setName(id); t.setFont(new Font("SansSerif", Font.PLAIN, 14)); t.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(191,204,218)), new EmptyBorder(7,9,7,9))); return t; }
    private static JLabel indicador() { JLabel l = new JLabel("0"); l.setFont(new Font("SansSerif", Font.BOLD, 30)); return l; }
    private static JLabel etiqueta(String texto) { JLabel l = new JLabel(texto); l.setForeground(MARINO); l.setFont(new Font("SansSerif", Font.BOLD, 12)); return l; }
    private static JPanel panelBlanco(LayoutManager layout) { JPanel p = new JPanel(layout); p.setBackground(Color.WHITE); p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(215,224,234)),new EmptyBorder(13,14,13,14))); return p; }
    private JButton boton(String texto, Color color, Runnable accion) { JButton b = new JButton(texto); b.setName(texto); b.setBackground(color); b.setForeground(Color.WHITE); b.setFont(new Font("SansSerif",Font.BOLD,12)); b.setFocusPainted(false); b.setBorder(new EmptyBorder(9,12,9,12)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); b.addActionListener(e -> ejecutar(accion)); return b; }
    private JPanel cabecera() { JPanel p = new JPanel(new BorderLayout()); p.setBackground(MARINO); p.setBorder(new EmptyBorder(19,22,19,22)); JLabel t = new JLabel("Sistema de gestión de inventario"); t.setForeground(Color.WHITE); t.setFont(new Font("SansSerif",Font.BOLD,25)); JLabel s = new JLabel("GRUPO 7  /  PROYECTO JAVA"); s.setForeground(new Color(195,215,234)); p.add(t,BorderLayout.WEST); p.add(s,BorderLayout.EAST); return p; }
    private JPanel tarjeta(String texto, JLabel valor, Color color) { JPanel p = panelBlanco(new BorderLayout(0,5)); p.add(etiqueta(texto),BorderLayout.NORTH); valor.setForeground(color); p.add(valor,BorderLayout.CENTER); return p; }
    private JPanel formulario() {
        JPanel p = panelBlanco(new BorderLayout(0,12)); p.setPreferredSize(new Dimension(290,0));
        JLabel t = new JLabel("Registro de productos"); t.setFont(new Font("SansSerif",Font.BOLD,17)); t.setForeground(MARINO); p.add(t,BorderLayout.NORTH);
        JPanel campos = new JPanel(); campos.setOpaque(false); campos.setLayout(new BoxLayout(campos,BoxLayout.Y_AXIS));
        agregarCampo(campos,"Código único",codigo); agregarCampo(campos,"Nombre",nombre); agregarCampo(campos,"Precio (S/)",precio); agregarCampo(campos,"Stock (unidades)",stock); agregarCampo(campos,"Categoría",categoria);
        JLabel ayuda = new JLabel("Seleccione una fila para editar su stock."); ayuda.setForeground(GRIS); ayuda.setFont(new Font("SansSerif",Font.PLAIN,11)); ayuda.setAlignmentX(Component.LEFT_ALIGNMENT); campos.add(ayuda); campos.add(Box.createVerticalGlue()); p.add(campos,BorderLayout.CENTER);
        JPanel botones = new JPanel(new GridLayout(2,2,7,7)); botones.setOpaque(false);
        botones.add(boton("Registrar",AZUL,this::registrar)); botones.add(boton("Actualizar stock",VERDE,this::actualizar)); botones.add(boton("Eliminar",ROJO,this::eliminar)); botones.add(boton("Limpiar",GRIS,this::limpiar)); p.add(botones,BorderLayout.SOUTH); return p;
    }
    private void agregarCampo(JPanel p, String texto, JTextField campo) { JLabel l = etiqueta(texto); l.setAlignmentX(Component.LEFT_ALIGNMENT); p.add(l); p.add(Box.createVerticalStrut(4)); campo.setAlignmentX(Component.LEFT_ALIGNMENT); campo.setMaximumSize(new Dimension(Integer.MAX_VALUE,34)); p.add(campo); p.add(Box.createVerticalStrut(7)); }
    private JPanel listado() {
        JPanel p = panelBlanco(new BorderLayout(0,10)); JPanel superior = new JPanel(); superior.setOpaque(false); superior.setLayout(new BoxLayout(superior,BoxLayout.Y_AXIS));
        JPanel busqueda = new JPanel(new BorderLayout(7,0)); busqueda.setOpaque(false); tipoBusqueda.setName("tipoBusqueda"); busqueda.add(tipoBusqueda,BorderLayout.WEST); busqueda.add(consulta,BorderLayout.CENTER); busqueda.add(boton("Buscar",AZUL,this::buscar),BorderLayout.EAST); consulta.addActionListener(e -> ejecutar(this::buscar)); superior.add(busqueda); superior.add(Box.createVerticalStrut(8));
        JPanel herramientas = new JPanel(new FlowLayout(FlowLayout.LEFT,5,0)); herramientas.setOpaque(false); criterio.setName("criterio"); sentido.setName("sentido"); herramientas.add(etiqueta("Orden:")); herramientas.add(criterio); herramientas.add(sentido); herramientas.add(boton("Ordenar",MARINO,() -> { refrescar(); mensaje("Orden aplicado."); })); herramientas.add(boton("Bajo stock",ROJO,() -> { filtro="bajo"; refrescar(); mensaje("Reporte: stock de 0 a 5 unidades."); })); herramientas.add(boton("Ver todos",GRIS,() -> { filtro="todos"; consulta.setText(""); refrescar(); mensaje("Inventario completo."); })); superior.add(herramientas); superior.add(Box.createVerticalStrut(10)); tituloTabla.setFont(new Font("SansSerif",Font.BOLD,14)); tituloTabla.setForeground(MARINO); tituloTabla.setAlignmentX(Component.LEFT_ALIGNMENT); superior.add(tituloTabla); p.add(superior,BorderLayout.NORTH);
        tabla.setName("tabla"); tabla.setRowHeight(31); tabla.setFont(new Font("SansSerif",Font.PLAIN,13)); tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); tabla.setShowVerticalLines(false); tabla.setGridColor(new Color(225,232,239)); tabla.setSelectionBackground(new Color(213,231,250)); tabla.setSelectionForeground(MARINO); tabla.getTableHeader().setReorderingAllowed(false); tabla.getTableHeader().setBackground(MARINO); tabla.getTableHeader().setForeground(Color.WHITE); tabla.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,12)); tabla.getTableHeader().setPreferredSize(new Dimension(0,32));
        DefaultTableCellRenderer render = new DefaultTableCellRenderer() { @Override public Component getTableCellRendererComponent(JTable t,Object valor,boolean seleccionado,boolean foco,int fila,int col) { super.getTableCellRendererComponent(t,valor,seleccionado,foco,fila,col); if (!seleccionado) setBackground(fila%2==0?Color.WHITE:new Color(245,248,252)); setForeground((col==3||col==5) && ((Integer)t.getValueAt(fila,3))<=5 ? ROJO : MARINO); setHorizontalAlignment(col==2||col==3?SwingConstants.RIGHT:SwingConstants.LEFT); setBorder(new EmptyBorder(0,8,0,8)); return this; }};
        for(int c=0;c<tabla.getColumnCount();c++) tabla.getColumnModel().getColumn(c).setCellRenderer(render);
        int[] anchos={75,145,90,65,110,100}; for(int c=0;c<anchos.length;c++) tabla.getColumnModel().getColumn(c).setPreferredWidth(anchos[c]);
        tabla.getSelectionModel().addListSelectionListener(e -> { if(!e.getValueIsAdjusting() && tabla.getSelectedRow()>=0) cargarCampos(visibles.get(tabla.getSelectedRow())); });
        JScrollPane scroll = new JScrollPane(tabla); scroll.getViewport().setBackground(Color.WHITE); scroll.setBorder(BorderFactory.createLineBorder(new Color(215,224,234))); p.add(scroll,BorderLayout.CENTER);
        JPanel pie = new JPanel(new BorderLayout()); pie.setOpaque(false); JLabel leyenda = new JLabel("Bajo stock: 5 unidades o menos (incluye agotados)."); leyenda.setForeground(GRIS); pie.add(leyenda,BorderLayout.CENTER); if(!demo) pie.add(boton("Guardar",VERDE,() -> { guardar(); if(!pendiente) mensaje("Inventario guardado."); }),BorderLayout.EAST); p.add(pie,BorderLayout.SOUTH); return p;
    }
    private void ejecutar(Runnable accion) { try { accion.run(); } catch(IllegalArgumentException e) { estado.setForeground(ROJO); estado.setText(e.getMessage()); JOptionPane.showMessageDialog(this,e.getMessage(),"Validación",JOptionPane.WARNING_MESSAGE); } }
    private int leerStock() { try { int s=Integer.parseInt(stock.getText().strip()); if(s<0) throw new NumberFormatException(); return s; } catch(NumberFormatException e) { throw new IllegalArgumentException("El stock debe ser un número entero no negativo."); } }
    private BigDecimal leerPrecio() { String s=precio.getText().strip().replace(',','.'); if(!s.matches("[0-9]+(\\.[0-9]{1,2})?")) throw new IllegalArgumentException("Ingrese un precio válido con hasta dos decimales."); return new BigDecimal(s); }
    private void registrar() { Producto p=new Producto(codigo.getText(),nombre.getText(),leerPrecio(),leerStock(),categoria.getText()); inventario.registrar(p); filtro="todos"; limpiar(); refrescar(); mensaje("Producto registrado: "+p.getCodigo()); guardar(); }
    private void actualizar() { String c=codigo.getText(); inventario.actualizarStock(c,leerStock()); refrescar(); mensaje("Stock actualizado: "+Producto.normalizarCodigo(c)); guardar(); }
    private void eliminar() { Producto p=inventario.buscarCodigo(codigo.getText()).orElseThrow(()->new IllegalArgumentException("Producto no encontrado.")); if(JOptionPane.showConfirmDialog(this,"¿Eliminar "+p.getNombre()+" ("+p.getCodigo()+")?","Confirmar eliminación",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) { inventario.eliminar(p.getCodigo()); limpiar(); refrescar(); mensaje("Producto eliminado: "+p.getCodigo()); guardar(); } }
    private void buscar() { textoFiltro=Producto.requerido(consulta.getText(),"texto de búsqueda"); filtro=tipoBusqueda.getSelectedIndex()==0?"codigo":"nombre"; refrescar(); mensaje(visibles.isEmpty()?"No se encontraron productos.":"Resultados: "+visibles.size()); }
    private void cargarCampos(Producto p) { codigo.setText(p.getCodigo()); nombre.setText(p.getNombre()); precio.setText(p.getPrecio().toPlainString()); stock.setText(Integer.toString(p.getStock())); categoria.setText(p.getCategoria()); }
    private void limpiar() { tabla.clearSelection(); for(JTextField t:new JTextField[]{codigo,nombre,precio,stock,categoria}) t.setText(""); codigo.requestFocusInWindow(); }
    private void refrescar() {
        List<Producto> lista=switch(filtro) { case "bajo"->inventario.bajoStock(); case "codigo"->inventario.buscarCodigo(textoFiltro).map(List::of).orElse(List.of()); case "nombre"->inventario.buscarNombre(textoFiltro); default->inventario.listar(); };
        int orden=criterio.getSelectedIndex(); if(orden>0) lista=Ordenamiento.ordenar(lista,Ordenamiento.Criterio.values()[orden-1],sentido.getSelectedIndex()==0);
        tabla.clearSelection(); visibles=lista; modelo.setRowCount(0);
        for(Producto p:lista) modelo.addRow(new Object[]{p.getCodigo(),p.getNombre(),p.getPrecio(),p.getStock(),p.getCategoria(),p.getStock()==0?"Agotado":p.getStock()<=5?"Bajo stock":"Disponible"});
        total.setText(Integer.toString(inventario.listar().size())); unidades.setText(Long.toString(inventario.unidades())); bajos.setText(Integer.toString(inventario.bajoStock().size()));
        tituloTabla.setText((filtro.equals("bajo")?"Reporte de bajo stock":filtro.equals("todos")?"Todos los productos":"Resultados de búsqueda")+"  ·  "+lista.size()+" registros");
    }
    private void mensaje(String texto) { estado.setForeground(VERDE); estado.setText(texto); }
    private void guardar() { if(archivo==null) return; try { archivo.guardar(inventario); pendiente=false; } catch(java.io.IOException e) { pendiente=true; estado.setForeground(ROJO); estado.setText("Cambios en memoria, no guardados."); JOptionPane.showMessageDialog(this,"No se pudo guardar. Intente nuevamente con Guardar.\n"+e.getMessage(),"Error de escritura",JOptionPane.ERROR_MESSAGE); } }
}
