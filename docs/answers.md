# Respuestas

**Estudiante:** Christian Muñoz

## Desafío 1: Casos de prueba

### Técnica de diseño

Los casos se derivaron **solo de las reglas de cobro** (caja negra), sin mirar la implementación, usando:

- **Particiones de equivalencia**: para cada entrada se identificaron clases válidas e inválidas.
- **Análisis de valores límite**: para cada frontera numérica (0, 15, 60, 480 y 1440 minutos) se prueba el valor justo en el límite y el inmediatamente siguiente, porque ahí se concentran los errores de tipo `<` vs `<=`.
- **Ejemplos del enunciado**: los cuatro ejemplos se incluyen tal cual como oráculo (TC-07, TC-14, TC-34, TC-32).
- **Combinación de reglas**: los casos de la regla 5 combinan recargo y tope para verificar el *orden* de aplicación (primero tope, después recargo).

| Entrada | Clases válidas | Clases inválidas | Límites |
|---|---|---|---|
| `minutes` | [0, 15] gratis · [16, 480] por hora · [481, 1440] con tope | `< 0` · `> 1440` | -1, 0, 15, 16, 60, 61, 480, 481, 1440, 1441 |
| `vehicleType` | `CAR`, `MOTORCYCLE`, `PICKUP` | otro texto, minúsculas, `null`, vacío | — |
| `weekend` | `true`, `false` | — | — |

### Casos de prueba

Automatizados en `src/test/java/cl/ufro/isoft/parking/ParkingFeeCalculatorTest.java` (JUnit 6, pruebas parametrizadas agrupadas por regla con `@Nested`).

| ID | Regla | Minutos | Tipo | F. semana | Esperado | Justificación | Resultado con código heredado |
|---|---|---|---|---|---|---|---|
| TC-01 | 1 | -1 | CAR | No | `IllegalArgumentException` | Límite inferior inválido | ✅ |
| TC-02 | 1 | 1441 | CAR | No | `IllegalArgumentException` | Límite superior inválido | ✅ |
| TC-03 | 1 | `Integer.MIN_VALUE` | CAR | No | `IllegalArgumentException` | Extremo de la clase inválida | ✅ |
| TC-04 | 1 | `Integer.MAX_VALUE` | CAR | No | `IllegalArgumentException` | Extremo de la clase inválida | ✅ |
| TC-05 | 1 | 0 | CAR | No | $0 | Límite inferior válido | ✅ |
| TC-06 | 1 | 1440 | CAR | No | $9.600 | Límite superior válido (24 h → tope) | ✅ |
| TC-07 | 2 | 10 | CAR | No | $0 | Ejemplo del enunciado | ✅ |
| TC-08 | 2 | 15 | CAR | No | $0 | Límite del tiempo gratis | ❌ cobró $1.200 |
| TC-09 | 2 | 15 | MOTORCYCLE | No | $0 | Límite del tiempo gratis en otro tipo | ❌ cobró $600 |
| TC-10 | 2 | 15 | PICKUP | Sí | $0 | Gratis también con recargo | ❌ cobró $1.800 |
| TC-11 | 2/3 | 16 | CAR | No | $1.200 | Primer minuto pagado: se cobra **todo** el tiempo | ✅ |
| TC-12 | 3 | 60 | CAR | No | $1.200 | Hora exacta | ✅ |
| TC-13 | 3 | 61 | CAR | No | $2.400 | Fracción de hora | ✅ |
| TC-14 | 3 | 90 | CAR | No | $2.400 | Ejemplo del enunciado | ✅ |
| TC-15 | 3 | 60 | MOTORCYCLE | No | $600 | Tarifa moto, hora exacta | ✅ |
| TC-16 | 3 | 61 | MOTORCYCLE | No | $1.200 | Tarifa moto, fracción | ✅ |
| TC-17 | 3 | 60 | PICKUP | No | $1.500 | Tarifa camioneta, hora exacta | ✅ |
| TC-18 | 3 | 61 | PICKUP | No | $3.000 | Tarifa camioneta, fracción | ✅ |
| TC-19 | 3 | 90 | `BUS` | No | `IllegalArgumentException` | Tipo desconocido | ✅ |
| TC-20 | 3 | 90 | `car` | No | `IllegalArgumentException` | Tipo en minúsculas no es válido | ✅ |
| TC-21 | 3 | 90 | `null` | No | `IllegalArgumentException` | Tipo nulo | ✅ |
| TC-22 | 3 | 90 | `""` | No | `IllegalArgumentException` | Tipo vacío | ✅ |
| TC-23 | 3 | 10 | `BUS` | No | `IllegalArgumentException` | El tipo se valida aunque la estadía sea gratis | ✅ |
| TC-24 | 4 | 420 | CAR | No | $8.400 | 7 h, bajo el tope | ✅ |
| TC-25 | 4 | 437 | CAR | No | $9.600 | 7 h 17 min → 8 h por fracción: alcanza justo el tope | ✅ |
| TC-26 | 4 | 480 | CAR | No | $9.600 | Límite del tope (8 h) | ✅ |
| TC-27 | 4 | 481 | CAR | No | $9.600 | 9 h → se aplica el tope | ✅ |
| TC-28 | 4 | 480 | MOTORCYCLE | No | $4.800 | Límite del tope moto | ✅ |
| TC-29 | 4 | 481 | MOTORCYCLE | No | $4.800 | Sobre el tope moto | ❌ cobró $5.400 |
| TC-30 | 4 | 1440 | MOTORCYCLE | No | $4.800 | Máximo de minutos, tope moto | ❌ cobró $9.600 |
| TC-31 | 4 | 480 | PICKUP | No | $12.000 | Límite del tope camioneta | ✅ |
| TC-32 | 4 | 600 | PICKUP | No | $12.000 | Ejemplo del enunciado | ✅ |
| TC-33 | 4 | 1440 | PICKUP | No | $12.000 | Máximo de minutos, tope camioneta | ✅ |
| TC-34 | 5 | 90 | MOTORCYCLE | Sí | $1.440 | Ejemplo del enunciado | ✅ |
| TC-35 | 5 | 90 | CAR | Sí | $2.880 | Recargo sobre auto | ✅ |
| TC-36 | 5 | 61 | PICKUP | Sí | $3.600 | Recargo sobre camioneta | ✅ |
| TC-37 | 5 | 600 | PICKUP | Sí | $14.400 | Recargo **después** del tope (antes daría $18.000 → $12.000) | ✅ |
| TC-38 | 5 | 1440 | MOTORCYCLE | Sí | $5.760 | Recargo después del tope moto | ❌ cobró $11.520 |
| TC-39 | 5 | 1440 | CAR | Sí | $11.520 | Recargo después del tope auto | ✅ |

