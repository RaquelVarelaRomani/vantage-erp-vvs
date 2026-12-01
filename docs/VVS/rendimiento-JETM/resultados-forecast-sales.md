# Análisis de rendimiento con JETM – Forecast, Sales e Inventory

## Metodología

Para comprobar el rendimiento de las operaciones de predicción de stock, ventas e inventario, se han implementado pruebas dinámicas no funcionales de caja blanca usando la librería JETM, cubriendo pruebas de unidad y de integración.

En cada escenario se lanzan primero 10 iteraciones de calentamiento y luego se registran 50 mediciones reales a partir de las cuales se calculan los tiempos medio, mínimo, máximo y acumulado.

Se han establecido umbrales de referencia basándose en las primeras ejecuciones de prueba, dejando un margen amplio para absorber posibles fluctuaciones del entorno.

## Pruebas unitarias

Los test unitarios se implementan en ForecastingServicePerformanceTest

En este caso se emplea Mockito para simular el comportamiento de ProductRepository, para no depender de una base de datos.Además, el tiempo medio de cada operación se ha fijado en 5 ms

![Resultados de las pruebas unitarias](resultados-unitarias-rendimiento-forecast.png)

## Pruebas de integración

Las pruebas de integración se implementan en ForecastSalesInventoryPerformanceIntegrationTest

Aquí se hacen las pruebas trabajando contra el repositorio real y la base de datos en memoria H2.

Para estas pruebas se ha definido un límite medio de 20 ms en las consultas habituales y de 50 ms para la predicción de 1000 productos.

![Resultados de las pruebas de integración](resultados-integracion-rendimiento-forecast.png)

## Comparación de resultados

Tiempos medios obtenidos en una ejecución representativa de cada conjunto de pruebas:

| Operación | Unidad (ms) | Integración (ms) |
|---|---:|---:|
| predict (producto existente) | 0,089 | 1,265 |
| predict (producto inexistente) | 0,116 | 1,488 |
| forecastSummary (10 productos) | 0,123 | 4,528 |
| forecastSummary (1000 productos) | 0,511 | 12,830 |
| getSales | 0,058 | 0,028 |
| getInventoryMovements | 0,057 | 0,056 |


## Conclusiones

En total se han ejecutado 13 escenarios de rendimiento: 6 a nivel unitario y 7 de integración.

Las funciones de predicción aumentan su tiempo de respuesta al interactuar con la base de datos, notándose especialmente al procesar 1000 productos de golpe.
En cambio, getSales y getInventoryMovements mantienen valores similares en ambas pruebas, ya que devuelven listas estáticas en memoria sin realizar consultas a la base de datos.

Todos los promedios quedan muy por debajo de los límites definidos, por lo que no ha hecho falta registrar issues nuevas.

Los resultados corresponden al entorno de pruebas con H2 y no necesariamente representan el rendimiento en producción.