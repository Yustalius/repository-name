package ru.bulgakov.booking.lesson;

import ru.bulgakov.booking.dto.BookingInfo;
import ru.bulgakov.booking.dto.BookingDTO;

public interface BookingClient {

  BookingDTO createBooking(BookingInfo bookingDTO);

  BookingInfo updateBooking(BookingInfo bookingDTO);

  BookingInfo getBooking(Integer id);

  void deleteBooking(Integer id);
}
