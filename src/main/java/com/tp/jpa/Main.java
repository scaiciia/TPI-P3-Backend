package com.tp.jpa;

import com.tp.jpa.model.Categoria;
import com.tp.jpa.model.DetallePedido;
import com.tp.jpa.model.Pedido;
import com.tp.jpa.model.Producto;
import com.tp.jpa.model.Usuario;
import com.tp.jpa.model.dto.ItemPedido;
import com.tp.jpa.model.enums.Estado;
import com.tp.jpa.model.enums.FormaPago;
import com.tp.jpa.model.enums.Rol;
import com.tp.jpa.repository.CategoriaRepository;
import com.tp.jpa.repository.PedidoRepository;
import com.tp.jpa.repository.ProductoRepository;
import com.tp.jpa.repository.UsuarioRepository;
import com.tp.jpa.util.InputUtils;
import com.tp.jpa.util.JPAUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Punto de entrada del backend Food Store.
 * Menú de consola con ABM de Categorías, Productos, Usuarios y Pedidos,
 * más reportes implementados con consultas JPQL.
 *
 * @author Santiago Caiciia Massello
 * Programación III - TUPaD - UTN
 */
public class Main {

    private static final CategoriaRepository categoriaRepo = new CategoriaRepository();
    private static final ProductoRepository productoRepo = new ProductoRepository();
    private static final UsuarioRepository usuarioRepo = new UsuarioRepository();
    private static final PedidoRepository pedidoRepo = new PedidoRepository();

    public static void main(String[] args) {
        try {
            int opcion;
            do {
                limpiarPantalla();
                System.out.println("=====================================================");
                System.out.println("        FOOD STORE - BACKEND JPA / CONSOLA");
                System.out.println("=====================================================");
                System.out.println("  1. Gestionar Categorías");
                System.out.println("  2. Gestionar Productos");
                System.out.println("  3. Gestionar Usuarios");
                System.out.println("  4. Gestionar Pedidos");
                System.out.println("  5. Reportes");
                System.out.println("  0. Salir");
                opcion = InputUtils.leerOpcion("  Opción: ", 0, 5);

                switch (opcion) {
                    case 1 -> menuCategorias();
                    case 2 -> menuProductos();
                    case 3 -> menuUsuarios();
                    case 4 -> menuPedidos();
                    case 5 -> menuReportes();
                    case 0 -> System.out.println("\nCerrando la aplicación...");
                    default -> {
                    }
                }
            } while (opcion != 0);
        } catch (RuntimeException ex) {
            System.err.println("\nError inesperado: " + descripcionError(ex));
        } finally {
            JPAUtil.close();
            System.out.println("EntityManagerFactory cerrado. ¡Hasta luego!");
        }
    }

    // ------------------------------------------------------------------
    // Utilidades generales
    // ------------------------------------------------------------------

    private static void limpiarPantalla() {
        if (System.console() != null) {
            System.out.print("\033[H\033[2J");
            System.out.flush();
        } else {
            System.out.println();
        }
    }

    private static String formatearDinero(Double valor) {
        double numero = valor == null ? 0.0 : valor;
        return String.format(Locale.US, "$%.2f", numero);
    }

    private static String descripcionError(RuntimeException ex) {
        return ex.getMessage() == null || ex.getMessage().isBlank()
                ? ex.getClass().getSimpleName()
                : ex.getMessage();
    }

    private static String nombreUsuarioDePedido(Long idPedido) {
        return usuarioRepo.buscarPorPedido(idPedido)
                .map(Usuario::getNombreCompleto)
                .orElse("(usuario no encontrado)");
    }

    private static String nombreCategoriaDeProducto(Long idProducto) {
        return categoriaRepo.buscarCategoriaDeProducto(idProducto)
                .map(Categoria::getNombre)
                .orElse("-");
    }

    // ------------------------------------------------------------------
    // Listados
    // ------------------------------------------------------------------

    private static List<Categoria> listarCategorias() {
        List<Categoria> lista = categoriaRepo.listarActivos();
        System.out.println("\n--- Categorías activas ---");
        if (lista.isEmpty()) {
            System.out.println("  (No hay categorías activas)");
        } else {
            System.out.printf("  %-5s %-25s %s%n", "ID", "NOMBRE", "DESCRIPCIÓN");
            for (Categoria c : lista) {
                System.out.printf("  %-5d %-25s %s%n",
                        c.getId(),
                        c.getNombre(),
                        c.getDescripcion() == null ? "" : c.getDescripcion());
            }
        }
        return lista;
    }

