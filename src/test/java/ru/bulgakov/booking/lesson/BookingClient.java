package ru.bulgakov.booking.lesson;

import ru.bulgakov.booking.config.BookingConfig;
import ru.bulgakov.booking.dto.BookingDTO;
import ru.bulgakov.booking.dto.CreateBookingResponse;

public interface BookingClient {

  CreateBookingResponse createBooking(BookingDTO bookingDTO);

  BookingDTO updateBooking(BookingDTO bookingDTO);

  BookingDTO getBooking(Integer id);

  void deleteBooking(Integer id);
}
