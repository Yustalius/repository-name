package ru.bulgakov.booking.lesson;

import org.junit.jupiter.api.Test;

public class InterfaceTest {

  @Test
  void test() {
    BookingClient apiClient = new BookingApiClient();
    BookingClient dbClient = new BookingDbClient();

    apiClient.deleteBooking(1);
    dbClient.deleteBooking(1);
  }
}
