package cr.ac.ucenfotec.bl.logic;

import cr.ac.ucenfotec.bl.entidades.Cancion;
import cr.ac.ucenfotec.bl.entidades.ListaReproduccion;
import cr.ac.ucenfotec.bl.entidades.Usuario;
import cr.ac.ucenfotec.dl.daos.DaoCancion;
import cr.ac.ucenfotec.dl.daos.DaoLista;
import cr.ac.ucenfotec.dl.daos.DaoUsuario;

public class GestorLista {

    public static String mostrarListas(Usuario usuario) {
        if (usuario.getListasReproduccion().isEmpty()) {
            return "Aún no tienes listas de reproducción creadas.";
        }
        StringBuilder sb = new StringBuilder();
        for (ListaReproduccion l : usuario.getListasReproduccion()) {
            sb.append(l.toString()).append("\n");
        }
        return sb.toString();
    }

    public static String crearLista(Usuario usuario, String nombre) throws Exception {
        ListaReproduccion nueva = usuario.crearLista(nombre);
        if (nueva != null) {
            int usuarioId = DaoUsuario.obtenerIdPorUsuario(usuario.getNombreUsuario());
            int listaId = DaoLista.insertarLista(nueva, usuarioId);
            if (listaId != -1) {
                return "✓ Lista creada y guardada en la base de datos (ID: " + listaId + ").";
            } else {
                return "✗ La lista se creó en memoria pero no se pudo obtener el ID de la base de datos.";
            }
        } else {
            return "✗ No se pudo crear la lista (nombre vacío o ya existe).";
        }
    }

    public static String agregarCancionALista(Usuario usuario, String nombreLista, String tituloCancion) throws Exception {
        Cancion c = usuario.buscarCancionEnColeccion(tituloCancion);
        if (c == null) {
            return "✗ La canción no se encuentra en su colección.";
        }

        ListaReproduccion lista = usuario.buscarLista(nombreLista);
        if (lista == null) {
            return "✗ No se encontró la lista con ese nombre.";
        }

        // 1. Agregar en memoria
        if (usuario.agregarCancionALista(nombreLista, c)) {
            // 2. Persistir en BD usando métodos del DAO (sin SQL crudo en el Gestor)
            int usuarioId = DaoUsuario.obtenerIdPorUsuario(usuario.getNombreUsuario());
            int listaId = DaoLista.obtenerIdPorNombreYUsuario(nombreLista, usuarioId);

            if (listaId != -1) {
                int cancionId = DaoCancion.obtenerIdPorTitulo(tituloCancion);
                DaoLista.agregarCancionALista(listaId, cancionId);
                return "✓ Canción agregada a la lista y guardada en la base de datos.";
            } else {
                return "⚠ Canción agregada en memoria pero no se pudo persistir en la base de datos.";
            }
        } else {
            return "✗ No se pudo agregar. Verifique el nombre de la lista.";
        }
    }

    public static ListaReproduccion buscarLista(Usuario usuario, String nombre) {
        return usuario.buscarLista(nombre);
    }
}