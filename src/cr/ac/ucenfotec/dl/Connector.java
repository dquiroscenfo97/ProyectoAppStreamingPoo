package cr.ac.ucenfotec.dl;

import cr.ac.ucenfotec.utils.Utils;

/**
 * Clase Singleton que gestiona la conexión única a la base de datos.
 * Establece el enlace entre las credenciales (leídas por Utils)
 * y la clase DBAccess que utiliza dichas credenciales.
 */
public class Connector {

    private static DBAccess connection = null;

    /**
     * Obtiene la conexión activa. Si no existe, la crea.
     * @return La instancia de DBAccess conectada.
     */
    public static DBAccess getConnection() throws Exception {
        String[] infoAccesoBD = Utils.getProperties();
        String direccion = infoAccesoBD[0] + "//" + infoAccesoBD[1] + "/" + infoAccesoBD[2];
        String usuario = infoAccesoBD[3];
        String contrasenia = infoAccesoBD[4];

        if (connection == null) {
            connection = new DBAccess(direccion, usuario, contrasenia);
        }
        return connection;
    }
}