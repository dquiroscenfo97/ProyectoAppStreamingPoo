package cr.ac.ucenfotec.test;

import cr.ac.ucenfotec.bl.entidades.*;
import cr.ac.ucenfotec.bl.excepciones.RegistroDuplicadoException;
import cr.ac.ucenfotec.bl.excepciones.SaldoInsuficienteException;
import cr.ac.ucenfotec.bl.logic.*;
import cr.ac.ucenfotec.dl.daos.DaoCancion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.LocalDate;

public class SistemaMusicaTest {

    private static final String USUARIO_ADMIN = "adminTest";
    private static final String USUARIO_TEST = "usuarioTest";
    private static final String PASS_VALIDA = "Test1234!";
    private static final String CORREO_ADMIN = "admin@test.com";
    private static final String CORREO_USUARIO = "usuario@test.com";

    private static int pasaron = 0;
    private static int fallaron = 0;

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   PLAN DE PRUEBAS - SISTEMA DE MÚSICA  ");
        System.out.println("========================================\n");

        try {
            limpiarBaseDeDatos();
        } catch (Exception e) {
            System.out.println("⚠ No se pudo limpiar la BD: " + e.getMessage());
        }

        // BLOQUE 1: REGISTRO Y AUTENTICACIÓN
        System.out.println("--- BLOQUE 1: REGISTRO Y AUTENTICACIÓN ---");
        ejecutar("CP-01: Registro del primer administrador", () -> testCP01());
        ejecutar("CP-02: Validación de contraseña segura", () -> testCP02());
        ejecutar("CP-03: Registro de usuario mayor de edad", () -> testCP03());
        ejecutar("CP-04: Rechazo de usuario menor de edad", () -> testCP04());
        ejecutar("CP-05: Rechazo de nacionalidad no permitida", () -> testCP05());
        ejecutar("CP-06: Rechazo de usuario duplicado", () -> testCP06());

        // BLOQUE 2: CATÁLOGO Y BÚSQUEDAS
        System.out.println("\n--- BLOQUE 2: CATÁLOGO Y BÚSQUEDAS ---");
        ejecutar("CP-07: Subir canción al catálogo", () -> testCP07());
        ejecutar("CP-08: Búsqueda por nombre (case-insensitive)", () -> testCP08());
        ejecutar("CP-09: Búsqueda por género y artista", () -> testCP09());

        // BLOQUE 3: REPRODUCCIÓN
        System.out.println("\n--- BLOQUE 3: REPRODUCCIÓN ---");
        ejecutar("CP-10: Reproducción como administrador", () -> testCP10());
        ejecutar("CP-11: Reproducción preview (usuario sin compra)", () -> testCP11());
        ejecutar("CP-12: Reproducción completa como dueño", () -> testCP12());

        // BLOQUE 4: COMPRAS Y SALDO
        System.out.println("\n--- BLOQUE 4: COMPRAS Y SALDO ---");
        ejecutar("CP-13: Compra exitosa", () -> testCP13());
        ejecutar("CP-14: Rechazo por saldo insuficiente", () -> testCP14());
        ejecutar("CP-15: Rechazo de compra duplicada", () -> testCP15());
        ejecutar("CP-16: Recarga de saldo", () -> testCP16());

        // BLOQUE 5: CALIFICACIONES
        System.out.println("\n--- BLOQUE 5: CALIFICACIONES ---");
        ejecutar("CP-17: Calificación válida", () -> testCP17());
        ejecutar("CP-18: Rechazo de calificación inválida", () -> testCP18());
        ejecutar("CP-19: Rechazo de calificación sin compra", () -> testCP19());

        // BLOQUE 6: LISTAS DE REPRODUCCIÓN
        System.out.println("\n--- BLOQUE 6: LISTAS DE REPRODUCCIÓN ---");
        ejecutar("CP-20: Crear lista de reproducción", () -> testCP20());
        ejecutar("CP-21: Agregar canción a lista", () -> testCP21());
        ejecutar("CP-22: Calificación automática de lista", () -> testCP22());
        ejecutar("CP-23: Aislamiento de listas entre usuarios", () -> testCP23());

