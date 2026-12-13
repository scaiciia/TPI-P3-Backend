# TPI - Programación III - FoodStore

 - Nombre: Santiago Caiciia Massello
 - Comisión 11
 - [Repositorio Github](https://github.com/scaiciia/TPI-P3-Backend)
 - [Enlace vídeo](https://drive.google.com/file/d/1ofvLKhBEPyNUCAfkxpyM9tfA8d5q-uSX/view?usp=sharing)

---

## 1. Descripción

Este proyecto implementa la **Parte 2** del Trabajo Final de Food Store: un backend de consola en Java con **JPA + Hibernate + H2 en modo archivo**, que permite gestionar Categorías, Productos, Usuarios y Pedidos con sus Detalles.

Incluye:

- Entidades JPA con relaciones unidireccionales, baja lógica y fecha de creación.
- Repositorio genérico `BaseRepository<T>` con CRUD común.
- Repositorios específicos con consultas **JPQL** y parámetros nombrados.
- Menú de consola completo con ABM de las cuatro entidades y submenú de reportes.
- Alta de pedido **atómica**: valida stock, calcula subtotales y total, reduce inventario y persiste todo en una única transacción.
- Base de datos H2 en archivo, persistente entre ejecuciones.

---

## 2. Tecnologías

| Componente | Versión / detalle |
|---|---|
| Java | 21 (LTS) |
| Gradle | 9.8.1 (wrapper incluido) |
| Hibernate ORM | 6.5.2.Final |
| Jakarta Persistence API | 3.1 |
| H2 Database | 2.2.224 (modo archivo) |
| Base de datos | `jdbc:h2:file:./data/jpa_db` |

---

## 3. Requisitos previos

- **JDK 21 (LTS)** instalado y disponible (`JAVA_HOME` configurado o `java` en el `PATH`).
- No es necesario instalar Gradle: el proyecto incluye el **Gradle Wrapper**.

El proyecto fija Java 21 mediante un **toolchain de Gradle**. Si hay un JDK 21 instalado, Gradle lo usa automáticamente aunque el `java` del `PATH` sea otra versión.

Verificación rápida:

```bash
java -version
```

---

## 4. Compilar y ejecutar

Desde la raíz de esta carpeta (`TPI_Prog3_Backend`):

```bash
# Compilar el proyecto
./gradlew build

# Ejecutar el menú de consola
./gradlew run
```

En Windows:

```bash
gradlew.bat build
gradlew.bat run
```

También se puede generar una distribución ejecutable:

```bash
./gradlew installDist
build/install/TPI_Prog3_Backend/bin/TPI_Prog3_Backend
```

> Si Gradle no encuentra Java, definí `JAVA_HOME` antes de ejecutar:
>
> ```bash
> export JAVA_HOME=/ruta/al/jdk-21
> export PATH="$JAVA_HOME/bin:$PATH"
> ```

---

## 5. Estructura del proyecto

```text
TPI_Prog3_Backend/
├── build.gradle
├── settings.gradle
├── gradlew
├── gradlew.bat
├── gradle/wrapper/
├── data/                                  # Base H2 (se crea al ejecutar)
└── src/main/
    ├── java/com/tp/jpa/
    │   ├── Main.java                      # Menú de consola
    │   ├── model/
    │   │   ├── Base.java
    │   │   ├── Categoria.java
    │   │   ├── Producto.java
    │   │   ├── Usuario.java
    │   │   ├── Pedido.java
    │   │   ├── DetallePedido.java
    │   │   ├── dto/ItemPedido.java
    │   │   ├── enums/
    │   │   │   ├── Rol.java
    │   │   │   ├── Estado.java
    │   │   │   └── FormaPago.java
    │   │   └── interfaces/Calculable.java
    │   ├── repository/
    │   │   ├── BaseRepository.java
    │   │   ├── CategoriaRepository.java
    │   │   ├── ProductoRepository.java
    │   │   ├── UsuarioRepository.java
    │   │   └── PedidoRepository.java
    │   └── util/
    │       ├── JPAUtil.java
    │       └── InputUtils.java
    └── resources/META-INF/persistence.xml
```

---

## 6. Modelo de dominio

### 6.1 Entidades

- **Base** (`@MappedSuperclass`): `id` autogenerado, `eliminado` (baja lógica) y `createdAt`.
- **Categoria**: `nombre`, `descripcion` y colección de productos.
- **Producto**: `nombre`, `precio`, `descripcion`, `stock`, `imagen`, `disponible`.
- **Usuario**: `nombre`, `apellido`, `mail`, `celular`, `contrasena`, `rol` y colección de pedidos.
- **Pedido**: `fecha`, `estado`, `total`, `formaPago` y colección de detalles. Implementa `Calculable`.
- **DetallePedido**: `cantidad`, `subtotal` y referencia `@ManyToOne` a `Producto`.

### 6.2 Relaciones unidireccionales

Tal como indica la consigna, las relaciones se modelan de forma **unidireccional**:

| Relación | Dueño de la FK | Anotación |
|---|---|---|
| Categoria → Producto | `Categoria` | `@OneToMany @JoinColumn(name = "categoria_id")` |
| Usuario → Pedido | `Usuario` | `@OneToMany(cascade = ALL) @JoinColumn(name = "usuario_id")` |
| Pedido → DetallePedido | `Pedido` | `@OneToMany(cascade = ALL) @JoinColumn(name = "pedido_id")` |
| DetallePedido → Producto | `DetallePedido` | `@ManyToOne @JoinColumn(name = "producto_id")` |

Consecuencias prácticas:

- `Producto` **no** declara un campo `Categoria`. Para guardar un producto se usa `ProductoRepository.guardarEnCategoria(...)`, que agrega el producto a la colección de la categoría gestionada dentro de la misma transacción.
- `Pedido` **no** declara un campo `Usuario`. El alta se realiza con `PedidoRepository.registrarPedido(...)`, que agrega el pedido a la colección del usuario gestionado.
- Para mostrar el nombre de la categoría de un producto o el nombre del usuario de un pedido se usan consultas JPQL auxiliares (`buscarCategoriaDeProducto`, `buscarPorPedido`), sin agregar referencias inversas.

### 6.3 Enumerados

- `Rol`: `ADMIN`, `USUARIO`
- `Estado`: `PENDIENTE`, `CONFIRMADO`, `TERMINADO`, `CANCELADO`
- `FormaPago`: `TARJETA`, `TRANSFERENCIA`, `EFECTIVO`

---

## 7. Funcionalidades del menú

### Menú principal

```text
1. Gestionar Categorías
2. Gestionar Productos
3. Gestionar Usuarios
4. Gestionar Pedidos
5. Reportes
0. Salir
```

### 7.1 Categorías

- Alta con nombre obligatorio y descripción opcional.
- Modificación: campo vacío conserva el valor anterior.
- Baja lógica con confirmación.
- Listado de categorías activas.

### 7.2 Productos

- Alta asociada a una categoría activa.
- Validaciones: nombre obligatorio, precio mayor a 0, stock mayor o igual a 0.
- Modificación de nombre, precio y stock (campo vacío conserva el valor anterior).
- Baja lógica con confirmación.
- Listado con precio, stock, disponibilidad y nombre de categoría.

### 7.3 Usuarios

- Alta con nombre, apellido, mail, celular, contraseña y rol.
- Validación de mail único entre usuarios activos mediante `buscarPorMail`.
- Modificación con conservación de valores al dejar campos vacíos y validación de mail no repetido.
- Baja lógica; sus pedidos permanecen en el sistema.
- Listado y búsqueda por mail (sin mostrar la contraseña).

### 7.4 Pedidos

- **Alta de pedido**:
  1. Selección de un usuario activo.
  2. Selección de forma de pago.
  3. Carga repetible de productos con validación de disponibilidad y stock.
  4. Confirmación de la lista temporal (solo IDs y cantidades).
  5. Transacción única: recupera productos gestionados, crea detalles, calcula subtotales y total, reduce stock, persiste pedido y detalles por cascade.
  6. Rollback completo ante cualquier error.
- Cambio de estado (`PENDIENTE`, `CONFIRMADO`, `TERMINADO`, `CANCELADO`).
- Baja lógica sin restaurar stock (los detalles permanecen en la base).
- Listados y filtros por usuario y por estado.

### 7.5 Reportes

1. **Productos por categoría** — `CategoriaRepository.buscarProductosPorCategoria`.
2. **Pedidos por usuario** — `UsuarioRepository.buscarPedidosPorUsuario`.
3. **Pedidos por estado** — `PedidoRepository.buscarPorEstado`.
4. **Total facturado** — suma de los pedidos `TERMINADO`, formateado con `String.format(Locale.US, "$%.2f", total)`.

---

## 8. Consultas JPQL implementadas

| Método | Descripción |
|---|---|
| `BaseRepository.listarActivos()` | `SELECT e FROM <Entidad> e WHERE e.eliminado = false` |
| `CategoriaRepository.buscarProductosPorCategoria(Long)` | Productos activos de una categoría mediante `JOIN c.productos`. |
| `CategoriaRepository.buscarCategoriaDeProducto(Long)` | Categoría dueña de un producto (para listados). |
| `UsuarioRepository.buscarPorMail(String)` | Usuario activo por mail; retorna `Optional<Usuario>`. |
| `UsuarioRepository.buscarPedidosPorUsuario(Long)` | Pedidos activos de un usuario mediante `JOIN u.pedidos`. |
| `UsuarioRepository.buscarPorPedido(Long)` | Usuario dueño de un pedido (para mostrar el nombre del cliente). |
| `PedidoRepository.buscarPorEstado(Estado)` | Pedidos activos filtrados por estado. |
| `PedidoRepository.buscarPorUsuario(Long)` | Pedidos activos de un usuario. |

Todas las consultas personalizadas incluyen un comentario explicativo en el código.

---

## 9. Reglas técnicas cumplidas

- Cada método de repositorio abre su propio `EntityManager` y lo cierra en `finally`.
- Las escrituras usan `begin()` / `commit()` con `rollback()` ante excepción.
- El alta de pedido se ejecuta en **una única transacción atómica**.
- Las bajas son **lógicas** (`eliminado = true`); los registros no se borran físicamente.
- En las modificaciones, un campo vacío conserva el valor anterior.
- Al salir con la opción `0`, se llama a `JPAUtil.close()` para cerrar el `EntityManagerFactory`.
- El total facturado se formatea a dos decimales con `Locale.US`.
- El proyecto compila y ejecuta desde línea de comandos con Gradle.

---

## 10. Base de datos y reinicio

La base H2 se guarda en:

```text
data/jpa_db.mv.db
```

Hibernate crea/actualiza el esquema automáticamente (`hibernate.hbm2ddl.auto = update`).

Para **reiniciar la base** y comenzar con datos vacíos:

1. Cerrar la aplicación.
2. Eliminar el archivo `data/jpa_db.mv.db` (y, si existe, `data/jpa_db.trace.db`).
3. Ejecutar nuevamente `./gradlew run`.

---

## 11. Flujo de prueba sugerido

1. Crear al menos 2 categorías.
2. Crear al menos 3 productos asociados a esas categorías.
3. Crear al menos 2 usuarios (uno `ADMIN` y uno `USUARIO`).
4. Registrar un pedido con al menos 2 productos y verificar subtotales, total y reducción de stock.
5. Cambiar el estado del pedido a `CONFIRMADO` y luego a `TERMINADO`.
6. Consultar “Pedidos por usuario” y “Total facturado”.
7. Dar de baja lógica un producto y verificar que ya no aparece en los listados activos.
8. Dar de baja lógica un pedido y verificar que el stock **no** se restaura.

---

## 12. Nota sobre la independencia del frontend

Este backend **no** se conecta con el frontend web. No hay llamadas HTTP, ni CORS, ni endpoints REST. El proyecto `final-prog3` no fue modificado.

La integración futura entre ambos proyectos queda fuera del alcance de esta entrega.

---
