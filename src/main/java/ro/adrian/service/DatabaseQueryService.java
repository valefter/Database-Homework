package ro.adrian.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ro.adrian.model.RoomPriceResult;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
public class DatabaseQueryService {

  private final Connection connection;

  public List<RoomPriceResult> getRoomPriceResults() {
    String sql =
        """
        SELECT a.type, rf.value, rf.season
        FROM accommodation a
        JOIN accommodation_room_fair_relation arfr ON a.id = arfr.accommodation_id
        JOIN room_fair rf ON arfr.room_fair_id = rf.id;
        """;

    try (PreparedStatement preparedStatement = connection.prepareStatement(sql);
        ResultSet rs = preparedStatement.executeQuery()) {
      return parseResultSetToRoomPriceResult(rs);
    } catch (SQLException e) {
      log.error("Failed to get room prices from database", e);
      throw new RuntimeException(e);
    }
  }

  public void printRoomPrices(List<RoomPriceResult> roomPriceResults) {
    log.info("Printing room prices");
    roomPriceResults.forEach(System.out::println);
    log.info("Room prices printed successfully");
  }

  private List<RoomPriceResult> parseResultSetToRoomPriceResult(ResultSet rs) throws SQLException {
    log.info("Parsing ResultSet");
    List<RoomPriceResult> roomPriceResults = new ArrayList<>();
    while (rs.next()) {
      String type = rs.getString("type");
      double value = rs.getDouble("value");
      String season = rs.getString("season");

      RoomPriceResult result = new RoomPriceResult(type, value, season);
      roomPriceResults.add(result);
    }
    log.info("ResultSet parsed successfully");
    return roomPriceResults;
  }
}
