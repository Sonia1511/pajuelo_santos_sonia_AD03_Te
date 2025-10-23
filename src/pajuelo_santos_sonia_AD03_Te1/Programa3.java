package pajuelo_santos_sonia_AD03_Te1;

import java.sql.*;
import java.util.regex.*;

public class Programa3 {
    private static final String DB_URL = "jdbc:mysql://localhost/dbeventos";
    private static final String DB_USER = "birt";
    private static final String DB_PASS = "birt";

    public static void main(String[] args) {
        try (Connection conexion = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {

            String dni = getDNI();
            while (!validarDNI(dni)) {
                System.out.println("Formato de DNI incorrecto. Debe tener 8 números seguidos de una letra. Ej: 12345678A");
                dni = getDNI();
            }

            String nombreAsistente = obtenerAsistente(conexion, dni);

            if (nombreAsistente == null) {
                System.out.println("No se encontró un asistente con el DNI proporcionado.");
                System.out.print("Introduce el nombre del asistente: ");
                nombreAsistente = Consola.readString();
                insertarAsistente(conexion, dni, nombreAsistente);
            }

            System.out.println("Estás realizando la reserva para: " + nombreAsistente);

            mostrarEventos(conexion);

            int eventoSeleccionado = getEvento();

            if (eventoDisponible(conexion, eventoSeleccionado)) {
                registrarAsistenteEvento(conexion, dni, eventoSeleccionado);
                System.out.println(nombreAsistente + " ha sido registrado para el evento seleccionado.");
            } else {
                System.out.println("El evento seleccionado ya ha alcanzado su capacidad máxima. No se puede realizar la reserva.");
            }

        } catch (SQLException e) {
            System.err.println("Error de conexión o SQL: " + e.getMessage());
        }
    }

    
    public static String getDNI() {
        System.out.print("Introduce el DNI del asistente: ");
        return Consola.readString().trim().toUpperCase();
    }

    public static boolean validarDNI(String dni) {
        Pattern pattern = Pattern.compile("^[0-9]{8}[A-Z]$");
        Matcher matcher = pattern.matcher(dni);
        return matcher.matches();
    }

    public static String obtenerAsistente(Connection conexion, String dni) throws SQLException {
        String sql = "SELECT nombre FROM asistentes WHERE dni = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, dni);
            try (ResultSet rs = sentencia.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("nombre");
                }
            }
        }
        return null;
    }

    public static void insertarAsistente(Connection conexion, String dni, String nombre) throws SQLException {
        String sql = "INSERT INTO asistentes (dni, nombre) VALUES (?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, dni);
            ps.setString(2, nombre);
            ps.executeUpdate();
        }
    }

    public static void mostrarEventos(Connection conexion) throws SQLException {
        String sql = "SELECT e.id_evento, e.nombre_evento, " +
                     "(u.capacidad - COUNT(ae.dni)) AS espacios_disponibles " +
                     "FROM eventos e " +
                     "JOIN ubicaciones u ON e.id_ubicacion = u.id_ubicacion " +
                     "LEFT JOIN asistentes_eventos ae ON e.id_evento = ae.id_evento " +
                     "GROUP BY e.id_evento, e.nombre_evento, u.capacidad";
        try (PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("Lista de eventos:");
            while (rs.next()) {
                System.out.println(rs.getInt("id_evento") + ".- " + rs.getString("nombre_evento")
                        + " - Espacios disponibles: " + rs.getInt("espacios_disponibles"));
            }
        }
    }

    public static int getEvento() {
        System.out.print("Elige el número del evento al que quieres asistir: ");
        return Consola.readInt();
    }

    public static boolean eventoDisponible(Connection conexion, int idEvento) throws SQLException {
        String sql = "SELECT (u.capacidad - COUNT(ae.dni)) AS disponibles " +
                     "FROM eventos e " +
                     "JOIN ubicaciones u ON e.id_ubicacion = u.id_ubicacion " +
                     "LEFT JOIN asistentes_eventos ae ON e.id_evento = ae.id_evento " +
                     "WHERE e.id_evento = ? " +
                     "GROUP BY u.capacidad";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idEvento);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("disponibles") > 0;
                }
            }
        }
        return false;
    }

    public static void registrarAsistenteEvento(Connection conexion, String dni, int idEvento) throws SQLException {
        String sql = "INSERT INTO asistentes_eventos (dni, id_evento) VALUES (?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, dni);
            ps.setInt(2, idEvento);
            ps.executeUpdate();
        }
    }
}
