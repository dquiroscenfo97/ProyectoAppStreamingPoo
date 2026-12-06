package cr.ac.ucenfotec.bl.logic;

import cr.ac.ucenfotec.bl.entidades.Cancion;
import cr.ac.ucenfotec.bl.entidades.ColaReproduccion;
import cr.ac.ucenfotec.bl.entidades.Cuenta;
import cr.ac.ucenfotec.bl.entidades.ListaReproduccion;
import cr.ac.ucenfotec.bl.entidades.Usuario;
import cr.ac.ucenfotec.bl.excepciones.SaldoInsuficienteException;
import cr.ac.ucenfotec.dl.daos.DaoCancion;
import cr.ac.ucenfotec.dl.daos.DaoColeccion;
import cr.ac.ucenfotec.dl.daos.DaoLista;
import cr.ac.ucenfotec.dl.daos.DaoUsuario;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class GestorCancion {

    private static final ColaReproduccion cola = new ColaReproduccion();

    public static String subirCancion(String titulo, String genero, String artista, String compositor,
                                      LocalDate fecha, String album, String caratula, double precio, String rutaAudio) throws Exception {
        Cancion nueva = new Cancion(titulo, genero, artista, compositor, fecha, album, caratula, 0.0, precio, 0, rutaAudio);
        return DaoCancion.insertarCancion(nueva);
    }

    public static String obtenerCatalogo() throws Exception {
        ArrayList<Cancion> catalogo = DaoCancion.obtenerTodas();
        if (catalogo.isEmpty()) return "El catálogo está vacío.";
        StringBuilder sb = new StringBuilder();
        for (Cancion c : catalogo) sb.append(c.toString()).append("\n");
        return sb.toString();
    }

    public static String buscarCancion(int tipo, String termino) throws Exception {
        ArrayList<Cancion> resultados = new ArrayList<>();
        if (tipo == 1) {
            Cancion c = DaoCancion.buscarPorTitulo(termino);
            if (c != null) resultados.add(c);
        } else if (tipo == 2) {
            resultados = DaoCancion.buscarPorGenero(termino);
        } else if (tipo == 3) {
            resultados = DaoCancion.buscarPorArtista(termino);
        }

        if (resultados.isEmpty()) return "No se encontraron resultados.";
        StringBuilder sb = new StringBuilder();
        for (Cancion c : resultados) sb.append(c.toString()).append("\n");
        return sb.toString();
    }

    // MÉTODO AUXILIAR AGREGADO: Para que el Controlador obtenga el objeto sin violar MVC
    public static Cancion obtenerCancionPorTitulo(String titulo) throws Exception {
        return DaoCancion.buscarPorTitulo(titulo);
    }

    public static void reproducirCancion(Cancion c, Cuenta cuenta) {
        if (c == null || cuenta == null) return;

        if (cuenta.getRol().equals("Administrador")) {
            reproducirAudioLocal(c.getRutaArchivoAudio(), 0);
        } else {
            Usuario u = (Usuario) cuenta;
            if (u.esDuenoDe(c)) {
                reproducirAudioLocal(c.getRutaArchivoAudio(), 0);
            } else {
                reproducirAudioLocal(c.getRutaArchivoAudio(), 30);
            }
        }
    }

    public static String comprarCancion(Usuario usuario, String titulo) throws Exception {
        Cancion c = DaoCancion.buscarPorTitulo(titulo);
        if (c == null) throw new Exception("Canción no encontrada.");
        if (usuario.esDuenoDe(c)) throw new Exception("Ya eres dueño de esta canción.");
        if (usuario.getSaldo() < c.getPrecio()) throw new SaldoInsuficienteException("No tienes saldo suficiente.");

        // Lógica en memoria
        usuario.agregarCancion(c);

        // Sincronizar con BD
        int usuarioId = DaoUsuario.obtenerIdPorUsuario(usuario.getNombreUsuario());
        int cancionId = DaoCancion.obtenerIdPorTitulo(titulo);

        DaoColeccion.agregarCancionAColeccion(usuarioId, cancionId);
        DaoCancion.incrementarVecesComprada(titulo);
        DaoUsuario.actualizarSaldo(usuario.getNombreUsuario(), usuario.getSaldo());

        return "Compra exitosa. Canción agregada a su colección.";
    }

    public static String obtenerColeccion(Usuario usuario) {
        if (usuario.getColeccionCanciones().isEmpty()) return "No has comprado ninguna canción aún.";
        StringBuilder sb = new StringBuilder();
        for (Cancion c : usuario.getColeccionCanciones()) sb.append(c.toString()).append("\n");
        return sb.toString();
    }

    public static String calificarCancion(Usuario usuario, String titulo, double nota) throws Exception {
        Cancion c = usuario.buscarCancionEnColeccion(titulo);
        if (c == null) throw new Exception("La canción no está en tu colección.");
        if (!c.esCalificacionValida(nota)) throw new Exception("Calificación inválida (0.0 - 5.0).");

        c.agregarCalificacion(nota);
        return DaoCancion.actualizarCalificacion(titulo, c.getCalificacion(), c.getCantidadCalificaciones());
    }

    // --- LÓGICA DE COLA ---
    public static boolean agregarCancionACola(Cancion cancion) {
        return cola.agregarCancion(cancion);
    }

    public static boolean agregarListaACola(ListaReproduccion lista) {
        if (lista == null || lista.getCanciones().isEmpty()) return false;
        for (Cancion c : lista.getCanciones()) {
            cola.agregarCancion(c);
        }
        return true;
    }

    public static void reproducirSiguienteEnCola(Cuenta cuenta) {
        if (cola.estaVacia()) {
            System.out.println("La cola está vacía.");
            return;
        }
        Cancion siguiente = cola.eliminarSiguiente();
        System.out.println("Reproduciendo: " + siguiente.getTitulo());
        reproducirCancion(siguiente, cuenta);
    }

    // --- LÓGICA TOP 3 ---
    public static String obtenerTop3() throws Exception {
        ArrayList<Cancion> catalogo = DaoCancion.obtenerTodas();
        StringBuilder sb = new StringBuilder();

        // Top 3 Mejor Calificadas
        sb.append("\n=== TOP 3 MEJOR CALIFICADAS ===\n");
        ArrayList<Cancion> copiaCalif = new ArrayList<>(catalogo);
        ordenarPorCalificacion(copiaCalif);
        imprimirTop3(sb, copiaCalif);

        // Top 3 Más Compradas
        sb.append("\n=== TOP 3 MÁS COMPRADAS ===\n");
        ArrayList<Cancion> copiaCompradas = new ArrayList<>(catalogo);
        ordenarPorVecesCompradas(copiaCompradas);
        imprimirTop3(sb, copiaCompradas);

        // Top 3 Más Incluidas en Listas
        sb.append("\n=== TOP 3 MÁS INCLUIDAS EN LISTAS ===\n");
        ArrayList<Cancion> topIncluidas = obtenerTop3MasIncluidasEnListas();
        imprimirTop3(sb, topIncluidas);

        return sb.toString();
    }

    private static ArrayList<Cancion> obtenerTop3MasIncluidasEnListas() throws Exception {
        HashMap<Cancion, Integer> contador = new HashMap<>();
        ArrayList<Usuario> todosUsuarios = DaoUsuario.obtenerTodos();

        for (Usuario usuario : todosUsuarios) {
            int usuarioId = DaoUsuario.obtenerIdPorUsuario(usuario.getNombreUsuario());
            ArrayList<ListaReproduccion> listas = DaoLista.obtenerPorUsuario(usuarioId);

            for (ListaReproduccion lista : listas) {
                for (Cancion cancion : lista.getCanciones()) {
                    if (contador.containsKey(cancion)) {
                        contador.put(cancion, contador.get(cancion) + 1);
                    } else {
                        contador.put(cancion, 1);
                    }
                }
            }
        }

        List<Cancion> cancionesContadas = new ArrayList<>(contador.keySet());
        for (int i = 0; i < cancionesContadas.size() - 1; i++) {
            for (int j = 0; j < cancionesContadas.size() - 1 - i; j++) {
                Cancion cancionActual = cancionesContadas.get(j);
                Cancion cancionSiguiente = cancionesContadas.get(j + 1);
                int conteoActual = contador.get(cancionActual);
                int conteoSiguiente = contador.get(cancionSiguiente);
                if (conteoActual < conteoSiguiente) {
                    Collections.swap(cancionesContadas, j, j + 1);
                }
            }
        }

        ArrayList<Cancion> top3 = new ArrayList<>();
        for (int i = 0; i < 3 && i < cancionesContadas.size(); i++) {
            top3.add(cancionesContadas.get(i));
        }
        return top3;
    }

    private static void ordenarPorCalificacion(List<Cancion> lista) {
        lista.sort((c1, c2) -> Double.compare(c2.getCalificacion(), c1.getCalificacion()));
    }

    private static void ordenarPorVecesCompradas(List<Cancion> lista) {
        lista.sort((c1, c2) -> Integer.compare(c2.getVecesComprada(), c1.getVecesComprada()));
    }

    private static void imprimirTop3(StringBuilder sb, List<Cancion> lista) {
        if (lista.isEmpty()) {
            sb.append("No hay canciones disponibles.\n");
            return;
        }
        for (int i = 0; i < 3 && i < lista.size(); i++) {
            sb.append(lista.get(i).toString()).append("\n");
        }
    }

    // --- MÉTODO DE AUDIO ---
    private static void reproducirAudioLocal(String rutaArchivo, int limiteSegundos) {
        try {
            File archivo = new File(rutaArchivo);
            if (!archivo.exists()) {
                System.out.println("Error: El archivo de audio no existe en la ruta especificada.");
                return;
            }
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(archivo);
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);

            if (limiteSegundos > 0) {
                long maxInicio = Math.max(0, clip.getMicrosecondLength() - 30_000_000L);
                long inicioAleatorio = (long) (Math.random() * maxInicio);
                clip.setMicrosecondPosition(inicioAleatorio);
                clip.start();
                Thread.sleep((long) limiteSegundos * 1000L);
                if (clip.isRunning()) {
                    clip.stop();
                }
            } else {
                clip.setFramePosition(0);
                clip.start();
                Thread.sleep(100);
                while (clip.isRunning()) {
                    Thread.sleep(1000);
                }
            }
            clip.close();
        } catch (UnsupportedAudioFileException e) {
            System.out.println("Error: El formato de audio no es soportado. Use archivos .WAV");
        } catch (LineUnavailableException e) {
            System.out.println("Error: El sistema de audio no está disponible.");
        } catch (IOException e) {
            System.out.println("Error de lectura al acceder al archivo de audio.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.out.println("Error inesperado al reproducir: " + e.getMessage());
        }
    }
}