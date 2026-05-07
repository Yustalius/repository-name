package ru.bulgakov.booking.steps;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import net.datafaker.Faker;
import ru.bulgakov.booking.BookingApiClient;
import ru.bulgakov.booking.dto.BookingInfo;
import ru.bulgakov.booking.dto.BookingId;
import ru.bulgakov.booking.dto.BookingDTO;

import java.util.ArrayList;
import java.util.List;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

public class BookingSteps {
  private static final Faker faker = new Faker();
  private final BookingApiClient bookingClient = new BookingApiClient();

  public BookingDTO createBooking() {
    return createBooking(randomBooking());
  }

  public BookingDTO createBooking(BookingInfo booking) {
    Response createResp = bookingClient.createBooking(booking);
    step("Проверить, что статус код = 200", () ->
        assertThat(createResp.getStatusCode()).isEqualTo(200));

    return createResp.as(BookingDTO.class);
  }

  @Step("Сгенерировать {bookingQuantity} бронирований с фамилией {lastName}")
  public List<Integer> generateBookings(int bookingQuantity, String lastName) {
    List<Integer> bookingIds = new ArrayList<>();
    for (int i = 0; i < bookingQuantity; i++) {
      BookingInfo bookingDTO = randomBooking();
      bookingDTO.setLastname(lastName);

      Integer bookingId = createBooking(bookingDTO).getBookingid();
      bookingIds.add(bookingId);
    }
    return bookingIds;
  }

  @Step("Проверить соответствие всех полей в ответе")
  public static void bookingsShouldBeEqual(BookingInfo expected, BookingInfo actual) {
    assertAll(
        () -> assertThat(actual.getFirstname())
            .as("firstName отличается от ожидаемого")
            .isEqualTo(expected.getFirstname()),
        () -> assertThat(actual.getLastname())
            .as("lastName отличается от ожидаемого")
            .isEqualTo(expected.getLastname()),
        () -> assertThat(actual.getTotalprice())
            .as("totalPrice отличается от ожидаемого")
            .isEqualTo(expected.getTotalprice()),
        () -> assertThat(actual.getDepositpaid())
            .as("depositpaid отличается от ожидаемого")
            .isEqualTo(expected.getDepositpaid()),
        () -> assertThat(actual.getAdditionalneeds())
            .as("additionalneeds отличается от ожидаемого")
            .isEqualTo(expected.getAdditionalneeds()),
        () -> assertThat(actual.getBookingdates())
            .as("bookingdates равен null")
            .isNotNull(),
        () -> assertThat(actual.getBookingdates().getCheckin())
            .as("checkin отличается от ожидаемого")
            .isEqualTo(expected.getBookingdates().getCheckin()),
        () -> assertThat(actual.getBookingdates().getCheckout())
            .as("checkout отличается от ожидаемого")
            .isEqualTo(expected.getBookingdates().getCheckout())
    );
  }

  @Step("Проверить список бронирований")
  public static void bookingListShouldBeValid(List<BookingId> bookings, List<Integer> expectedBookingIds, int expectedQuantity) {
    assertThat(bookings)
        .as("Количество бронирований")
        .hasSize(expectedQuantity)
        .as("Список бронирований не должен содержать null")
        .doesNotContainNull()
        .as("Список бронирований не должен содержать дубликаты")
        .doesNotHaveDuplicates()
        .extracting(booking -> booking.bookingid())
        .as("ID бронирований должны совпадать с ожидаемыми")
        .containsExactlyInAnyOrderElementsOf(expectedBookingIds);
  }

  public static BookingInfo randomBooking() {
    return BookingInfo.builder()
        .firstname(faker.name().firstName())
        .lastname(faker.name().lastName())
        .totalprice(faker.number().numberBetween(1000, 10000))
        .depositpaid(faker.bool().bool())
        .bookingdates(BookingInfo.BookingDates.builder()
            .checkin("2026-01-01")
            .checkout("2027-01-01")
            .build())
        .additionalneeds(faker.videoGame().title())
        .build();
  }
}
