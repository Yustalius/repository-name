package ru.bulgakov.db.nospring.springjdbc;

import org.junit.jupiter.api.*;
import ru.bulgakov.db.nospring.springjdbc.client.BookingSpringClient;
import ru.bulgakov.db.nospring.springjdbc.client.UserSpringClient;
import ru.bulgakov.db.nospring.springjdbc.model.Booking;
import ru.bulgakov.db.nospring.springjdbc.model.User;
import ru.bulgakov.db.nospring.springjdbc.util.DataSourceConfig;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Демонстрация работы с БД через Spring JDBC
 *
 * СРАВНЕНИЕ С ЧИСТЫМ JDBC:
 *
 * 1. Код клиентов стал в 3-5 раз короче
 * 2. Вместо Map<String, Object> используем типизированные модели (User, Booking)
 * 3. RowMapper инкапсулирует логику маппинга
 * 4. JdbcTemplate управляет ресурсами автоматически
 * 5. Нет checked SQLException - Spring оборачивает в DataAccessException
 *
 * Тесты идентичны JdbcDemoTest, но используют Spring JDBC клиенты.
 * Это позволяет наглядно сравнить оба подхода.
 */
@DisplayName("Spring JDBC Demo Tests - Демонстрация JdbcTemplate и RowMapper")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SpringJdbcDemoTest {

    private static UserSpringClient userClient;
    private static BookingSpringClient bookingClient;

    private static int createdUserId;
    private static int createdBookingId;

    @BeforeAll
    static void setUp() {
        userClient = new UserSpringClient();
        bookingClient = new BookingSpringClient();

        System.out.println("=".repeat(80));
        System.out.println("SPRING JDBC DEMO - JdbcTemplate + RowMapper");
        System.out.println("=".repeat(80));
    }

    @AfterAll
    static void tearDown() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("✅ Spring JDBC тесты завершены");
        System.out.println("=".repeat(80));
    }

    // ==================== ТЕСТЫ ПОДКЛЮЧЕНИЯ ====================

    @Test
    @Order(1)
    @DisplayName("1. Проверка подключения через DataSource")
    void testDatabaseConnection() {
        System.out.println("\n📋 Тест: Проверка DataSource и JdbcTemplate");

        boolean isAvailable = DataSourceConfig.isDatabaseAvailable();

        assertThat(isAvailable)
                .as("БД должна быть доступна через DataSource")
                .isTrue();

        System.out.println("✅ DataSource настроен, JdbcTemplate работает");
    }

    // ==================== ТЕСТЫ SELECT ====================

    @Test
    @Order(2)
    @DisplayName("2. SELECT - Получение всех пользователей (List<User>)")
    void testGetAllUsers() {
        /*
         * Spring JDBC возвращает типизированный List<User>
         * вместо List<Map<String, Object>>
         *
         * Преимущества:
         * - user.getEmail() вместо user.get("email")
         * - Компилятор проверяет типы
         * - Автодополнение в IDE
         */
        System.out.println("\n📋 Тест: SELECT всех пользователей с RowMapper");

        List<User> users = userClient.getAllUsers();

        assertThat(users)
                .isNotEmpty()
                .hasSizeGreaterThanOrEqualTo(5);

        // Проверяем типизированный доступ к полям
        User firstUser = users.get(0);
        assertThat(firstUser.getEmail()).isNotBlank();
        assertThat(firstUser.getId()).isPositive();

        System.out.println("✅ Найдено пользователей: " + users.size());
        users.forEach(user ->
                System.out.println("   • ID: " + user.getId() +
                        " | Email: " + user.getEmail() +
                        " | Имя: " + user.getFirstName() + " " + user.getLastName())
        );
    }

    @Test
    @Order(3)
    @DisplayName("3. SELECT с WHERE - queryForObject()")
    void testGetUserById() {
        /*
         * queryForObject() - для получения одной записи
         * Автоматически обрабатывает случай "не найдено"
         */
        System.out.println("\n📋 Тест: queryForObject() для получения одной записи");

        User user = userClient.getUserById(1);

        assertThat(user)
                .isNotNull();
        assertThat(user.getEmail())
                .isNotBlank();

        System.out.println("✅ Найден: " + user.getEmail());
        System.out.println("   Полные данные: " + user);
    }

    @Test
    @Order(4)
    @DisplayName("4. SELECT - Обработка пустого результата")
    void testGetUserByIdNotFound() {
        /*
         * queryForObject() бросает EmptyResultDataAccessException
         * если запись не найдена. Мы ловим это и возвращаем null.
         */
        System.out.println("\n📋 Тест: Обработка EmptyResultDataAccessException");

        User user = userClient.getUserById(99999);

        assertThat(user).isNull();

        System.out.println("✅ Несуществующий пользователь корректно возвращает null");
    }

    // ==================== ТЕСТЫ INSERT ====================

    @Test
    @Order(5)
    @DisplayName("5. INSERT - Создание пользователя с KeyHolder")
    void testCreateUser() {
        /*
         * KeyHolder + GeneratedKeyHolder используются
         * для получения auto-generated ID после INSERT
         */
        System.out.println("\n📋 Тест: INSERT с KeyHolder для получения ID");

        String email = "spring.jdbc." + System.currentTimeMillis() + "@example.com";
        String firstName = "Spring";
        String lastName = "JdbcUser";

        createdUserId = userClient.createUser(email, firstName, lastName);

        assertThat(createdUserId).isGreaterThan(0);

        // Проверяем создание
        User created = userClient.getUserById(createdUserId);
        assertThat(created).isNotNull();
        assertThat(created.getEmail()).isEqualTo(email);
        assertThat(created.getFirstName()).isEqualTo(firstName);

        System.out.println("✅ Создан пользователь ID: " + createdUserId);
        System.out.println("   " + created);
    }

    @Test
    @Order(6)
    @DisplayName("6. INSERT - DataIntegrityViolationException при дубликате")
    void testCreateUserDuplicateEmail() {
        /*
         * Spring JDBC оборачивает SQLException в понятные исключения:
         * - DataIntegrityViolationException - нарушение constraints
         * - DuplicateKeyException - дубликат ключа
         * - DataAccessException - базовый класс
         *
         * Это RuntimeException, не нужно throws в сигнатуре!
         */
        System.out.println("\n📋 Тест: DataIntegrityViolationException при дубликате email");

        assertThatThrownBy(() ->
                userClient.createUser("john.doe@example.com", "Duplicate", "User")
        )
                .as("Должна быть ошибка при дублировании email")
                .isInstanceOf(org.springframework.dao.DataAccessException.class);

        System.out.println("✅ DataAccessException корректно выброшено");
    }

    // ==================== ТЕСТЫ JOIN ====================

    @Test
    @Order(7)
    @DisplayName("7. SELECT с JOIN - BookingWithUserRowMapper")
    void testGetUserBookingsWithJoin() {
        /*
         * Для JOIN используем отдельный RowMapper,
         * который маппит поля из обеих таблиц
         */
        System.out.println("\n📋 Тест: JOIN с отдельным RowMapper");

        List<Booking> bookings = bookingClient.getUserBookings(1);

        assertThat(bookings).isNotEmpty();

        // Проверяем что данные из обеих таблиц присутствуют
        Booking first = bookings.get(0);
        assertThat(first.getHotelName()).isNotBlank();     // из bookings
        assertThat(first.getUserEmail()).isNotBlank();     // из users (JOIN)

        System.out.println("✅ Найдено бронирований: " + bookings.size());
        bookings.forEach(b ->
                System.out.println("   • #" + b.getId() +
                        " | " + b.getHotelName() +
                        " | " + b.getCheckIn() + " - " + b.getCheckOut() +
                        " | " + b.getStatus() +
                        " | " + b.getTotalPrice() + " руб." +
                        " | User: " + b.getUserEmail())
        );
    }

    // ==================== ТЕСТЫ UPDATE ====================

    @Test
    @Order(8)
    @DisplayName("8. UPDATE - jdbcTemplate.update()")
    void testUpdateBookingStatus() {
        /*
         * jdbcTemplate.update() для INSERT/UPDATE/DELETE
         * Возвращает количество затронутых строк
         */
        System.out.println("\n📋 Тест: jdbcTemplate.update() для UPDATE");

        List<Booking> pendingBookings = bookingClient.getBookingsByStatus("PENDING");

        if (pendingBookings.isEmpty()) {
            System.out.println("⚠️ Нет PENDING бронирований, пропускаем");
            return;
        }

        int bookingId = pendingBookings.get(0).getId();
        System.out.println("   Бронирование ID: " + bookingId);

        boolean updated = bookingClient.updateBookingStatus(bookingId, "CONFIRMED");
        assertThat(updated).isTrue();

        Booking updatedBooking = bookingClient.getBookingById(bookingId);
        assertThat(updatedBooking.getStatus()).isEqualTo("CONFIRMED");

        // Возвращаем обратно
        bookingClient.updateBookingStatus(bookingId, "PENDING");

        System.out.println("✅ UPDATE выполнен успешно");
    }

    @Test
    @Order(9)
    @DisplayName("9. UPDATE - Несуществующая запись возвращает 0")
    void testUpdateNonExistentBooking() {
        System.out.println("\n📋 Тест: UPDATE несуществующей записи");

        boolean updated = bookingClient.updateBookingStatus(99999, "CONFIRMED");

        assertThat(updated).isFalse();

        System.out.println("✅ Корректно возвращает false когда запись не найдена");
    }

    // ==================== ТЕСТЫ DELETE ====================

    @Test
    @Order(10)
    @DisplayName("10. CRUD цикл - создание и удаление бронирования")
    void testCreateAndDeleteBooking() {
        System.out.println("\n📋 Тест: Полный CRUD цикл для Booking");

        // CREATE
        createdBookingId = bookingClient.createBooking(
                1,
                "Spring JDBC Test Hotel",
                LocalDate.now().plusDays(30),
                LocalDate.now().plusDays(35),
                new BigDecimal("25000.00"),
                "PENDING"
        );

        assertThat(createdBookingId).isGreaterThan(0);
        System.out.println("   ✅ CREATE: ID = " + createdBookingId);

        // READ
        Booking booking = bookingClient.getBookingById(createdBookingId);
        assertThat(booking).isNotNull();
        assertThat(booking.getHotelName()).isEqualTo("Spring JDBC Test Hotel");
        System.out.println("   ✅ READ: " + booking.getHotelName());

        // DELETE
        boolean deleted = bookingClient.deleteBooking(createdBookingId);
        assertThat(deleted).isTrue();
        System.out.println("   ✅ DELETE: успешно");

        // Verify deletion
        Booking deletedBooking = bookingClient.getBookingById(createdBookingId);
        assertThat(deletedBooking).isNull();
        System.out.println("   ✅ VERIFY: запись отсутствует");
    }

    @Test
    @Order(11)
    @DisplayName("11. DELETE - Удаление тестового пользователя")
    void testDeleteCreatedUser() {
        System.out.println("\n📋 Тест: Cleanup - удаление тестового пользователя");

        if (createdUserId == 0) {
            System.out.println("⚠️ Тестовый пользователь не создан");
            return;
        }

        boolean deleted = userClient.deleteUser(createdUserId);
        assertThat(deleted).isTrue();

        User deletedUser = userClient.getUserById(createdUserId);
        assertThat(deletedUser).isNull();

        System.out.println("✅ Пользователь ID=" + createdUserId + " удален");
    }

    // ==================== ДОПОЛНИТЕЛЬНЫЕ ТЕСТЫ ====================

    @Test
    @Order(12)
    @DisplayName("12. COUNT - queryForObject() со скалярным значением")
    void testCountOperations() {
        /*
         * queryForObject(sql, Integer.class) - для скалярных значений
         * Автоматическое преобразование результата в нужный тип
         */
        System.out.println("\n📋 Тест: queryForObject() для COUNT(*)");

        int userCount = userClient.countUsers();
        int bookingsCount = bookingClient.countUserBookings(1);

        assertThat(userCount).isGreaterThanOrEqualTo(5);
        assertThat(bookingsCount).isGreaterThanOrEqualTo(1);

        System.out.println("✅ Пользователей: " + userCount);
        System.out.println("✅ Бронирований у user #1: " + bookingsCount);
    }

    @Test
    @Order(13)
    @DisplayName("13. Фильтрация - query() с параметрами")
    void testFilterByStatus() {
        /*
         * query(sql, rowMapper, params...) - параметры передаются
         * как varargs, Spring автоматически подставляет их в плейсхолдеры
         */
        System.out.println("\n📋 Тест: query() с параметрами фильтрации");

        List<Booking> confirmed = bookingClient.getBookingsByStatus("CONFIRMED");
        List<Booking> pending = bookingClient.getBookingsByStatus("PENDING");

        System.out.println("✅ CONFIRMED: " + confirmed.size());
        System.out.println("✅ PENDING: " + pending.size());

        // Проверяем корректность фильтрации
        confirmed.forEach(b -> assertThat(b.getStatus()).isEqualTo("CONFIRMED"));
        pending.forEach(b -> assertThat(b.getStatus()).isEqualTo("PENDING"));
    }

    @Test
    @Order(14)
    @DisplayName("14. Сравнение: Типизированный доступ vs Map")
    void testTypeSafetyDemo() {
        /*
         * Демонстрация преимуществ типизированных моделей
         */
        System.out.println("\n📋 Демонстрация типобезопасности");

        User user = userClient.getUserById(1);

        // ✅ Spring JDBC + Model: Компилятор проверяет типы
        String email = user.getEmail();           // String
        Integer id = user.getId();                // Integer
        // user.getAge();  // Ошибка компиляции - метода нет!

        // ❌ Чистый JDBC + Map: Ошибки только в runtime
        // String email = (String) map.get("email");    // ClassCastException если не String
        // Integer id = (Integer) map.get("idd");       // null если опечатка в ключе

        System.out.println("✅ Типобезопасный доступ:");
        System.out.println("   ID: " + id + " (Integer)");
        System.out.println("   Email: " + email + " (String)");
        System.out.println("   Компилятор гарантирует корректность типов!");
    }
}
