package pajuelo_santos_sonia_AD03_Te1;


import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.DriverManager;
import java.sql.ResultSet;

public class Programa1 {
	
	private static final String CONNECTION_URL = "jdbc:mysql://localhost/dbeventos";
	private static final String USERNAME = "birt";
	private static final String PASSWORD = "birt";
	
	
	public static void main(String[] args) {
		
		try (Connection c = getConnection();
			Statement s = c.createStatement()) {	
			
			ResultSet rs = ejecutarConsulta(s);
			mostrarResultados(rs);
			
		} catch(SQLException e) {
			muestraErrorSQL(e);
		} 
	}
	
	public static Connection getConnection() throws SQLException {
			return DriverManager.getConnection(CONNECTION_URL, USERNAME, PASSWORD);
			
	}
	
	public static ResultSet ejecutarConsulta(Statement s) throws SQLException {
		String sql = """
                SELECT e.nombre_evento AS evento,
                       COUNT(ae.dni) AS asistentes,
                       u.nombre AS ubicacion,
                       u.direccion
                FROM eventos e
                JOIN ubicaciones u ON e.id_ubicacion = u.id_ubicacion
                LEFT JOIN asistentes_eventos ae ON e.id_evento = ae.id_evento
                GROUP BY e.id_evento
                ORDER BY e.id_evento;
            """;
		return s.executeQuery(sql);	
		
	}
	
	public static void mostrarResultados(ResultSet rs)throws SQLException {
		
		System.out.printf("%-30s| %-15s| %-40s| %s%n", "Evento", "Asistentes", "Ubicación", "Dirección");
        System.out.println("-------------------------------------------------------------------------------------------------------------------");
        
        while (rs.next()) {
            String evento = rs.getString("evento");
            int asistentes = rs.getInt("asistentes");
            String ubicacion = rs.getString("ubicacion");
            String direccion = rs.getString("direccion");

            System.out.printf("%-30s %-15d %-40s %s%n", evento, asistentes, ubicacion, direccion);
		}
        rs.close();
        
	}
	
	public static void muestraErrorSQL(SQLException e) {
		System.err.println("SQL ERROR mensaje: " + e.getMessage());
		System.err.println("SQL Estado: "+ e.getSQLState());
		System.err.println("SQL código específico: " + e.getErrorCode());
	}
}
