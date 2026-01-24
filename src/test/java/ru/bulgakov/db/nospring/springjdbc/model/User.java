package ru.bulgakov.db.nospring.springjdbc.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Модель пользователя
 *
 * В Spring JDBC вместо Map<String, Object> используем типизированные модели.
 * Преимущества:
 * - Типобезопасность (компилятор проверяет типы)
 * - Автодополнение в IDE
 * - Легче рефакторить
 * - Понятнее код
 *
 * Lombok аннотации:
 * @Data - генерирует getters, setters, equals, hashCode, toString
 * @Builder - паттерн Builder для создания объектов
 * @NoArgsConstructor - конструктор без аргументов (нужен для маппинга)
 * @AllArgsConstructor - конструктор со всеми аргументами
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private Integer id;
    private String email;
    private String firstName;
    private String lastName;
    private LocalDateTime createdAt;
}
