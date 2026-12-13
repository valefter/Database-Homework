package ro.adrian;

import lombok.extern.slf4j.Slf4j;
import ro.adrian.model.Accommodation;
import ro.adrian.model.RoomFair;
import ro.adrian.model.RoomPriceResult;
import ro.adrian.service.DatabaseInsertService;
import ro.adrian.service.DatabaseQueryService;
import ro.adrian.validator.InputValidator;

import java.sql.Connection;
import java.util.List;

@Slf4j
public class DatabaseApplication {

  public static void run() {
    ConnectionProvider connectionProvider = new ConnectionProvider();
    InputValidator validator = new InputValidator();

    try (Connection connection = connectionProvider.getConnection()) {
      DatabaseInsertService insertService = new DatabaseInsertService(connection, validator);
      DatabaseQueryService queryService = new DatabaseQueryService(connection);

      // The IDs are manually set based on the current database state.
      // The next generated IDs are expected to be 7 for accommodation
      // and 8 for room_fair.
      Accommodation accommodation = new Accommodation();
      accommodation.setId(7);
      accommodation.setType("Single Room");
      accommodation.setBedType("Single");
      accommodation.setMaxGuests(1);
      accommodation.setDescription("Single Room description");

      RoomFair roomFair = new RoomFair();
      roomFair.setId(8);
      roomFair.setValue(600.0);
      roomFair.setSeason("Summer");

      insertService.insertAccommodationWithRoomFair(accommodation, roomFair);

      List<RoomPriceResult> results = queryService.getRoomPriceResults();
      queryService.printRoomPrices(results);

    } catch (Exception e) {
      log.error("An error occurred while running the application", e);
    }
  }
}
