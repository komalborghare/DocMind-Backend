import java.sql.*;
class DbTest {
    public static void main(String[] args) throws Exception {
        try (Connection c = DriverManager.getConnection(
            "jdbc:postgresql://127.0.0.1:5432/docmind",
            "postgres", "postgres")) {
            System.out.println("DATABASE CONNECTION SUCCESS!");
            System.out.println(c.getMetaData().getURL());
        }
    }
}
