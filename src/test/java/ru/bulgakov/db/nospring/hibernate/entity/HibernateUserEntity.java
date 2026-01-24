package ru.bulgakov.db.nospring.hibernate.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity для таблицы users
 *
 * ENTITY - это Java класс, который маппится на таблицу в БД.
 * Hibernate автоматически преобразует объекты в SQL и обратно.
 *
 * Основные аннотации JPA (Jakarta Persistence API):
 *
 * @Entity - помечает класс как Entity (обязательно)
 * @Table - указывает имя таблицы (если отличается от имени класса)
 * @Id - первичный ключ (обязательно)
 * @GeneratedValue - стратегия генерации ID
 * @Column - настройка колонки (имя, nullable, unique и т.д.)
 * @OneToMany/@ManyToOne - связи между таблицами
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "bookings") // исключаем bookings чтобы избежать бесконечной рекурсии
public class HibernateUserEntity {

    /**
     * Первичный ключ
     *
     * @Id - обязательная аннотация для PK
     * @GeneratedValue(strategy = GenerationType.IDENTITY)
     *   - IDENTITY: БД сама генерирует ID (SERIAL в PostgreSQL)
     *   - SEQUENCE: использует sequence БД
     *   - AUTO: Hibernate выбирает стратегию сам
     *   - TABLE: отдельная таблица для генерации ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    /**
     * Email пользователя
     *
     * @Column настройки:
     * - name: имя колонки в БД (если отличается от имени поля)
     * - nullable: может ли быть NULL
     * - unique: уникальное значение
     * - length: максимальная длина (для VARCHAR)
     */
    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    /**
     * Дата создания
     *
     * LocalDateTime автоматически маппится на TIMESTAMP в PostgreSQL
     */
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    /**
     * Связь One-To-Many с бронированиями
     *
     * @OneToMany - один пользователь имеет много бронирований
     *
     * mappedBy = "user" - указывает поле в HibernateBookingEntity,
     *   которое является владельцем связи (содержит @ManyToOne)
     *
     * cascade = CascadeType.ALL - операции с User каскадируются на Booking:
     *   - PERSIST: при сохранении User сохраняются и его Booking
     *   - MERGE: при обновлении User обновляются и Booking
     *   - REMOVE: при удалении User удаляются и Booking
     *   - REFRESH: при обновлении из БД обновляются и Booking
     *   - DETACH: при отсоединении User отсоединяются и Booking
     *
     * orphanRemoval = true - удаляет "осиротевшие" Booking
     *   (если удалить Booking из списка, он удалится из БД)
     *
     * fetch = FetchType.LAZY - ленивая загрузка (по умолчанию для коллекций)
     *   - LAZY: загружается только при обращении
     *   - EAGER: загружается сразу вместе с User
     */
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<HibernateBookingEntity> bookings = new ArrayList<>();

    /**
     * Вспомогательный метод для добавления бронирования
     * Поддерживает двустороннюю связь
     */
    public void addBooking(HibernateBookingEntity booking) {
        bookings.add(booking);
        booking.setUser(this);
    }

    /**
     * Вспомогательный метод для удаления бронирования
     */
    public void removeBooking(HibernateBookingEntity booking) {
        bookings.remove(booking);
        booking.setUser(null);
    }
}