**Supuesto documentado:** el tipo de vehículo se valida siempre, antes de revisar el tiempo gratis (TC-23). Es lo que hacía el código heredado y la regla 3 no exceptúa las estadías gratuitas.

### Defectos encontrados

Sobre el código recibido, 6 de los 39 casos fallaron. Corresponden a **dos defectos**:

| # | Casos que lo detectan | Síntoma | Causa | Corrección (commit) |
|---|---|---|---|---|
| 1 | TC-08, TC-09, TC-10 | Una estadía de exactamente 15 minutos cobra una hora | Error de valor límite: la condición de tiempo gratis era `minutes < 15`, pero la regla dice "**hasta** 15 minutos". El error estaba repetido en los tres bloques de vehículo (código duplicado). | `minutes <= 15` en los tres bloques (`fix: las estadias de hasta 15 minutos no pagan`) |
| 2 | TC-29, TC-30, TC-38 | Las motos sobre 8 horas pagan hasta $9.600 (o $11.520 en fin de semana) | Error de copiar y pegar: el bloque `MOTORCYCLE` se copió del de `CAR` y conservó el tope `9600` en vez de `4800` (8 h × $600). | Tope `4800` (`fix: tope diario de MOTORCYCLE es $4.800`) |

El historial de `feature/tests` muestra el ciclo: primero el commit con las pruebas (6 fallan), luego un commit por defecto. Tras ambas correcciones pasan los 39 casos y JaCoCo reporta **100 % de líneas y ramas** en `ParkingFeeCalculator`.

Otras observaciones (no son defectos funcionales, se abordan en el Desafío 4): `System.out.println` en código de producción, variable `discount` sin uso, código comentado y lógica triplicada por tipo de vehículo, que es justamente lo que permitió que ambos defectos existieran.