    private static List<Producto> listarProductos() {
        List<Producto> lista = productoRepo.listarActivos();
        System.out.println("\n--- Productos activos ---");
        if (lista.isEmpty()) {
            System.out.println("  (No hay productos activos)");
        } else {
            System.out.printf("  %-5s %-25s %10s %7s %-12s %-20s%n",
                    "ID", "NOMBRE", "PRECIO", "STOCK", "DISPONIBLE", "CATEGORÍA");
            for (Producto p : lista) {
                System.out.printf("  %-5d %-25s %10s %7d %-12s %-20s%n",
                        p.getId(),
                        p.getNombre(),
                        formatearDinero(p.getPrecio()),
                        p.getStock(),
                        Boolean.TRUE.equals(p.getDisponible()) ? "Sí" : "No",
                        nombreCategoriaDeProducto(p.getId()));
            }
        }
        return lista;
    }

    private static List<Usuario> listarUsuarios() {
        List<Usuario> lista = usuarioRepo.listarActivos();
        System.out.println("\n--- Usuarios activos ---");
        if (lista.isEmpty()) {
            System.out.println("  (No hay usuarios activos)");
        } else {
            System.out.printf("  %-5s %-30s %-28s %-10s%n", "ID", "NOMBRE COMPLETO", "MAIL", "ROL");
            for (Usuario u : lista) {
                System.out.printf("  %-5d %-30s %-28s %-10s%n",
                        u.getId(),
                        u.getNombreCompleto(),
                        u.getMail(),
                        u.getRol());
            }
        }
        return lista;
    }

    private static void imprimirPedidos(List<Pedido> pedidos, boolean incluirUsuario) {
        System.out.println("\n--- Pedidos activos ---");
        if (pedidos.isEmpty()) {
            System.out.println("  (No hay pedidos para mostrar)");
            return;
        }
        if (incluirUsuario) {
            System.out.printf("  %-5s %-12s %-12s %-14s %-28s %10s%n",
                    "ID", "FECHA", "ESTADO", "FORMA PAGO", "USUARIO", "TOTAL");
        } else {
            System.out.printf("  %-5s %-12s %-12s %-14s %10s%n",
                    "ID", "FECHA", "ESTADO", "FORMA PAGO", "TOTAL");
        }
        for (Pedido p : pedidos) {
            if (incluirUsuario) {
                System.out.printf("  %-5d %-12s %-12s %-14s %-28s %10s%n",
                        p.getId(), p.getFecha(), p.getEstado(), p.getFormaPago(),
                        nombreUsuarioDePedido(p.getId()), formatearDinero(p.getTotal()));
            } else {
                System.out.printf("  %-5d %-12s %-12s %-14s %10s%n",
                        p.getId(), p.getFecha(), p.getEstado(), p.getFormaPago(),
                        formatearDinero(p.getTotal()));
            }
        }
    }

    private static void imprimirDetallePedidoNuevo(Pedido pedido, Usuario usuario) {
        System.out.println("\n--- Pedido registrado con éxito ---");
        System.out.println("ID generado:  " + pedido.getId());
        System.out.println("Fecha:        " + pedido.getFecha());
        System.out.println("Usuario:      " + usuario.getNombreCompleto());
        System.out.println("Forma de pago:" + pedido.getFormaPago());
        System.out.println("Detalles:");
        for (DetallePedido detalle : pedido.getDetalles()) {
            System.out.printf("  - %s x %d = %s%n",
                    detalle.getProducto().getNombre(),
                    detalle.getCantidad(),
                    formatearDinero(detalle.getSubtotal()));
        }
        System.out.println("TOTAL:        " + formatearDinero(pedido.getTotal()));
    }

    // ------------------------------------------------------------------
    // Selección de registros activos
    // ------------------------------------------------------------------

    private static Categoria seleccionarCategoriaActiva() {
        return seleccionarCategoriaActiva(listarCategorias());
    }

