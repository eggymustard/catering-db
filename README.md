# catering-db

Aplicación de escritorio en JavaFX para gestionar servicios de banquetería (cóctel, buffet y menú servido): registro,
búsqueda, edición y eliminación de servicios, cálculo de costos y seguimiento de estados. Arquitectura MVC con patrón
DAO/Repository y persistencia en MySQL.

## Requisitos

| Herramienta | Versión | Nota |
| --- | --- | --- |
| JDK | **21** | El código usa Java 21 (`pom.xml`); con 17 no compila |
| Maven | 3.9+ | O usa el wrapper incluido: `./mvnw` |
| MySQL | 8.0+ | O MariaDB 10.4+ (ambos vienen con XAMPP) |

### Dejar Java listo

El proyecto necesita **JDK 21**. Hay dos formas de que el build lo encuentre:

**En Windows, la simple:** instalar JDK 21 y que sea el Java con el que corre Maven. Basta con tener `JAVA_HOME`
apuntando a esa instalación. No hay que configurar nada más.

**En Linux o macOS, si el Java por defecto es otro:** ejecutar una vez

```bash
./scripts/preparar-jdk21.sh
```

Ese script busca un JDK 21, escribe `~/.m2/toolchains.xml` y verifica que el proyecto compile. `verificar.sh` y
`ejecutar.sh` lo llaman solos si falta.

El `pom.xml` activa el *toolchain* únicamente cuando ese archivo existe. Si no existe, compila con el JDK que esté
corriendo Maven, así que en un equipo nuevo con JDK 21 todo funciona sin configuración previa.

En **IntelliJ IDEA** hay que fijar el SDK del proyecto en 21: `File > Project Structure > Project SDK`.

### Configuración del IDE

La carpeta `.idea/` **sí se versiona**, a propósito. Contiene el vínculo del proyecto con Git (`vcs.xml`) y el JDK con
el que se abre (`misc.xml`, que apunta a `21`). Gracias a eso, al clonar o actualizar el proyecto en otro equipo,
IntelliJ abre con la configuración correcta y no hay que rehacerla.

Lo que no se versiona es lo personal de cada uno: `workspace.xml`, `compiler.xml` y `jarRepositories.xml`.

Si tras un `pull` el panel de Git mostrara "No structure", o IntelliJ dijera que no hay JDK, cierra y reabre el
proyecto. Si aun así pide un SDK, verifica que el JDK 21 esté instalado en ese equipo.

### Equipo nuevo, o algo deja de funcionar

Un solo comando repara el entorno completo:

```bash
./scripts/reparar-entorno.sh
```

Configura el JDK 21, recrea `.idea/vcs.xml` si falta y comprueba que el proyecto compile y arranque.
Es lo primero que hay que ejecutar después de clonar el repositorio en otro computador, o cuando algo
deje de andar sin explicación.

## Compilar y ejecutar

**En Windows** (el caso más simple, con JDK 21 instalado y XAMPP encendido):

```
mvnw.cmd clean compile
mvnw.cmd javafx:run
```

O abrir el proyecto en IntelliJ, con el SDK en 21, y ejecutar `Launcher`.

**En Linux o macOS**, los scripts hacen lo mismo resolviendo el JDK por su cuenta:

```bash
./scripts/verificar.sh
./scripts/ejecutar.sh
```

`mvn javafx:run` solo funciona si el Java que ejecuta Maven es un JDK 21, porque el plugin de JavaFX lanza la
aplicación con ese Java. Por eso en Linux se usan los scripts.

## Flujo de trabajo

Ramas cortas por tarea, `main` siempre funcionando y Pull Request solo para cambios grandes o archivos delicados.
Todo el detalle en [docs/flujo-git.md](docs/flujo-git.md).

## Base de datos (XAMPP)

1. Abrir **XAMPP Control Panel** y presionar **Start** en **MySQL** y **Apache**.
2. Entrar a `http://localhost/phpmyadmin` → pestaña **Importar** → elegir `database/banqueteria.sql` → **Continuar**.
   Se crea la base `banqueteria` con sus 7 tablas y datos de prueba ficticios (3 clientes y 5 servicios).

   Si el script se carga por consola en vez de phpMyAdmin, hay que indicar el charset:

   ```
   mysql -u root --default-character-set=utf8mb4 < database/banqueteria.sql
   ```

   Sin eso las tildes de las comunas se guardan mal y las restricciones de la tabla las rechazan.

3. Ejecutar la clase `com.example.cateringdb.Launcher`, o `mvnw.cmd javafx:run` en Windows.

La conexión usa el usuario `root` sin contraseña, que es la configuración por defecto de XAMPP. Si tu MySQL usa otra
clave, cámbiala en `conexion/ConexionBD.java` solo en tu equipo y no la subas al repositorio. Ojo: si tienes otro
MySQL corriendo en el puerto 3306, XAMPP no va a poder levantar el suyo.

El modelo entidad-relación está en [docs/mer.png](docs/mer.png). Cada clase del modelo tiene su tabla: las tablas hijas
(`cliente_persona`, `cliente_empresa`, `coctel`, `buffet`, `menu_servido`) usan la misma clave que su tabla padre.

## Estructura

| Paquete | Contenido |
| --- | --- |
| `modelo` | `ServicioBanqueteria` (abstracta) con `Coctel`, `Buffet` y `MenuServido`; `Cliente` (abstracta) con `ClientePersona` y `ClienteEmpresa`; interfaz `ConGarzones`; listas de opciones (`TipoServicio`, `EstadoServicio`, `Comuna`, `TipoBocado`, `TipoMenu`) |
| `dao` | Interfaces `ServicioDAO` y `ClienteDAO`, sus implementaciones JDBC y `PersistenciaException` |
| `repository` | `ServicioRepository` y `ClienteRepository`: listas observables y reglas del negocio |
| `controller` | `PrincipalController` y `FormularioServicioController` |
| `conexion` | `ConexionBD`: datos de conexión a MySQL |
| `database/` | Script SQL de la base de datos |
| `docs/` | Modelo entidad-relación y flujo de Git |

## Integrantes

- Gaspar Román ([gaspar67](https://github.com/gaspar67))
- Benjamín Cornejo ([eggymustard](https://github.com/eggymustard))
