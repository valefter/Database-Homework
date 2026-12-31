package ro.adrian.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Accommodation {

  private int id;
  private String type;
  private String bedType;
  private int maxGuests;
  private String description;
}
