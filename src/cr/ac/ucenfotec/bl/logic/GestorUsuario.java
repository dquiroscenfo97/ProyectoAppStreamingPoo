package cr.ac.ucenfotec.bl.logic;

import cr.ac.ucenfotec.bl.entidades.Cuenta;
import cr.ac.ucenfotec.bl.entidades.Usuario;
import cr.ac.ucenfotec.bl.excepciones.RegistroDuplicadoException;
import cr.ac.ucenfotec.dl.daos.DaoUsuario;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;

public class GestorUsuario {

    public static int calcularEdad(LocalDate fechaNacimiento) {
        if (fechaNacimiento == null) {
            return 0;
        }
        LocalDate fechaActual = LocalDate.now();
        Period periodo = Period.between(fechaNacimiento, fechaActual);
        return periodo.getYears();
    }

    public static String registrarUsuario(String correo, String usuario, String pass, String nombreCompleto,
                                          LocalDate fechaNac, String nacionalidad, String cedula, String avatar) throws Exception {
        if (DaoUsuario.buscarPorUsuario(usuario) != null) {
            throw new RegistroDuplicadoException("El nombre de usuario ya existe.");
        }

        int edad = calcularEdad(fechaNac);
        if (edad < 18) {
            throw new IllegalArgumentException("El usuario debe ser mayor de 18 años.");
        }

        Usuario nuevoUsuario = new Usuario(correo, usuario, pass, nombreCompleto, fechaNac, nacionalidad, cedula, avatar, 4.99);
        return DaoUsuario.insertarUsuario(nuevoUsuario);
    }

    public static Cuenta iniciarSesion(String usuario, String pass) throws Exception {
        // DaoUsuario.buscarPorUsuario YA carga la colección y las listas de reproducción.
        // No es necesario volver a cargarlas aquí, evitando consultas duplicadas a la BD.
        Usuario user = DaoUsuario.buscarPorUsuario(usuario);
        if (user != null && user.autenticar(pass)) {
            return user;
        }
        return null;
    }

    public static String recargarSaldo(Usuario usuario, double monto) throws Exception {
        if (monto <= 0) throw new Exception("El monto debe ser mayor a 0.");
        usuario.recargarSaldo(monto);
        return DaoUsuario.actualizarSaldo(usuario.getNombreUsuario(), usuario.getSaldo());
    }

    public static String modificarContrasenia(Cuenta cuenta, String actual, String nueva) throws Exception {
        if (cuenta.autenticar(actual)) {
            if (actual.equals(nueva)) throw new Exception("La nueva contraseña no puede ser igual a la actual.");
            String resultado = DaoUsuario.actualizarContrasenia(cuenta.getNombreUsuario(), nueva);
            cuenta.modificarContrasenia(actual, nueva, nueva);
            return resultado;
        } else {
            throw new Exception("La contraseña actual es incorrecta.");
        }
    }

    // --- Métodos CRUD adicionales para sincronizar con DaoUsuario ---

    public static String modificarUsuario(int id, Usuario usuario) throws Exception {
        return DaoUsuario.modificarUsuario(id, usuario);
    }

    public static String eliminarUsuario(int id) throws Exception {
        return DaoUsuario.eliminarUsuario(id);
    }

    public static ArrayList<Integer> listarIDs() throws Exception {
        return DaoUsuario.listarIDs();
    }
}