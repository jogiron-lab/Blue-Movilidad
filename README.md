# Blue Movilidad — Guía del Proyecto y Defensa

**Autores:** Johannes y Andres  
**Dominio:** Sistema de Gestión de Terminal de Buses  
**Tecnologías:** Java 17 (Modular), JavaFX 17 (FXML + CSS), MySQL 8 (JDBC), Mavenn

---

## 1. ¿Cómo está organizado el proyecto? (Arquitectura en capas)

El código está separado en paquetes según su responsabilidad para mantener orden y bajo acoplamiento:

```text
cl.duoc.bluemovilidad
├── App.java / Launcher.java        -> Inicio de JavaFX e inyección de dependencias
├── model/                          -> Reglas de negocio y entidades (EA1)
├── dao/                            -> Acceso a MySQL con interfaces y PreparedStatement (EA2/EA3)
├── repository/                     -> Centraliza colecciones observables y valida antes de guardar (EA2)
├── conexion/                       -> Parámetros y conexión centralizada a MySQL (EA3)
└── controller/ + view/             -> Pantallas FXML, estilos CSS y controladores MVC (EA2)
```

---

## 2. Explicación simple de cada área de la rúbrica

### A. Modelo Orientado a Objetos (EA1)
* **Tipificación estática y encapsulamiento:** Todos los atributos son `private` con tipos definidos (`int`, `double`, `String`, `LocalDate`, `boolean`), constructores parametrizados y `getters/setters`.
* **Colaboración entre objetos:** Un `Viaje` **tiene un** `Bus` (`private Bus bus;`). No guardamos solo el ID o la patente suelta, sino el objeto `Bus` completo para validar, por ejemplo, que los `pasajerosVendidos` no superen `bus.getCapacidadAsientos()`.
* **Clase abstracta e Interfaz:**
  * `Tarifable` (interfaz): define el contrato `calcularTarifaPasaje()`, `calcularRecaudacion()` y `generarDetalleTarifa()`.
  * `Viaje` (clase abstracta): implementa `Tarifable` y agrupa lo común de todo viaje (`origen`, `destino`, `fechaSalida`, `precioBase`, `pasajerosVendidos`, `bus`). No se puede instanciar directamente porque todo viaje debe ser de una modalidad concreta.
  * `ViajeRegional` y `ViajeInterurbano` (subclases): heredan de `Viaje` (`extends`) y agregan sus propios atributos.
* **Polimorfismo observable:**
  * En la tabla principal (`TableView<Viaje>`) y en `BlueMovilidadRepository.calcularRecaudacionTotal()`, recorremos una colección de tipo padre (`Viaje`), pero al llamar `viaje.calcularTarifaPasaje()` o `viaje.generarDetalleTarifa()`, Java ejecuta el cálculo específico de `ViajeRegional` (+$2.500 si tiene equipaje extra) o de `ViajeInterurbano` (+$8.000 si es Salón Cama y +$2.500 si incluye refrigerio).
* **Sobrecarga de métodos:**
  * En `Viaje` y en `BlueMovilidadRepository`: `coincideCon(String criterio)` (1 parámetro) y `coincideCon(String criterio, String tipo)` (2 parámetros), además de `buscarViajes(String)` y `buscarViajes(String, String)`.
* **Manejo de excepciones específicas:**
  * `ValidacionException`: se lanza cuando el usuario ingresa datos inválidos (ej. origen igual a destino, pasajeros mayor a la capacidad del bus, precio <= 0).
  * `PersistenciaException`: envuelve errores de `SQLException` para que la vista nunca dependa de detalles técnicos de JDBC.

---

### B. Interfaz Gráfica JavaFX con MVC y DAO/Repository (EA2)
* **Módulos (`module-info.java`):** Declara `requires javafx.controls`, `javafx.fxml`, `requires java.sql`; usa `opens` para que JavaFX pueda inyectar los `@FXML` en los controladores y leer propiedades del modelo en la tabla, y `exports` para exponer los paquetes.
* **Separación MVC:**
  * **Vista (`.fxml` + `styles.css`):** Define solo el diseño visual y los `fx:id`. No tiene lógica Java.
  * **Controlador (`MainController`, `ViajeFormController`, `BusController`):** Captura eventos del usuario, valida campos, llama al **Repository** y actualiza la vista.
  * **Modelo / Repository:** Contiene la lógica y los datos.
