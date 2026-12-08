# Flujo de trabajo en Git

Proyecto de **dos integrantes**. Ramas cortas, y `main` siempre funcionando.

## La regla que sostiene todo

**`main` compila y arranca siempre.** Nada llega a `main` sin pasar `./scripts/verificar.sh` en verde.

Si esa regla se rompe, el otro integrante se queda sin poder trabajar. Todo lo demás de este documento existe
para sostenerla.

## Ramas

Una rama corta por tarea, siempre desde `main` actualizado:

```bash
git switch main
git pull
git switch -c feat/13-servicio-banqueteria
```

El nombre lleva el número de issue cuando lo hay. Lo importante no es el nombre sino la duración: **horas o días,
nunca semanas**. Una rama que vive dos semanas es un conflicto garantizado.

## Ciclo completo

1. Actualizar `main` y crear la rama (comandos de arriba).
2. Trabajar y commitear.
3. Pasar `./scripts/verificar.sh`.
4. Subir la rama: `git push -u origin feat/13-servicio-banqueteria`.
5. Fusionar cuando esté verde (siguiente sección).
6. Borrar la rama, local y en GitHub.

## Fusionar

Sin Pull Request, para cambios pequeños:

```bash
git switch main
git pull
git merge feat/13-servicio-banqueteria
./scripts/verificar.sh
git push
git branch -d feat/13-servicio-banqueteria
```

El paso que no se puede saltar es el `verificar.sh` **después** del merge. Es el que confirma que la combinación de
los dos trabajos sigue en pie, no solo cada uno por su lado.

## Pull Request: opcional

- **Con PR** cuando el cambio es grande o toca archivos delicados: `pom.xml`, `module-info.java`, `.idea/`.
- **Sin PR** cuando es pequeño y claro: una clase nueva del modelo, un mensaje, un documento.

La revisión del compañero sigue siendo valiosa, pero ya no es obligatoria para cada línea. Es una decisión de criterio,
no un trámite.

## Antes de cada push

- `./scripts/verificar.sh` en verde.
- `git status` sin archivos del IDE ni `target/`.
- Un commit, un cambio con sentido.

## Commits triviales

No subas cambios de espacios, saltos de línea o formato suelto. Generan commits que no explican nada y merges
innecesarios, y ensucian el historial justo cuando hay que revisarlo.

Si el cambio es real, va con su commit. Si no es un cambio, no va.

## Formato de los commits

Impersonal, describiendo qué le pasó al código:

```
se creó la clase ServicioBanqueteria
se corrigió el mensaje de error en EstadoServicio
se agregó la verificación previa al push
```

El cuerpo explica el porqué cuando hace falta. Al final, `Closes #13` para cerrar la issue al fusionar.

## Si algo se rompe

```bash
git log --oneline
git revert <sha>
```

`git revert` deshace sin borrar historia. Nunca `reset --hard` seguido de `push --force`: eso reescribe lo que el
compañero ya tiene.

## Si el merge tiene conflictos

Se resuelven **en la rama**, no en `main`:

```bash
git switch feat/13-servicio-banqueteria
git merge main
# resolver conflictos, guardar
git add .
git commit
./scripts/verificar.sh
```

## Qué se versiona y qué no

| Se versiona | No se versiona |
| --- | --- |
| `src/`, `pom.xml`, `scripts/`, `docs/` | `target/` |
| `.idea/vcs.xml`, `.idea/misc.xml`, `.idea/encodings.xml` | `.idea/workspace.xml`, `compiler.xml`, `jarRepositories.xml` |

La configuración del IDE se versiona a propósito: contiene el vínculo con Git y el JDK del proyecto. Sin ella, el
proyecto deja de abrir bien en el otro equipo. Lo personal de cada uno queda fuera.

## Requisitos de JDK

Ver el `README.md`. En resumen: JDK 21, y `./scripts/reparar-entorno.sh` deja todo listo en un equipo nuevo.
