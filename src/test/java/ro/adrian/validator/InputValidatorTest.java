package ro.adrian.validator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ro.adrian.model.Accommodation;
import ro.adrian.model.RoomFair;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InputValidatorTest {

  @ParameterizedTest
  @MethodSource("nullObjects")
  public void testValidateWhenNullObjectsGiven(
      Accommodation accommodation, RoomFair roomFair, String expectedErrorMessage) {
    // given
    InputValidator validator = new InputValidator();

    // when + then
    assertThatThrownBy(() -> validator.validate(accommodation, roomFair))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage(expectedErrorMessage);
  }

  private static Stream<Arguments> nullObjects() {
    return Stream.of(
        Arguments.of(null, new RoomFair(1, 150.0, "Summer"), "Accommodation cannot be null"),
        Arguments.of(
            new Accommodation(1, "Single Room", "Single", 2, "Description"),
            null,
            "Room fair cannot be null"),
        Arguments.of(null, null, "Accommodation and room fair cannot be null"));
  }

  @ParameterizedTest
  @MethodSource("invalidAccommodations")
  public void testValidateInvalidAccommodation(
      Accommodation accommodation, RoomFair roomFair, String expectedErrorMessage) {
    // given
    InputValidator validator = new InputValidator();

    // when + then
    assertThatThrownBy(() -> validator.validate(accommodation, roomFair))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage(expectedErrorMessage);
  }

  private static Stream<Arguments> invalidAccommodations() {
    return Stream.of(
        Arguments.of(
            new Accommodation(0, "Single Room", "Single", 2, "Description"),
            new RoomFair(1, 150.0, "Summer"),
            "Accommodation ID must be positive"),
        Arguments.of(
            new Accommodation(-2, "Single Room", "Single", 2, "Description"),
            new RoomFair(1, 150.0, "Summer"),
            "Accommodation ID must be positive"),
        Arguments.of(
            new Accommodation(1, "Single Room", "Single", 0, "Description"),
            new RoomFair(1, 150.0, "Summer"),
            "Max guests must be positive"),
        Arguments.of(
            new Accommodation(1, "Single Room", "Single", -3, "Description"),
            new RoomFair(1, 150.0, "Summer"),
            "Max guests must be positive"),
        Arguments.of(
            new Accommodation(1, null, "Single", 2, "Description"),
            new RoomFair(1, 150.0, "Summer"),
            "An accommodation type must be provided"),
        Arguments.of(
            new Accommodation(1, "", "Single", 2, "Description"),
            new RoomFair(1, 150.0, "Summer"),
            "An accommodation type must be provided"),
        Arguments.of(
            new Accommodation(1, "  ", "Single", 2, "Description"),
            new RoomFair(1, 150.0, "Summer"),
            "An accommodation type must be provided"),
        Arguments.of(
            new Accommodation(1, "Single Room", null, 2, "Description"),
            new RoomFair(1, 150.0, "Summer"),
            "A bed type must be provided"),
        Arguments.of(
            new Accommodation(1, "Single Room", "", 2, "Description"),
            new RoomFair(1, 150.0, "Summer"),
            "A bed type must be provided"),
        Arguments.of(
            new Accommodation(1, "Single Room", "   ", 2, "Description"),
            new RoomFair(1, 150.0, "Summer"),
            "A bed type must be provided"),
        Arguments.of(
            new Accommodation(1, "Single Room", "Single", 2, null),
            new RoomFair(1, 150.0, "Summer"),
            "A description must be provided"),
        Arguments.of(
            new Accommodation(1, "Single Room", "Single", 2, ""),
            new RoomFair(1, 150.0, "Summer"),
            "A description must be provided"),
        Arguments.of(
            new Accommodation(1, "Single Room", "Single", 2, "   "),
            new RoomFair(1, 150.0, "Summer"),
            "A description must be provided"));
  }

  @ParameterizedTest
  @MethodSource("invalidRoomFairs")
  public void testValidateInvalidRoomFair(
      Accommodation accommodation, RoomFair roomFair, String expectedErrorMessage) {
    // given
    InputValidator validator = new InputValidator();

    // when + then
    assertThatThrownBy(() -> validator.validate(accommodation, roomFair))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage(expectedErrorMessage);
  }

  private static Stream<Arguments> invalidRoomFairs() {
    return Stream.of(
        Arguments.of(
            new Accommodation(1, "Single Room", "Single", 2, "Description"),
            new RoomFair(0, 150.0, "Summer"),
            "Room fair ID must be positive"),
        Arguments.of(
            new Accommodation(1, "Single Room", "Single", 2, "Description"),
            new RoomFair(-1, 150.0, "Summer"),
            "Room fair ID must be positive"),
        Arguments.of(
            new Accommodation(1, "Single Room", "Single", 2, "Description"),
            new RoomFair(1, 0, "Summer"),
            "Room fair value must be positive"),
        Arguments.of(
            new Accommodation(1, "Single Room", "Single", 2, "Description"),
            new RoomFair(1, -2, "Summer"),
            "Room fair value must be positive"),
        Arguments.of(
            new Accommodation(1, "Single Room", "Single", 2, "Description"),
            new RoomFair(1, 150.0, null),
            "A season must be provided"),
        Arguments.of(
            new Accommodation(1, "Single Room", "Single", 2, "Description"),
            new RoomFair(1, 150.0, ""),
            "A season must be provided"),
        Arguments.of(
            new Accommodation(1, "Single Room", "Single", 2, "Description"),
            new RoomFair(1, 150.0, "  "),
            "A season must be provided"));
  }

  @Test
  public void testValidateHappyPath() {
    // given
    InputValidator validator = new InputValidator();

    Accommodation accommodation = new Accommodation(1, "Single Room", "Single", 2, "Description");

    RoomFair roomFair = new RoomFair(1, 150.0, "Summer");

    // when + then
    assertThatCode(() -> validator.validate(accommodation, roomFair)).doesNotThrowAnyException();
  }
}
