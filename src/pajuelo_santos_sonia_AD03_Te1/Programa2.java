package pajuelo_santos_sonia_AD03_Te1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Programa2 {

    private static final String CONNECTION_URL = "jdbc:mysql://localhost/dbeventos";
    private static final String USERNAME = "birt";
    private static final String PASSWORD = "birt";

    public static void main(String[] args) {
        try (Connection c = getConnection();
             Statement s = c.createStatement();
             Scanner sc = new Scanner(System.in)) {

            String dni = pedirDni(sc);
            String nombreActual = buscarAsistente(s, dni);

            if (nombreActual == null) {
                System.out.println("No se encontró ningún asistente con el DNI " + dni);
            } else {
                System.out.println("Nombre actual: " + nombreActual);
                String nuevoNombre = pedirNuevoNombre(sc);
                if (nuevoNombre.isEmpty()) {
                    System.out.println("No se ha realizado ningún cambio");
                } else {
                    boolean actualizado = actualizarNombre(s, dni, nuevoNombre);
                    if (actualizado) {
                        System.out.println("Nombre actualizado con éxito.");
                    } else {
                        System.out.println("No se encontró ningún asistente con el DNI " + dni);
                    }
                }
            }

        } catch (SQLException e) {
            muestraErrorSQL(e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(CONNECTION_URL, USERNAME, PASSWORD);
    }

    public static String pedirDni(Scanner sc) {
        System.out.print("Introduce el DNI del asistente: ");
        return sc.nextLine().trim();
    }

    public static String pedirNuevoNombre(Scanner sc) {
        System.out.print("Introduce el nuevo nombre (deja en blanco para no modificar): ");
        return sc.nextLine().trim();
    }

    public static String buscarAsistente(Statement s, String dni) throws SQLException {
        String sql = "SELECT nombre FROM asistentes WHERE dni = '" + dni + "'";
        try (ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getString("nombre");
            } else {
                return null;
            }
        }
    }

    public static boolean actualizarNombre(Statement s, String dni, String nuevoNombre) throws SQLException {
        String sql = "UPDATE asistentes SET nombre = '" + nuevoNombre + "' WHERE dni = '" + dni + "'";
        int filas = s.executeUpdate(sql);
        return filas > 0;
    }

    public static void muestraErrorSQL(SQLException e) {
        System.err.println("SQL ERROR mensaje: " + e.getMessage());
        System.err.println("SQL Estado: " + e.getSQLState());
        System.err.println("SQL código específico: " + e.getErrorCode());
    }
}
