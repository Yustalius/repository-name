package ru.bulgakov.db.nospring.hibernate.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entity для таблицы bookings
 *
 * Демонстрирует:
 * - @ManyToOne связь с User
 * - @Enumerated для enum полей
 * - Работу с BigDecimal и LocalDate
 */
@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "user") // исключаем user чтобы избежать бесконечной рекурсии
public class HibernateBookingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    /**
     * Связь Many-To-One с пользователем
     *
     * @ManyToOne - много бронирований принадлежат одному пользователю
     *
     * @JoinColumn - указывает колонку внешнего ключа:
     *   - name: имя колонки FK в этой таблице
     *   - nullable: может ли FK быть NULL
     *   - foreignKey: настройка внешнего ключа
     *
     * fetch = FetchType.LAZY - ленивая загрузка
     *   User загрузится только при обращении к полю user
     *   Это оптимизация - не загружаем лишние данные
     *
     * ВАЖНО: @ManyToOne по умолчанию EAGER, поэтому явно указываем LAZY
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private HibernateUserEntity user;

    @Column(name = "hotel_name", nullable = false, length = 255)
    private String hotelName;

    /**
     * LocalDate автоматически маппится на DATE в PostgreSQL
     */
    @Column(name = "check_in", nullable = false)
    private LocalDate checkIn;

    @Column(name = "check_out", nullable = false)
    private LocalDate checkOut;

    /**
     * BigDecimal для денежных сумм
     *
     * precision = 10: всего цифр
     * scale = 2: цифр после запятой
     *
     * В PostgreSQL: DECIMAL(10,2) или NUMERIC(10,2)
     */
    @Column(name = "total_price", precision = 10, scale = 2)
    private BigDecimal totalPrice;

    /**
     * Статус бронирования как Enum
     *
     * @Enumerated(EnumType.STRING):
     * - В БД хранится строка "PENDING", "CONFIRMED", "CANCELLED"
     * - Читаемо при просмотре БД
     * - Устойчиво к изменению порядка enum
     *
     * EnumType.ORDINAL хранил бы числа 0, 1, 2 - НЕ рекомендуется!
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 50)
    private BookingStatus status;

    /**
     * Вспомогательный метод для получения ID пользователя
     * без загрузки всего объекта User (если LAZY)
     */
    public Integer getUserId() {
        return user != null ? user.getId() : null;
    }
}
