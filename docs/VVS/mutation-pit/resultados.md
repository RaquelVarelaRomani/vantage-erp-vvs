# Análisis de calidad de pruebas (Mutación con PIT)

## Metodología

Para evaluar la calidad real de las baterías de pruebas y comprobar si son capaces de detectar mutaciones, se ha ejecutado la herramienta PIT sobre las clases del proyecto.

Para poder lanzar el análisis sin que PIT falle, se han excluido mediante la etiqueta @Tag("known-bug") las pruebas que fallan intencionadamente por haber detectado defectos funcionales ya documentados en las issues del repositorio. También hemos ignorado los test de Performance ya que evalúan el tiempo de respuesta y no la lógica funcional.

## Resultados iniciales

Al principio los tests daban los siguientes resultados globales:

![Resumen inicial de mutación](MutationReport-Antes.png)

- **Line Coverage:** 99 % (230/231)
- **Mutation Coverage:** 92 % (90/98)
- **Test Strength:** 92 % (90/98)

Habiendo margen de mejora en Config, Model y Service.

### Pruebas de mutación en Config

![Resultados iniciales en config](config/Config-Antes.png)

En este paquete se obtiene un 98 % de Line Coverage (62/63) y un 73 % de Mutation Coverage y Test Strength (8/11).

- DataSeeder.java y GlobalExceptionHandler.java alcanzan el 100 % tanto en líneas como en mutación (2/2 y 6/6 respectivamente).
- OpenApiConfig.java (0/1) y WebConfig.java (0/2) mantienen mutantes sin matar al tratarse de configuración de infraestructura que no se ejecuta en las pruebas unitarias ni de integración de controlador.

### Pruebas de mutación en Controller

![Resultados en controller](controller/Controller.png)

En este paquete se obtiene un 100 % de Line Coverage, un 100 % de Mutation Coverage y Test Strength, por lo que no se han tenido que hacer pruebas adicionales o abrir issues relacionadas.

### Pruebas de mutación en Model

![Resultados iniciales en model](model/Model-Antes.png)

En este paquete se obtiene un 100 % de Line Coverage y un 95 % de Mutation Coverage y Test Strength (35/37).

#### ForecastPrediction

![Mutante en ForecastPrediction](model/ForecastPrediction-Antes.png)

Como se puede ver en la captura, el mutante se encontraba en el método hashCode(), ya que los tests no comprobaban que un objeto con datos distintos tenga un hashCode distinto de 0. Por ello, se crea un nuevo test en ForecastPredictionTest llamado testHashCodeNoEsCeroParaObjetoConDatos.

Después de los cambios quedaría así:

![Resultado final en ForecastPrediction](model/ForecastPrediction.png)

Con los cambios se ha conseguido un Line Coverage, Mutation Coverage y Test Strength del 100 %.

### Pruebas de mutación en Service

![Resultados iniciales en service](service/Service-Antes.png)

En este paquete se obtiene un 100 % de Line Coverage y un 92 % de Mutation Coverage y Test Strength (36/39).

#### ForecastingService

![Mutante en ForecastingService](service/ForecastingService-Antes.png)

Como se puede ver en la captura, inicialmente se obtenía una mutation coverage de 18/21 debido a 3 mutantes supervivientes:

1. **Línea 36 (if (estimatedDays < 1) cambiado a <=):** Es un mutante equivalente para entradas válidas (stock >= 1), ya que el resultado siempre es al menos 1. El único caso que lo diferenciaría es stock = 0, que corresponde a la issue abierta: "ForecastingService.predict() devuelve 1 día restante cuando el stock actual es 0" y está excluido de PIT con @Tag("known-bug").
2. **Línea 42 (estimatedDays <= 7 cambiado a <):** Faltaba verificar el mensaje "Repor em breve" en la frontera exacta de 7 días. Se añade el test testPredictFronteraExactaSieteDiasMensaje para matarlo.
3. **Línea 52 ((minLevel * 0.75) + 1.0 cambiado a -):** Ningún test comprobaba el cálculo exacto de días con un stock mínimo alto. Se añade testPredictCalculoExactoDiasConMinStockAlto (stock = 80, minLevel = 20) para cubrir esta operación.

Después de los cambios quedaría así:

![Resultado final en ForecastingService](service/ForecastingService.png)

Se puede ver que aún queda un mutation coverage de 20/21, ya que corresponde con la línea 36 y la issue abierta "ForecastingService.predict() devuelve 1 día restante cuando el stock actual es 0".