package ru.bulgakov.db.springdata.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.bulgakov.db.springdata.entity.UserEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Integer> {

    // ==========================================================================
    // БАЗОВЫЕ CRUD ОПЕРАЦИИ (наследуются от JpaRepository):
    // ==========================================================================
    // save(entity)      - сохранить/обновить
    // findById(id)      - найти по ID
    // findAll()         - получить все
    // delete(entity)    - удалить
    // deleteById(id)    - удалить по ID
    // count()           - подсчитать
    // existsById(id)    - проверить существование

    // ==========================================================================
    // QUERY METHODS - Spring генерирует SQL по имени метода
    // ==========================================================================

    // findBy + ИмяПоля -> SELECT * FROM users WHERE email = ?
    Optional<UserEntity> findByEmail(String email);

    Optional<UserEntity> findByLastName(String lastName);

    // findBy + ИмяПоля + And + ИмяПоля -> WHERE first_name = ? AND last_name = ?
    Optional<UserEntity> findByFirstNameAndLastName(String firstName, String lastName);

    // findBy + ИмяПоля + Containing -> WHERE first_name LIKE '%value%'
    List<UserEntity> findByFirstNameContaining(String namePart);

    // findBy + ИмяПоля + OrderBy -> ORDER BY last_name ASC
    List<UserEntity> findAllByOrderByLastNameAsc();

    // exists + By + ИмяПоля -> SELECT EXISTS(SELECT 1 FROM users WHERE email = ?)
    boolean existsByEmail(String email);

    // ==========================================================================
    // @QUERY - кастомные JPQL запросы
    // ==========================================================================

    @Query("SELECT u FROM UserEntity u WHERE u.firstName LIKE %:name% OR u.lastName LIKE %:name%")
    List<UserEntity> searchByName(@Param("name") String name);

    // Native SQL запрос
    @Query(value = "SELECT * FROM users WHERE email LIKE %:domain", nativeQuery = true)
    List<UserEntity> findByEmailDomain(@Param("domain") String domain);
}