    private static Categoria seleccionarCategoriaActiva(List<Categoria> categorias) {
        if (categorias.isEmpty()) {
            return null;
        }
        while (true) {
            Long id = InputUtils.leerLong("  ID de categoría (0 para cancelar): ");
            if (id == 0) {
                return null;
            }
            Optional<Categoria> encontrada = categorias.stream()
                    .filter(c -> c.getId().equals(id))
                    .findFirst();
            if (encontrada.isPresent()) {
                return encontrada.get();
            }
            System.out.println("  No existe una categoría activa con ese ID.");
        }
    }

    private static Producto seleccionarProductoActivo() {
        return seleccionarProductoActivo(listarProductos());
    }

    private static Producto seleccionarProductoActivo(List<Producto> productos) {
        if (productos.isEmpty()) {
            return null;
        }
        while (true) {
            Long id = InputUtils.leerLong("  ID de producto (0 para cancelar): ");
            if (id == 0) {
                return null;
            }
            Optional<Producto> encontrado = productos.stream()
                    .filter(p -> p.getId().equals(id))
                    .findFirst();
            if (encontrado.isPresent()) {
                return encontrado.get();
            }
            System.out.println("  No existe un producto activo con ese ID.");
        }
    }

    private static Usuario seleccionarUsuarioActivo() {
        return seleccionarUsuarioActivo(listarUsuarios());
    }

    private static Usuario seleccionarUsuarioActivo(List<Usuario> usuarios) {
        if (usuarios.isEmpty()) {
            return null;
        }
        while (true) {
            Long id = InputUtils.leerLong("  ID de usuario (0 para cancelar): ");
            if (id == 0) {
                return null;
            }
            Optional<Usuario> encontrado = usuarios.stream()
                    .filter(u -> u.getId().equals(id))
                    .findFirst();
            if (encontrado.isPresent()) {
                return encontrado.get();
            }
            System.out.println("  No existe un usuario activo con ese ID.");
        }
    }

    private static Pedido seleccionarPedidoActivo() {
        List<Pedido> pedidos = pedidoRepo.listarActivos();
        imprimirPedidos(pedidos, true);
        if (pedidos.isEmpty()) {
            return null;
        }
        while (true) {
            Long id = InputUtils.leerLong("  ID de pedido (0 para cancelar): ");
            if (id == 0) {
                return null;
            }
            Optional<Pedido> encontrado = pedidos.stream()
                    .filter(p -> p.getId().equals(id))
                    .findFirst();
            if (encontrado.isPresent()) {
                return encontrado.get();
            }
            System.out.println("  No existe un pedido activo con ese ID.");
        }
    }

    // ------------------------------------------------------------------
    // Menú Categorías
    // ------------------------------------------------------------------

    private static void menuCategorias() {
        int opcion;
        do {
            limpiarPantalla();
            System.out.println("\n--- Menú Categorías ---");
            System.out.println("  1. Alta");
            System.out.println("  2. Modificar");
            System.out.println("  3. Baja lógica");
            System.out.println("  4. Listado");
            System.out.println("  0. Volver");
            opcion = InputUtils.leerOpcion("  Opción: ", 0, 4);

            try {
                switch (opcion) {
                    case 1 -> altaCategoria();
                    case 2 -> modificarCategoria();
                    case 3 -> bajaCategoria();
                    case 4 -> listarCategorias();
                    default -> {
                    }
                }
            } catch (RuntimeException ex) {
                System.out.println("  Error: " + descripcionError(ex));
            }

            if (opcion != 0) {
                InputUtils.pausar();
            }
        } while (opcion != 0);
    }

    private static void altaCategoria() {
        String nombre = InputUtils.leerTextoObligatorio("  Nombre: ");
        String descripcion = InputUtils.leerLinea("  Descripción (opcional): ");

        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        categoria.setDescripcion(descripcion);

        Categoria guardada = categoriaRepo.guardar(categoria);
        System.out.println("  Categoría creada con ID " + guardada.getId() + ".");
    }

    private static void modificarCategoria() {
        Categoria categoria = seleccionarCategoriaActiva();
        if (categoria == null) {
            System.out.println("  Operación cancelada.");
            return;
        }

        System.out.println("  Nombre actual:      " + categoria.getNombre());
        String nombre = InputUtils.leerLinea("  Nuevo nombre (Enter para conservar): ");
        if (!nombre.isBlank()) {
            categoria.setNombre(nombre);
        }

        System.out.println("  Descripción actual: " + categoria.getDescripcion());
        String descripcion = InputUtils.leerLinea("  Nueva descripción (Enter para conservar): ");
        if (!descripcion.isBlank()) {
            categoria.setDescripcion(descripcion);
        }

        categoriaRepo.guardar(categoria);
        System.out.println("  Categoría actualizada correctamente.");
    }

