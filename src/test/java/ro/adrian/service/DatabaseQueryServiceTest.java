package ro.adrian.service;

import org.junit.jupiter.api.Test;
import ro.adrian.model.RoomPriceResult;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DatabaseQueryServiceTest {

  @Test
  public void testGetRoomPriceResultsHappyPath() throws SQLException {
    // given
    Connection connection = mock(Connection.class);
    PreparedStatement preparedStatement = mock(PreparedStatement.class);
    ResultSet resultSet = mock(ResultSet.class);
    DatabaseQueryService databaseQueryService = new DatabaseQueryService(connection);

    when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
    when(preparedStatement.executeQuery()).thenReturn(resultSet);

    when(resultSet.next()).thenReturn(true, true, false);
    when(resultSet.getString("type")).thenReturn("Single Room", "Double Deluxe");
    when(resultSet.getDouble("value")).thenReturn(170.0, 250.0);
    when(resultSet.getString("season")).thenReturn("Winter", "Summer");

    List<RoomPriceResult> expectedResult =
        List.of(
            new RoomPriceResult("Single Room", 170.0, "Winter"),
            new RoomPriceResult("Double Deluxe", 250.0, "Summer"));

    // when
    List<RoomPriceResult> result = databaseQueryService.getRoomPriceResults();

    // then
    assertThat(result).isEqualTo(expectedResult);
  }

  @Test
  public void testGetRoomPriceResultsWhenEmpty() throws SQLException {
    // given
    Connection connection = mock(Connection.class);
    PreparedStatement preparedStatement = mock(PreparedStatement.class);
    ResultSet resultSet = mock(ResultSet.class);
    DatabaseQueryService databaseQueryService = new DatabaseQueryService(connection);

    when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
    when(preparedStatement.executeQuery()).thenReturn(resultSet);
    when(resultSet.next()).thenReturn(false);

    // when
    List<RoomPriceResult> result = databaseQueryService.getRoomPriceResults();

    // then
    assertThat(result).isEmpty();
  }

  @Test
  public void testGetRoomPriceResultsThrowsRuntimeExceptionWhenPreparedStatementFails()
      throws SQLException {
    // given
    Connection connection = mock(Connection.class);
    DatabaseQueryService databaseQueryService = new DatabaseQueryService(connection);

    when(connection.prepareStatement(anyString())).thenThrow(SQLException.class);
    // when + then
    assertThatThrownBy(() -> databaseQueryService.getRoomPriceResults())
        .isInstanceOf(RuntimeException.class)
        .hasCauseInstanceOf(SQLException.class);
  }

  @Test
  public void testGetRoomPriceResultsThrowsRuntimeExceptionWhenExecuteQueryFails()
      throws SQLException {

    // given
    Connection connection = mock(Connection.class);
    PreparedStatement preparedStatement = mock(PreparedStatement.class);

    DatabaseQueryService databaseQueryService = new DatabaseQueryService(connection);

    when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);

    when(preparedStatement.executeQuery()).thenThrow(SQLException.class);

    // when + then
    assertThatThrownBy(() -> databaseQueryService.getRoomPriceResults())
        .isInstanceOf(RuntimeException.class)
        .hasCauseInstanceOf(SQLException.class);
  }
}
