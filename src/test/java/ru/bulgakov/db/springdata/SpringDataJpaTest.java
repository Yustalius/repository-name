package ru.bulgakov.db.springdata;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;
import ru.bulgakov.db.springdata.entity.UserEntity;
import ru.bulgakov.db.springdata.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Демонстрация Spring Data JPA.
 *
 * Spring Data JPA автоматически генерирует реализацию репозиториев!
 * Мы только объявляем интерфейс - Spring делает всю работу.
 */
@SpringBootTest(classes = DatabaseConfig.class)
@DisplayName("Spring Data JPA Demo")
public class SpringDataJpaTest {

    @Autowired
    private UserRepository userRepository;

    @Nested
    @DisplayName("Базовые CRUD операции")
    class CrudOperationsTest {

        @Test
        @DisplayName("findAll() - получение всех записей")
        void testFindAll() {
            List<UserEntity> users = userRepository.findAll();

            assertThat(users).isNotEmpty();
            System.out.println("Найдено пользователей: " + users.size());
            users.forEach(u -> System.out.println("  - " + u.getEmail()));
        }

        @Test
        @DisplayName("findById() - поиск по ID")
        void testFindById() {
            Optional<UserEntity> user = userRepository.findById(1);

            assertThat(user).isPresent();
            System.out.println("Найден: " + user.get().getFirstName());
        }

        @Test
        @DisplayName("count() - подсчет записей")
        void testCount() {
            long count = userRepository.count();

            assertThat(count).isGreaterThan(0);
            System.out.println("Всего пользователей: " + count);
        }

        @Test
        @DisplayName("existsById() - проверка существования")
        void testExistsById() {
            boolean exists = userRepository.existsById(1);
            boolean notExists = userRepository.existsById(99999);

            assertThat(exists).isTrue();
            assertThat(notExists).isFalse();
        }

        @Test
        @Transactional
        @Rollback
        @DisplayName("save() - создание новой записи")
        void testSave() {
            // Arrange
            UserEntity newUser = UserEntity.builder()
                    .email("new.user@test.com")
                    .firstName("New")
                    .lastName("User")
                    .createdAt(LocalDateTime.now())
                    .build();

            // Act
            UserEntity saved = userRepository.save(newUser);

            // Assert
            assertThat(saved.getId()).isNotNull();
            System.out.println("Создан пользователь с ID: " + saved.getId());

            // Verify in DB
            Optional<UserEntity> found = userRepository.findById(saved.getId());
            assertThat(found).isPresent();
            assertThat(found.get().getEmail()).isEqualTo("new.user@test.com");
        }

        @Test
        @Transactional
        @Rollback
        @DisplayName("save() - обновление существующей записи")
        void testUpdate() {
            // Arrange - получаем существующего пользователя
            UserEntity user = userRepository.findById(1).orElseThrow();
            String originalName = user.getFirstName();

            // Act - меняем имя
            user.setFirstName("UpdatedName");
            userRepository.save(user);

            // Assert
            UserEntity updated = userRepository.findById(1).orElseThrow();
            assertThat(updated.getFirstName()).isEqualTo("UpdatedName");
            System.out.println("Имя изменено: " + originalName + " -> " + updated.getFirstName());
        }

        @Test
        @Transactional
        @Rollback
        @DisplayName("delete() - удаление записи")
        void testDelete() {
            // Arrange - создаем пользователя для удаления
            UserEntity toDelete = userRepository.save(UserEntity.builder()
                    .email("to.delete@test.com")
                    .firstName("ToDelete")
                    .lastName("User")
                    .build());
            Integer id = toDelete.getId();

            // Act
            userRepository.delete(toDelete);

            // Assert
            assertThat(userRepository.findById(id)).isEmpty();
            System.out.println("Пользователь удален");
        }
    }

    // ==========================================================================
    // QUERY METHODS - магия Spring Data
    // ==========================================================================

    @Nested
    @DisplayName("Query Methods - автогенерация запросов")
    class QueryMethodsTest {

        @Test
        @DisplayName("findByEmail() - поиск по полю")
        void testFindByEmail() {
            Optional<UserEntity> user = userRepository.findByEmail("john.doe@example.com");

            assertThat(user).isPresent();
            assertThat(user.get().getFirstName()).isEqualTo("John");
        }

        @Test
        @DisplayName("findByFirstNameAndLastName() - поиск по нескольким полям")
        void testFindByFirstNameAndLastName() {
            Optional<UserEntity> user = userRepository.findByFirstNameAndLastName("John", "Doe");

            assertThat(user).isPresent();
            System.out.println("Найден: " + user.get().getEmail());
        }

        @Test
        @DisplayName("findByFirstNameContaining() - поиск с LIKE")
        void testFindByFirstNameContaining() {
            List<UserEntity> users = userRepository.findByFirstNameContaining("a");

            assertThat(users).isNotEmpty();
            System.out.println("Пользователи с 'a' в имени:");
            users.forEach(u -> System.out.println("  - " + u.getFirstName()));
        }

        @Test
        @DisplayName("findAllByOrderByLastNameAsc() - сортировка")
        void testFindAllOrderBy() {
            List<UserEntity> users = userRepository.findAllByOrderByLastNameAsc();

            assertThat(users).isNotEmpty();
            System.out.println("Пользователи отсортированы по фамилии:");
            users.forEach(u -> System.out.println("  - " + u.getLastName() + ", " + u.getFirstName()));

            // Проверяем сортировку
            for (int i = 1; i < users.size(); i++) {
                assertThat(users.get(i).getLastName())
                        .isGreaterThanOrEqualTo(users.get(i - 1).getLastName());
            }
        }

        @Test
        @DisplayName("existsByEmail() - проверка существования по полю")
        void testExistsByEmail() {
            boolean exists = userRepository.existsByEmail("john.doe@example.com");
            boolean notExists = userRepository.existsByEmail("nonexistent@test.com");

            assertThat(exists).isTrue();
            assertThat(notExists).isFalse();
        }
    }

    // ==========================================================================
    // @QUERY - кастомные запросы
    // ==========================================================================

    @Nested
    @DisplayName("@Query - кастомные JPQL/SQL запросы")
    class CustomQueryTest {

        @Test
        @DisplayName("searchByName() - JPQL с параметром")
        void testSearchByName() {
            List<UserEntity> users = userRepository.searchByName("John");

            assertThat(users).isNotEmpty();
            System.out.println("Поиск по 'John':");
            users.forEach(u -> System.out.println("  - " + u.getFirstName() + " " + u.getLastName()));
        }

        @Test
        @DisplayName("findByEmailDomain() - Native SQL запрос")
        void testFindByEmailDomain() {
            List<UserEntity> users = userRepository.findByEmailDomain("example.com");

            assertThat(users).isNotEmpty();
            System.out.println("Пользователи с @example.com:");
            users.forEach(u -> System.out.println("  - " + u.getEmail()));
        }
    }
}