## Desafío 2: Caja blanca

### Código numerado

```java
public int calculate(int excessMinutes, boolean repeatOffender, boolean reservedZone) {
    int penalty = 0;                                   // 1
    if (excessMinutes > 0) {                           // 1  (predicado)
        penalty = 5000;                                // 2
        while (excessMinutes > 60                      // 3  (predicado)
               && penalty < 20000) {                   // 4  (predicado)
            penalty += 3000;                           // 5
            excessMinutes -= 60;                       // 5
        }
        if (reservedZone) {                            // 6  (predicado)
            penalty += 10000;                          // 7
        } else if (repeatOffender) {                   // 8  (predicado)
            penalty += 4000;                           // 9
        }
    }
    return penalty;                                    // 10
}
```

La condición compuesta del `while` se separa en dos nodos predicado (3 y 4), porque cada condición simple es una decisión distinta (cortocircuito de `&&`).

### Grafo de flujo

```mermaid
flowchart TD
    N1(("1<br/>penalty=0<br/>excess > 0?"))
    N2(("2<br/>penalty=5000"))
    N3(("3<br/>excess > 60?"))
    N4(("4<br/>penalty < 20000?"))
    N5(("5<br/>penalty+=3000<br/>excess-=60"))
    N6(("6<br/>reservedZone?"))
    N7(("7<br/>penalty+=10000"))
    N8(("8<br/>repeatOffender?"))
    N9(("9<br/>penalty+=4000"))
    N10(("10<br/>return"))

    N1 -- V --> N2
    N1 -- F --> N10
    N2 --> N3
    N3 -- V --> N4
    N3 -- F --> N6
    N4 -- V --> N5
    N4 -- F --> N6
    N5 --> N3
    N6 -- V --> N7
    N6 -- F --> N8
    N7 --> N10
    N8 -- V --> N9
    N8 -- F --> N10
    N9 --> N10
```

Aristas (14): 1→2, 1→10, 2→3, 3→4, 3→6, 4→5, 4→6, 5→3, 6→7, 6→8, 7→10, 8→9, 8→10, 9→10.

### Complejidad ciclomática

Se calculó de las tres formas, que coinciden:

| Fórmula | Cálculo | V(G) |
|---|---|---|
| Aristas − nodos + 2 | 14 − 10 + 2 | **6** |
| Nodos predicado + 1 | 5 (nodos 1, 3, 4, 6, 8) + 1 | **6** |
| Regiones del grafo | 5 regiones cerradas + 1 exterior | **6** |

JaCoCo lo confirma de forma independiente: reporta complejidad 7 para la clase, que es 6 de `calculate` más 1 del constructor por defecto.

**Interpretación:** V(G) = 6 es una complejidad **baja** (rango 1–10: método simple, bajo riesgo y fácil de mantener). Indica que existen **6 caminos linealmente independientes**, por lo que se necesitan al menos 6 casos para recorrer todos y es también una cota superior de los casos necesarios para cubrir todas las ramas. No justifica refactorizar el método; el riesgo está en el ciclo, cuya salida depende de dos condiciones.

### Caminos independientes y casos de prueba

| Caso | Camino | Exceso | Reincidente | Zona reservada | Esperado | Qué recorre |
|---|---|---|---|---|---|---|
| C1 | 1-10 | 0 | false | false | $0 | Sin exceso |
| C2 | 1-2-3-6-8-10 | 30 | false | false | $5.000 | Multa base, sin recargos |
| C3 | 1-2-3-6-7-10 | 30 | false | true | $15.000 | Recargo zona reservada |
| C4 | 1-2-3-6-8-9-10 | 30 | true | false | $9.000 | Recargo reincidente |
| C5 | 1-2-3-4-5-3-6-8-10 | 90 | false | false | $8.000 | El ciclo itera y termina porque el exceso baja a 60 o menos (3 F) |
| C6 | 1-2-3-4-5-3-…-4-6-8-10 | 400 | false | false | $20.000 | El ciclo termina por el límite de la multa (4 F) |

