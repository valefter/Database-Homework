package ro.adrian.model;

import lombok.Data;

@Data
public class RoomPriceResult {
  private final String type;
  private final double value;
  private final String season;
}
