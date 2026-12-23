import dao.DBUtil;
import java.sql.Connection;

public class DBConnectTest {
    public static void main(String[] args) {
        try (Connection c = DBUtil.getConnection()) {
            System.out.println("Terhubung ke database: " + c.getCatalog());
        } catch (Exception e) {
            System.out.println("Gagal: " + e.getMessage());
        }
    }
}
