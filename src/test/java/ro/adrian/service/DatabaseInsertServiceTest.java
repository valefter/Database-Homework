package ro.adrian.service;

import org.junit.jupiter.api.Test;
import ro.adrian.validator.InputValidator;
import ro.adrian.model.Accommodation;
import ro.adrian.model.RoomFair;
import java.sql.*;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class DatabaseInsertServiceTest {

  @Test
  public void testInsertAccommodationWithRoomFairHappyPath() throws SQLException {
    // given
    Connection connection = mock(Connection.class);
    PreparedStatement accommodationStatement = mock(PreparedStatement.class);
    PreparedStatement roomFairStatement = mock(PreparedStatement.class);
    PreparedStatement relationTableStatement = mock(PreparedStatement.class);
    ResultSet accommodationKeys = mock(ResultSet.class);
    ResultSet roomFairKeys = mock(ResultSet.class);
    InputValidator validator = new InputValidator();

    DatabaseInsertService databaseInsertService = new DatabaseInsertService(connection, validator);

    Accommodation accommodation = new Accommodation();
    accommodation.setType("Single Room");
    accommodation.setBedType("Single");
    accommodation.setMaxGuests(1);
    accommodation.setDescription("Description");

    RoomFair roomFair = new RoomFair();
    roomFair.setValue(150.0);
    roomFair.setSeason("Winter");

    when(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS)))
        .thenReturn(accommodationStatement, roomFairStatement);
    when(connection.prepareStatement(anyString())).thenReturn(relationTableStatement);

    when(accommodationStatement.getGeneratedKeys()).thenReturn(accommodationKeys);
    when(accommodationKeys.next()).thenReturn(true);
    when(accommodationKeys.getInt(1)).thenReturn(4);

    when(roomFairStatement.getGeneratedKeys()).thenReturn(roomFairKeys);
    when(roomFairKeys.next()).thenReturn(true);
    when(roomFairKeys.getInt(1)).thenReturn(5);

    // when
    databaseInsertService.insertAccommodationWithRoomFair(accommodation, roomFair);

    // then
    verify(accommodationStatement).executeUpdate();
    verify(roomFairStatement).executeUpdate();
    verify(relationTableStatement).executeUpdate();

    verify(accommodationStatement).setString(1, "Single Room");
    verify(accommodationStatement).setString(2, "Single");
    verify(accommodationStatement).setInt(3, 1);
    verify(accommodationStatement).setString(4, "Description");

    verify(roomFairStatement).setDouble(1, 150.0);
    verify(roomFairStatement).setString(2, "Winter");

    verify(relationTableStatement).setInt(1, 4);
    verify(relationTableStatement).setInt(2, 5);

    verify(connection).setAutoCommit(false);
    verify(connection).commit();
    verify(connection).setAutoCommit(true);
  }

  @Test
  public void testInsertAccommodationWithRoomFairThrowsRuntimeExceptionWhenPreparedStatementFails()
      throws SQLException {
    // given
    Connection connection = mock(Connection.class);
    InputValidator validator = new InputValidator();

    DatabaseInsertService databaseInsertService = new DatabaseInsertService(connection, validator);
    Accommodation accommodation = new Accommodation();
    accommodation.setType("Double Room");
    accommodation.setBedType("Double");
    accommodation.setMaxGuests(2);
    accommodation.setDescription("Description 1");

    RoomFair roomFair = new RoomFair();
    roomFair.setValue(200);
    roomFair.setSeason("Summer");

    when(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS)))
        .thenThrow(SQLException.class);

    // when + then
    assertThatThrownBy(
            () -> databaseInsertService.insertAccommodationWithRoomFair(accommodation, roomFair))
        .isInstanceOf(RuntimeException.class);

    verify(connection).rollback();
    verify(connection, never()).commit();
    verify(connection).setAutoCommit(true);
  }

  @Test
  public void testInsertAccommodationWithRoomFairThrowsRuntimeExceptionWhenExecuteUpdateFails()
      throws SQLException {
    // given
    Connection connection = mock(Connection.class);
    InputValidator validator = new InputValidator();
    PreparedStatement preparedStatement = mock(PreparedStatement.class);

    DatabaseInsertService databaseInsertService = new DatabaseInsertService(connection, validator);
    Accommodation accommodation = new Accommodation();
    accommodation.setType("Double Room");
    accommodation.setBedType("Double");
    accommodation.setMaxGuests(2);
    accommodation.setDescription("Description 1");

    RoomFair roomFair = new RoomFair();
    roomFair.setValue(200);
    roomFair.setSeason("Summer");

    when(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS)))
        .thenReturn(preparedStatement);
    when(preparedStatement.executeUpdate()).thenThrow(SQLException.class);

    // when + then
    assertThatThrownBy(
            () -> databaseInsertService.insertAccommodationWithRoomFair(accommodation, roomFair))
        .isInstanceOf(RuntimeException.class);

    verify(connection).rollback();
    verify(connection, never()).commit();
    verify(connection).setAutoCommit(true);
  }
}
