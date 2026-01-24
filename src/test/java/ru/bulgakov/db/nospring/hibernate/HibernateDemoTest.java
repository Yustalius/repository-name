package ru.bulgakov.db.nospring.hibernate;

import org.junit.jupiter.api.*;
import ru.bulgakov.db.nospring.hibernate.entity.BookingStatus;
import ru.bulgakov.db.nospring.hibernate.entity.HibernateBookingEntity;
import ru.bulgakov.db.nospring.hibernate.entity.HibernateUserEntity;
import ru.bulgakov.db.nospring.hibernate.repository.BookingRepository;
import ru.bulgakov.db.nospring.hibernate.repository.UserRepository;
import ru.bulgakov.db.nospring.hibernate.util.HibernateUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Демонстрация работы с БД через Hibernate ORM
 *
 * СРАВНЕНИЕ ТРЁХ ПОДХОДОВ:
 *
 * ╔══════════════════╦════════════════════════╦════════════════════════╦════════════════════════╗
 * ║                  ║ JDBC                   ║ Spring JDBC            ║ Hibernate              ║
 * ╠══════════════════╬════════════════════════╬════════════════════════╬════════════════════════╣
 * ║ SQL              ║ Пишем вручную          ║ Пишем вручную          ║ Генерируется авто      ║
 * ║ Маппинг          ║ Ручной (Map)           ║ RowMapper              ║ Entity аннотации       ║
 * ║ Ресурсы          ║ try-with-resources     ║ Автоматически          ║ Session управляет      ║
 * ║ Связи таблиц     ║ JOIN вручную           ║ JOIN вручную           ║ @OneToMany/@ManyToOne  ║
 * ║ Транзакции       ║ conn.commit()          ║ @Transactional         ║ session.beginTx()      ║
 * ║ Код              ║ Много                  ║ Средне                 ║ Мало                   ║
 * ║ Контроль         ║ Полный                 ║ Полный                 ║ ORM управляет          ║
 * ║ Производительн.  ║ Максимальная           ║ Высокая                ║ Зависит от настроек    ║
 * ╚══════════════════╩════════════════════════╩════════════════════════╩════════════════════════╝
 *
 * Когда что использовать:
 * - JDBC: максимальный контроль, критичная производительность, legacy
 * - Spring JDBC: баланс контроля и удобства, простые проекты
 * - Hibernate: сложные доменные модели, много связей, быстрая разработка
 */
