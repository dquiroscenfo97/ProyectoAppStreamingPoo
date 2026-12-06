package cr.ac.ucenfotec.dl.daos;

import cr.ac.ucenfotec.bl.entidades.Administrador;
import cr.ac.ucenfotec.dl.Connector;

import java.sql.ResultSet;
import java.util.ArrayList;

public class DaoAdministrador {
    private static String statement;
    private static String query;
    private static ResultSet resultado;

    // CREATE
    public static String insertarAdministrador(Administrador admin) throws Exception {
        statement = "INSERT INTO administradores (correoElectronico, nombreUsuario, contrasenia) VALUES ('" +
                admin.getCorreoElectronico() + "', '" + admin.getNombreUsuario() + "', '" + admin.getContrasenia() + "');";
        Connector.getConnection().ejecutarStatement(statement);
        return "El administrador se registró en la base de datos correctamente.";
    }

    // READ (búsqueda única)
    public static Administrador buscarPorUsuario(String nombreUsuario) throws Exception {
        query = "SELECT * FROM administradores WHERE nombreUsuario = '" + nombreUsuario + "';";
        resultado = Connector.getConnection().ejecutarQuery(query);
        if (resultado.next()) {
            return new Administrador(resultado.getString("correoElectronico"),
                    resultado.getString("nombreUsuario"), resultado.getString("contrasenia"));
        }
        return null;
    }

    // READ (lista completa)
    public static ArrayList<Administrador> obtenerTodos() throws Exception {
        query = "SELECT * FROM administradores;";
        resultado = Connector.getConnection().ejecutarQuery(query);
        ArrayList<Administrador> lista = new ArrayList<>();
        if (!resultado.next()) return lista;
        do {
            lista.add(new Administrador(resultado.getString("correoElectronico"),
                    resultado.getString("nombreUsuario"), resultado.getString("contrasenia")));
        } while (resultado.next());
        return lista;
    }

    // UPDATE (modificar datos completos)
    public static String modificarAdministrador(int id, Administrador admin) throws Exception {
        statement = "UPDATE administradores SET correoElectronico = '" + admin.getCorreoElectronico() +
                "', nombreUsuario = '" + admin.getNombreUsuario() +
                "', contrasenia = '" + admin.getContrasenia() + "' WHERE ID = " + id + ";";
        Connector.getConnection().ejecutarStatement(statement);
        return "El administrador se modificó en la base de datos correctamente.";
    }

    // UPDATE (solo contraseña - caso de uso específico)
    public static String actualizarContrasenia(String nombreUsuario, String nuevaContrasenia) throws Exception {
        statement = "UPDATE administradores SET contrasenia = '" + nuevaContrasenia + "' WHERE nombreUsuario = '" + nombreUsuario + "';";
        Connector.getConnection().ejecutarStatement(statement);
        return "La contraseña del administrador se actualizó correctamente.";
    }

    // DELETE
    public static String eliminarAdministrador(int id) throws Exception {
        statement = "DELETE FROM administradores WHERE ID = ?;";
        Connector.getConnection().ejecutarStatement(statement, id);
        return "El administrador se eliminó de la base de datos correctamente (si existía).";
    }

    // LISTAR IDs (para que el usuario seleccione cuál modificar/eliminar)
    public static ArrayList<Integer> listarIDs() throws Exception {
        query = "SELECT ID FROM administradores;";
        resultado = Connector.getConnection().ejecutarQuery(query);
        ArrayList<Integer> lista = new ArrayList<>();
        if (!resultado.next()) return lista;
        do {
            lista.add(resultado.getInt("ID"));
        } while (resultado.next());
        return lista;
    }
}