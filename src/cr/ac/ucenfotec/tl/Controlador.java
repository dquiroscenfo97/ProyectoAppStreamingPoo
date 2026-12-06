package cr.ac.ucenfotec.tl;

import cr.ac.ucenfotec.bl.entidades.Cancion;
import cr.ac.ucenfotec.bl.entidades.Cuenta;
import cr.ac.ucenfotec.bl.entidades.ListaReproduccion;
import cr.ac.ucenfotec.bl.entidades.Usuario;
import cr.ac.ucenfotec.bl.logic.GestorAdministrador;
import cr.ac.ucenfotec.bl.logic.GestorCancion;
import cr.ac.ucenfotec.bl.logic.GestorLista;
import cr.ac.ucenfotec.bl.logic.GestorUsuario;
import cr.ac.ucenfotec.ui.VistaCLI;

import java.time.LocalDate;

public class Controlador {

    // --- VERIFICACIONES ---
    public static boolean hayAdministradores() {
        return GestorAdministrador.hayAdministradores();
    }

    // --- MENÚ PRINCIPAL ---
    public static void procesarMenuPrincipal(int opcion) throws Exception {
        switch (opcion) {
            case 1:
                VistaCLI.flujoRegistroUsuario();
                break;
            case 2:
                VistaCLI.flujoLogin();
                break;
            case 3:
                break;
        }
    }

    // --- REGISTRO ADMINISTRADOR ---
    public static void registrarAdministrador(String correo, String usuario, String pass) {
        try {
            String mensaje = GestorAdministrador.registrarAdministrador(correo, usuario, pass);
            VistaCLI.mostrarMensaje("✓ " + mensaje);
        } catch (Exception e) {
            VistaCLI.mostrarMensaje("✗ Error: " + e.getMessage());
        }
    }

    // --- REGISTRO USUARIO ---
    public static void registrarUsuario(String correo, String usuario, String pass,
                                        String nombreCompleto, LocalDate fechaNac,
                                        String nacionalidad, String cedula, String avatar) {
        try {
            GestorUsuario.registrarUsuario(correo, usuario, pass, nombreCompleto, fechaNac, nacionalidad, cedula, avatar);
            VistaCLI.mostrarMensaje("✓ Usuario registrado exitosamente. Bono de $4.99 aplicado.");
        } catch (Exception e) {
            VistaCLI.mostrarMensaje("✗ Error: " + e.getMessage());
        }
    }

    // --- INICIO DE SESIÓN ---
    public static Cuenta iniciarSesion(String usuario, String pass) {
        try {
            Cuenta cuenta = GestorUsuario.iniciarSesion(usuario, pass);
            if (cuenta == null) {
                cuenta = GestorAdministrador.iniciarSesion(usuario, pass);
            }
            return cuenta;
        } catch (Exception e) {
            return null;
        }
    }

    // --- MENÚ ADMINISTRADOR ---
    public static void procesarMenuAdministrador(int opcion, Cuenta cuenta) throws Exception {
        switch (opcion) {
            case 1: subirCancion(); break;
            case 2: verCatalogo(); break;
            case 3: buscarCancion(); break;
            case 4: reproducirCancion(cuenta); break;
            case 5: gestionarCola(cuenta); break;
            case 6: modificarContrasenia(cuenta); break;
            case 0: VistaCLI.mostrarMensaje("Sesión cerrada."); break;
        }
    }

    // --- SUBIR CANCIÓN ---
    private static void subirCancion() {
        try {
            String titulo = VistaCLI.leerTextoConMensaje("Título: ");
            String genero = VistaCLI.leerTextoConMensaje("Género: ");
            String artista = VistaCLI.leerTextoConMensaje("Artista: ");
            String compositor = VistaCLI.leerTextoConMensaje("Compositor: ");
            LocalDate fecha = VistaCLI.leerFecha("Fecha de lanzamiento (AAAA-MM-DD): ");
            String album = VistaCLI.leerTextoConMensaje("Álbum: ");
            String caratula = VistaCLI.leerTextoConMensaje("Ruta de carátula (vacío para predeterminada): ");
            double precio = VistaCLI.leerDouble("Precio: ");
            String rutaAudio = VistaCLI.leerTextoConMensaje("Ruta del archivo de audio: ");

            String mensaje = GestorCancion.subirCancion(titulo, genero, artista, compositor, fecha, album, caratula, precio, rutaAudio);
            VistaCLI.mostrarMensaje("✓ " + mensaje);
        } catch (Exception e) {
            VistaCLI.mostrarMensaje("✗ Error: " + e.getMessage());
        }
    }

    // --- VER CATÁLOGO ---
    private static void verCatalogo() {
        try {
            VistaCLI.mostrarMensaje("\n--- CATÁLOGO DE CANCIONES ---");
            VistaCLI.mostrarMensaje(GestorCancion.obtenerCatalogo());
        } catch (Exception e) {
            VistaCLI.mostrarMensaje("✗ Error: " + e.getMessage());
        }
    }

