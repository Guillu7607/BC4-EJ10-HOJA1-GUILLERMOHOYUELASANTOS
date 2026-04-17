import java.sql.*;

public class Main {
    private static final String URL = "jdbc:oracle:thin:@localhost:1521:xe";
    private static final String USER = "RIBERA";
    private static final String PASS = "ribera";

    public static void main(String[] args) {
        //llamamos al método desde el main
        realizarTransaccion();
    }

    public static void realizarTransaccion() {
        String sql = "INSERT INTO empleado (id, nombre, salario) VALUES (?, ?, ?)";
        Connection con = null;

        try {
            con = DriverManager.getConnection(URL, USER, PASS);

            //Desactivar el autocommit para iniciar la transacción
            con.setAutoCommit(false);
            System.out.println("Transacción iniciada");

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                // Inserción 1
                ps.setInt(1, 10);
                ps.setString(2, "Ana");
                ps.setDouble(3, 2500.0);
                ps.executeUpdate();
                System.out.println("Primera inserción preparada");

                // Inserción 2 (Si el ID 11 ya existe, saltará al catch y hará rollback)
                ps.setInt(1, 11);
                ps.setString(2, "Carlos");
                ps.setDouble(3, 3000.0);
                ps.executeUpdate();
                System.out.println("Segunda inserción preparada");

                //Confirmar cambios
                con.commit();
                System.out.println("Transacción confirmada");

            } catch (SQLException e) {
                // Si algo falló en los ps.executeUpdate(), deshacemos TODO
                System.out.println("Error en los datos: " + e.getMessage());
                System.out.println("Ejecutando ROLLBACK");
                if (con != null) {
                    con.rollback();
                }
                System.out.println("La base de datos ha vuelto a su estado original.");
            }

        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        } finally {
            //Cerramos la conexión
            try {
                if (con != null) con.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}