    private static void bajaCategoria() {
        Categoria categoria = seleccionarCategoriaActiva();
        if (categoria == null) {
            System.out.println("  Operación cancelada.");
            return;
        }

        if (!InputUtils.confirmar("  ¿Confirma la baja de \"" + categoria.getNombre()
                + "\"? (S/n): ", true)) {
            System.out.println("  Operación cancelada.");
            return;
        }

        if (categoriaRepo.eliminarLogico(categoria.getId())) {
            System.out.println("  Categoría \"" + categoria.getNombre() + "\" dada de baja.");
        } else {
            System.out.println("  No se pudo dar de baja: no existe o ya estaba eliminada.");
        }
    }

    // ------------------------------------------------------------------
    // Menú Productos
    // ------------------------------------------------------------------

    private static void menuProductos() {
        int opcion;
        do {
            limpiarPantalla();
            System.out.println("\n--- Menú Productos ---");
            System.out.println("  1. Alta");
            System.out.println("  2. Modificar");
            System.out.println("  3. Baja lógica");
            System.out.println("  4. Listado");
            System.out.println("  0. Volver");
            opcion = InputUtils.leerOpcion("  Opción: ", 0, 4);

            try {
                switch (opcion) {
                    case 1 -> altaProducto();
                    case 2 -> modificarProducto();
                    case 3 -> bajaProducto();
                    case 4 -> listarProductos();
                    default -> {
                    }
                }
            } catch (RuntimeException ex) {
                System.out.println("  Error: " + descripcionError(ex));
            }

            if (opcion != 0) {
                InputUtils.pausar();
            }
        } while (opcion != 0);
    }

    private static void altaProducto() {
        List<Categoria> categorias = listarCategorias();
        if (categorias.isEmpty()) {
            System.out.println("  No hay categorías activas. Cree una categoría antes de dar de alta un producto.");
            return;
        }
        Categoria categoria = seleccionarCategoriaActiva(categorias);
        if (categoria == null) {
            System.out.println("  Operación cancelada.");
            return;
        }

        String nombre = InputUtils.leerTextoObligatorio("  Nombre: ");
        String descripcion = InputUtils.leerLinea("  Descripción (opcional): ");
        double precio = InputUtils.leerDoublePositivo("  Precio (> 0): ");
        int stock = InputUtils.leerEnteroNoNegativo("  Stock (>= 0): ");
        String imagen = InputUtils.leerLinea("  Imagen / URL (opcional): ");
        boolean disponible = InputUtils.confirmar("  ¿Disponible? (S/n): ", true);

        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(precio);
        producto.setStock(stock);
        producto.setImagen(imagen);
        producto.setDisponible(disponible);

        Producto guardado = productoRepo.guardarEnCategoria(producto, categoria.getId());
        System.out.println("  Producto creado con ID " + guardado.getId()
                + " en la categoría \"" + categoria.getNombre() + "\".");
    }

    private static void modificarProducto() {
        Producto producto = seleccionarProductoActivo();
        if (producto == null) {
            System.out.println("  Operación cancelada.");
            return;
        }

        System.out.println("  Nombre actual: " + producto.getNombre());
        String nombre = InputUtils.leerLinea("  Nuevo nombre (Enter para conservar): ");
        if (!nombre.isBlank()) {
            producto.setNombre(nombre);
        }

        while (true) {
            System.out.println("  Precio actual: " + formatearDinero(producto.getPrecio()));
            Double precio = InputUtils.leerDoubleOpcional("  Nuevo precio (Enter para conservar): ");
            if (precio == null) {
                break;
            }
            if (precio > 0) {
                producto.setPrecio(precio);
                break;
            }
            System.out.println("  El precio debe ser mayor a 0.");
        }

        while (true) {
            System.out.println("  Stock actual: " + producto.getStock());
            Integer stock = InputUtils.leerEnteroOpcional("  Nuevo stock (Enter para conservar): ");
            if (stock == null) {
                break;
            }
            if (stock >= 0) {
                producto.setStock(stock);
                break;
            }
            System.out.println("  El stock no puede ser negativo.");
        }

        productoRepo.guardar(producto);
        System.out.println("  Producto actualizado correctamente.");
    }