    // --- BUSCAR CANCIÓN ---
    private static void buscarCancion() {
        try {
            VistaCLI.mostrarMensaje("\n--- BUSCAR CANCIÓN ---");
            VistaCLI.mostrarMensaje("1. Por nombre");
            VistaCLI.mostrarMensaje("2. Por género");
            VistaCLI.mostrarMensaje("3. Por artista");
            int tipo = VistaCLI.leerEntero("Seleccione una opción: ");
            String termino = VistaCLI.leerTextoConMensaje("Ingrese el término de búsqueda: ");
            VistaCLI.mostrarMensaje(GestorCancion.buscarCancion(tipo, termino));
        } catch (Exception e) {
            VistaCLI.mostrarMensaje("✗ Error: " + e.getMessage());
        }
    }

    // --- REPRODUCIR CANCIÓN ---
    private static void reproducirCancion(Cuenta cuenta) {
        try {
            String titulo = VistaCLI.leerTextoConMensaje("\nIngrese el título de la canción a reproducir: ");
            // Usamos el Gestor en lugar de llamar al DAO directamente
            Cancion c = GestorCancion.obtenerCancionPorTitulo(titulo);

            if (c != null) {
                VistaCLI.mostrarMensaje("Reproduciendo: " + c.getTitulo() + "...");
                GestorCancion.reproducirCancion(c, cuenta);
            } else {
                VistaCLI.mostrarMensaje("✗ Canción no encontrada en el catálogo.");
            }
        } catch (Exception e) {
            VistaCLI.mostrarMensaje("✗ Error: " + e.getMessage());
        }
    }

    // --- GESTIONAR COLA ---
    private static void gestionarCola(Cuenta cuenta) {
        try {
            VistaCLI.mostrarMensaje("\n--- COLA DE REPRODUCCIÓN ---");
            VistaCLI.mostrarMensaje("1. Agregar canción a la cola");
            VistaCLI.mostrarMensaje("2. Agregar lista completa a la cola");
            VistaCLI.mostrarMensaje("3. Reproducir siguiente en la cola");
            int subOp = VistaCLI.leerEntero("Seleccione una opción: ");

            if (subOp == 1) {
                String titulo = VistaCLI.leerTextoConMensaje("Título de la canción: ");
                Cancion c = GestorCancion.obtenerCancionPorTitulo(titulo);
                if (c != null) {
                    if (GestorCancion.agregarCancionACola(c)) {
                        VistaCLI.mostrarMensaje("✓ Canción agregada a la cola.");
                    } else {
                        VistaCLI.mostrarMensaje("✗ No se pudo agregar la canción.");
                    }
                } else {
                    VistaCLI.mostrarMensaje("✗ Canción no encontrada.");
                }
            } else if (subOp == 2) {
                if (cuenta instanceof Usuario) {
                    Usuario u = (Usuario) cuenta;
                    String nombreLista = VistaCLI.leerTextoConMensaje("Nombre de la lista a agregar: ");
                    ListaReproduccion lista = u.buscarLista(nombreLista);
                    if (lista != null) {
                        if (GestorCancion.agregarListaACola(lista)) {
                            VistaCLI.mostrarMensaje("✓ Lista agregada a la cola de reproducción.");
                        } else {
                            VistaCLI.mostrarMensaje("✗ La lista está vacía o no se pudo agregar.");
                        }
                    } else {
                        VistaCLI.mostrarMensaje("✗ Lista no encontrada.");
                    }
                } else {
                    VistaCLI.mostrarMensaje("✗ Solo los usuarios pueden agregar sus listas personales a la cola.");
                }
            } else if (subOp == 3) {
                VistaCLI.mostrarMensaje("Reproduciendo siguiente elemento de la cola...");
                GestorCancion.reproducirSiguienteEnCola(cuenta);
            } else {
                VistaCLI.mostrarMensaje("Opción inválida.");
            }
        } catch (Exception e) {
            VistaCLI.mostrarMensaje("✗ Error: " + e.getMessage());
        }
    }

    // --- MODIFICAR CONTRASEÑA ---
    private static void modificarContrasenia(Cuenta cuenta) {
        try {
            String actual = VistaCLI.leerTextoConMensaje("Ingrese su contraseña actual: ");
            String nueva = VistaCLI.leerContrasenia();
            String mensaje;
            if (cuenta.getRol().equals("Administrador")) {
                mensaje = GestorAdministrador.modificarContrasenia(cuenta, actual, nueva);
            } else {
                mensaje = GestorUsuario.modificarContrasenia(cuenta, actual, nueva);
            }
            VistaCLI.mostrarMensaje("✓ " + mensaje);
        } catch (Exception e) {
            VistaCLI.mostrarMensaje("✗ Error: " + e.getMessage());
        }
    }