@DisplayName("Hibernate Demo Tests - ORM подход")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class HibernateDemoTest {

    private static UserRepository userRepository;
    private static BookingRepository bookingRepository;

    private static Integer createdUserId;
    private static Integer createdBookingId;

    @BeforeAll
    static void setUp() {
        userRepository = new UserRepository();
        bookingRepository = new BookingRepository();
    }

    // ==================== ТЕСТЫ ПОДКЛЮЧЕНИЯ ====================

    @Test
    @Order(1)
    @DisplayName("1. Проверка SessionFactory")
    void testSessionFactory() {
        System.out.println("\n📋 Тест: Инициализация Hibernate SessionFactory");

        boolean isAvailable = HibernateUtil.isDatabaseAvailable();

        assertThat(isAvailable)
                .as("SessionFactory должен успешно создаться и подключиться к БД")
                .isTrue();

        System.out.println("✅ SessionFactory создан, подключение к БД работает");
    }

    // ==================== ТЕСТЫ SELECT ====================

    @Test
    @Order(2)
    @DisplayName("2. SELECT - Получение всех пользователей (HQL)")
    void testFindAllUsers() {
        /*
         * HQL: FROM HibernateUserEntity ORDER BY id
         * Hibernate генерирует: SELECT id, email, first_name, last_name, created_at FROM users ORDER BY id
         */
        System.out.println("\n📋 Тест: HQL запрос 'FROM HibernateUserEntity'");

        List<HibernateUserEntity> users = userRepository.findAll();

        assertThat(users)
                .isNotEmpty()
                .hasSizeGreaterThanOrEqualTo(5);

        // Типизированный доступ к Entity
        HibernateUserEntity first = users.get(0);
        assertThat(first.getEmail()).isNotBlank();
        assertThat(first.getId()).isPositive();

        System.out.println("✅ Найдено пользователей: " + users.size());
        users.forEach(user ->
                System.out.println("   • ID: " + user.getId() +
                        " | Email: " + user.getEmail() +
                        " | Имя: " + user.getFirstName() + " " + user.getLastName())
        );
    }

    @Test
    @Order(3)
    @DisplayName("3. SELECT по ID - session.get()")
    void testFindUserById() {
        Optional<HibernateUserEntity> userOpt = userRepository.findById(1);

        assertThat(userOpt).isPresent();

        HibernateUserEntity user = userOpt.get();
        assertThat(user.getEmail()).isNotBlank();
    }

    @Test
    @Order(4)
    @DisplayName("4. SELECT с параметром - HQL с :named параметром")
    void testFindUserByEmail() {
        /*
         * HQL: FROM HibernateUserEntity u WHERE u.email = :email
         * :email - именованный параметр (безопаснее позиционных)
         */
        System.out.println("\n📋 Тест: HQL с именованным параметром :email");

        Optional<HibernateUserEntity> userOpt = userRepository.findByEmail("john.doe@example.com");

        assertThat(userOpt).isPresent();
        assertThat(userOpt.get().getFirstName()).isEqualTo("John");

        System.out.println("✅ Найден пользователь по email: " + userOpt.get().getEmail());
    }

    @Test
    @Order(5)
    @DisplayName("5. SELECT - Entity не найден")
    void testFindUserByIdNotFound() {
        System.out.println("\n📋 Тест: session.get() для несуществующего ID");

        Optional<HibernateUserEntity> userOpt = userRepository.findById(99999);

        assertThat(userOpt).isEmpty();

        System.out.println("✅ Optional.empty() для несуществующей записи");
    }

    // ==================== ТЕСТЫ INSERT ====================

    @Test
    @Order(6)
    @DisplayName("6. INSERT - session.persist()")
    void testSaveUser() {
        /*
         * session.persist(entity):
         * - Добавляет entity в persistence context
         * - Hibernate генерирует INSERT при commit
         * - ID заполняется автоматически (IDENTITY strategy)
         */
        System.out.println("\n📋 Тест: session.persist() для создания User");

        HibernateUserEntity newUser = HibernateUserEntity.builder()
                .email("hibernate.test." + System.currentTimeMillis() + "@example.com")
                .firstName("Hibernate")
                .lastName("TestUser")
                .build();

        HibernateUserEntity saved = userRepository.save(newUser);
        createdUserId = saved.getId();

        assertThat(createdUserId).isGreaterThan(0);
        assertThat(saved.getEmail()).contains("hibernate.test");

        // Проверяем что сохранилось
        Optional<HibernateUserEntity> found = userRepository.findById(createdUserId);
        assertThat(found).isPresent();

        System.out.println("✅ User создан с ID: " + createdUserId);
        System.out.println("   " + saved);
    }

    @Test
    @Order(7)
    @DisplayName("7. INSERT - Нарушение UNIQUE constraint")
    void testSaveUserDuplicateEmail() {
        /*
         * При нарушении constraints Hibernate выбрасывает
         * ConstraintViolationException (обернутый в PersistenceException)
         */
        System.out.println("\n📋 Тест: persist() с дублирующимся email");

        HibernateUserEntity duplicate = HibernateUserEntity.builder()
                .email("john.doe@example.com")  // уже существует!
                .firstName("Duplicate")
                .lastName("User")
                .build();

        assertThatThrownBy(() -> userRepository.save(duplicate))
                .as("Должна быть ошибка при дублировании email")
                .isInstanceOf(Exception.class);

        System.out.println("✅ Exception выброшено при дубликате email");
    }

    // ==================== ТЕСТЫ СВЯЗЕЙ (RELATIONS) ====================

    @Test
    @Order(8)
    @DisplayName("8. @OneToMany - Загрузка User с Bookings (JOIN FETCH)")
    void testFindUserWithBookings() {
        /*
         * JOIN FETCH решает N+1 проблему:
         * Без FETCH: 1 запрос на user + N запросов на каждый booking
         * С FETCH: 1 запрос с JOIN
         *
         * HQL: FROM HibernateUserEntity u LEFT JOIN FETCH u.bookings WHERE u.id = :id
         */
        System.out.println("\n📋 Тест: JOIN FETCH для загрузки связанных Entity");

        Optional<HibernateUserEntity> userOpt = userRepository.findByIdWithBookings(1);

        assertThat(userOpt).isPresent();

        HibernateUserEntity user = userOpt.get();
        List<HibernateBookingEntity> bookings = user.getBookings();

        assertThat(bookings).isNotEmpty();

        System.out.println("✅ User: " + user.getEmail());
        System.out.println("   Бронирований: " + bookings.size());
        bookings.forEach(b ->
                System.out.println("   • #" + b.getId() + " | " + b.getHotelName() +
                        " | " + b.getStatus())
        );
    }

    @Test
    @Order(9)
    @DisplayName("9. @ManyToOne - Загрузка Booking с User")
    void testFindBookingWithUser() {
        Optional<HibernateBookingEntity> bookingOpt = bookingRepository.findByIdWithUser(1);

        bookingOpt.get().getUser().getEmail(); //select user.email from users join bookings on user.id = bookings.user_id where

        assertThat(bookingOpt).isPresent();

        HibernateBookingEntity booking = bookingOpt.get();
        HibernateUserEntity user = booking.getUser();

        assertThat(user).isNotNull();
        assertThat(user.getEmail()).isNotBlank();
    }

    @Test
    @Order(10)
    @DisplayName("10. @Enumerated - Фильтрация по enum статусу")
    void testFindByStatus() {
        /*
         * @Enumerated(EnumType.STRING) автоматически
         * преобразует enum <-> строку в БД
         */
        System.out.println("\n📋 Тест: HQL с enum параметром");

        List<HibernateBookingEntity> confirmed = bookingRepository.findByStatus(BookingStatus.CONFIRMED);
        List<HibernateBookingEntity> pending = bookingRepository.findByStatus(BookingStatus.PENDING);

        System.out.println("✅ CONFIRMED: " + confirmed.size());
        System.out.println("✅ PENDING: " + pending.size());

        confirmed.forEach(b ->
                assertThat(b.getStatus()).isEqualTo(BookingStatus.CONFIRMED)
        );
    }

    // ==================== ТЕСТЫ UPDATE ====================

    @Test
    @Order(11)
    @DisplayName("11. UPDATE - Dirty Checking (автоматический)")
    void testUpdateBookingStatus() {
        /*
         * Hibernate Dirty Checking:
         * - Изменяем поле managed entity
         * - НЕ вызываем save/update явно
         * - Hibernate автоматически определяет изменения
         * - При commit генерирует UPDATE
         */
        System.out.println("\n📋 Тест: Dirty Checking - автоматический UPDATE");

        List<HibernateBookingEntity> pendingList = bookingRepository.findByStatus(BookingStatus.PENDING);

        if (pendingList.isEmpty()) {
            System.out.println("⚠️ Нет PENDING бронирований");
            return;
        }

        Integer bookingId = pendingList.get(0).getId();
        System.out.println("   Бронирование ID: " + bookingId);

        boolean updated = bookingRepository.updateStatus(bookingId, BookingStatus.CONFIRMED);
        assertThat(updated).isTrue();

        // Проверяем
        Optional<HibernateBookingEntity> updatedBooking = bookingRepository.findById(bookingId);
        assertThat(updatedBooking).isPresent();
        assertThat(updatedBooking.get().getStatus()).isEqualTo(BookingStatus.CONFIRMED);

        // Возвращаем обратно
        bookingRepository.updateStatus(bookingId, BookingStatus.PENDING);

        System.out.println("✅ Статус обновлен через Dirty Checking");
    }

    // ==================== ТЕСТЫ DELETE И CRUD ====================

    @Test
    @Order(12)
    @DisplayName("12. CRUD - Создание и удаление Booking")
    void testCreateAndDeleteBooking() {
        System.out.println("\n📋 Тест: Полный CRUD цикл для Booking");

        // CREATE
        HibernateBookingEntity newBooking = HibernateBookingEntity.builder()
                .hotelName("Hibernate Test Hotel")
                .checkIn(LocalDate.now().plusDays(30))
                .checkOut(LocalDate.now().plusDays(35))
                .totalPrice(new BigDecimal("35000.00"))
                .status(BookingStatus.PENDING)
                .build();

        HibernateBookingEntity saved = bookingRepository.createForUser(1, newBooking);
        createdBookingId = saved.getId();

        assertThat(createdBookingId).isGreaterThan(0);
        System.out.println("   ✅ CREATE: ID = " + createdBookingId);

        // READ
        Optional<HibernateBookingEntity> found = bookingRepository.findById(createdBookingId);
        assertThat(found).isPresent();
        assertThat(found.get().getHotelName()).isEqualTo("Hibernate Test Hotel");
        System.out.println("   ✅ READ: " + found.get().getHotelName());

        // UPDATE
        bookingRepository.updateStatus(createdBookingId, BookingStatus.CONFIRMED);
        Optional<HibernateBookingEntity> updated = bookingRepository.findById(createdBookingId);
        assertThat(updated.get().getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        System.out.println("   ✅ UPDATE: status -> CONFIRMED");

        // DELETE
        boolean deleted = bookingRepository.deleteById(createdBookingId);
        assertThat(deleted).isTrue();
        System.out.println("   ✅ DELETE: успешно");

        // Verify
        Optional<HibernateBookingEntity> deletedBooking = bookingRepository.findById(createdBookingId);
        assertThat(deletedBooking).isEmpty();
        System.out.println("   ✅ VERIFY: запись удалена");
    }

    @Test
    @Order(13)
    @DisplayName("13. DELETE - Удаление тестового User")
    void testDeleteCreatedUser() {
        System.out.println("\n📋 Тест: Cleanup - удаление тестового User");

        if (createdUserId == null) {
            System.out.println("⚠️ Тестовый User не создан");
            return;
        }

        boolean deleted = userRepository.deleteById(createdUserId);
        assertThat(deleted).isTrue();

        Optional<HibernateUserEntity> deletedUser = userRepository.findById(createdUserId);
        assertThat(deletedUser).isEmpty();

        System.out.println("✅ User ID=" + createdUserId + " удален");
    }

    // ==================== ДОПОЛНИТЕЛЬНЫЕ ТЕСТЫ ====================

    @Test
    @Order(14)
    @DisplayName("14. COUNT - Агрегатная функция в HQL")
    void testCountOperations() {
        /*
         * HQL: SELECT COUNT(u) FROM HibernateUserEntity u
         * Hibernate генерирует: SELECT COUNT(*) FROM users
         */
        System.out.println("\n📋 Тест: HQL с COUNT()");

        long userCount = userRepository.count();
        long bookingsCount = bookingRepository.countByUserId(1);

        assertThat(userCount).isGreaterThanOrEqualTo(5);
        assertThat(bookingsCount).isGreaterThanOrEqualTo(1);

        System.out.println("✅ Пользователей: " + userCount);
        System.out.println("✅ Бронирований у user #1: " + bookingsCount);
    }

    @Test
    @Order(15)
    @DisplayName("15. Преимущества Entity vs Map")
    void testEntityBenefits() {
        System.out.println("\n📋 Демонстрация преимуществ Entity подхода");

        Optional<HibernateUserEntity> userOpt = userRepository.findByIdWithBookings(1);
        assertThat(userOpt).isPresent();

        HibernateUserEntity user = userOpt.get();

        // 1. Типобезопасность
        String email = user.getEmail();           // ✅ String, проверяется компилятором
        Integer id = user.getId();                // ✅ Integer
        // user.getAge();                         // ❌ Ошибка компиляции!

        // 2. Навигация по связям как по объектам
        List<HibernateBookingEntity> bookings = user.getBookings();  // ✅ Список объектов
        if (!bookings.isEmpty()) {
            HibernateBookingEntity booking = bookings.get(0);
            BookingStatus status = booking.getStatus();              // ✅ Enum, не String
            BigDecimal price = booking.getTotalPrice();              // ✅ BigDecimal
        }

        // 3. Двунаправленная навигация
        if (!bookings.isEmpty()) {
            HibernateUserEntity sameUser = bookings.get(0).getUser();  // ✅ Обратная связь
            assertThat(sameUser.getId()).isEqualTo(user.getId());
        }

        System.out.println("✅ Entity преимущества:");
        System.out.println("   • Типобезопасность на этапе компиляции");
        System.out.println("   • Навигация по связям: user.getBookings()");
        System.out.println("   • Enum вместо String для статусов");
        System.out.println("   • IDE автодополнение для всех полей");
    }
}
