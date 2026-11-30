# Análisis estático funcional de caja blanca — SpotBugs

## Resultados

Tras ejecutar SpotBugs sobre el código del backend, se detectaron dos avisos.

### ProductService — THROWS_METHOD_THROWS_RUNTIMEEXCEPTION

- Método: `update()`.
- Línea: 80.
- Categoría: Bad practice.
- Resultado: hallazgo confirmado.

El método lanza una excepción genérica cuando el producto no existe, dificultando la distinción entre este error y otros errores internos.

Documentamos mediante una issue en GitHub. (Issue 10)

![Resultado ProductService](Issue-10.png)

### ProductController — EI_EXPOSE_REP2

- Método: constructor.
- Línea: 34.
- Categoría: Malicious code vulnerability.
- Resultado: falso positivo contextual.

SpotBugs detecta que el constructor guarda una referencia a un objeto externo que puede ser modificado.

Sin embargo, esto forma parte de la inyección de dependencias de Spring Boot, ya que el controlador necesita utilizar la misma instancia del servicio que le proporciona Spring.

Por este motivo, consideramos que se trata de un falso positivo y descartamos el aviso, ya que no hemos detectado ningún problema real en este caso.

![Resultado ProductController](ProductController.png)

## Conclusiones

- Avisos detectados: 2.
- Hallazgos confirmados: 1.
- Falsos positivos contextuales: 1.
- Issues generadas: 1.