    private static void bajaProducto() {
        Producto producto = seleccionarProductoActivo();
        if (producto == null) {
            System.out.println("  Operación cancelada.");
            return;
        }

        if (!InputUtils.confirmar("  ¿Confirma la baja de \"" + producto.getNombre()
                + "\"? (S/n): ", true)) {
            System.out.println("  Operación cancelada.");
            return;
        }

        if (productoRepo.eliminarLogico(producto.getId())) {
            System.out.println("  Producto \"" + producto.getNombre() + "\" dado de baja.");
        } else {
            System.out.println("  No se pudo dar de baja: no existe o ya estaba eliminado.");
        }
    }

    // ------------------------------------------------------------------
    // Menú Usuarios
    // ------------------------------------------------------------------

    private static void menuUsuarios() {
        int opcion;
        do {
            limpiarPantalla();
            System.out.println("\n--- Menú Usuarios ---");
            System.out.println("  1. Alta");
            System.out.println("  2. Modificar");
            System.out.println("  3. Baja lógica");
            System.out.println("  4. Listado");
            System.out.println("  5. Buscar por mail");
            System.out.println("  0. Volver");
            opcion = InputUtils.leerOpcion("  Opción: ", 0, 5);

            try {
                switch (opcion) {
                    case 1 -> altaUsuario();
                    case 2 -> modificarUsuario();
                    case 3 -> bajaUsuario();
                    case 4 -> listarUsuarios();
                    case 5 -> buscarUsuarioPorMail();
                    default -> {
                    }
                }
            } catch (RuntimeException ex) {
                System.out.println("  Error: " + descripcionError(ex));
            }

            if (opcion != 0) {
                InputUtils.pausar();
            }
        } while (opcion != 0);
    }

    private static void altaUsuario() {
        String nombre = InputUtils.leerTextoObligatorio("  Nombre: ");
        String apellido = InputUtils.leerTextoObligatorio("  Apellido: ");
        String mail = InputUtils.leerTextoObligatorio("  Mail: ");

        if (usuarioRepo.buscarPorMail(mail).isPresent()) {
            System.out.println("  Ya existe un usuario activo con ese mail. No se persistió el alta.");
            return;
        }

        String celular = InputUtils.leerLinea("  Celular (opcional): ");
        String contrasena = InputUtils.leerTextoObligatorio("  Contraseña: ");
        Rol rol = InputUtils.elegirEnum("  Rol:", Rol.class);

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setApellido(apellido);
        usuario.setMail(mail);
        usuario.setCelular(celular);
        usuario.setContrasena(contrasena);
        usuario.setRol(rol);

        Usuario guardado = usuarioRepo.guardar(usuario);
        System.out.println("  Usuario creado con ID " + guardado.getId() + ".");
    }

    private static void modificarUsuario() {
        Usuario usuario = seleccionarUsuarioActivo();
        if (usuario == null) {
            System.out.println("  Operación cancelada.");
            return;
        }

        System.out.println("  Datos actuales:");
        System.out.println("    Nombre:   " + usuario.getNombre());
        System.out.println("    Apellido: " + usuario.getApellido());
        System.out.println("    Mail:     " + usuario.getMail());
        System.out.println("    Celular:  " + usuario.getCelular());
        System.out.println("    Rol:      " + usuario.getRol());

        String nombre = InputUtils.leerLinea("  Nuevo nombre (Enter para conservar): ");
        if (!nombre.isBlank()) {
            usuario.setNombre(nombre);
        }

        String apellido = InputUtils.leerLinea("  Nuevo apellido (Enter para conservar): ");
        if (!apellido.isBlank()) {
            usuario.setApellido(apellido);
        }

        String mail = InputUtils.leerLinea("  Nuevo mail (Enter para conservar): ");
        if (!mail.isBlank() && !mail.equals(usuario.getMail())) {
            Optional<Usuario> existente = usuarioRepo.buscarPorMail(mail);
            if (existente.isPresent() && !existente.get().getId().equals(usuario.getId())) {
                System.out.println("  El mail ya está en uso por otro usuario activo. No se modificó.");
                return;
            }
            usuario.setMail(mail);
        }

        String celular = InputUtils.leerLinea("  Nuevo celular (Enter para conservar): ");
        if (!celular.isBlank()) {
            usuario.setCelular(celular);
        }

        String contrasena = InputUtils.leerLinea("  Nueva contraseña (Enter para conservar): ");
        if (!contrasena.isBlank()) {
            usuario.setContrasena(contrasena);
        }

        usuarioRepo.guardar(usuario);
        System.out.println("  Usuario actualizado correctamente.");
    }

