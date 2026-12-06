package cr.ac.ucenfotec.dl.daos;

import cr.ac.ucenfotec.bl.entidades.Cancion;
import cr.ac.ucenfotec.bl.entidades.ListaReproduccion;
import cr.ac.ucenfotec.dl.Connector;

import java.sql.ResultSet;
import java.util.ArrayList;

public class DaoLista {
    private static String statement;
    private static String query;

    public static int insertarLista(ListaReproduccion lista, int usuarioID) throws Exception {
        statement = "INSERT INTO listas_reproduccion (nombre, fechaCreacion, calificacion, usuarioID) VALUES ('" +
                lista.getNombre() + "', '" + lista.getFechaCreacion() + "', " + lista.getCalificacion() + ", " + usuarioID + ");";
        Connector.getConnection().ejecutarStatement(statement);

        query = "SELECT ID FROM listas_reproduccion WHERE nombre = '" + lista.getNombre() + "' AND usuarioID = " + usuarioID + ";";
        ResultSet resultado = Connector.getConnection().ejecutarQuery(query);
        if (resultado.next()) {
            return resultado.getInt("ID");
        }
        return -1;
    }

    // NUEVO: Método auxiliar para que el Gestor obtenga el ID sin escribir SQL crudo
    public static int obtenerIdPorNombreYUsuario(String nombre, int usuarioID) throws Exception {
        query = "SELECT ID FROM listas_reproduccion WHERE nombre = '" + nombre + "' AND usuarioID = " + usuarioID + ";";
        ResultSet resultado = Connector.getConnection().ejecutarQuery(query);
        if (resultado.next()) {
            return resultado.getInt("ID");
        }
        return -1;
    }

    public static ArrayList<ListaReproduccion> obtenerPorUsuario(int usuarioID) throws Exception {
        query = "SELECT * FROM listas_reproduccion WHERE usuarioID = " + usuarioID + ";";
        ResultSet resultado = Connector.getConnection().ejecutarQuery(query);
        ArrayList<ListaReproduccion> lista = new ArrayList<>();
        if (!resultado.next()) return lista;
        do {
            ListaReproduccion nuevaLista = new ListaReproduccion(
                    resultado.getString("nombre"),
                    resultado.getDate("fechaCreacion").toLocalDate(),
                    resultado.getDouble("calificacion")
            );
            ArrayList<Cancion> canciones = obtenerCancionesPorLista(resultado.getInt("ID"));
            for (Cancion c : canciones) {
                nuevaLista.agregarCancion(c);
            }
            lista.add(nuevaLista);
        } while (resultado.next());
        return lista;
    }

    public static ArrayList<Cancion> obtenerCancionesPorLista(int listaId) throws Exception {
        query = "SELECT c.* FROM canciones c INNER JOIN canciones_listas cl ON c.ID = cl.cancionID WHERE cl.listaID = " + listaId + ";";
        ResultSet resultado = Connector.getConnection().ejecutarQuery(query);
        ArrayList<Cancion> lista = new ArrayList<>();
        if (!resultado.next()) return lista;
        do {
            lista.add(new Cancion(resultado.getString("titulo"), resultado.getString("genero"), resultado.getString("artista"),
                    resultado.getString("compositor"), resultado.getDate("fechaLanzamiento").toLocalDate(),
                    resultado.getString("album"), resultado.getString("caratula"), resultado.getDouble("calificacion"),
                    resultado.getDouble("precio"), resultado.getInt("vecesComprada"), resultado.getInt("cantidadCalificaciones"),
                    resultado.getString("rutaArchivoAudio")));
        } while (resultado.next());
        return lista;
    }

    public static String agregarCancionALista(int listaId, int cancionId) throws Exception {
        statement = "INSERT INTO canciones_listas (listaID, cancionID) VALUES (" + listaId + ", " + cancionId + ");";
        Connector.getConnection().ejecutarStatement(statement);
        return "La canción se agregó a la lista en la base de datos correctamente.";
    }

    public static String eliminarCancionDeLista(int listaId, int cancionId) throws Exception {
        statement = "DELETE FROM canciones_listas WHERE listaID = ? AND cancionID = ?;";
        Connector.getConnection().ejecutarStatement(statement, listaId, cancionId);
        return "La canción se eliminó de la lista en la base de datos correctamente.";
    }

    public static String modificarLista(int listaId, ListaReproduccion lista) throws Exception {
        statement = "UPDATE listas_reproduccion SET nombre = '" + lista.getNombre() +
                "', calificacion = " + lista.getCalificacion() +
                " WHERE ID = " + listaId + ";";
        Connector.getConnection().ejecutarStatement(statement);
        return "La lista se modificó en la base de datos correctamente.";
    }

    public static String eliminarLista(int listaId) throws Exception {
        statement = "DELETE FROM listas_reproduccion WHERE ID = ?;";
        Connector.getConnection().ejecutarStatement(statement, listaId);
        return "La lista se eliminó de la base de datos correctamente (si existía).";
    }

    public static ArrayList<Integer> listarIDs(int usuarioID) throws Exception {
        query = "SELECT ID FROM listas_reproduccion WHERE usuarioID = " + usuarioID + ";";
        ResultSet resultado = Connector.getConnection().ejecutarQuery(query);
        ArrayList<Integer> lista = new ArrayList<>();
        if (!resultado.next()) return lista;
        do {
            lista.add(resultado.getInt("ID"));
        } while (resultado.next());
        return lista;
    }
}