# Análisis de calidad de pruebas (Mutación con PIT)

## Metodología

Para evaluar la calidad real de las baterías de pruebas y comprobar si son capaces de detectar mutaciones, se ha ejecutado la herramienta PIT sobre las clases del proyecto.

Para poder lanzar el análisis sin que PIT falle, se han excluido mediante la etiqueta @Tag("known-bug") y el parámetro -DexcludedGroups=known-bug las pruebas que reproducen defectos funcionales ya documentados en las issues del repositorio. También se han excluido las pruebas de rendimiento, ya que evalúan el tiempo de ejecución y no la lógica funcional.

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
- OpenApiConfig.java (0/1) y WebConfig.java (0/2) mantienen mutantes supervivientes, ya que no se han realizado pruebas específicas sobre estas clases de configuración. Las pruebas se han centrado en las funcionalidades del ERP.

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

#### Product

![Mutante en Product](model/Product-Antes.png)

Como se puede ver en la captura, el mutante se encontraba en el método hashCode(), ya que los tests existentes no detectaban que devolviese siempre 0. Por ello, se crea un nuevo test en ProductTest llamado shouldReturnDifferentHashCodesForProductsWithDifferentIds, que comprueba que dos productos con distintos identificadores generan valores hash diferentes para los casos seleccionados.

Después de los cambios quedaría así:

![Resultado final en Product](model/Product.png)

![Resultado final en Model](model/Model.png)

Tras añadir las nuevas pruebas en ForecastPredictionTest y ProductTest, se obtiene un 100 % de Line Coverage, Mutation Coverage y Test Strength en el paquete model (37/37 mutantes eliminados). No ha sido necesario abrir nuevas issues, ya que las mutaciones han permitido detectar carencias en las pruebas existentes y no defectos en el código original.

### Pruebas de mutación en Service

![Resultados iniciales en service](service/Service-Antes.png)

En este paquete se obtiene un 100 % de Line Coverage y un 92 % de Mutation Coverage y Test Strength (36/39).

#### ForecastingService

![Mutante en ForecastingService](service/ForecastingService-Antes.png)

Como se puede ver en la captura, inicialmente se obtenía una mutation coverage de 18/21 debido a 3 mutantes supervivientes:

1. **Línea 36 (if (estimatedDays < 1) cambiado a <=):** Es un mutante equivalente, ya que cuando estimatedDays es igual a 1, se le vuelve a asignar el mismo valor. Por tanto, ambas versiones presentan el mismo comportamiento.
2. **Línea 42 (estimatedDays <= 7 cambiado a <):** Faltaba verificar el mensaje "Repor em breve" en la frontera exacta de 7 días. Se añade el test testPredictFronteraExactaSieteDiasMensaje para matarlo.
3. **Línea 52 ((minLevel * 0.75) + 1.0 cambiado a -):** Ningún test comprobaba el cálculo exacto de días con un stock mínimo alto. Se añade testPredictCalculoExactoDiasConMinStockAlto (stock = 80, minLevel = 20) para cubrir esta operación.

Después de los cambios quedaría así:

![Resultado final en ForecastingService](service/ForecastingService.png)

Se puede ver que aún queda una Mutation Coverage de 20/21 debido al mutante equivalente de la línea 36. PIT cambia la condición < 1 por <= 1, pero ambas versiones producen el mismo resultado. La única diferencia se da cuando estimatedDays es igual a 1, ya que el código mutado le vuelve a asignar el valor que ya tenía.
Por este motivo, no se han añadido nuevas pruebas para eliminarlo, ya que la mutación no altera el comportamiento del programa.

## Resultados finales

Tras añadir las nuevas pruebas derivadas del análisis de mutación, se obtienen los siguientes resultados:

![Resumen final de mutación](MutationReport-Final.png)

- **Line Coverage:** 99 % (230/231)
- **Mutation Coverage:** 96 % (94/98)
- **Test Strength:** 96 % (94/98)

Se han añadido un total de cuatro pruebas a partir de los resultados obtenidos con PIT, consiguiendo eliminar cuatro mutantes.

Los cuatro mutantes restantes corresponden a tres mutantes de las clases de configuración y un mutante equivalente en ForecastingService.

El análisis de mutación ha permitido mejorar la calidad de las pruebas existentes, detectando carencias que no se habían identificado mediante el análisis de cobertura.