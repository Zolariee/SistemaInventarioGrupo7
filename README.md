# Sistema de inventario para tienda pequeña — Grupo 7

Proyecto académico Java 17+ con interfaz Swing, sin bibliotecas externas.

## Ejecutar en Windows
1. Extraer el ZIP completo. Instalar JDK 17 o superior si no está disponible.
2. Ejecutar `Iniciar.bat` para abrir el inventario vacío (o recuperar los datos guardados).
3. Ejecutar `Demostracion.bat` para abrir 8 productos ficticios sin alterar el inventario real.

También se puede usar una terminal desde la carpeta del proyecto:

```sh
java -jar dist/SistemaInventarioGrupo7.jar
java -jar dist/SistemaInventarioGrupo7.jar --demo
```

## Abrir en Apache NetBeans
1. File > Open Project (Archivo > Abrir proyecto).
2. Seleccionar la carpeta `SistemaInventarioGrupo7`, que contiene `pom.xml`.
3. Verificar que el JDK del proyecto sea 17 o superior.
4. En Source Packages > inventario, abrir Main.java y ejecutar Run File (Shift+F6), o Run Project (F6). La primera compilación Maven puede requerir conexión a Internet para descargar sus plugins.

## Funciones
- Registrar código único, nombre, precio en soles, stock entero y categoría.
- Buscar código exacto (HashMap) o nombre parcial (recorrido de ArrayList).
- Actualizar stock: seleccionar un producto o escribir su código, cambiar el stock y pulsar Actualizar stock. Los demás atributos no se editan con este botón.
- Eliminar por código con confirmación.
- Ordenar por nombre, precio o stock en ambos sentidos mediante Merge Sort implementado en Java.
- Reportar bajo stock: 0 a 5 unidades inclusive. Los agotados aparecen diferenciados.
- Validar campos vacíos, código duplicado, precio positivo con hasta dos decimales y stock entero no negativo.
- Guardar automáticamente los cambios en `~/.inventario-grupo7/productos.tsv` (carpeta personal del usuario). El botón Guardar permite reintentar si falla la escritura. No usa una base de datos ni está diseñado para acceso simultáneo desde varios equipos. El modo demostración no guarda cambios.

## Estructuras y complejidad (n = cantidad de productos)
| Operación | Estructura / algoritmo | Tiempo |
|---|---|---|
| Registrar | ArrayList + HashMap | O(1) promedio amortizado |
| Buscar por código | HashMap | O(1) promedio |
| Buscar por nombre | Recorrido secuencial | O(n) |
| Actualizar stock | HashMap | O(1) promedio |
| Eliminar | HashMap + ArrayList | O(n) |
| Ordenar | Merge Sort | O(n log n) |
| Bajo stock | Recorrido secuencial | O(n) |

Las complejidades corresponden a las operaciones en memoria, no incluyen refresco de la interfaz ni guardado en archivo (O(n)). Merge Sort requiere O(n) memoria auxiliar. La lista y el índice contienen referencias a los mismos productos; el código es inmutable.

## Clases
- Producto: entidad y validación.
- Inventario: operaciones y estructuras de datos.
- Ordenamiento: Merge Sort.
- AlmacenArchivo: lectura y escritura local.
- VentanaInventario: formulario, tabla, filtros y eventos.
- Main: inicio y datos ficticios de demostración.

## Pruebas y evidencias
`evidencias/` contiene capturas reales de la interfaz ejecutada con datos ficticios y registros de pruebas. Se compiló con `javac --release 17` en JDK 21. Se ejecutaron 31 comprobaciones de lógica y 8 de integración gráfica. No se verificó NetBeans/Maven ni Windows en este entorno.

Las pruebas no requieren JUnit. En NetBeans se pueden ejecutar los archivos de Test Packages `PruebasInventario.java` y `PruebasInterfaz.java` individualmente (Run File). La segunda necesita entorno gráfico.

## GitHub
Crear un repositorio y subir `src/`, `pom.xml`, `README.md`, `.gitignore` y, si se desea, las evidencias y scripts. No publicar datos reales de una tienda. El repositorio y el enlace de Drive aún deben crearse en las cuentas del grupo.
