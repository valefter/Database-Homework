package ro.adrian.validator;

import ro.adrian.model.Accommodation;
import ro.adrian.model.RoomFair;

public class InputValidator {

  public void validate(Accommodation accommodation, RoomFair roomFair) {

    if (accommodation == null && roomFair == null) {
      throw new IllegalArgumentException("Accommodation and room fair cannot be null");
    }

    if (accommodation == null) {
      throw new IllegalArgumentException("Accommodation cannot be null");
    }

    if (roomFair == null) {
      throw new IllegalArgumentException("Room fair cannot be null");
    }

    if (accommodation.getId() <= 0) {
      throw new IllegalArgumentException("Accommodation ID must be positive");
    }

    if (accommodation.getMaxGuests() <= 0) {
      throw new IllegalArgumentException("Max guests must be positive");
    }

    if (roomFair.getId() <= 0) {
      throw new IllegalArgumentException("Room fair ID must be positive");
    }

    if (roomFair.getValue() <= 0) {
      throw new IllegalArgumentException("Room fair value must be positive");
    }

    if (accommodation.getType() == null || accommodation.getType().isBlank()) {
      throw new IllegalArgumentException("An accommodation type must be provided");
    }

    if (accommodation.getBedType() == null || accommodation.getBedType().isBlank()) {
      throw new IllegalArgumentException("A bed type must be provided");
    }

    if (accommodation.getDescription() == null || accommodation.getDescription().isBlank()) {
      throw new IllegalArgumentException("A description must be provided");
    }

    if (roomFair.getSeason() == null || roomFair.getSeason().isBlank()) {
      throw new IllegalArgumentException("A season must be provided");
    }
  }
}
