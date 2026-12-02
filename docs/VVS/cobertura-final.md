# Cobertura final de las pruebas

## Resultados finales

Tras realizar las pruebas unitarias, de integración y las nuevas pruebas derivadas del análisis de mutación, se ha vuelto a medir la cobertura del proyecto mediante JaCoCo.

![Cobertura final](cobertura-final.png)

## Comparación con la cobertura inicial

| Tipo de cobertura | Inicial | Final |
|---|---:|---:|
| Instrucciones | 21,63 % (278/1285) | 98,60 % (1267/1285) |
| Ramas | 11,11 % (6/54) | 96,30 % (52/54) |
| Líneas | 27,31 % (65/238) | 98,74 % (235/238) |
| Métodos | 26,92 % (21/78) | 98,72 % (77/78) |
| Clases | 68,75 % (11/16) | 100 % (16/16) |

Se observa un aumento considerable de la cobertura respecto al estado inicial del proyecto, alcanzando el 100 % de cobertura de instrucciones en los paquetes model, service, controller y dto.

## Justificación de la cobertura inferior al 100 %

Las únicas clases que no alcanzan el 100 % de cobertura son WebConfig y ErpApplication.

### WebConfig

![Cobertura de WebConfig](cobertura/WebConfig.png)

La parte del código que queda sin cubrir corresponde a la configuración de CORS para el entorno de producción y a algunas ramas de la condición que comprueba la variable FRONTEND_URL.

Las pruebas se han realizado en el entorno de desarrollo, centrándose en las funcionalidades del ERP y sin comprobar específicamente las distintas configuraciones de CORS.

### ErpApplication

![Cobertura de ErpApplication](cobertura/ErpApplication.png)

El método main() no se ha cubierto porque las pruebas de integración arrancan la aplicación mediante @SpringBootTest, por lo que no es necesario llamar directamente a este método para ejecutar las pruebas.

## Resultado de la ejecución final

Se han ejecutado un total de 370 pruebas:

- Pruebas superadas: 360.
- Fallos: 8.
- Errores: 2.
- Pruebas omitidas: 0.

Los fallos y errores corresponden a discrepancias detectadas durante la práctica y documentadas en las issues del repositorio.

Para obtener el informe final de cobertura se ha utilizado el comando:

`mvn clean test "-Dmaven.test.failure.ignore=true"`

Este parámetro permite generar el informe de JaCoCo aunque existan pruebas fallidas, sin excluirlas de la ejecución ni modificar sus resultados.

## Conclusiones

Se ha conseguido aumentar considerablemente la cobertura inicial del proyecto, alcanzando el 100 % en los paquetes correspondientes a las principales funcionalidades del ERP.

La cobertura restante corresponde a código de configuración y arranque de la aplicación que no se ha probado específicamente.

Además, mediante el análisis de mutación con PIT se han detectado carencias en las pruebas que no se habían identificado mediante el análisis de cobertura, demostrando que una cobertura del 100 % no garantiza que las pruebas detecten todos los errores.