    private static void bajaUsuario() {
        Usuario usuario = seleccionarUsuarioActivo();
        if (usuario == null) {
            System.out.println("  Operación cancelada.");
            return;
        }

        if (!InputUtils.confirmar("  ¿Confirma la baja de \"" + usuario.getNombreCompleto()
                + "\"? (S/n): ", true)) {
            System.out.println("  Operación cancelada.");
            return;
        }

        if (usuarioRepo.eliminarLogico(usuario.getId())) {
            System.out.println("  Usuario \"" + usuario.getNombreCompleto()
                    + "\" dado de baja. Sus pedidos permanecen en el sistema.");
        } else {
            System.out.println("  No se pudo dar de baja: no existe o ya estaba eliminado.");
        }
    }

    private static void buscarUsuarioPorMail() {
        String mail = InputUtils.leerTextoObligatorio("  Mail a buscar: ");
        Optional<Usuario> resultado = usuarioRepo.buscarPorMail(mail);

        if (resultado.isEmpty()) {
            System.out.println("  No existe un usuario activo con el mail \"" + mail + "\".");
            return;
        }

        Usuario usuario = resultado.get();
        System.out.println("  Usuario encontrado:");
        System.out.println("    ID:       " + usuario.getId());
        System.out.println("    Nombre:   " + usuario.getNombre());
        System.out.println("    Apellido: " + usuario.getApellido());
        System.out.println("    Mail:     " + usuario.getMail());
        System.out.println("    Celular:  " + usuario.getCelular());
        System.out.println("    Rol:      " + usuario.getRol());
    }

    // ------------------------------------------------------------------
    // Menú Pedidos
    // ------------------------------------------------------------------

    private static void menuPedidos() {
        int opcion;
        do {
            limpiarPantalla();
            System.out.println("\n--- Menú Pedidos ---");
            System.out.println("  1. Alta de pedido");
            System.out.println("  2. Cambiar estado");
            System.out.println("  3. Baja lógica");
            System.out.println("  4. Listado");
            System.out.println("  5. Pedidos por usuario");
            System.out.println("  6. Pedidos por estado");
            System.out.println("  0. Volver");
            opcion = InputUtils.leerOpcion("  Opción: ", 0, 6);

            try {
                switch (opcion) {
                    case 1 -> altaPedido();
                    case 2 -> cambiarEstadoPedido();
                    case 3 -> bajaPedido();
                    case 4 -> imprimirPedidos(pedidoRepo.listarActivos(), true);
                    case 5 -> pedidosPorUsuario();
                    case 6 -> pedidosPorEstado();
                    default -> {
                    }
                }
            } catch (RuntimeException ex) {
                System.out.println("  Error: " + descripcionError(ex));
            }

            if (opcion != 0) {
                InputUtils.pausar();
            }
        } while (opcion != 0);
    }

