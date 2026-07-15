import com.supermarket.db.DatabaseConnection;
import java.sql.*;
import java.nio.file.*;
import java.util.stream.*;

try (Connection con = DatabaseConnection.getConnection(); Statement st = con.createStatement()) {
    System.out.println("Connected to " + con.getMetaData().getURL());
    try (ResultSet rs = st.executeQuery("SELECT tablename FROM pg_tables WHERE schemaname='public' ORDER BY tablename")) {
        while (rs.next()) {
            System.out.println(rs.getString(1));
        }
    }
}