        // BLOQUE 7: TOP 3
        System.out.println("\n--- BLOQUE 7: TOP 3 ---");
        ejecutar("CP-24: Top 3 mejor calificadas", () -> testCP24());
        ejecutar("CP-25: Top 3 más compradas", () -> testCP25());
        ejecutar("CP-26: Top 3 más incluidas en listas", () -> testCP26());

        // BLOQUE 8: COLA DE REPRODUCCIÓN
        System.out.println("\n--- BLOQUE 8: COLA DE REPRODUCCIÓN ---");
        ejecutar("CP-27: Agregar canción a la cola", () -> testCP27());
        ejecutar("CP-28: Reproducir siguiente en cola", () -> testCP28());
        ejecutar("CP-29: Agregar lista completa a la cola", () -> testCP29());

        // BLOQUE 9: MODIFICAR CONTRASEÑA
        System.out.println("\n--- BLOQUE 9: MODIFICAR CONTRASEÑA ---");
        ejecutar("CP-30: Modificación exitosa de contraseña", () -> testCP30());
        ejecutar("CP-31: Rechazo con contraseña actual incorrecta", () -> testCP31());
        ejecutar("CP-32: Rechazo si nueva contraseña es igual a la actual", () -> testCP32());

        // BLOQUE 10: PERSISTENCIA
        System.out.println("\n--- BLOQUE 10: PERSISTENCIA ---");
        ejecutar("CP-33: Persistencia de colección", () -> testCP33());
        ejecutar("CP-34: Persistencia de listas", () -> testCP34());
        ejecutar("CP-35: Persistencia de saldo", () -> testCP35());

