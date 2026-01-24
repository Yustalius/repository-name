package ru.bulgakov.booking.lesson;

import ru.bulgakov.booking.dto.BookingDTO;
import ru.bulgakov.booking.dto.CreateBookingResponse;

public class BookingApiClient implements BookingClient{
  @Override
  public CreateBookingResponse createBooking(BookingDTO bookingDTO) {
    System.out.println("Создаем букинг через API");
    return null;
  }

  @Override
  public BookingDTO updateBooking(BookingDTO bookingDTO) {
    System.out.println("Обновляем букинг через API");
    return null;
  }

  @Override
  public BookingDTO getBooking(Integer id) {
    System.out.println("Получаем букинг через API");
    return null;
  }

  @Override
  public void deleteBooking(Integer id) {
    System.out.println("Удаляем букинг через API");

  }
}
