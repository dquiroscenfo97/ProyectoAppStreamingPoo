package cr.ac.ucenfotec.ui;

import cr.ac.ucenfotec.bl.entidades.Cuenta;
import cr.ac.ucenfotec.bl.entidades.Usuario;
import cr.ac.ucenfotec.tl.Controlador;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class VistaCLI {

    private static final BufferedReader entrada = new BufferedReader(new InputStreamReader(System.in));
    private static Cuenta cuentaActual = null;

    // --- LECTURA DE DATOS ---
    public static String leerTexto() throws IOException {
        return entrada.readLine().trim();
    }

    public static int leerEntero(String mensaje) throws IOException {
        System.out.print(mensaje);
        while (true) {
            try {
                return Integer.parseInt(leerTexto());
            } catch (NumberFormatException e) {
                System.out.print("Error: Ingrese un número válido. " + mensaje);
            }
        }
    }

    public static double leerDouble(String mensaje) throws IOException {
        System.out.print(mensaje);
        while (true) {
            try {
                return Double.parseDouble(leerTexto());
            } catch (NumberFormatException e) {
                System.out.print("Error: Ingrese un número decimal válido. " + mensaje);
            }
        }
    }

    public static LocalDate leerFecha(String mensaje) throws IOException {
        System.out.print(mensaje);
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        while (true) {
            try {
                return LocalDate.parse(leerTexto(), formato);
            } catch (DateTimeParseException e) {
                System.out.print("Error: Formato inválido. Use AAAA-MM-DD. " + mensaje);
            }
        }
    }

    public static String leerContrasenia() throws IOException {
        String pass1, pass2;
        while (true) {
            System.out.print("Contraseña (8-12 caracteres, mayús, minús, número y carácter especial): ");
            pass1 = leerTexto();
            System.out.print("Confirme su contraseña: ");
            pass2 = leerTexto();

            if (pass1.equals(pass2) && Cuenta.esContraseniaValida(pass1)) {
                return pass1;
            }
            System.out.println("Error: Las contraseñas no coinciden o no cumplen los requisitos.");
        }
    }

    // --- SALIDA DE DATOS ---
    public static void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    // --- FLUJO PRINCIPAL ---
    public static void iniciar() throws Exception {
        if (!Controlador.hayAdministradores()) {
            mostrarMensaje("\n========================================");
            mostrarMensaje("      SISTEMA DE MÚSICA (INICIO)        ");
            mostrarMensaje("========================================");
            mostrarMensaje("No hay administradores registrados.");
            mostrarMensaje("Es obligatorio registrar uno para continuar.\n");
            flujoRegistroAdministrador();
        }
        menuPrincipal();
    }

    public static void menuPrincipal() throws Exception {
        int opcion = -1;
        while (opcion != 3) {
            mostrarMensaje("\n========================================");
            mostrarMensaje("          MENÚ PRINCIPAL              ");
            mostrarMensaje("========================================");
            mostrarMensaje("1. Registrarse como Usuario");
            mostrarMensaje("2. Iniciar Sesión");
            mostrarMensaje("3. Salir");

            opcion = leerEntero("Seleccione una opción: ");

            if (opcion >= 1 && opcion <= 3) {
                Controlador.procesarMenuPrincipal(opcion);
            } else {
                mostrarMensaje("Error: Opción no válida.");
            }
        }
        mostrarMensaje("Saliendo del sistema...");
    }

    // --- FLUJOS DE REGISTRO Y LOGIN ---
    public static void flujoRegistroAdministrador() {
        while (true) {
            try {
                mostrarMensaje("--- REGISTRO DE ADMINISTRADOR ---");
                String correo = leerTextoConMensaje("Correo electrónico: ");
                String usuario = leerTextoConMensaje("Nombre de usuario: ");
                String pass = leerContrasenia();
                Controlador.registrarAdministrador(correo, usuario, pass);
                return; // Sale del bucle si todo salió bien
            } catch (Exception e) {
                mostrarMensaje("✗ Error al registrar administrador: " + e.getMessage());
                mostrarMensaje("Por favor, intente nuevamente.\n");
            }
        }
    }

    public static void flujoRegistroUsuario() throws Exception {
        mostrarMensaje("\n--- REGISTRO DE USUARIO ---");
        String nombreCompleto = leerTextoConMensaje("Nombre completo: ");
        LocalDate fechaNac = leerFecha("Fecha de nacimiento (AAAA-MM-DD): ");
        String nacionalidad = leerTextoConMensaje("Nacionalidad: ");
        String cedula = leerTextoConMensaje("Cédula: ");
        String correo = leerTextoConMensaje("Correo electrónico: ");
        String usuario = leerTextoConMensaje("Nombre de usuario: ");
        String pass = leerContrasenia();
        String avatar = leerTextoConMensaje("Ruta del avatar (vacío para predeterminado): ");

        Controlador.registrarUsuario(correo, usuario, pass, nombreCompleto, fechaNac, nacionalidad, cedula, avatar);
    }

    public static void flujoLogin() throws Exception {
        mostrarMensaje("\n--- INICIAR SESIÓN ---");
        String usuario = leerTextoConMensaje("Nombre de usuario: ");
        String pass = leerTextoConMensaje("Contraseña: ");

        Cuenta cuenta = Controlador.iniciarSesion(usuario, pass);

        if (cuenta != null) {
            cuentaActual = cuenta;
            mostrarMensaje("✓ Bienvenido, " + cuenta.getRol() + ": " + cuenta.getNombreUsuario());

            if (cuenta.getRol().equals("Administrador")) {
                menuAdministrador();
            } else {
                mostrarMensaje("\n--- SUS LISTAS DE REPRODUCCIÓN ---");
                Controlador.mostrarListasUsuario((Usuario) cuenta);
                menuUsuario();
            }
        } else {
            mostrarMensaje("✗ Credenciales incorrectas.");
        }
    }

    // --- MENÚS SECUNDARIOS ---
    public static void menuAdministrador() throws Exception {
        int opcion = -1;
        while (opcion != 0) {
            mostrarMensaje("\n========================================");
            mostrarMensaje("          PANEL DE ADMINISTRADOR      ");
            mostrarMensaje("========================================");
            mostrarMensaje("1. Subir nueva canción");
            mostrarMensaje("2. Ver catálogo");
            mostrarMensaje("3. Buscar canción");
            mostrarMensaje("4. Reproducir canción");
            mostrarMensaje("5. Gestionar cola");
            mostrarMensaje("6. Modificar contraseña");
            mostrarMensaje("0. Cerrar sesión");

            opcion = leerEntero("Seleccione una opción: ");
            if (opcion >= 0 && opcion <= 6) {
                Controlador.procesarMenuAdministrador(opcion, cuentaActual);
            } else {
                mostrarMensaje("Error: Opción no válida.");
            }
        }
        cuentaActual = null;
    }

    public static void menuUsuario() throws Exception {
        int opcion = -1;
        while (opcion != 0) {
            mostrarMensaje("\n========================================");
            mostrarMensaje("          PANEL DE USUARIO            ");
            mostrarMensaje("========================================");
            mostrarMensaje("1. Ver perfil y saldo");
            mostrarMensaje("2. Recargar saldo");
            mostrarMensaje("3. Buscar canciones");       // ← NUEVA OPCIÓN
            mostrarMensaje("4. Comprar canciones");
            mostrarMensaje("5. Mi colección");
            mostrarMensaje("6. Mis listas");
            mostrarMensaje("7. Ver Top 3");
            mostrarMensaje("8. Cola de reproducción");
            mostrarMensaje("9. Modificar contraseña");
            mostrarMensaje("0. Cerrar sesión");

            opcion = leerEntero("Seleccione una opción: ");
            if (opcion >= 0 && opcion <= 9) {            // ← Rango actualizado
                Controlador.procesarMenuUsuario(opcion, (Usuario) cuentaActual);
            } else {
                mostrarMensaje("Error: Opción no válida.");
            }
        }
        cuentaActual = null;
    }

    // --- AUXILIARES ---
    public static String leerTextoConMensaje(String mensaje) throws IOException {
        System.out.print(mensaje);
        return leerTexto();
    }
}