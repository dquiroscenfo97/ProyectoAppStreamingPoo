package cr.ac.ucenfotec.dl.daos;

import cr.ac.ucenfotec.bl.entidades.Cancion;
import cr.ac.ucenfotec.dl.Connector;

import java.sql.ResultSet;
import java.util.ArrayList;

public class DaoCancion {
    private static String statement;
    private static String query;
    private static ResultSet resultado;

    public static String insertarCancion(Cancion cancion) throws Exception {
        statement = "INSERT INTO canciones (titulo, genero, artista, compositor, fechaLanzamiento, album, caratula, calificacion, precio, vecesComprada, cantidadCalificaciones, rutaArchivoAudio) VALUES ('" +
                cancion.getTitulo() + "', '" + cancion.getGenero() + "', '" + cancion.getArtista() + "', '" + cancion.getCompositor() + "', '" +
                cancion.getFechaLanzamiento() + "', '" + cancion.getAlbum() + "', '" + cancion.getCaratula() + "', " + cancion.getCalificacion() + ", " +
                cancion.getPrecio() + ", " + cancion.getVecesComprada() + ", " + cancion.getCantidadCalificaciones() + ", '" + cancion.getRutaArchivoAudio() + "');";
        Connector.getConnection().ejecutarStatement(statement);
        return "La canción se registró en la base de datos correctamente.";
    }

    public static Cancion buscarPorTitulo(String titulo) throws Exception {
        query = "SELECT * FROM canciones WHERE LOWER(titulo) = LOWER('" + titulo + "');";
        resultado = Connector.getConnection().ejecutarQuery(query);
        if (resultado.next()) {
            return new Cancion(resultado.getString("titulo"), resultado.getString("genero"), resultado.getString("artista"),
                    resultado.getString("compositor"), resultado.getDate("fechaLanzamiento").toLocalDate(),
                    resultado.getString("album"), resultado.getString("caratula"), resultado.getDouble("calificacion"),
                    resultado.getDouble("precio"), resultado.getInt("vecesComprada"), resultado.getInt("cantidadCalificaciones"),
                    resultado.getString("rutaArchivoAudio"));
        }
        return null;
    }

    public static ArrayList<Cancion> obtenerTodas() throws Exception {
        query = "SELECT * FROM canciones;";
        resultado = Connector.getConnection().ejecutarQuery(query);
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

    public static ArrayList<Cancion> buscarPorGenero(String genero) throws Exception {
        query = "SELECT * FROM canciones WHERE LOWER(genero) = LOWER('" + genero + "');";
        resultado = Connector.getConnection().ejecutarQuery(query);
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

    public static ArrayList<Cancion> buscarPorArtista(String artista) throws Exception {
        query = "SELECT * FROM canciones WHERE LOWER(artista) = LOWER('" + artista + "');";
        resultado = Connector.getConnection().ejecutarQuery(query);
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

    public static String modificarCancion(int id, Cancion cancion) throws Exception {
        statement = "UPDATE canciones SET titulo = '" + cancion.getTitulo() +
                "', genero = '" + cancion.getGenero() +
                "', artista = '" + cancion.getArtista() +
                "', compositor = '" + cancion.getCompositor() +
                "', precio = " + cancion.getPrecio() +
                ", rutaArchivoAudio = '" + cancion.getRutaArchivoAudio() +
                "' WHERE ID = " + id + ";";
        Connector.getConnection().ejecutarStatement(statement);
        return "La canción se modificó en la base de datos correctamente.";
    }

    public static String eliminarCancion(int id) throws Exception {
        statement = "DELETE FROM canciones WHERE ID = ?;";
        Connector.getConnection().ejecutarStatement(statement, id);
        return "La canción se eliminó de la base de datos correctamente (si existía).";
    }

    public static int obtenerIdPorTitulo(String titulo) throws Exception {
        query = "SELECT ID FROM canciones WHERE titulo = '" + titulo + "';";
        resultado = Connector.getConnection().ejecutarQuery(query);
        if (resultado.next()) {
            return resultado.getInt("ID");
        }
        return -1;
    }

    public static String incrementarVecesComprada(String titulo) throws Exception {
        statement = "UPDATE canciones SET vecesComprada = vecesComprada + 1 WHERE titulo = '" + titulo + "';";
        Connector.getConnection().ejecutarStatement(statement);
        return "Las veces comprada de la canción se incrementaron correctamente.";
    }

    // CORREGIDO: Usa concatenación segura (valores numéricos) para evitar error de compilación
    // si DBAccess no tiene el método varargs de 3 parámetros.
    public static String actualizarCalificacion(String titulo, double nuevaCalificacion, int nuevasCalificaciones) throws Exception {
        int id = obtenerIdPorTitulo(titulo);
        statement = "UPDATE canciones SET calificacion = " + nuevaCalificacion +
                ", cantidadCalificaciones = " + nuevasCalificaciones +
                " WHERE ID = " + id + ";";
        Connector.getConnection().ejecutarStatement(statement);
        return "La calificación de la canción se actualizó correctamente.";
    }

    public static ArrayList<Integer> listarIDs() throws Exception {
        query = "SELECT ID FROM canciones;";
        resultado = Connector.getConnection().ejecutarQuery(query);
        ArrayList<Integer> lista = new ArrayList<>();
        if (!resultado.next()) return lista;
        do {
            lista.add(resultado.getInt("ID"));
        } while (resultado.next());
        return lista;
    }
}