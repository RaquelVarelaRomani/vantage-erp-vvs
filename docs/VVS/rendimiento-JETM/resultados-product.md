# Pruebas de rendimiento con JETM – Product

## Metodología

Se han realizado pruebas dinámicas no funcionales de caja blanca utilizando JETM para evaluar el rendimiento de las operaciones relacionadas con los productos, tanto a nivel unitario como de integración.

En cada prueba se realizan 10 ejecuciones de calentamiento y 50 mediciones, obteniendo los tiempos medios, mínimos, máximos y totales de ejecución.

Como el proyecto no establece requisitos temporales explícitos, se han definido límites orientativos a partir de las primeras mediciones, dejando margen para las posibles variaciones entre ejecuciones.

## Pruebas unitarias

Las pruebas se encuentran en `ProductServicePerformanceTest.java`.

Se utiliza Mockito para simular el repositorio y medir el rendimiento del servicio de forma aislada, sin acceder a la base de datos.

Se establece un tiempo medio máximo de 5 ms para cada prueba.

![Resultados de las pruebas unitarias](resultados-unitarias-rendimiento.png)

## Pruebas de integración

Las pruebas se encuentran en `ProductPerformanceIntegrationTest.java`.

A diferencia de las pruebas unitarias, se utiliza el repositorio real y la base de datos H2. Se accede directamente al servicio para medir el rendimiento de la lógica de negocio y la persistencia, sin incluir el coste de las peticiones HTTP.

Se establece un tiempo medio máximo de 20 ms para las operaciones habituales y de 50 ms para el listado de 1000 productos.

![Resultados de las pruebas de integración](resultados-integracion-rendimiento.png)

## Comparación de resultados

Tiempos medios obtenidos en una ejecución representativa de cada conjunto de pruebas:

| Operación | Unidad (ms) | Integración (ms) |
|---|---:|---:|
| findAll (10 productos) | 0,117 | 2,181 |
| findAll (1000 productos) | 0,178 | 7,866 |
| findById | 0,180 | 1,707 |
| save | 0,159 | 0,940 |
| update | 0,266 | 2,208 |
| deleteById | 0,139 | 1,625 |

La comprobación de stock crítico no se incluye en la comparación directa porque en las pruebas unitarias se comprueba el stock de 1000 productos, mientras que en integración se recupera un producto de la base de datos y se comprueba su stock.

## Conclusiones

Se han realizado un total de 14 pruebas de rendimiento, 7 unitarias y 7 de integración.

Los tiempos de ejecución aumentan al incorporar el acceso a la base de datos, especialmente en la lista de 1000 productos.

Se han realizado varias ejecuciones y se han observado variaciones en los tiempos obtenidos, que se pueden deber a factores como la carga del equipo.

Todos los tiempos medios obtenidos cumplen los límites establecidos, por lo que no se han detectado problemas de rendimiento en los escenarios evaluados y no ha sido necesario abrir nuevas issues.

Los resultados corresponden al entorno de pruebas con H2 y no necesariamente representan el rendimiento en producción.