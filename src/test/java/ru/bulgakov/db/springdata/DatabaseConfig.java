package ru.bulgakov.db.springdata;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.domain.EntityScan;

/**
 * Конфигурация Spring Data JPA для тестов.
 *
 * Этот класс служит точкой входа для Spring в тестах.
 * Spring автоматически найдет его и использует для конфигурации контекста.
 */
@SpringBootConfiguration
@TestConfiguration
@EnableAutoConfiguration
@ComponentScan(basePackages = "ru.bulgakov.db.springdata")
@EnableJpaRepositories(basePackages = "ru.bulgakov.db.springdata.repository")
@EntityScan(basePackages = "ru.bulgakov.db.springdata.entity")
public class DatabaseConfig {
    // Пустой класс - вся магия в аннотациях
    // Spring Boot Auto-Configuration создаст:
    // - DataSource (из application.yaml)
    // - EntityManagerFactory (для JPA/Hibernate)
    // - TransactionManager (для @Transactional)
}
