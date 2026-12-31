package ro.adrian;

import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@Slf4j
public class ConnectionProvider {

  private static final String URL = "jdbc:postgresql://localhost:5432/postgres";
  private static final String USER = "postgres";
  private static final String PASSWORD = "mysecretpassword";

  public Connection getConnection() {
    try {
      log.info("Trying to connect to database");
      Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
      log.info("Database connection established successfully");
      return connection;
    } catch (SQLException e) {
      log.error("Database connection failed", e);
      throw new RuntimeException(e);
    }
  }
}
