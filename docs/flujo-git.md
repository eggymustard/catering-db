# Flujo de trabajo en Git

Proyecto de **dos integrantes**. Todo el trabajo se hace directo en `main`, sin ramas intermedias.

La regla que sostiene todo: **`main` siempre tiene que compilar y arrancar.** Un commit roto en `main` bloquea al compañero.

## Ciclo de una tarea

1. **Antes de empezar:** `git pull` (para no trabajar sobre una versión vieja).
2. Escribir el código.
3. **Antes de subir:** `./scripts/verificar.sh` y esperar `OK`.
4. `git add` + `git commit`.
5. `git push`.

Ese es el ciclo completo. No hay pasos ocultos.

## Antes de cada push

- `./scripts/verificar.sh` en verde.
- `git status` sin archivos del IDE ni `target/`.
- Que el commit trate de una sola cosa.

Si el script da rojo, **no se sube**: se arregla primero.

## Qué verifica el script

`scripts/verificar.sh` hace dos comprobaciones, porque una sola no basta:

| Comprobación | Qué atrapa |
| --- | --- |
| `mvn clean compile` | errores de sintaxis, clases faltantes, el módulo mal configurado |
| validación del descriptor de módulo | paquetes declarados en `module-info` que no existen |

La segunda existe porque la primera no siempre avisa: `javac` puede dar solo una advertencia y la aplicación falla al arrancar.

## Formato de los commits

Impersonal, describiendo qué le pasó al código. Sin prefijos.

```
se creó la clase TipoMenu con precio por tiempo
se corrigió el mensaje de error en EstadoServicio
se agregó la jerarquía Cliente
```

El cuerpo, si hace falta, explica el porqué. Al final se cierra la issue:

```
Closes #12
```

Cerrar la issue desde el commit mantiene el tablero al día sin trabajo extra.

## Si algo se rompe

```bash
git log --oneline          # encontrar el commit que rompió
git revert <sha>            # crear el commit que lo deshace
```

`git revert` deshace sin borrar historia, así que es seguro. Lo que **no** se hace es `git reset --hard` seguido de `push --force`: eso reescribe lo que el compañero ya tiene y le rompe su copia.

## Coordinación entre dos

Al no haber ramas aisladas, el riesgo es que los dos toquen lo mismo al mismo tiempo. Tres hábitos lo evitan:

- Avisar en el chat qué archivo se va a tocar antes de empezar.
- `git pull` seguido, sobre todo al retomar el trabajo.
- Si hay que tocar un archivo que el otro está editando, esperar.

La regla práctica: **si empujas y git te rechaza porque hay commits nuevos, haz `git pull` y vuelve a empujar.** Nunca resuelvas el conflicto borrando.

## Qué no se versiona

- `.idea/`, `*.iml` (configuración del IDE de cada equipo).
- `target/` (salida de compilación).
- Credenciales reales de MySQL: en `ConexionBD` van valores de ejemplo.

## Requisitos de JDK

Ver el `README.md`. En resumen: JDK 21 y, la primera vez en cada equipo, `./scripts/preparar-jdk21.sh`.
