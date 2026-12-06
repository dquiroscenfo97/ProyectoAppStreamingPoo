package cr.ac.ucenfotec.utils;

import java.io.FileInputStream;
import java.util.Properties;

/**
 * Clase utilitaria para leer el archivo de configuración db.properties.
 * Devuelve las credenciales de la base de datos en un array de strings.
 */
public class Utils {

    /**
     * Lee las propiedades de conexión a la base de datos.
     * return Un array de Strings con [driver, server, dataBase, user, password].
     */
    public static String[] getProperties() throws Exception {
        String[] propiedades = new String[5];
        Properties propiedadesAccesoBD = new Properties();
        String ruta = "src/cr/ac/ucenfotec/db.properties";

        try {
            propiedadesAccesoBD.load(new FileInputStream(ruta));
            propiedades[0] = propiedadesAccesoBD.getProperty("driver");
            propiedades[1] = propiedadesAccesoBD.getProperty("server");
            propiedades[2] = propiedadesAccesoBD.getProperty("dataBase");
            propiedades[3] = propiedadesAccesoBD.getProperty("user");
            propiedades[4] = propiedadesAccesoBD.getProperty("password");
            return propiedades;
        } catch (Exception e) {
            System.out.println("Se dio un error inesperado al cargar las credenciales de acceso a la base de datos.\n");
            throw e;
        }
    }
}