El camino de base 1-2-3-4-6-8-10 es **no factible** tal cual: en la primera evaluación `penalty` vale 5.000 y el predicado 4 siempre es verdadero. Para recorrer la arista 4→6 hay que iterar el ciclo 5 veces (5.000 → 20.000) con exceso mayor a 360 minutos; por eso C6 usa 400 minutos (tras 5 iteraciones queda un exceso de 100 > 60 y sale por `penalty < 20000` falso).

Automatizados en `src/test/java/cl/ufro/isoft/parking/PenaltyCalculatorTest.java`. Se agregaron además casos complementarios de límite (exceso negativo, 60 y 61 minutos, salida exacta con 360 minutos, ambas banderas activas y multa máxima de $30.000). Resultado: **100 % de líneas y ramas** cubiertas en `PenaltyCalculator`.

Observación: si el vehículo está en zona reservada y además es reincidente, solo se suma el recargo de zona reservada (`else if`). No hay reglas escritas para las multas, así que se documenta como comportamiento actual, verificado por una prueba, sin modificarlo.

## Desafío 3: Convenios con TDD

`AgreementDiscount.apply(int fee, String agreement, int purchaseAmount)` se construyó en la rama `feature/tdd` con ciclos **rojo → verde → refactor**: cada regla entra primero como prueba que falla (commit `test(red)`), luego con el código mínimo que la hace pasar (commit `feat(green)`), y cuando el diseño lo pidió, con un commit `refactor` que mantiene todo en verde.

### Ciclos y evidencia

Cada commit se exportó por separado (`git archive`) y se ejecutó `./mvnw test` sobre él. Resultado:

| # | Commit | Fase | Regla | Pruebas (fallos) |
|---|---|---|---|---|
| 1 | `224c3cd` sin convenio se conserva la tarifa | 🔴 red | R1 | 54 (3 fallan) |
| | `cd777a1` retornar la tarifa cuando no hay convenio | 🟢 green | | 54 (0) |
| 2 | `8c2ddad` STUDENT descuenta 30 % y descarta decimales | 🔴 red | R2 | 56 (2 fallan) |
| | `a23c949` aplicar 30 % al convenio STUDENT | 🟢 green | | 56 (0) |
| 3 | `26620e2` STAFF descuenta 50 % | 🔴 red | R2 | 58 (2 fallan) |
| | `1bf3604` aplicar 50 % al convenio STAFF | 🟢 green | | 58 (0) |
| 4 | `e872a4b` compras ≥ $20.000 rebajan $1.000 después del convenio | 🔴 red | R3 | 61 (2 fallan) |
| | `6575aa6` rebajar $1.000 por compras sobre el umbral | 🟢 green | | 61 (0) |
| 5 | `912548f` el monto final nunca es menor que $0 | 🔴 red | R4 | 64 (2 fallan) |
| | `b9952ae` limitar el monto final a un mínimo de $0 | 🟢 green | | 64 (0) |
| | `72973fb` extraer constantes y cálculo del descuento | 🔵 refactor | | 64 (0) |
| 6 | `3ee3a20` convenio desconocido lanza `IllegalArgumentException` | 🔴 red | R5 | 66 (2 fallan) |
| | `8842cf9` rechazar convenios desconocidos | 🟢 green | | 66 (0) |
| 7 | `325c3e2` tarifa negativa lanza `IllegalArgumentException` | 🔴 red | R5 | 69 (2 fallan) |
| | `79e99f8` validar que la tarifa no sea negativa | 🟢 green | | 69 (0) |
| 8 | `cdd76fb` compras negativas lanzan `IllegalArgumentException` | 🔴 red | R5 | 71 (2 fallan) |
| | `2cb9149` validar que el monto de compras no sea negativo | 🟢 green | | 71 (0) |
| 9 | `1f4d0c4` tarifas grandes no desbordan el cálculo | 🔴 red | R2 | 73 (2 fallan) |
| | `472bac0` calcular el descuento con aritmética `long` | 🟢 green | | 73 (0) |
| | `aae1882` extraer validación de montos y documentar | 🔵 refactor | | 73 (0) |

Los totales incluyen las 51 pruebas de los desafíos 1 y 2, que siguen pasando en todos los commits. En los commits rojos el código compila (el primero agrega solo un esqueleto que retorna 0), así que el fallo es siempre una aserción y no un error de compilación.

### Casos de prueba (`AgreementDiscountTest`)

