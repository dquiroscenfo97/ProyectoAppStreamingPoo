package cr.ac.ucenfotec.dl;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Clase que controla la conexión con la base de datos MySQL.
 * Proporciona métodos para ejecutar statements (INSERT/UPDATE/DELETE)
 * y queries (SELECT).
 */
public class DBAccess {
    private final Connection connection;
    private Statement statement = null;
    private PreparedStatement preparedStatement = null;

    /**
     * Constructor que carga el driver JDBC y establece la conexión.
     * @param direccion URL del servidor + base de datos
     * @param usuario Nombre de usuario de MySQL
     * @param contrasenia Contraseña de MySQL
     */
    public DBAccess(String direccion, String usuario, String contrasenia)
            throws ClassNotFoundException, SQLException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        connection = DriverManager.getConnection(direccion, usuario, contrasenia);
    }

    /**
     * Ejecuta un statement SQL simple (INSERT/UPDATE/DELETE).
     */
    public void ejecutarStatement(String pStatement) throws SQLException {
        statement = connection.createStatement();
        statement.executeUpdate(pStatement);
    }

    /**
     * Ejecuta un statement con parámetros double e int.
     */
    public void ejecutarStatement(String pStatement, double pValor1, int pValor2)
            throws SQLException {
        preparedStatement = connection.prepareStatement(pStatement);
        preparedStatement.setDouble(1, pValor1);
        preparedStatement.setInt(2, pValor2);
        preparedStatement.executeUpdate();
    }

    /**
     * Ejecuta un statement con un parámetro int.
     */
    public void ejecutarStatement(String pStatement, int pValor1)
            throws SQLException {
        preparedStatement = connection.prepareStatement(pStatement);
        preparedStatement.setInt(1, pValor1);
        preparedStatement.executeUpdate();
    }

    /**
     * NUEVO MÉTODO: Ejecuta un statement con cualquier cantidad de parámetros (varargs).
     * Soporta Double, Integer y String.
     * Este método es la mejor práctica profesional y reemplaza la necesidad de
     * crear múltiples sobrecargas.
     */
    public void ejecutarStatement(String pStatement, Object... pValores) throws SQLException {
        preparedStatement = connection.prepareStatement(pStatement);
        for (int i = 0; i < pValores.length; i++) {
            if (pValores[i] instanceof Double) {
                preparedStatement.setDouble(i + 1, (Double) pValores[i]);
            } else if (pValores[i] instanceof Integer) {
                preparedStatement.setInt(i + 1, (Integer) pValores[i]);
            } else if (pValores[i] instanceof String) {
                preparedStatement.setString(i + 1, (String) pValores[i]);
            }
        }
        preparedStatement.executeUpdate();
    }

    /**
     * Ejecuta un query SQL (SELECT) y retorna los resultados.
     */
    public ResultSet ejecutarQuery(String pQuery) throws SQLException {
        ResultSet resultado;
        statement = connection.createStatement();
        resultado = statement.executeQuery(pQuery);
        return resultado;
    }

    /**
     * Ejecuta un query con un parámetro int.
     */
    public ResultSet ejecutarQuery(String pQuery, int pValor) throws SQLException {
        ResultSet resultado;
        preparedStatement = connection.prepareStatement(pQuery);
        preparedStatement.setInt(1, pValor);
        resultado = preparedStatement.executeQuery();
        return resultado;
    }
}