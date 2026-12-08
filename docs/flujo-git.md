# Flujo de trabajo en Git

Proyecto de **dos integrantes**. Regla base: **nadie escribe directo en `main`**. `main` siempre compila.

## Ramas

Una rama por issue, creada desde `main` actualizado:

| Prefijo | Cuándo | Ejemplo |
| --- | --- | --- |
| `feat/` | funcionalidad nueva | `feat/12-cliente-jerarquia` |
| `fix/` | corregir algo que ya existe | `fix/17-espacio-estado` |
| `db/` | script SQL y datos de prueba | `db/3-script-sql` |
| `chore/` | configuracion, docs, dependencias | `chore/flujo-git` |

Formato: `prefijo/<numero-de-issue>-<resumen-corto>`. El número de issue conecta la rama con el tablero.

```bash
git switch main && git pull
git switch -c feat/12-cliente-jerarquia
```

## Ciclo de una tarea

1. Crear la rama (tabla de arriba) y mover la issue a *En progreso* en el tablero.
2. Commits pequeños, uno por avance real. Ver formato abajo.
3. `mvn -B compile` en verde **antes** de subir.
4. `git push -u origin <rama>` y abrir el Pull Request hacia `main`.
5. **El otro integrante revisa y aprueba.** Nadie aprueba su propio PR.
6. Se fusiona con *Squash and merge* y se cierra la issue (`Closes #12` en la descripción del PR).

## Formato de commit

`tipo: resumen en imperativo` — el "tipo" es `feat`, `fix`, `db`, `docs`, `chore`, `refactor`, `test`.

```
feat: agrega jerarquia Cliente con polimorfismo en getNombreParaMostrar
fix: corrige espacio faltante en el mensaje de EstadoServicio.siguiente
db: crea script de tablas cliente y servicio con CHECK de estados
```

Sin "se agrego", sin "cambios varios". Si el commit necesita un "y" para describirse, son dos commits.

## Antes de cada push

- `git status` no debe mostrar archivos del IDE ni `target/`.
- La rama no debe mezclar tareas distintas.
- Si `main` avanzó: `git switch main && git pull && git switch - && git merge main`, y resuelves los conflictos **en tu rama**, nunca en `main`.

## Qué no se versiona

- `.idea/`, `*.iml` (configuracion del IDE, ya estan en `.gitignore`).
- `target/` (salida de compilacion).
- Credenciales de MySQL reales. En `ConexionBD` van valores de ejemplo y la clave real queda fuera del repo.