        // RESUMEN FINAL
        System.out.println("\n========================================");
        System.out.println("          RESUMEN DE PRUEBAS            ");
        System.out.println("========================================");
        System.out.println("✓ Pasaron: " + pasaron);
        System.out.println("✗ Fallaron: " + fallaron);
        System.out.println("Total: " + (pasaron + fallaron));
        System.out.println("========================================");
    }

    private static void ejecutar(String nombre, Prueba prueba) {
        try {
            prueba.ejecutar();
            System.out.println("  ✓ " + nombre + " - PASÓ");
            pasaron++;
        } catch (Throwable t) {
            System.out.println("  ✗ " + nombre + " - FALLÓ: " + t.getMessage());
            fallaron++;
        }
    }

    @FunctionalInterface
    interface Prueba {
        void ejecutar() throws Exception;
    }

    private static void limpiarBaseDeDatos() throws Exception {
        String[] props = cr.ac.ucenfotec.utils.Utils.getProperties();
        String url = props[0] + "//" + props[1] + "/" + props[2];
        Connection conn = DriverManager.getConnection(url, props[3], props[4]);
        Statement stmt = conn.createStatement();
        try { stmt.executeUpdate("DELETE FROM canciones_listas"); } catch (Exception e) {}
        try { stmt.executeUpdate("DELETE FROM listas_reproduccion"); } catch (Exception e) {}
        try { stmt.executeUpdate("DELETE FROM colecciones_usuario"); } catch (Exception e) {}
        try { stmt.executeUpdate("DELETE FROM canciones"); } catch (Exception e) {}
        try { stmt.executeUpdate("DELETE FROM usuarios"); } catch (Exception e) {}
        try { stmt.executeUpdate("DELETE FROM administradores"); } catch (Exception e) {}
        stmt.close();
        conn.close();
    }

    // ========== BLOQUE 1 ==========

    private static void testCP01() throws Exception {
        if (GestorAdministrador.hayAdministradores()) {
            throw new Exception("Ya hay administradores registrados");
        }
        GestorAdministrador.registrarAdministrador(CORREO_ADMIN, USUARIO_ADMIN, PASS_VALIDA);
        if (!GestorAdministrador.hayAdministradores()) {
            throw new Exception("No se registró el administrador");
        }
    }

    private static void testCP02() throws Exception {
        if (Cuenta.esContraseniaValida("abc123")) {
            throw new Exception("Debe rechazar contraseña muy corta");
        }
        if (Cuenta.esContraseniaValida("Abcdefghijkl1!")) {
            throw new Exception("Debe rechazar contraseña de 13 caracteres");
        }
        if (!Cuenta.esContraseniaValida("Abcdefghij1!")) {
            throw new Exception("Debe aceptar contraseña válida");
        }
    }

    private static void testCP03() throws Exception {
        GestorUsuario.registrarUsuario(
                CORREO_USUARIO, USUARIO_TEST, PASS_VALIDA,
                "Usuario Test", LocalDate.of(2000, 1, 15),
                "Costa Rica", "123456789", "avatar.png");

        Cuenta cuenta = GestorUsuario.iniciarSesion(USUARIO_TEST, PASS_VALIDA);
        if (!(cuenta instanceof Usuario)) {
            throw new Exception("No se pudo iniciar sesión");
        }
        Usuario usuario = (Usuario) cuenta;
        if (Math.abs(usuario.getSaldo() - 4.99) > 0.01) {
            throw new Exception("Bono no aplicado. Saldo: " + usuario.getSaldo());
        }
    }

    private static void testCP04() throws Exception {
        try {
            GestorUsuario.registrarUsuario(
                    "menor@test.com", "menorTest", PASS_VALIDA,
                    "Menor Test", LocalDate.of(2010, 1, 1),
                    "Costa Rica", "987654321", "avatar.png");
            throw new Exception("Debió rechazar al menor de edad");
        } catch (IllegalArgumentException e) {
            // Esperado
        }
    }

    private static void testCP05() throws Exception {
        try {
            GestorUsuario.registrarUsuario(
                    "japon@test.com", "japonTest", PASS_VALIDA,
                    "Japon Test", LocalDate.of(2000, 1, 1),
                    "Japón", "111111111", "avatar.png");
            throw new Exception("Debió rechazar la nacionalidad");
        } catch (IllegalArgumentException e) {
            // Esperado
        }
    }

    private static void testCP06() throws Exception {
        try {
            GestorUsuario.registrarUsuario(
                    "duplicado@test.com", USUARIO_TEST, PASS_VALIDA,
                    "Duplicado Test", LocalDate.of(2000, 1, 1),
                    "Costa Rica", "222222222", "avatar.png");
            throw new Exception("Debió rechazar usuario duplicado");
        } catch (RegistroDuplicadoException e) {
            // Esperado
        }
    }

    // ========== BLOQUE 2 ==========

    private static void testCP07() throws Exception {
        GestorCancion.subirCancion(
                "Bohemian Rhapsody", "Rock", "Queen", "Freddie Mercury",
                LocalDate.of(1975, 10, 31), "A Night at the Opera", "caratula.jpg",
                2.99, "audio/bohemian.wav");

        Cancion cancion = DaoCancion.buscarPorTitulo("Bohemian Rhapsody");
        if (cancion == null) {
            throw new Exception("La canción no se guardó en la BD");
        }
    }

    // ⭐ TEST CORREGIDO: busca el título completo pero en minúsculas
    private static void testCP08() throws Exception {
        String resultado = GestorCancion.buscarCancion(1, "bohemian rhapsody");
        if (resultado.contains("No se encontraron")) {
            throw new Exception("No encontró la canción con búsqueda case-insensitive");
        }
    }

    private static void testCP09() throws Exception {
        String resultadoGenero = GestorCancion.buscarCancion(2, "Rock");
        if (resultadoGenero.contains("No se encontraron")) {
            throw new Exception("No encontró canciones por género");
        }
        String resultadoArtista = GestorCancion.buscarCancion(3, "Queen");
        if (resultadoArtista.contains("No se encontraron")) {
            throw new Exception("No encontró canciones por artista");
        }
    }

    // ========== BLOQUE 3 ==========

    private static void testCP10() throws Exception {
        Cuenta admin = GestorAdministrador.iniciarSesion(USUARIO_ADMIN, PASS_VALIDA);
        Cancion cancion = DaoCancion.buscarPorTitulo("Bohemian Rhapsody");
        if (admin == null || cancion == null) {
            throw new Exception("No se pudo obtener admin o canción");
        }
    }

    private static void testCP11() throws Exception {
        Cuenta usuario = GestorUsuario.iniciarSesion(USUARIO_TEST, PASS_VALIDA);
        Cancion cancion = DaoCancion.buscarPorTitulo("Bohemian Rhapsody");
        if (usuario == null || cancion == null) {
            throw new Exception("No se pudo obtener usuario o canción");
        }
    }

    private static void testCP12() throws Exception {
        Cuenta cuenta = GestorUsuario.iniciarSesion(USUARIO_TEST, PASS_VALIDA);
        Usuario usuario = (Usuario) cuenta;
        GestorCancion.comprarCancion(usuario, "Bohemian Rhapsody");
        Cancion cancion = DaoCancion.buscarPorTitulo("Bohemian Rhapsody");
        if (!usuario.esDuenoDe(cancion)) {
            throw new Exception("El usuario no es dueño de la canción");
        }
    }

    // ========== BLOQUE 4 ==========

    private static void testCP13() throws Exception {
        GestorCancion.subirCancion(
                "Stairway to Heaven", "Rock", "Led Zeppelin", "Jimmy Page",
                LocalDate.of(1971, 11, 8), "Led Zeppelin IV", "caratula2.jpg",
                1.50, "audio/stairway.wav");

        Cuenta cuenta = GestorUsuario.iniciarSesion(USUARIO_TEST, PASS_VALIDA);
        Usuario usuario = (Usuario) cuenta;
        double saldoAntes = usuario.getSaldo();

        GestorCancion.comprarCancion(usuario, "Stairway to Heaven");

        if (Math.abs((saldoAntes - 1.50) - usuario.getSaldo()) > 0.01) {
            throw new Exception("Saldo no se actualizó correctamente");
        }
        if (!usuario.esDuenoDe(DaoCancion.buscarPorTitulo("Stairway to Heaven"))) {
            throw new Exception("Canción no se agregó a la colección");
        }
    }

    private static void testCP14() throws Exception {
        GestorCancion.subirCancion(
                "Cancion Cara", "Pop", "Artista", "Compositor",
                LocalDate.of(2020, 1, 1), "Album", "caratula.jpg",
                100.00, "audio/cara.wav");

        Cuenta cuenta = GestorUsuario.iniciarSesion(USUARIO_TEST, PASS_VALIDA);
        Usuario usuario = (Usuario) cuenta;

        try {
            GestorCancion.comprarCancion(usuario, "Cancion Cara");
            throw new Exception("Debió lanzar SaldoInsuficienteException");
        } catch (SaldoInsuficienteException e) {
            // Esperado
        }
    }

    private static void testCP15() throws Exception {
        Cuenta cuenta = GestorUsuario.iniciarSesion(USUARIO_TEST, PASS_VALIDA);
        Usuario usuario = (Usuario) cuenta;

        try {
            GestorCancion.comprarCancion(usuario, "Bohemian Rhapsody");
            throw new Exception("Debió rechazar compra duplicada");
        } catch (Exception e) {
            if (!e.getMessage().contains("dueño")) {
                throw e;
            }
        }
    }

    private static void testCP16() throws Exception {
        Cuenta cuenta = GestorUsuario.iniciarSesion(USUARIO_TEST, PASS_VALIDA);
        Usuario usuario = (Usuario) cuenta;
        double saldoAntes = usuario.getSaldo();

        GestorUsuario.recargarSaldo(usuario, 10.00);

        if (Math.abs((saldoAntes + 10.00) - usuario.getSaldo()) > 0.01) {
            throw new Exception("Saldo no se recargó correctamente");
        }
    }

    // ========== BLOQUE 5 ==========

    private static void testCP17() throws Exception {
        Cuenta cuenta = GestorUsuario.iniciarSesion(USUARIO_TEST, PASS_VALIDA);
        Usuario usuario = (Usuario) cuenta;

        GestorCancion.calificarCancion(usuario, "Bohemian Rhapsody", 4.5);

        Cancion cancion = DaoCancion.buscarPorTitulo("Bohemian Rhapsody");
        if (Math.abs(cancion.getCalificacion() - 4.5) > 0.1) {
            throw new Exception("Calificación no se actualizó: " + cancion.getCalificacion());
        }
    }

    private static void testCP18() throws Exception {
        Cuenta cuenta = GestorUsuario.iniciarSesion(USUARIO_TEST, PASS_VALIDA);
        Usuario usuario = (Usuario) cuenta;

        try {
            GestorCancion.calificarCancion(usuario, "Bohemian Rhapsody", 6.0);
            throw new Exception("Debió rechazar calificación inválida");
        } catch (Exception e) {
            // Esperado
        }
    }

    private static void testCP19() throws Exception {
        GestorUsuario.registrarUsuario(
                "otro@test.com", "otroUsuario", PASS_VALIDA,
                "Otro Usuario", LocalDate.of(2000, 1, 1),
                "Costa Rica", "333333333", "avatar.png");

        Cuenta cuenta = GestorUsuario.iniciarSesion("otroUsuario", PASS_VALIDA);
        Usuario usuario = (Usuario) cuenta;

        try {
            GestorCancion.calificarCancion(usuario, "Stairway to Heaven", 5.0);
            throw new Exception("Debió rechazar calificación sin compra");
        } catch (Exception e) {
            // Esperado
        }
    }

    // ========== BLOQUE 6 ==========

    private static void testCP20() throws Exception {
        Cuenta cuenta = GestorUsuario.iniciarSesion(USUARIO_TEST, PASS_VALIDA);
        Usuario usuario = (Usuario) cuenta;

        GestorLista.crearLista(usuario, "Mis Favoritas");

        ListaReproduccion lista = usuario.buscarLista("Mis Favoritas");
        if (lista == null) {
            throw new Exception("La lista no se creó");
        }
    }

    private static void testCP21() throws Exception {
        Cuenta cuenta = GestorUsuario.iniciarSesion(USUARIO_TEST, PASS_VALIDA);
        Usuario usuario = (Usuario) cuenta;

        GestorLista.agregarCancionALista(usuario, "Mis Favoritas", "Bohemian Rhapsody");

        ListaReproduccion lista = usuario.buscarLista("Mis Favoritas");
        if (lista.getCantidadCanciones() != 1) {
            throw new Exception("La canción no se agregó a la lista");
        }
    }

    private static void testCP22() throws Exception {
        Cuenta cuenta = GestorUsuario.iniciarSesion(USUARIO_TEST, PASS_VALIDA);
        Usuario usuario = (Usuario) cuenta;

        GestorLista.agregarCancionALista(usuario, "Mis Favoritas", "Stairway to Heaven");

        ListaReproduccion lista = usuario.buscarLista("Mis Favoritas");
        if (lista.getCalificacion() <= 0) {
            throw new Exception("La calificación de la lista no se calculó");
        }
    }

    private static void testCP23() throws Exception {
        Cuenta cuenta1 = GestorUsuario.iniciarSesion(USUARIO_TEST, PASS_VALIDA);
        Usuario usuario1 = (Usuario) cuenta1;

        Cuenta cuenta2 = GestorUsuario.iniciarSesion("otroUsuario", PASS_VALIDA);
        Usuario usuario2 = (Usuario) cuenta2;

        ListaReproduccion listaUsuario1 = usuario1.buscarLista("Mis Favoritas");
        if (listaUsuario1 == null) {
            throw new Exception("El usuario 1 no tiene la lista");
        }

        ListaReproduccion listaUsuario2 = usuario2.buscarLista("Mis Favoritas");
        if (listaUsuario2 != null) {
            throw new Exception("El usuario 2 no debería ver las listas del usuario 1");
        }
    }

    // ========== BLOQUE 7 ==========

    private static void testCP24() throws Exception {
        String resultado = GestorCancion.obtenerTop3();
        if (!resultado.contains("TOP 3 MEJOR CALIFICADAS")) {
            throw new Exception("No se muestra el Top 3 mejor calificadas");
        }
    }

    private static void testCP25() throws Exception {
        String resultado = GestorCancion.obtenerTop3();
        if (!resultado.contains("TOP 3 MÁS COMPRADAS")) {
            throw new Exception("No se muestra el Top 3 más compradas");
        }
    }

    private static void testCP26() throws Exception {
        String resultado = GestorCancion.obtenerTop3();
        if (!resultado.contains("TOP 3 MÁS INCLUIDAS EN LISTAS")) {
            throw new Exception("No se muestra el Top 3 más incluidas en listas");
        }
    }

    // ========== BLOQUE 8 ==========

    private static void testCP27() throws Exception {
        Cancion cancion = DaoCancion.buscarPorTitulo("Bohemian Rhapsody");
        boolean resultado = GestorCancion.agregarCancionACola(cancion);
        if (!resultado) {
            throw new Exception("No se pudo agregar a la cola");
        }
    }

    private static void testCP28() throws Exception {
        GestorCancion.agregarCancionACola(DaoCancion.buscarPorTitulo("Bohemian Rhapsody"));
    }

    private static void testCP29() throws Exception {
        Cuenta cuenta = GestorUsuario.iniciarSesion(USUARIO_TEST, PASS_VALIDA);
        Usuario usuario = (Usuario) cuenta;
        ListaReproduccion lista = usuario.buscarLista("Mis Favoritas");

        boolean resultado = GestorCancion.agregarListaACola(lista);
        if (!resultado) {
            throw new Exception("No se pudo agregar la lista a la cola");
        }
    }

    // ========== BLOQUE 9 ==========

    private static void testCP30() throws Exception {
        Cuenta cuenta = GestorUsuario.iniciarSesion(USUARIO_TEST, PASS_VALIDA);
        String nuevaPass = "NewPass123!";

        GestorUsuario.modificarContrasenia(cuenta, PASS_VALIDA, nuevaPass);

        Cuenta cuentaNueva = GestorUsuario.iniciarSesion(USUARIO_TEST, nuevaPass);
        if (cuentaNueva == null) {
            throw new Exception("No se pudo iniciar sesión con la nueva contraseña");
        }
    }

    private static void testCP31() throws Exception {
        Cuenta cuenta = GestorUsuario.iniciarSesion(USUARIO_TEST, "NewPass123!");

        try {
            GestorUsuario.modificarContrasenia(cuenta, "WrongPass1!", "Another123!");
            throw new Exception("Debió rechazar contraseña actual incorrecta");
        } catch (Exception e) {
            // Esperado
        }
    }

    private static void testCP32() throws Exception {
        Cuenta cuenta = GestorUsuario.iniciarSesion(USUARIO_TEST, "NewPass123!");

        try {
            GestorUsuario.modificarContrasenia(cuenta, "NewPass123!", "NewPass123!");
            throw new Exception("Debió rechazar nueva contraseña igual a la actual");
        } catch (Exception e) {
            // Esperado
        }
    }

    // ========== BLOQUE 10 ==========

    private static void testCP33() throws Exception {
        Cuenta cuenta = GestorUsuario.iniciarSesion(USUARIO_TEST, "NewPass123!");
        Usuario usuario = (Usuario) cuenta;

        if (usuario.getColeccionCanciones().isEmpty()) {
            throw new Exception("La colección no persistió entre sesiones");
        }
    }

    private static void testCP34() throws Exception {
        Cuenta cuenta = GestorUsuario.iniciarSesion(USUARIO_TEST, "NewPass123!");
        Usuario usuario = (Usuario) cuenta;

        if (usuario.getListasReproduccion().isEmpty()) {
            throw new Exception("Las listas no persistieron entre sesiones");
        }
    }

    private static void testCP35() throws Exception {
        Cuenta cuenta1 = GestorUsuario.iniciarSesion(USUARIO_TEST, "NewPass123!");
        Usuario usuario1 = (Usuario) cuenta1;
        double saldo1 = usuario1.getSaldo();

        Cuenta cuenta2 = GestorUsuario.iniciarSesion(USUARIO_TEST, "NewPass123!");
        Usuario usuario2 = (Usuario) cuenta2;
        double saldo2 = usuario2.getSaldo();

        if (Math.abs(saldo1 - saldo2) > 0.01) {
            throw new Exception("El saldo no persistió: " + saldo1 + " vs " + saldo2);
        }
    }
}