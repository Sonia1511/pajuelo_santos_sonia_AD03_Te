package pajuelo_santos_sonia_AD03_Te1;

import java.sql.*;

public class Programa4 {
    private static final String DB_URL = "jdbc:mysql://localhost/dbeventos";
    private static final String DB_USER = "birt";
    private static final String DB_PASS = "birt";

    public static void main(String[] args) {
        try (Connection conexion = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
        	
        	mostrarEventos(conexion);
        	System.out.println();

            System.out.print("Introduce el ID del evento para consultar la cantidad de asistentes: ");
            int codEvento = Consola.readInt();

            int numeroAsistentes = obtenerNumeroAsistentes(conexion, codEvento);
            System.out.println("El número de asistentes para el evento seleccionado es: " + numeroAsistentes);

        } catch (SQLException e) {
            System.err.println("Error de conexión o SQL: " + e.getMessage());
        }
    }

    // Llamada a la función almacenada
    public static int obtenerNumeroAsistentes(Connection conexion, int codEvento) throws SQLException {
        String sql = "{ ? = call obtener_numero_asistentes(?) }"; 
        try (CallableStatement cs = conexion.prepareCall(sql)) {
            cs.registerOutParameter(1, Types.INTEGER); 
            cs.setInt(2, codEvento);                  
            cs.execute();
            return cs.getInt(1);                       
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
                System.out.println(rs.getInt("id_evento") + ". " + rs.getString("nombre_evento"));
            }
        }
    }
}