    private static void altaPedido() {
        List<Usuario> usuarios = listarUsuarios();
        if (usuarios.isEmpty()) {
            System.out.println("  No hay usuarios activos. Cree un usuario antes de registrar un pedido.");
            return;
        }
        Usuario usuario = seleccionarUsuarioActivo(usuarios);
        if (usuario == null) {
            System.out.println("  Operación cancelada.");
            return;
        }

        FormaPago formaPago = InputUtils.elegirEnum("  Forma de pago:", FormaPago.class);

        List<ItemPedido> items = new ArrayList<>();
        Map<Long, Integer> cantidadesAcumuladas = new HashMap<>();
        boolean agregarOtro = true;

        while (agregarOtro) {
            List<Producto> productos = listarProductos();
            if (productos.isEmpty()) {
                System.out.println("  No hay productos activos para agregar.");
                break;
            }

            Producto producto = seleccionarProductoActivo(productos);
            if (producto == null) {
                break;
            }

            if (!Boolean.TRUE.equals(producto.getDisponible())) {
                System.out.println("  El producto \"" + producto.getNombre() + "\" no está disponible.");
                agregarOtro = InputUtils.confirmar("  ¿Intentar con otro producto? (S/n): ", true);
                continue;
            }

            int yaAgregado = cantidadesAcumuladas.getOrDefault(producto.getId(), 0);
            int disponibleParaEstePedido = producto.getStock() - yaAgregado;
            if (disponibleParaEstePedido <= 0) {
                System.out.println("  No queda stock disponible de \"" + producto.getNombre() + "\".");
                agregarOtro = InputUtils.confirmar("  ¿Intentar con otro producto? (S/n): ", true);
                continue;
            }

            System.out.println("  Stock disponible para este pedido: " + disponibleParaEstePedido);
            int cantidad = InputUtils.leerEnteroPositivo("  Cantidad: ");
            if (cantidad > disponibleParaEstePedido) {
                System.out.println("  La cantidad supera el stock disponible ("
                        + disponibleParaEstePedido + "). No se agregó.");
                agregarOtro = InputUtils.confirmar("  ¿Intentar con otro producto? (S/n): ", true);
                continue;
            }

            items.add(new ItemPedido(producto.getId(), cantidad));
            cantidadesAcumuladas.merge(producto.getId(), cantidad, Integer::sum);
            System.out.println("  Producto agregado al pedido.");

            agregarOtro = InputUtils.confirmar("  ¿Agregar otro producto? (S/n): ", true);
        }

        if (items.isEmpty()) {
            System.out.println("  El pedido debe tener al menos un detalle. Operación cancelada.");
            return;
        }

        try {
            Pedido pedido = pedidoRepo.registrarPedido(usuario.getId(), formaPago, items);
            imprimirDetallePedidoNuevo(pedido, usuario);
        } catch (RuntimeException ex) {
            System.out.println("  No se pudo registrar el pedido. Se realizó rollback completo.");
            System.out.println("  Motivo: " + descripcionError(ex));
        }
    }

    private static void cambiarEstadoPedido() {
        Pedido pedido = seleccionarPedidoActivo();
        if (pedido == null) {
            System.out.println("  Operación cancelada.");
            return;
        }

        System.out.println("  Estado actual: " + pedido.getEstado());
        Estado nuevoEstado = InputUtils.elegirEnum("  Nuevo estado:", Estado.class);
        pedido.setEstado(nuevoEstado);
        pedidoRepo.guardar(pedido);
        System.out.println("  Pedido " + pedido.getId() + " actualizado a " + pedido.getEstado() + ".");
    }

    private static void bajaPedido() {
        Pedido pedido = seleccionarPedidoActivo();
        if (pedido == null) {
            System.out.println("  Operación cancelada.");
            return;
        }

        if (!InputUtils.confirmar("  ¿Confirma la baja del pedido " + pedido.getId()
                + "? (S/n): ", true)) {
            System.out.println("  Operación cancelada.");
            return;
        }

        if (pedidoRepo.eliminarLogico(pedido.getId())) {
            System.out.println("  Pedido " + pedido.getId() + " dado de baja. Total: "
                    + formatearDinero(pedido.getTotal()) + ".");
            System.out.println("  El stock de los productos NO se restaura; los detalles permanecen en la BD.");
        } else {
            System.out.println("  No se pudo dar de baja: no existe o ya estaba eliminado.");
        }
    }

    private static void pedidosPorUsuario() {
        Usuario usuario = seleccionarUsuarioActivo();
        if (usuario == null) {
            System.out.println("  Operación cancelada.");
            return;
        }
        List<Pedido> pedidos = pedidoRepo.buscarPorUsuario(usuario.getId());
        System.out.println("\n--- Pedidos de " + usuario.getNombreCompleto() + " ---");
        imprimirPedidos(pedidos, false);
    }

    private static void pedidosPorEstado() {
        Estado estado = InputUtils.elegirEnum("  Estado:", Estado.class);
        List<Pedido> pedidos = pedidoRepo.buscarPorEstado(estado);
        System.out.println("\n--- Pedidos en estado " + estado + " ---");
        imprimirPedidos(pedidos, true);
    }