* **Tabla y Filtrado Dinámico en Tiempo Real:**
  * `MainController` envuelve la `ObservableList<Viaje>` del repositorio en un `FilteredList<Viaje>`.
  * Los listeners de `txtBuscar.textProperty()` y `cmbTipoFiltro.valueProperty()` actualizan el predicado (`setPredicate`) automáticamente con cada tecla o cambio, **sin botón de buscar**.
* **Vistas secundarias y transferencia de datos:**
  * Desde `MainController` se abre `viaje-form-view.fxml` en modo modal (`APPLICATION_MODAL`), pasando el `BlueMovilidadRepository` y el `Viaje` a editar (o `null` si es nuevo).
  * Desde `ViajeFormController` se puede abrir `bus-view.fxml` (`+ Bus`) en modo selección; al elegir un bus y presionar *Seleccionar y Volver*, `BusController` guarda el `Bus` elegido y `ViajeFormController` lo recupera con `controller.getBusSeleccionado()` para seleccionarlo en el `ComboBox`.
* **Patrón DAO / Repository estricto:**
  * `App.java` crea `new ViajeDAOMySQL()` y `new BusDAOMySQL()` y los pasa por constructor a `BlueMovilidadRepository`.
  * `BlueMovilidadRepository` **solo conoce las interfaces** `ViajeDAO` y `BusDAO` (no sabe si usan MySQL o archivos).
  * Los controladores **solo interactúan con el Repository** (nunca tocan un DAO ni `ConexionBD`).

---

### C. Base de Datos Relacional y Conexión JDBC (EA3)
* **Esquema Normalizado (3FN):**
  * `bus` (`id_bus` PK, `patente` UNIQUE, `modelo`, `capacidad_asientos`, `nombre_conductor`)
  * `viaje` (`id_viaje` PK, `id_bus` FK, `tipo_viaje`, `origen`, `destino`, `fecha_salida`, `precio_base`, `pasajeros_vendidos`)
  * `viaje_regional` (`id_viaje` PK/FK, `paradas_intermedias`, `equipaje_extra`)
  * `viaje_interurbano` (`id_viaje` PK/FK, `kilometros`, `servicio_cama`, `incluye_refrigerio`)
  * Se usa herencia supertipo/subtipo en SQL con `ON DELETE CASCADE` en las tablas hijas (`viaje_regional` y `viaje_interurbano`) y `ON DELETE RESTRICT` en `bus` (para no borrar un bus que ya tiene viajes).
* **`ConexionBD.java`:** Centraliza `URL`, `USUARIO` y `PASSWORD` como constantes y expone `obtenerConexion()` y `cerrarConexion()`.
* **Seguridad y recursos en DAO:**
  * Todas las consultas usan `PreparedStatement` con marcadores `?` (previene inyección SQL).
  * Se usa `try-with-resources` para garantizar el cierre de `Connection`, `PreparedStatement` y `ResultSet`.
  * En `ViajeDAOMySQL.insertar` y `actualizar` se usan **transacciones** (`setAutoCommit(false)`, `commit()`, `rollback()`) porque se escriben 2 tablas (`viaje` + su tabla hija) como una sola operación atómica, verificando siempre las filas afectadas (`executeUpdate() == 0`).

---

## 3. El flujo completo de punta a punta (Pregunta clave de defensa)

Si el docente pregunta: *"¿Qué pasa exactamente desde que el usuario hace clic en Guardar Viaje hasta que se ve en la tabla?"*

