# Análisis de cobertura inicial

## Herramienta

- JaCoCo 0.8.12.
- Java 21.
- Maven.
- JUnit 5.

El análisis se ha realizado ejecutando:

```bash
mvn clean test
```

El informe se genera en `backend/erp/target/site/jacoco/index.html`.

## Estado inicial

El análisis se realiza antes de incorporar nuevas pruebas al proyecto original.

El proyecto dispone de tres pruebas originales, todas ellas superadas correctamente.

## Resultados

| Métrica | Elementos cubiertos | Total | Cobertura |
|---|---:|---:|---:|
| Instrucciones | 278 | 1285 | 21,63 % |
| Ramas | 6 | 54 | 11,11 % |
| Líneas | 65 | 238 | 27,31 % |
| Métodos | 21 | 78 | 26,92 % |
| Clases | 11 | 16 | 68,75 % |

## Cobertura por paquetes

| Paquete | Instrucciones | Ramas |
|---|---:|---:|
| model | 12 % | 0 % |
| service | 9 % | 18 % |
| controller | 6 % | N/A |
| config | 51 % | 50 % |
| dto | 0 % | N/A |
| erp | 37 % | N/A |

## Interpretación

La cobertura inicial del proyecto es reducida, especialmente en los paquetes de modelo, servicios, controladores y DTO.

La cobertura de ramas es inferior a la de instrucciones, lo que indica que gran parte de las decisiones del código no han sido ejercitadas.

Parte de la cobertura obtenida puede deberse a la inicialización del contexto de Spring Boot y no a la comprobación explícita de funcionalidades.

Estos resultados se utilizarán como línea base para evaluar la evolución de la cobertura tras la incorporación de nuevas pruebas.

## Informe de JaCoCo

![Cobertura inicial](cobertura-inicial.png)