package com.tp.jpa.util;

import java.util.Scanner;

/**
 * Entrada de datos por consola. Todos los métodos leen líneas completas para
 * evitar el clásico problema de los saltos de línea pendientes de Scanner.
 */
public final class InputUtils {

    private static final Scanner IN = new Scanner(System.in);

    private InputUtils() {
    }

    public static String leerLinea(String mensaje) {
        System.out.print(mensaje);
        if (!IN.hasNextLine()) {
            throw new IllegalStateException("Fin inesperado de la entrada por consola.");
        }
        return IN.nextLine().trim();
    }

    public static String leerTextoObligatorio(String mensaje) {
        while (true) {
            String valor = leerLinea(mensaje);
            if (!valor.isBlank()) {
                return valor;
            }
            System.out.println("  El valor no puede estar vacío. Intente nuevamente.");
        }
    }

    public static Long leerLong(String mensaje) {
        while (true) {
            String valor = leerLinea(mensaje);
            try {
                long numero = Long.parseLong(valor);
                if (numero >= 0) {
                    return numero;
                }
                System.out.println("  Debe ser un número entero mayor o igual a 0.");
            } catch (NumberFormatException ex) {
                System.out.println("  Ingrese un número válido.");
            }
        }
    }

    /**
     * Devuelve null cuando el operador presiona Enter sin escribir nada.
     */
    public static Integer leerEnteroOpcional(String mensaje) {
        while (true) {
            String valor = leerLinea(mensaje);
            if (valor.isBlank()) {
                return null;
            }
            try {
                return Integer.parseInt(valor);
            } catch (NumberFormatException ex) {
                System.out.println("  Ingrese un número entero válido.");
            }
        }
    }

    public static int leerEntero(String mensaje) {
        while (true) {
            Integer valor = leerEnteroOpcional(mensaje);
            if (valor != null) {
                return valor;
            }
            System.out.println("  El valor no puede estar vacío.");
        }
    }

    /**
     * Devuelve null cuando el operador presiona Enter sin escribir nada.
     * Acepta coma o punto como separador decimal.
     */
    public static Double leerDoubleOpcional(String mensaje) {
        while (true) {
            String valor = leerLinea(mensaje);
            if (valor.isBlank()) {
                return null;
            }
            try {
                return Double.parseDouble(valor.replace(",", "."));
            } catch (NumberFormatException ex) {
                System.out.println("  Ingrese un número válido (por ejemplo 1250,50).");
            }
        }
    }

    public static Double leerDouble(String mensaje) {
        while (true) {
            Double valor = leerDoubleOpcional(mensaje);
            if (valor != null) {
                return valor;
            }
            System.out.println("  El valor no puede estar vacío.");
        }
    }

    public static double leerDoublePositivo(String mensaje) {
        while (true) {
            double valor = leerDouble(mensaje);
            if (valor > 0) {
                return valor;
            }
            System.out.println("  El valor debe ser mayor a 0.");
        }
    }

    public static int leerEnteroNoNegativo(String mensaje) {
        while (true) {
            int valor = leerEntero(mensaje);
            if (valor >= 0) {
                return valor;
            }
            System.out.println("  El valor no puede ser negativo.");
        }
    }

    public static int leerEnteroPositivo(String mensaje) {
        while (true) {
            int valor = leerEntero(mensaje);
            if (valor > 0) {
                return valor;
            }
            System.out.println("  El valor debe ser mayor a 0.");
        }
    }

    public static boolean confirmar(String mensaje, boolean porDefecto) {
        while (true) {
            String valor = leerLinea(mensaje).toLowerCase();
            if (valor.isBlank()) {
                return porDefecto;
            }
            if (valor.equals("s") || valor.equals("si") || valor.equals("sí")) {
                return true;
            }
            if (valor.equals("n") || valor.equals("no")) {
                return false;
            }
            System.out.println("  Responda S o N.");
        }
    }

    public static int leerOpcion(String mensaje, int desde, int hasta) {
        while (true) {
            String valor = leerLinea(mensaje);
            try {
                int opcion = Integer.parseInt(valor);
                if (opcion >= desde && opcion <= hasta) {
                    return opcion;
                }
                System.out.printf("  Opción fuera de rango (%d-%d).%n", desde, hasta);
            } catch (NumberFormatException ex) {
                System.out.println("  Ingrese una opción válida.");
            }
        }
    }

    public static <E extends Enum<E>> E elegirEnum(String titulo, Class<E> tipo) {
        System.out.println(titulo);
        E[] valores = tipo.getEnumConstants();
        for (int i = 0; i < valores.length; i++) {
            System.out.printf("  %d. %s%n", i + 1, valores[i]);
        }
        int opcion = leerOpcion("Seleccione una opción: ", 1, valores.length);
        return valores[opcion - 1];
    }

    public static void pausar() {
        System.out.print("\nPresione Enter para continuar...");
        if (IN.hasNextLine()) {
            IN.nextLine();
        }
    }
}
