import java.sql.*;

public final class Database {

    private static final String URL =
            "jdbc:sqlite:travel_agency.db";

    private Database() {}

    // Establish database connection
    public static Connection connect() throws SQLException {

        Connection connection =
                DriverManager.getConnection(URL);

        try (Statement statement =
                     connection.createStatement()) {

            statement.execute("PRAGMA foreign_keys = ON");
        }

        return connection;
    }

    // Create database tables
    public static void initialize() {

        String[] sql = {

                "CREATE TABLE IF NOT EXISTS destinations(" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "name TEXT NOT NULL," +
                        "country TEXT NOT NULL," +
                        "description TEXT)",

                "CREATE TABLE IF NOT EXISTS hotels(" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "name TEXT NOT NULL," +
                        "destination_id INTEGER NOT NULL," +
                        "category TEXT," +
                        "price_per_night REAL NOT NULL," +
                        "FOREIGN KEY(destination_id) REFERENCES destinations(id) ON DELETE CASCADE)",

                "CREATE TABLE IF NOT EXISTS packages(" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "name TEXT NOT NULL," +
                        "destination_id INTEGER NOT NULL," +
                        "duration_days INTEGER NOT NULL," +
                        "price_per_person REAL NOT NULL," +
                        "description TEXT," +
                        "FOREIGN KEY(destination_id) REFERENCES destinations(id) ON DELETE CASCADE)",

                "CREATE TABLE IF NOT EXISTS bookings(" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "customer_name TEXT NOT NULL," +
                        "phone TEXT," +
                        "email TEXT," +
                        "package_id INTEGER NOT NULL," +
                        "travelers INTEGER NOT NULL," +
                        "start_date TEXT NOT NULL," +
                        "total_amount REAL NOT NULL," +
                        "status TEXT NOT NULL DEFAULT 'Confirmed'," +
                        "created_at TEXT DEFAULT CURRENT_TIMESTAMP," +
                        "FOREIGN KEY(package_id) REFERENCES packages(id))"
        };

        try (
                Connection connection = connect();
                Statement statement = connection.createStatement()
        ) {

            for (String query : sql) {
                statement.execute(query);
            }

            // Insert sample data if database is empty
            try (ResultSet rs =
                         statement.executeQuery(
                                 "SELECT COUNT(*) FROM destinations"
                         )) {

                if (rs.next() && rs.getInt(1) == 0) {
                    seed(connection);
                }
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Database initialization failed", e
            );
        }
    }

    // Insert sample records
    private static void seed(Connection connection)
            throws SQLException {

        try (Statement statement = connection.createStatement()) {

            statement.executeUpdate(
                    "INSERT INTO destinations(name,country,description) VALUES " +
                            "('Goa','India','Beaches, forts and coastal culture')," +
                            "('Mysuru','India','Palaces, heritage and gardens')," +
                            "('Jaipur','India','Forts, palaces and markets')"
            );

            statement.executeUpdate(
                    "INSERT INTO hotels(name,destination_id,category,price_per_night) VALUES " +
                            "('Sea View Resort',1,'4 Star',4500)," +
                            "('Heritage Stay',2,'3 Star',2800)," +
                            "('Pink City Hotel',3,'4 Star',3900)"
            );

            statement.executeUpdate(
                    "INSERT INTO packages(name,destination_id,duration_days,price_per_person,description) VALUES " +
                            "('Goa Beach Escape',1,4,12500,'Four days of beaches and sightseeing')," +
                            "('Mysuru Heritage Tour',2,2,6500,'Palace, gardens and local culture')," +
                            "('Jaipur Royal Experience',3,3,9800,'Explore forts, palaces and bazaars')"
            );
        }
    }
}
