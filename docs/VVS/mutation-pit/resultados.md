# Análisis de calidad de pruebas (Mutación con PIT)

## Metodología

Para evaluar la calidad real de las baterías de pruebas y comprobar si son capaces de detectar mutaciones, se ha ejecutado la herramienta PIT sobre las clases del proyecto.

Para poder lanzar el análisis sin que PIT falle, se han excluido mediante la etiqueta @Tag("known-bug") las pruebas que fallan intencionadamente por haber detectado defectos funcionales ya documentados en las issues del repositorio. También hemos ignorado los test de Performance ya que evalúan el tiempo de respuesta y no la lógica funcional. 

## Resultados iniciales

Al principio los tests daban los siguientes resultados globales:

![Resumen inicial de mutación](MutationReport-Antes.png)

* **Line Coverage:** 99 % (230/231)
* **Mutation Coverage:** 92 % (90/98)
* **Test Strength:** 92 % (90/98)

Habiendo margen de mejora en Config, Model y Service.

### Pruebas de mutación en Config

![Resultados iniciales en config](config/Config-Antes.png)

En este paquete se obtiene un 98 % de Line Coverage (62/63), un 73% de Mutation Coverage y Test Strength (8/11).

-DataSeeder.java  y GlobalExceptionHandler.java alcanzan el 100 % tanto en líneas como en mutación (2/2 y 6/6 respectivamente).

-OpenApiConfig.java (0/1) y WebConfig.java (0/2) mantienen mutantes sin matar al tratarse de configuración de infraestructura que no se ejercita en las pruebas unitarias ni de integración de controlador.

### Pruebas de mutación en Controller

![Resultados en controller](controller/Controller.png)

En este paquete se obtiene un 100% de Line Coverage, un 100% de Mutation Coverage y Test Strength . Por lo que no se han tenido que hacer pruebas adicionales o abrir issues relacionadas.

### Pruebas de mutación en Model

![Resultados iniciales en model](model/Model-Antes.png)

En este paquete se obtiene un 100% % de Line Coverage, un 95% de Mutation Coverage y Test Strength (35/37).

-ForecastPrediction
Como se puede ver en (model/ForecastPrediction.png) el mutante se encontraba en el método hashCode(), ya que la funcion no comprobaba que un objeto con datos distintos tenga un hascode distinto de 0.

### Pruebas de mutación en Service

![Resultados iniciales en service](service/Service-Antes.png)

En este paquete se obtiene un 100% % de Line Coverage, un 92% de Mutation Coverage y Test Strength (36/39).
