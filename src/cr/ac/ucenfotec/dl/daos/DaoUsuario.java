package cr.ac.ucenfotec.dl.daos;

import cr.ac.ucenfotec.bl.entidades.Cancion;
import cr.ac.ucenfotec.bl.entidades.ListaReproduccion;
import cr.ac.ucenfotec.bl.entidades.Usuario;
import cr.ac.ucenfotec.dl.Connector;

import java.sql.ResultSet;
import java.util.ArrayList;

public class DaoUsuario {
    private static String statement;
    private static String query;
    private static ResultSet resultado;

    public static String insertarUsuario(Usuario usuario) throws Exception {
        statement = "INSERT INTO usuarios (correoElectronico, nombreUsuario, contrasenia, nombreCompleto, fechaNacimiento, nacionalidad, cedula, avatar, saldo) VALUES ('" +
                usuario.getCorreoElectronico() + "', '" + usuario.getNombreUsuario() + "', '" + usuario.getContrasenia() + "', '" +
                usuario.getNombreCompleto() + "', '" + usuario.getFechaNacimiento() + "', '" + usuario.getNacionalidad() + "', '" +
                usuario.getCedula() + "', '" + usuario.getAvatar() + "', " + usuario.getSaldo() + ");";
        Connector.getConnection().ejecutarStatement(statement);
        return "El usuario se registró en la base de datos correctamente.";
    }

    public static Usuario buscarPorUsuario(String nombreUsuario) throws Exception {
        query = "SELECT * FROM usuarios WHERE nombreUsuario = '" + nombreUsuario + "';";
        resultado = Connector.getConnection().ejecutarQuery(query);
        if (resultado.next()) {
            Usuario usuario = new Usuario(resultado.getString("correoElectronico"), resultado.getString("nombreUsuario"),
                    resultado.getString("contrasenia"), resultado.getString("nombreCompleto"),
                    resultado.getDate("fechaNacimiento").toLocalDate(), resultado.getString("nacionalidad"),
                    resultado.getString("cedula"), resultado.getString("avatar"), resultado.getDouble("saldo"));

            int usuarioId = resultado.getInt("ID");

            // Cargar colección (con verificación de seguridad)
            ArrayList<Cancion> coleccion = DaoColeccion.obtenerCancionesPorUsuario(usuarioId);
            if (coleccion != null) {
                for (Cancion c : coleccion) {
                    usuario.getColeccionCanciones().add(c);
                }
            }

            // Cargar listas de reproducción (con verificación de seguridad)
            ArrayList<ListaReproduccion> listas = DaoLista.obtenerPorUsuario(usuarioId);
            if (listas != null) {
                for (ListaReproduccion l : listas) {
                    usuario.getListasReproduccion().add(l);
                }
            }

            return usuario;
        }
        return null;
    }

    public static ArrayList<Usuario> obtenerTodos() throws Exception {
        query = "SELECT * FROM usuarios;";
        resultado = Connector.getConnection().ejecutarQuery(query);
        ArrayList<Usuario> lista = new ArrayList<>();
        if (!resultado.next()) return lista;
        do {
            lista.add(new Usuario(resultado.getString("correoElectronico"), resultado.getString("nombreUsuario"),
                    resultado.getString("contrasenia"), resultado.getString("nombreCompleto"),
                    resultado.getDate("fechaNacimiento").toLocalDate(), resultado.getString("nacionalidad"),
                    resultado.getString("cedula"), resultado.getString("avatar"), resultado.getDouble("saldo")));
        } while (resultado.next());
        return lista;
    }

    public static String modificarUsuario(int id, Usuario usuario) throws Exception {
        statement = "UPDATE usuarios SET correoElectronico = '" + usuario.getCorreoElectronico() +
                "', nombreUsuario = '" + usuario.getNombreUsuario() +
                "', nombreCompleto = '" + usuario.getNombreCompleto() +
                "', nacionalidad = '" + usuario.getNacionalidad() +
                "', cedula = '" + usuario.getCedula() +
                "', avatar = '" + usuario.getAvatar() +
                "' WHERE ID = " + id + ";";
        Connector.getConnection().ejecutarStatement(statement);
        return "El usuario se modificó en la base de datos correctamente.";
    }

    public static String eliminarUsuario(int id) throws Exception {
        statement = "DELETE FROM usuarios WHERE ID = ?;";
        Connector.getConnection().ejecutarStatement(statement, id);
        return "El usuario se eliminó de la base de datos correctamente (si existía).";
    }

    public static String actualizarSaldo(String nombreUsuario, double nuevoSaldo) throws Exception {
        int id = obtenerIdPorUsuario(nombreUsuario);
        statement = "UPDATE usuarios SET saldo = ? WHERE ID = ?;";
        Connector.getConnection().ejecutarStatement(statement, nuevoSaldo, id);
        return "El saldo del usuario se actualizó correctamente.";
    }

    public static String actualizarContrasenia(String nombreUsuario, String nuevaContrasenia) throws Exception {
        statement = "UPDATE usuarios SET contrasenia = '" + nuevaContrasenia + "' WHERE nombreUsuario = '" + nombreUsuario + "';";
        Connector.getConnection().ejecutarStatement(statement);
        return "La contraseña del usuario se actualizó correctamente.";
    }

    public static int obtenerIdPorUsuario(String nombreUsuario) throws Exception {
        query = "SELECT ID FROM usuarios WHERE nombreUsuario = '" + nombreUsuario + "';";
        resultado = Connector.getConnection().ejecutarQuery(query);
        if (resultado.next()) {
            return resultado.getInt("ID");
        }
        return -1;
    }

    public static ArrayList<Integer> listarIDs() throws Exception {
        query = "SELECT ID FROM usuarios;";
        resultado = Connector.getConnection().ejecutarQuery(query);
        ArrayList<Integer> lista = new ArrayList<>();
        if (!resultado.next()) return lista;
        do {
            lista.add(resultado.getInt("ID"));
        } while (resultado.next());
        return lista;
    }
}