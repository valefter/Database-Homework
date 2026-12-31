package ro.adrian.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ro.adrian.validator.InputValidator;
import ro.adrian.model.Accommodation;
import ro.adrian.model.RoomFair;

import java.sql.*;

@Slf4j
@RequiredArgsConstructor
public class DatabaseInsertService {

  private final Connection connection;
  private final InputValidator validator;

  public void insertAccommodationWithRoomFair(Accommodation accommodation, RoomFair roomFair) {
    log.info("Validating input");
    validator.validate(accommodation, roomFair);
    log.info("Input validated successfully");

    try {
      connection.setAutoCommit(false);

      log.info("Starting accommodation and room fair insertion");
      insertAccommodation(accommodation);
      insertRoomFair(roomFair);
      insertAccommodationRoomFairRelation(accommodation.getId(), roomFair.getId());

      connection.commit();
      log.info("Accommodation, room fair and their relation inserted successfully");

    } catch (SQLException | RuntimeException e) {
      try {
        connection.rollback();
        log.warn("Transaction rolled back");
      } catch (SQLException rollbackException) {
        log.error("Failed to rollback transaction", rollbackException);
      }
      log.error("Failed to insert accommodation, room fair and their relation", e);
      throw new RuntimeException(e);
    } finally {
      try {
        connection.setAutoCommit(true);
      } catch (SQLException e) {
        log.error("Failed to restore auto-commit", e);
      }
    }
  }

  private void insertAccommodation(Accommodation accommodation) {
    String sql =
        """
         INSERT INTO accommodation (type, bed_type, max_guests, description)
         VALUES (?, ?, ?, ?)
        """;

    try (PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
      preparedStatement.setString(1, accommodation.getType());
      preparedStatement.setString(2, accommodation.getBedType());
      preparedStatement.setInt(3, accommodation.getMaxGuests());
      preparedStatement.setString(4, accommodation.getDescription());
      preparedStatement.executeUpdate();

      try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
        if (generatedKeys.next()) {
          accommodation.setId(generatedKeys.getInt(1));
        } else {
          throw new SQLException("Failed to retrieve generated accommodation ID");
        }
      }

      log.info("Accommodation inserted successfully");
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  private void insertRoomFair(RoomFair roomFair) {
    String sql =
        """
         INSERT INTO room_fair (value, season)
         VALUES (?, ?)
        """;

    try (PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
      preparedStatement.setDouble(1, roomFair.getValue());
      preparedStatement.setString(2, roomFair.getSeason());
      preparedStatement.executeUpdate();

      try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
        if (generatedKeys.next()) {
          roomFair.setId(generatedKeys.getInt(1));
        } else {
          throw new SQLException("Failed to retrieve generated room fair ID");
        }
      }

      log.info("Room fair inserted successfully");
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  private void insertAccommodationRoomFairRelation(int accommodationId, int roomFairId) {
    String sql =
        """
         INSERT INTO accommodation_room_fair_relation (accommodation_id, room_fair_id)
         VALUES (?, ?)
        """;

    try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
      preparedStatement.setInt(1, accommodationId);
      preparedStatement.setInt(2, roomFairId);
      preparedStatement.executeUpdate();
      log.info("Accommodation and room fair relation inserted successfully");
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
}
