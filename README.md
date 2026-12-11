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

### Dejar Java listo (una sola vez por equipo)

El proyecto se ancla a un JDK 21 real mediante un *toolchain* de Maven, así que `mvn` puede correr sobre otro
Java del sistema y aun así compilar con 21:

```bash
./scripts/preparar-jdk21.sh
```

El script busca un JDK 21, escribe `~/.m2/toolchains.xml` y verifica que el proyecto compile. Si tu JDK 21 está en una
ruta no habitual: `JAVA_HOME_21=/ruta/jdk-21 ./scripts/preparar-jdk21.sh`.

No hace falta ejecutarlo a mano: `verificar.sh` y `ejecutar.sh` lo llaman solos cuando detectan que el toolchain falta.

En **IntelliJ IDEA** además hay que fijar el SDK del proyecto en 21: `File > Project Structure > Project SDK`.
Si no se declara el toolchain, el build falla con `[ERROR] Required toolchain: jdk [ version='21' ]`.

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

```bash
./scripts/verificar.sh
./scripts/ejecutar.sh
```

El primero compila y valida que el proyecto pueda arrancar; el segundo abre la aplicación.

También se puede usar Maven directamente: `mvn clean compile` funciona en cualquier equipo gracias al toolchain, pero `mvn javafx:run` necesita que `JAVA_HOME` apunte a un JDK 21, porque el plugin de JavaFX ejecuta con el Java de Maven y no con el del toolchain. El script resuelve eso por su cuenta.

## Flujo de trabajo

Cada tarea se hace en su propia rama y se integra con Pull Request revisado por el otro integrante.
Convenciones de ramas, commits y PR en [docs/flujo-git.md](docs/flujo-git.md).

## Base de datos (XAMPP)

1. Abrir **XAMPP Control Panel** y presionar **Start** en **MySQL** y **Apache**.
2. Entrar a `http://localhost/phpmyadmin` → pestaña **Importar** → elegir `database/banqueteria.sql` → **Continuar**.
   Se crea la base `banqueteria` con sus 7 tablas y datos de prueba ficticios (3 clientes y 5 servicios).
3. Ejecutar la clase `com.example.cateringdb.Launcher`.

La conexión usa el usuario `root` sin contraseña, que es la configuración por defecto de XAMPP. Si tu MySQL usa otra
clave, cámbiala en `conexion/ConexionBD.java` solo en tu equipo y no la subas al repositorio.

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
