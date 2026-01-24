package ru.bulgakov.db.nospring.jdbc;

import org.junit.jupiter.api.*;
import ru.bulgakov.db.nospring.jdbc.client.BookingDbClient;
import ru.bulgakov.db.nospring.jdbc.client.UserDbClient;
import ru.bulgakov.db.nospring.jdbc.util.DbConnectionManager;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

/**
 * Демонстрация работы с БД через JDBC в формате JUnit тестов
 *
 * Каждый тест демонстрирует отдельную операцию JDBC:
 * - SELECT (чтение данных)
 * - INSERT (создание записей)
 * - UPDATE (обновление)
 * - DELETE (удаление)
 * - JOIN (объединение таблиц)
 *
 * ВАЖНО: Тесты зависят от запущенной PostgreSQL БД!
 * Запустите: docker-compose up -d
 */
@DisplayName("JDBC Demo Tests - Демонстрация работы с БД")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class JdbcDemoTest {

    private static UserDbClient userClient;
    private static BookingDbClient bookingClient;

    // ID для тестов, которые создают и потом удаляют записи
    private static int createdUserId;
    private static int createdBookingId;

    @BeforeAll
    static void setUp() {
        userClient = new UserDbClient();
        bookingClient = new BookingDbClient();
    }

    // ==================== ТЕСТЫ ПОДКЛЮЧЕНИЯ ====================

    @Test
    @Order(1)
    @DisplayName("1. Проверка подключения к БД")
    void testDatabaseConnection() {
        /*
         * Первый шаг - убедиться, что БД доступна.
         * Это базовый smoke-тест для проверки инфраструктуры.
         */
        System.out.println("\n📋 Тест: Проверка подключения к PostgreSQL");

        boolean isAvailable = DbConnectionManager.isDatabaseAvailable();

        assertThat(isAvailable)
                .as("БД PostgreSQL должна быть доступна. Убедитесь что docker-compose up -d выполнен")
                .isTrue();

        System.out.println("✅ Подключение к БД успешно установлено");
    }

    // ==================== ТЕСТЫ SELECT ====================

    @Test
    @Order(2)
    @DisplayName("2. SELECT - Получение всех пользователей")
    void testGetAllUsers() throws SQLException {
        /*
         * Демонстрация: SELECT без WHERE
         * SQL: SELECT id, email, first_name, last_name, created_at FROM users ORDER BY id
         */
        System.out.println("\n📋 Тест: SELECT всех пользователей");

        List<Map<String, Object>> users = userClient.getAllUsers();

        assertThat(users)
                .as("В БД должны быть тестовые пользователи из init.sql")
                .isNotEmpty()
                .hasSizeGreaterThanOrEqualTo(5);

        System.out.println("✅ Найдено пользователей: " + users.size());
        users.forEach(user ->
                System.out.println("   • ID: " + user.get("id") +
                        " | Email: " + user.get("email") +
                        " | Имя: " + user.get("first_name") + " " + user.get("last_name"))
        );
    }

    @Test
    @Order(3)
    @DisplayName("3. SELECT с WHERE - Получение пользователя по ID")
    void testGetUserById() throws SQLException {
        /*
         * Демонстрация: Параметризованный SELECT с защитой от SQL-инъекций
         * SQL: SELECT ... FROM users WHERE id = ?
         *
         * PreparedStatement автоматически экранирует параметры,
         * предотвращая SQL-инъекции
         */
        System.out.println("\n📋 Тест: SELECT пользователя по ID (параметризованный запрос)");

        Map<String, Object> user = userClient.getUserById(1);

        assertThat(user)
                .as("Пользователь с ID=1 должен существовать")
                .isNotNull();

        assertThat(user.get("email"))
                .as("Email должен быть непустым")
                .isNotNull();

        System.out.println("✅ Найден пользователь: " + user.get("email"));
        System.out.println("   Данные: " + user);
    }

    @Test
    @Order(4)
    @DisplayName("4. SELECT с WHERE - Пользователь не найден")
    void testGetUserByIdNotFound() throws SQLException {
        /*
         * Демонстрация: Обработка случая когда запись не найдена
         * ResultSet.next() вернет false если нет записей
         */
        System.out.println("\n📋 Тест: SELECT несуществующего пользователя");

        Map<String, Object> user = userClient.getUserById(99999);

        assertThat(user)
                .as("Несуществующий пользователь должен возвращать null")
                .isNull();

        System.out.println("✅ Корректно обработан случай: пользователь не найден");
    }

    // ==================== ТЕСТЫ INSERT ====================

    @Test
    @Order(5)
    @DisplayName("5. INSERT - Создание нового пользователя")
    void testCreateUser() throws SQLException {
        /*
         * Демонстрация: INSERT с получением auto-generated ID
         * SQL: INSERT INTO users (...) VALUES (?, ?, ?)
         *
         * Statement.RETURN_GENERATED_KEYS позволяет получить
         * сгенерированный БД ID (SERIAL в PostgreSQL)
         */
        System.out.println("\n📋 Тест: INSERT нового пользователя");

        String email = "test.jdbc." + System.currentTimeMillis() + "@example.com";
        String firstName = "Test";
        String lastName = "JdbcUser";

        createdUserId = userClient.createUser(email, firstName, lastName);

        assertThat(createdUserId)
                .as("Должен вернуться сгенерированный ID")
                .isGreaterThan(0);

        // Проверяем что пользователь действительно создан
        Map<String, Object> createdUser = userClient.getUserById(createdUserId);
        assertThat(createdUser).isNotNull();
        assertThat(createdUser.get("email")).isEqualTo(email);

        System.out.println("✅ Пользователь создан с ID: " + createdUserId);
        System.out.println("   Email: " + email);
    }

    @Test
    @Order(6)
    @DisplayName("6. INSERT - Нарушение UNIQUE constraint")
    void testCreateUserDuplicateEmail() {
        /*
         * Демонстрация: Обработка ошибок БД
         * При попытке вставить дубликат email, PostgreSQL выбросит ошибку
         */
        System.out.println("\n📋 Тест: INSERT с дублирующимся email");

        // Пытаемся создать пользователя с существующим email
        assertThatThrownBy(() ->
                userClient.createUser("john.doe@example.com", "Duplicate", "User")
        )
                .as("Должна быть ошибка при дублировании email")
                .isInstanceOf(SQLException.class)
                .hasMessageContaining("duplicate key")
                .hasMessageContaining("email");

        System.out.println("✅ Корректно обработана ошибка уникальности email");
    }

    // ==================== ТЕСТЫ JOIN ====================

    @Test
    @Order(7)
    @DisplayName("7. SELECT с JOIN - Бронирования пользователя")
    void testGetUserBookingsWithJoin() throws SQLException {
        /*
         * Демонстрация: INNER JOIN двух таблиц
         * SQL: SELECT ... FROM bookings b INNER JOIN users u ON b.user_id = u.id WHERE u.id = ?
         *
         * JOIN позволяет получить данные из связанных таблиц одним запросом
         */
        System.out.println("\n📋 Тест: SELECT с JOIN (бронирования + пользователь)");

        List<Map<String, Object>> bookings = bookingClient.getUserBookings(1);

        assertThat(bookings)
                .as("У пользователя ID=1 должны быть бронирования")
                .isNotEmpty();

        // Проверяем что JOIN вернул данные из обеих таблиц
        Map<String, Object> firstBooking = bookings.get(0);
        assertThat(firstBooking).containsKey("hotel_name");      // из bookings
        assertThat(firstBooking).containsKey("user_email");      // из users (JOIN)

        System.out.println("✅ Найдено бронирований: " + bookings.size());
        bookings.forEach(booking ->
                System.out.println("   • #" + booking.get("booking_id") +
                        " | " + booking.get("hotel_name") +
                        " | " + booking.get("check_in") + " - " + booking.get("check_out") +
                        " | " + booking.get("status") +
                        " | " + booking.get("total_price") + " руб.")
        );
    }

    // ==================== ТЕСТЫ UPDATE ====================

    @Test
    @Order(8)
    @DisplayName("8. UPDATE - Изменение статуса бронирования")
    void testUpdateBookingStatus() throws SQLException {
        /*
         * Демонстрация: UPDATE запрос
         * SQL: UPDATE bookings SET status = ? WHERE id = ?
         *
         * executeUpdate() возвращает количество измененных строк
         */
        System.out.println("\n📋 Тест: UPDATE статуса бронирования");

        // Находим бронирование со статусом PENDING
        List<Map<String, Object>> pendingBookings = bookingClient.getBookingsByStatus("PENDING");

        if (pendingBookings.isEmpty()) {
            System.out.println("⚠️ Нет бронирований со статусом PENDING, пропускаем тест");
            return;
        }

        int bookingId = (int) pendingBookings.get(0).get("id");
        System.out.println("   Бронирование ID: " + bookingId + " (статус: PENDING)");

        // Обновляем статус
        boolean updated = bookingClient.updateBookingStatus(bookingId, "CONFIRMED");

        assertThat(updated)
                .as("Обновление должно быть успешным")
                .isTrue();

        // Проверяем что статус изменился
        Map<String, Object> updatedBooking = bookingClient.getBookingById(bookingId);
        assertThat(updatedBooking.get("status")).isEqualTo("CONFIRMED");

        // Возвращаем обратно для идемпотентности тестов
        bookingClient.updateBookingStatus(bookingId, "PENDING");

        System.out.println("✅ Статус обновлен: PENDING -> CONFIRMED -> PENDING");
    }

    @Test
    @Order(9)
    @DisplayName("9. UPDATE - Несуществующая запись")
    void testUpdateNonExistentBooking() throws SQLException {
        /*
         * Демонстрация: UPDATE когда запись не найдена
         * executeUpdate() вернет 0 если ни одна строка не обновлена
         */
        System.out.println("\n📋 Тест: UPDATE несуществующего бронирования");

        boolean updated = bookingClient.updateBookingStatus(99999, "CONFIRMED");

        assertThat(updated)
                .as("Обновление несуществующей записи должно вернуть false")
                .isFalse();

        System.out.println("✅ Корректно обработан случай: запись не найдена");
    }

    // ==================== ТЕСТЫ DELETE ====================

    @Test
    @Order(10)
    @DisplayName("10. INSERT + DELETE - Создание и удаление бронирования")
    void testCreateAndDeleteBooking() throws SQLException {
        /*
         * Демонстрация: Полный CRUD цикл
         * 1. INSERT - создаем запись
         * 2. SELECT - проверяем создание
         * 3. DELETE - удаляем запись
         * 4. SELECT - проверяем удаление
         */
        System.out.println("\n📋 Тест: CREATE и DELETE бронирования");

        // 1. Создаем бронирование
        createdBookingId = bookingClient.createBooking(
                1,                                          // user_id
                "Test Hotel for Deletion",                  // hotel_name
                LocalDate.now().plusDays(30),              // check_in
                LocalDate.now().plusDays(35),              // check_out
                new BigDecimal("15000.00"),                 // total_price
                "PENDING"                                   // status
        );

        assertThat(createdBookingId).isGreaterThan(0);
        System.out.println("   ✅ Создано бронирование ID: " + createdBookingId);

        // 2. Проверяем что запись существует
        Map<String, Object> booking = bookingClient.getBookingById(createdBookingId);
        assertThat(booking).isNotNull();
        assertThat(booking.get("hotel_name")).isEqualTo("Test Hotel for Deletion");

        // 3. Удаляем
        boolean deleted = bookingClient.deleteBooking(createdBookingId);
        assertThat(deleted).isTrue();
        System.out.println("   ✅ Бронирование удалено");

        // 4. Проверяем что запись удалена
        Map<String, Object> deletedBooking = bookingClient.getBookingById(createdBookingId);
        assertThat(deletedBooking).isNull();
        System.out.println("   ✅ Подтверждено: запись отсутствует в БД");
    }

    @Test
    @Order(11)
    @DisplayName("11. DELETE - Удаление созданного тестового пользователя")
    void testDeleteCreatedUser() throws SQLException {
        /*
         * Cleanup: Удаляем пользователя созданного в тесте #5
         */
        System.out.println("\n📋 Тест: DELETE тестового пользователя");

        if (createdUserId == 0) {
            System.out.println("⚠️ Тестовый пользователь не был создан, пропускаем");
            return;
        }

        boolean deleted = userClient.deleteUser(createdUserId);

        assertThat(deleted)
                .as("Пользователь должен быть удален")
                .isTrue();

        // Проверяем удаление
        Map<String, Object> deletedUser = userClient.getUserById(createdUserId);
        assertThat(deletedUser).isNull();

        System.out.println("✅ Тестовый пользователь ID=" + createdUserId + " удален");
    }

    // ==================== ДОПОЛНИТЕЛЬНЫЕ ТЕСТЫ ====================

    @Test
    @Order(12)
    @DisplayName("12. COUNT - Подсчет записей")
    void testCountOperations() throws SQLException {
        /*
         * Демонстрация: Агрегатные функции (COUNT)
         * SQL: SELECT COUNT(*) FROM users
         */
        System.out.println("\n📋 Тест: COUNT запросы");

        int userCount = userClient.countUsers();
        int user1BookingsCount = bookingClient.countUserBookings(1);

        assertThat(userCount).isGreaterThanOrEqualTo(5);
        assertThat(user1BookingsCount).isGreaterThanOrEqualTo(1);

        System.out.println("✅ Всего пользователей: " + userCount);
        System.out.println("✅ Бронирований у пользователя #1: " + user1BookingsCount);
    }

    @Test
    @Order(13)
    @DisplayName("13. Фильтрация по статусу")
    void testFilterByStatus() throws SQLException {
        /*
         * Демонстрация: WHERE с текстовым параметром
         */
        System.out.println("\n📋 Тест: Фильтрация бронирований по статусу");

        List<Map<String, Object>> confirmedBookings = bookingClient.getBookingsByStatus("CONFIRMED");
        List<Map<String, Object>> pendingBookings = bookingClient.getBookingsByStatus("PENDING");

        System.out.println("✅ CONFIRMED бронирований: " + confirmedBookings.size());
        System.out.println("✅ PENDING бронирований: " + pendingBookings.size());

        // Проверяем что все записи имеют правильный статус
        confirmedBookings.forEach(b ->
                assertThat(b.get("status")).isEqualTo("CONFIRMED")
        );
    }
}
