# Guía de estudio para la defensa

La pauta pide exponer sin leer: úsala para estudiar, no para llevarla.

## El flujo completo (apréndelo con "Guardar")

1. El usuario presiona **Guardar** en `formulario.fxml` (`onAction="#guardar"`).
2. `FormularioController.guardar()` arma el objeto; el **modelo** valida los datos.
3. `ServicioRepository.registrar()` revisa código repetido, imagen y RUT.
4. `ServicioDAOSQLite.insertar()` guarda cliente, servicio y detalle en **una transacción**.
5. El Repository agrega el objeto a su `ArrayList`.
6. Se cierra el formulario; `PrincipalController` recibe el código y llama a `refrescar()`.
7. La `ObservableList` cambia y la tabla se actualiza sola.

## Aspecto 1: programación orientada a objetos

| Concepto | Dónde mostrarlo |
|---|---|
| Clase abstracta y herencia | `Servicio` y sus 3 subclases |
| Interfaz | `CobroCalculable` |
| Polimorfismo sobre una colección | `ServicioRepository.calcularTotal()` |
| Sobrecarga | `calcularTotal()` y `calcularTotal(fecha, cobrados)` |
| Encapsulamiento | Atributos `private`; `codigo` es `final` |
| Colaboración entre objetos | `Servicio` tiene un `Cliente` |
| Colecciones | `ArrayList`; `add`, `set`, `Iterator.remove` |
| Excepciones | `IllegalArgumentException`, `IllegalStateException`, `PersistenciaException` |

## Aspecto 2: interfaz y MVC

- **Vista:** FXML y CSS. **Controlador:** responde eventos. **Modelo:** datos y reglas.
- `initialize()` configura columnas, combos, colores de fila y botones.
- La búsqueda es en tiempo real con `onKeyReleased`, combinada con el tipo.
- `cambiarTipo()` habilita solo los campos del tipo elegido.
- El formulario recibe datos con `configurar(...)` y devuelve con `getCodigoGuardado()`.

## Aspecto 3: base de datos

- Tres formas normales: el cliente está en su tabla, cada tipo en la suya y el monto no se guarda.
- `PreparedStatement` evita la inyección SQL.
- `try-with-resources` cierra los recursos; en la transacción se cierra en `finally`.
- SQLite guarda todo en un archivo; las claves foráneas se activan en `ConexionBD`.
- `ON DELETE CASCADE` borra la fila del tipo junto con el servicio.

## Preguntas probables

- **¿Por qué el controlador no usa el DAO?** Para separar la interfaz de la persistencia; solo conoce el Repository.
- **¿Qué cambia si usan MySQL u Oracle?** Otra implementación de los DAO, la conexión, el script y el driver. El modelo no cambia.
- **¿Por qué una transacción?** Para no dejar un servicio sin su detalle si algo falla.
- **¿Para qué sirve `getMonto()`?** La tabla lee la columna con ese getter, que llama a `calcularMonto()`.
- **¿Dónde hay `instanceof` y por qué?** En el DAO y el formulario, para saber qué datos propios guardar o mostrar.
