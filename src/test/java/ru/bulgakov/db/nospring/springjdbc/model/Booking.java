package ru.bulgakov.db.nospring.springjdbc.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Модель бронирования
 *
 * BigDecimal для денежных сумм - ОБЯЗАТЕЛЬНО!
 * double/float теряют точность при вычислениях с деньгами.
 *
 * Пример проблемы с double:
 * double price = 0.1 + 0.2;  // = 0.30000000000000004, а не 0.3!
 *
 * BigDecimal:
 * BigDecimal price = new BigDecimal("0.1").add(new BigDecimal("0.2"));  // = 0.3
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Booking {

    private Integer id;
    private Integer userId;
    private String hotelName;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private BigDecimal totalPrice;
    private String status;

    // Дополнительные поля для JOIN результата
    private String userEmail;
    private String userFirstName;
    private String userLastName;
}