    // ------------------------------------------------------------------
    // Menú Reportes
    // ------------------------------------------------------------------

    private static void menuReportes() {
        int opcion;
        do {
            limpiarPantalla();
            System.out.println("\n--- Menú Reportes ---");
            System.out.println("  1. Productos por categoría");
            System.out.println("  2. Pedidos por usuario");
            System.out.println("  3. Pedidos por estado");
            System.out.println("  4. Total facturado");
            System.out.println("  0. Volver");
            opcion = InputUtils.leerOpcion("  Opción: ", 0, 4);

            try {
                switch (opcion) {
                    case 1 -> reporteProductosPorCategoria();
                    case 2 -> reportePedidosPorUsuario();
                    case 3 -> reportePedidosPorEstado();
                    case 4 -> reporteTotalFacturado();
                    default -> {
                    }
                }
            } catch (RuntimeException ex) {
                System.out.println("  Error: " + descripcionError(ex));
            }

            if (opcion != 0) {
                InputUtils.pausar();
            }
        } while (opcion != 0);
    }

    private static void reporteProductosPorCategoria() {
        Categoria categoria = seleccionarCategoriaActiva();
        if (categoria == null) {
            System.out.println("  Operación cancelada.");
            return;
        }

        List<Producto> productos = categoriaRepo.buscarProductosPorCategoria(categoria.getId());
        System.out.println("\n--- Productos de la categoría \"" + categoria.getNombre() + "\" ---");
        if (productos.isEmpty()) {
            System.out.println("  La categoría no tiene productos activos.");
            return;
        }
        System.out.printf("  %-5s %-30s %10s %7s%n", "ID", "NOMBRE", "PRECIO", "STOCK");
        for (Producto p : productos) {
            System.out.printf("  %-5d %-30s %10s %7d%n",
                    p.getId(), p.getNombre(), formatearDinero(p.getPrecio()), p.getStock());
        }
    }

    private static void reportePedidosPorUsuario() {
        Usuario usuario = seleccionarUsuarioActivo();
        if (usuario == null) {
            System.out.println("  Operación cancelada.");
            return;
        }

        List<Pedido> pedidos = usuarioRepo.buscarPedidosPorUsuario(usuario.getId());
        System.out.println("\n--- Pedidos de " + usuario.getNombreCompleto() + " ---");
        if (pedidos.isEmpty()) {
            System.out.println("  El usuario no tiene pedidos activos.");
            return;
        }
        System.out.printf("  %-5s %-12s %-12s %-14s %10s%n",
                "ID", "FECHA", "ESTADO", "FORMA PAGO", "TOTAL");
        for (Pedido p : pedidos) {
            System.out.printf("  %-5d %-12s %-12s %-14s %10s%n",
                    p.getId(), p.getFecha(), p.getEstado(), p.getFormaPago(),
                    formatearDinero(p.getTotal()));
        }
    }

    private static void reportePedidosPorEstado() {
        Estado estado = InputUtils.elegirEnum("  Estado:", Estado.class);
        List<Pedido> pedidos = pedidoRepo.buscarPorEstado(estado);
        System.out.println("\n--- Pedidos en estado " + estado + " ---");
        if (pedidos.isEmpty()) {
            System.out.println("  No hay pedidos activos con ese estado.");
            return;
        }
        System.out.printf("  %-5s %-12s %-30s %10s%n", "ID", "FECHA", "USUARIO", "TOTAL");
        for (Pedido p : pedidos) {
            System.out.printf("  %-5d %-12s %-30s %10s%n",
                    p.getId(), p.getFecha(), nombreUsuarioDePedido(p.getId()),
                    formatearDinero(p.getTotal()));
        }
    }

    private static void reporteTotalFacturado() {
        List<Pedido> pedidos = pedidoRepo.buscarPorEstado(Estado.TERMINADO);
        double total = pedidos.stream()
                .mapToDouble(p -> p.getTotal() == null ? 0.0 : p.getTotal())
                .sum();
        System.out.println("\n--- Total facturado ---");
        System.out.println("  Pedidos TERMINADOS: " + pedidos.size());
        System.out.println("  Total facturado: " + String.format(Locale.US, "$%.2f", total));
    }
}