1. **Vista (`viaje-form-view.fxml`):** El usuario llena los datos y presiona **Guardar Viaje**, disparando `#handleGuardar`.
2. **Controlador (`ViajeFormController`):** Construye un objeto `ViajeRegional` o `ViajeInterurbano` con los datos del formulario y llama a `repository.guardarViaje(viaje)`.
3. **Repository (`BlueMovilidadRepository`):** Ejecuta `viaje.validar()` (si falla, lanza `ValidacionException` y el controlador muestra el error en rojo). Si es válido, llama a `viajeDAO.insertar(viaje)` a través de la interfaz `ViajeDAO`.
4. **DAO (`ViajeDAOMySQL`):** Pide una conexión a `ConexionBD.obtenerConexion()`, inicia una transacción, inserta en la tabla `viaje` con `PreparedStatement`, recupera el ID autogenerado, inserta en `viaje_regional` o `viaje_interurbano` y hace `commit()`.
5. **Colección Observable:** De vuelta en el Repository, agrega el nuevo `Viaje` a `ObservableList<Viaje>`.
6. **Reflejo en la Vista (`MainController`):** Como el `TableView` está enlazado a la `ObservableList` (vía `FilteredList` y `SortedList`), la tabla se actualiza automáticamente sin recargar toda la ventana, y `MainController` refresca el total de recaudación.

---

## 4. Preguntas frecuentes de defensa (Respuestas rápidas)

1. **¿Por qué `Viaje` es `abstract` y no una clase normal?**  
   Porque en el negocio no existe un viaje "genérico": todo viaje es `Regional` o `Interurbano`, cada uno con sus propios atributos y su forma de calcular tarifa. Hacerla abstracta impide instanciar un viaje incompleto y obliga a las subclases a definir `getTipoViaje()`, `getDetalleEspecifico()`, `calcularTarifaPasaje()` y `generarDetalleTarifa()`.

2. **¿Dónde se ve el polimorfismo en su proyecto?**  
   En dos lugares claros: en la tabla principal y en `calcularRecaudacionTotal()` del Repository. Recorremos objetos declarados como `Viaje`, pero al invocar `calcularTarifaPasaje()` o `calcularRecaudacion()`, cada objeto ejecuta el cálculo de `ViajeRegional` o `ViajeInterurbano` según su instancia real en tiempo de ejecución.

3. **¿Por qué usan una interfaz `DAO` y además un `Repository`?**  
   Para desacoplar capas: el controlador solo habla con `BlueMovilidadRepository` (que maneja la lista observable en memoria y reglas de negocio), y el Repository solo conoce las interfaces `ViajeDAO` y `BusDAO`. Si mañana cambiamos MySQL por PostgreSQL o un API, solo creamos otra implementación del DAO y la inyectamos en `App.java` sin tocar el Repository ni los controladores.

4. **¿Cómo evitan la inyección SQL?**  
   Usando `PreparedStatement` con parámetros posicionales `?` (`ps.setString(...)`, `ps.setInt(...)`, etc.) en todas las consultas CRUD. Nunca concatenamos strings con valores del usuario en el SQL.

5. **¿Cómo garantizan que no queden conexiones abiertas a MySQL?**  
   Mediante bloques `try-with-resources` en `BusDAOMySQL` y en las consultas de `ViajeDAOMySQL`, y con `finally` + `ConexionBD.cerrarConexion(conn)` en los métodos transaccionales.

6. **¿Por qué usaron 4 tablas en MySQL en vez de una sola con campos nulos?**  
   Para cumplir con la Tercera Forma Normal (3FN): evitamos duplicar los datos del bus en cada viaje (`bus` aparte con FK `id_bus`), y separamos los atributos exclusivos de cada modalidad en `viaje_regional` y `viaje_interurbano` para no tener columnas llenas de `NULL`.

7. **¿Cómo funciona el buscador en tiempo real sin botón?**  
   Usamos un `FilteredList<Viaje>` conectado a `txtBuscar.textProperty().addListener(...)` y `cmbTipoFiltro.valueProperty().addListener(...)`. Cada vez que el usuario escribe o cambia el combo, se ejecuta `setPredicate` usando el método sobrecargado `viaje.coincideCon(texto, tipo)`.

---

## 5. Cómo ejecutar el proyecto

1. Inicia **MySQL** en Laragon.
2. Ejecuta el script [bluemovilidad_mysql.sql](scripts/bluemovilidad_mysql.sql) en HeidiSQL o MySQL Workbench.
3. Si tu usuario/contraseña de MySQL es distinto a `root` sin clave, edítalo en `src/main/java/cl/duoc/bluemovilidad/conexion/ConexionBD.java`.
4. Desde la carpeta `BlueMovilidad/`, ejecuta:
   ```bash
   mvn clean javafx:run
   ```