| Regla | Tarifa | Convenio | Compras | Esperado | Por qué |
|---|---|---|---|---|---|
| R1 | 2.400 | `null`, `""`, `"   "` | 0 | $2.400 | Sin convenio no hay descuento |
| R2 | 2.400 | STUDENT | 0 | $1.680 | Ejemplo del enunciado |
| R2 | 1.001 | STUDENT | 0 | $700 | 700,7 → se descartan decimales |
| R2 | 2.400 | STAFF | 0 | $1.200 | 50 % |
| R2 | 999 | STAFF | 0 | $499 | 499,5 → se descartan decimales |
| R3 | 2.400 | `null` | 20.000 | $1.400 | Ejemplo del enunciado, límite exacto |
| R3 | 2.400 | `null` | 19.999 | $2.400 | Justo bajo el umbral |
| R3 | 2.400 | STUDENT | 25.000 | $680 | Rebaja **después** del convenio (antes daría $980) |
| R4 | 1.200 | STAFF | 25.000 | $0 | Ejemplo del enunciado (600 − 1.000) |
| R4 | 500 / 1.000 | `null` | 20.000 | $0 | Negativo y cero exacto |
| R5 | 2.400 | `VIP`, `student` | 0 | `IllegalArgumentException("Agreement without barrier")` | Convenio desconocido (los nombres distinguen mayúsculas) |
| R5 | -1 / -2.400 | STUDENT | 0 | `IllegalArgumentException` | Tarifa negativa |
| R5 | 0 | STUDENT | 0 | $0 | Tarifa $0 es válida (límite) |
| R5 | 2.400 | `null` | -1 / -20.000 | `IllegalArgumentException` | Compras negativas |
| R2 | 2.147.483.647 | STUDENT / STAFF | 0 | $1.503.238.552 / $1.073.741.823 | `fee * 70` desborda `int`; se calcula en `long` |

**Supuestos:** un convenio formado solo por espacios se trata como vacío (R1), y los nombres de convenio distinguen mayúsculas, igual que los tipos de vehículo de `ParkingFeeCalculator`.

### Diseño resultante

`apply` valida las entradas, aplica el convenio con un `switch` (el `default` rechaza los desconocidos), descuenta la rebaja por compras y acota a 0 con `Math.max`. El descuento usa división entera sobre `long`, que descarta los decimales y evita el desbordamiento. Cobertura de `AgreementDiscount`: 100 % de líneas y ramas.

## Desafío 4: Calidad con SonarQube

Servidor: SonarQube Community Build 26.12 local (`http://localhost:9000`), proyecto `parking`, perfil de calidad por defecto para Java (**Sonar way core**) y quality gate por defecto. Comando usado en ambos análisis:

```bash
./mvnw clean verify sonar:sonar -Dsonar.token=<token>
```

### Análisis 1: código recibido

Se analizó el código tal como venía en el template (commit `923b6eb`, exportado con `git archive`), sin pruebas.

![Dashboard del código recibido](img/01-sonar-original-dashboard.png)

![Duplicación del código recibido](img/02-sonar-original-measures.png)

![Complejidad cognitiva del código recibido](img/03-sonar-original-complexity.png)

| Archivo | Líneas de código | Complejidad ciclomática | Complejidad cognitiva | Duplicación | Cobertura |
|---|---|---|---|---|---|
| `ParkingFeeCalculator.java` | 72 | 19 | **76** | **62,2 %** (51 líneas, 2 bloques) | 0 % |
| `PenaltyCalculator.java` | 19 | 6 | 7 | 0 % | 0 % |

### Qué se decidió refactorizar y por qué

El perfil *Sonar way core* no levantó issues (0 bugs, 0 vulnerabilidades, 0 code smells), así que la decisión se basó en las **métricas** que sí marcó en rojo:

