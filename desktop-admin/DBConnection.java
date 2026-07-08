import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(
                "jdbc:mysql://" + AppConfig.dbHost() + ":" + AppConfig.dbPort() + "/" + AppConfig.dbName()
                    + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta",
                AppConfig.dbUser(),
                AppConfig.dbPassword()
            );
        } catch (Exception e) {
            System.out.println("Gagal konek database!");
            e.printStackTrace();
            return null;
        }
    }
}
