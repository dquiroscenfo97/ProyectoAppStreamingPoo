package cr.ac.ucenfotec.dl.daos;

import cr.ac.ucenfotec.bl.entidades.Cancion;
import cr.ac.ucenfotec.dl.Connector;

import java.sql.ResultSet;
import java.util.ArrayList;

public class DaoColeccion {
    private static String statement;
    private static String query;

    public static String agregarCancionAColeccion(int usuarioId, int cancionId) throws Exception {
        statement = "INSERT INTO colecciones_usuario (usuarioID, cancionID) VALUES (" + usuarioId + ", " + cancionId + ");";
        Connector.getConnection().ejecutarStatement(statement);
        return "La canción se agregó a la colección del usuario en la base de datos correctamente.";
    }

    public static boolean esDueno(int usuarioId, int cancionId) throws Exception {
        query = "SELECT * FROM colecciones_usuario WHERE usuarioID = " + usuarioId + " AND cancionID = " + cancionId + ";";
        ResultSet resultado = Connector.getConnection().ejecutarQuery(query);
        return resultado.next();
    }

    public static ArrayList<Cancion> obtenerCancionesPorUsuario(int usuarioId) throws Exception {
        query = "SELECT c.* FROM canciones c INNER JOIN colecciones_usuario cu ON c.ID = cu.cancionID WHERE cu.usuarioID = " + usuarioId + ";";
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

    public static String eliminarDeColeccion(int usuarioId, int cancionId) throws Exception {
        statement = "DELETE FROM colecciones_usuario WHERE usuarioID = ? AND cancionID = ?;";
        Connector.getConnection().ejecutarStatement(statement, usuarioId, cancionId);
        return "La canción se eliminó de la colección del usuario en la base de datos correctamente.";
    }
}