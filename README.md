# Navajas barbershop

Registro diario de servicios y cuadre de caja. Java 17+, JavaFX (FXML), SQLite, Maven.

## Abrir y ejecutar en IntelliJ IDEA

1. Descomprime el zip.
2. En IntelliJ: **File > Open** y elige la carpeta `Navajas-barbershop` (la que tiene `pom.xml`).
3. Si aparece "Trust project" / "Load Maven project", acepta. La primera vez descarga JavaFX y el driver (requiere internet).
4. **File > Project Structure > Project SDK**: JDK 17 o superior.
5. Abre `src/main/java/cl/navajas/barbershop/Launcher.java` y presiona el botón verde **Run**.

No hay que instalar ni configurar ninguna base de datos. Al abrir por primera vez, la aplicación crea
`navajas.db` en la carpeta `navajas-barbershop` dentro de tu usuario, con el script
`src/main/resources/sql/navajas.sql`. Para partir de cero, cierra la aplicación y borra ese archivo.

Alternativa: panel Maven > Plugins > javafx > `javafx:run`.

Para registrar un servicio puedes usar las fotos de `imagenes-ejemplo/`.

## Problemas comunes

| Mensaje | Solución |
|---|---|
| database is locked | Cierra otras ventanas o programas que tengan abierto `navajas.db`. |
| Package javafx does not exist | Panel Maven > Reload All Maven Projects. |

## Instalador para Windows

Ejecuta `instalador\crear-instalador.bat`. Necesita JDK 17+ (`jpackage`), Maven (`mvn`) y
WiX Toolset 3 en el PATH. El computador de destino no necesita instalar una base de datos.

## Estructura

    model/       Cliente, Servicio y subclases, estado, interfaz de cobro
    dao/         Interfaces DAO, implementación SQLite y conexión
    repository/  Reglas de la caja y colección de servicios
    controller/  Controladores de las dos vistas
    exception/   PersistenciaException
    resources/   FXML (editable con Scene Builder) y CSS

## Reglas

- Combos: corte + barba suma $4.000 al corte y corte + cejas suma $2.000. Se cambian en `ServicioCorte`.
- La caja de hoy suma solo los servicios **Cobrado** registrados hoy.
- Un servicio **Cobrado** no se edita ni se elimina.
- Al editar no cambian el código, el tipo, la fecha ni el estado.
- Toda imagen es obligatoria y pesa como máximo 2 MB.
