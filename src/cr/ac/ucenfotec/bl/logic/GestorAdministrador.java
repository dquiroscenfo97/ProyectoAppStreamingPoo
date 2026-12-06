package cr.ac.ucenfotec.bl.logic;

import cr.ac.ucenfotec.bl.entidades.Administrador;
import cr.ac.ucenfotec.bl.entidades.Cuenta;
import cr.ac.ucenfotec.bl.excepciones.RegistroDuplicadoException;
import cr.ac.ucenfotec.dl.daos.DaoAdministrador;

import java.util.ArrayList;

public class  GestorAdministrador {

    // Verifica si ya existe al menos un administrador registrado
    public static boolean hayAdministradores() {
        try {
            ArrayList<Administrador> lista = DaoAdministrador.obtenerTodos();
            return lista != null && !lista.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    // Registra un nuevo administrador (valida duplicado)
    public static String registrarAdministrador(String correo, String usuario, String pass) throws Exception {
        if (DaoAdministrador.buscarPorUsuario(usuario) != null) {
            throw new RegistroDuplicadoException("El nombre de usuario ya existe.");
        }
        Administrador nuevoAdmin = new Administrador(correo, usuario, pass);
        return DaoAdministrador.insertarAdministrador(nuevoAdmin);
    }

    // Inicia sesión de un administrador
    public static Cuenta iniciarSesion(String usuario, String pass) throws Exception {
        Administrador admin = DaoAdministrador.buscarPorUsuario(usuario);
        if (admin != null && admin.autenticar(pass)) {
            return admin;
        }
        return null;
    }

    // Modifica la contraseña del administrador (caso de uso específico)
    public static String modificarContrasenia(Cuenta cuenta, String actual, String nueva) throws Exception {
        if (cuenta.autenticar(actual)) {
            if (actual.equals(nueva)) throw new Exception("La nueva contraseña no puede ser igual a la actual.");
            String resultado = DaoAdministrador.actualizarContrasenia(cuenta.getNombreUsuario(), nueva);
            cuenta.modificarContrasenia(actual, nueva, nueva);
            return resultado;
        } else {
            throw new Exception("La contraseña actual es incorrecta.");
        }
    }

    // Modifica los datos completos de un administrador (CRUD - Update)
    public static String modificarAdministrador(int id, String correo, String usuario, String pass) throws Exception {
        Administrador adminModificado = new Administrador(correo, usuario, pass);
        return DaoAdministrador.modificarAdministrador(id, adminModificado);
    }

    // Elimina un administrador por su ID (CRUD - Delete)
    public static String eliminarAdministrador(int id) throws Exception {
        return DaoAdministrador.eliminarAdministrador(id);
    }

    // Lista los IDs de todos los administradores (para seleccionar cuál modificar/eliminar)
    public static ArrayList<Integer> listarIDs() throws Exception {
        return DaoAdministrador.listarIDs();
    }
}