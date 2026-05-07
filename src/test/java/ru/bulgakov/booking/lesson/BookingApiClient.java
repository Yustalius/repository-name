package ru.bulgakov.booking.lesson;

import ru.bulgakov.booking.dto.BookingInfo;
import ru.bulgakov.booking.dto.BookingDTO;

public class BookingApiClient implements BookingClient{
  @Override
  public BookingDTO createBooking(BookingInfo bookingDTO) {
    System.out.println("Создаем букинг через API");
    return null;
  }

  @Override
  public BookingInfo updateBooking(BookingInfo bookingDTO) {
    System.out.println("Обновляем букинг через API");
    return null;
  }

  @Override
  public BookingInfo getBooking(Integer id) {
    System.out.println("Получаем букинг через API");
    return null;
  }

  @Override
  public void deleteBooking(Integer id) {
    System.out.println("Удаляем букинг через API");

  }
}