| Hallazgo de SonarQube | Diagnóstico | Decisión | Commit |
|---|---|---|---|
| Cobertura 0 % (55 líneas sin cubrir) | Código que nunca se había probado | Pruebas de los desafíos 1 a 3 | `feature/tests`, `feature/tdd` |
| Duplicación 62,2 % en `ParkingFeeCalculator` | Los bloques de CAR, MOTORCYCLE y PICKUP son copias que solo cambian tarifa y tope. **Ambos defectos del Desafío 1 nacieron de esta duplicación**: el `< 15` estaba repetido tres veces y el tope de moto quedó copiado del de auto. | `enum VehicleType` con la tarifa por hora y **un solo camino de cálculo**. Agregar un tipo de vehículo nuevo es agregar una constante. | `73fc210` |
| Complejidad cognitiva 76 en un solo método | Cinco niveles de `if/else` anidados | Cláusulas de guarda (validar, tiempo gratis, cobrar) y métodos `billableHours` y `withWeekendSurcharge` | `73fc210` |
| Números mágicos (1440, 15, 60, 8, 20) | Reglas de negocio escondidas en literales | Constantes con nombre (`MAX_MINUTES`, `FREE_MINUTES`, `MAX_BILLABLE_HOURS`, …). El tope se expresa como 8 horas, igual que en la regla 4. | `73fc210` |
| `PenaltyCalculator`: complejidad 6, cognitiva 7, sin issues | Riesgo bajo (ver Desafío 2) | **No se refactoriza**; así se conserva además el grafo del Desafío 2 | — |

Además se hizo una revisión manual de los *code smells* clásicos que *Sonar way core* no incluye (las reglas java:S106, S125, S1125 y S1481 no están activas en ese perfil): `System.out.println` en producción, código comentado, `weekend == true` y la variable `discount` sin uso. Se eliminaron en `833e176`.

Todo el refactor se hizo con las 73 pruebas como red de seguridad: pasan antes y después de cada commit de `feature/quality`.

### Análisis 2: código integrado

Análisis sobre la rama `feature/quality`, que contiene `develop` (pruebas y convenios) más el refactor, es decir, el mismo código que queda en `develop` tras el merge.

![Dashboard del código integrado](img/04-sonar-final-dashboard.png)

![Cobertura por archivo](img/05-sonar-final-coverage.png)

![Complejidad cognitiva por archivo](img/06-sonar-final-complexity.png)

![Historial de cobertura entre ambos análisis](img/07-sonar-activity.png)

### Comparación de métricas

| Métrica | Código recibido | Código integrado | Requisito |
|---|---|---|---|
| Bugs | 0 | **0** | 0 ✅ |
| Vulnerabilidades | 0 | **0** | 0 ✅ |
| Code smells | 0 | **0** | ≤ 2 ✅ |
| Cobertura | 0,0 % (0 de 55 líneas) | **100 %** (51 de 51 líneas) | ≥ 80 % ✅ |
| Duplicación | 29,1 % (51 líneas) | **0,0 %** | — |
| Complejidad cognitiva total | 83 | **18** | — |
| Complejidad cognitiva `ParkingFeeCalculator` | 76 | **4** | — |
| Complejidad ciclomática `ParkingFeeCalculator` | 19 | **7** (+5 en `VehicleType`) | — |
| Complejidad ciclomática total | 25 | 28 | — |
| Líneas de código (incluye 61 del `pom.xml`) | 152 | 164 | — |
| Quality gate | Passed | Passed | — |

**Qué cambió y por qué:**

- **Cobertura 0 % → 100 %**: es el cambio principal y el que exigía la pauta. Lo produjeron las 73 pruebas de los desafíos 1 a 3. Cada línea y cada rama de las cuatro clases queda ejecutada (JaCoCo reporta lo mismo).
- **Duplicación 29,1 % → 0 %**: al pasar las diferencias entre vehículos a datos (`VehicleType`), desaparecen los tres bloques copiados.
- **Complejidad cognitiva 83 → 18**: `ParkingFeeCalculator` baja de 76 a 4 al reemplazar el anidamiento por cláusulas de guarda. El 18 restante se reparte en métodos pequeños: `PenaltyCalculator` 7, `AgreementDiscount` 4, `ParkingFeeCalculator` 4 y `VehicleType` 3.
- **La complejidad ciclomática total sube de 25 a 28**, aunque el código es más simple. Se explica porque se agregó funcionalidad: `AgreementDiscount` aporta 10. La parte de cobro baja de 19 a 12 (`ParkingFeeCalculator` 7 + `VehicleType` 5).
- **Bugs, vulnerabilidades y code smells se mantienen en 0**: el código nuevo no introdujo issues.