    // --- MENÚ USUARIO ---
    public static void procesarMenuUsuario(int opcion, Usuario usuario) throws Exception {
        switch (opcion) {
            case 1: VistaCLI.mostrarMensaje(usuario.toString()); break;
            case 2: recargarSaldo(usuario); break;
            case 3: buscarCancion(); break;  // ← NUEVA OPCIÓN (reutiliza el método del admin)
            case 4: explorarYComprar(usuario); break;
            case 5: calificarColeccion(usuario); break;
            case 6: gestionarListas(usuario); break;
            case 7: verTop3(); break;
            case 8: gestionarCola(usuario); break;
            case 9: modificarContrasenia(usuario); break;
            case 0: VistaCLI.mostrarMensaje("Sesión cerrada."); break;
        }
    }

    // --- RECARGAR SALDO ---
    private static void recargarSaldo(Usuario usuario) {
        try {
            double monto = VistaCLI.leerDouble("Monto a recargar: ");
            String mensaje = GestorUsuario.recargarSaldo(usuario, monto);
            VistaCLI.mostrarMensaje("✓ " + mensaje + " Nuevo saldo: $" + usuario.getSaldo());
        } catch (Exception e) {
            VistaCLI.mostrarMensaje("✗ Error: " + e.getMessage());
        }
    }

    // --- EXPLORAR Y COMPRAR ---
    private static void explorarYComprar(Usuario usuario) {
        try {
            verCatalogo();
            String titulo = VistaCLI.leerTextoConMensaje("\nIngrese el título de la canción que desea comprar: ");
            String mensaje = GestorCancion.comprarCancion(usuario, titulo);
            VistaCLI.mostrarMensaje("✓ " + mensaje);
        } catch (Exception e) {
            VistaCLI.mostrarMensaje("✗ " + e.getMessage());
        }
    }

    // --- CALIFICAR COLECCIÓN ---
    private static void calificarColeccion(Usuario usuario) {
        try {
            VistaCLI.mostrarMensaje("--- COLECCIÓN DE " + usuario.getNombreUsuario().toUpperCase() + " ---");
            VistaCLI.mostrarMensaje(GestorCancion.obtenerColeccion(usuario));
            String titulo = VistaCLI.leerTextoConMensaje("\nIngrese el título de la canción a calificar: ");
            double nota = VistaCLI.leerDouble("Ingrese su calificación (0.0 a 5.0): ");
            String mensaje = GestorCancion.calificarCancion(usuario, titulo, nota);
            VistaCLI.mostrarMensaje("✓ " + mensaje);
        } catch (Exception e) {
            VistaCLI.mostrarMensaje("✗ " + e.getMessage());
        }
    }

    // --- GESTIONAR LISTAS ---
    private static void gestionarListas(Usuario usuario) {
        try {
            VistaCLI.mostrarMensaje("\n--- GESTIÓN DE LISTAS ---");
            VistaCLI.mostrarMensaje("1. Crear nueva lista");
            VistaCLI.mostrarMensaje("2. Agregar canción a una lista");
            VistaCLI.mostrarMensaje("3. Ver mis listas");
            VistaCLI.mostrarMensaje("4. Buscar lista por nombre");
            int subOp = VistaCLI.leerEntero("Seleccione una opción: ");

            if (subOp == 1) {
                String nombre = VistaCLI.leerTextoConMensaje("Nombre de la nueva lista: ");
                String mensaje = GestorLista.crearLista(usuario, nombre);
                VistaCLI.mostrarMensaje(mensaje);
            } else if (subOp == 2) {
                String nombreLista = VistaCLI.leerTextoConMensaje("Nombre de la lista de destino: ");
                String titulo = VistaCLI.leerTextoConMensaje("Título de la canción a agregar: ");
                String mensaje = GestorLista.agregarCancionALista(usuario, nombreLista, titulo);
                VistaCLI.mostrarMensaje(mensaje);
            } else if (subOp == 3) {
                VistaCLI.mostrarMensaje("\n--- SUS LISTAS DE REPRODUCCIÓN ---");
                VistaCLI.mostrarMensaje(GestorLista.mostrarListas(usuario));
            } else if (subOp == 4) {
                String nombre = VistaCLI.leerTextoConMensaje("Nombre de la lista a buscar: ");
                ListaReproduccion lista = GestorLista.buscarLista(usuario, nombre);
                if (lista != null) {
                    VistaCLI.mostrarMensaje("✓ " + lista.toString());
                } else {
                    VistaCLI.mostrarMensaje("✗ Lista no encontrada.");
                }
            } else {
                VistaCLI.mostrarMensaje("Opción inválida.");
            }
        } catch (Exception e) {
            VistaCLI.mostrarMensaje("✗ Error: " + e.getMessage());
        }
    }

    // --- VER TOP 3 ---
    private static void verTop3() {
        try {
            VistaCLI.mostrarMensaje(GestorCancion.obtenerTop3());
        } catch (Exception e) {
            VistaCLI.mostrarMensaje("✗ Error: " + e.getMessage());
        }
    }

    public static void mostrarListasUsuario(Usuario usuario) {
        try {
            VistaCLI.mostrarMensaje(GestorLista.mostrarListas(usuario));
        } catch (Exception e) {
            VistaCLI.mostrarMensaje("✗ Error al mostrar las listas: " + e.getMessage());
        }
    }
}