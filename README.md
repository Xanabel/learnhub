# LearnHub — Learning Management System

LearnHub — учебная REST-платформа для управления онлайн-курсами, пользователями, уроками, домашними заданиями и проверкой знаний.

Проект демонстрирует многослойную архитектуру Spring Boot, работу с Hibernate/JPA и PostgreSQL, валидацию данных и автоматическое тестирование.

## Технологии

- Java 25
- Spring Boot 4.0.10
- Spring Web MVC
- Spring Data JPA
- Hibernate ORM
- Jakarta Bean Validation
- PostgreSQL 18
- Maven и Maven Wrapper
- JUnit 5
- Mockito
- Spring Boot Test
- Docker и Docker Compose
- GitHub Actions

Сторонние Java-зависимости перечислены в `pom.xml` и загружаются Maven автоматически. Отдельная ручная установка Hibernate, JUnit и других Java-библиотек не требуется.

## Функциональность

### Пользователи и профили

- Создание, просмотр, изменение и удаление пользователей.
- Поддержка ролей `STUDENT`, `TEACHER`, `ADMIN`.
- Управление профилями пользователей.
- Проверка уникальности email.

### Курсы и учебные материалы

- Создание и управление категориями.
- Создание, просмотр, редактирование и удаление курсов.
- Назначение преподавателя.
- Добавление модулей и уроков.
- Управление тегами курсов.
- Использование связей JPA между сущностями.

### Запись студентов на курсы

- Запись студента на курс.
- Проверка повторной записи.
- Отписка студента от курса.
- Просмотр студентов курса.
- Просмотр курсов конкретного студента.

### Домашние задания

- Создание и управление заданиями.
- Установка срока сдачи.
- Отправка решений студентами.
- Запрет повторной отправки решения одного задания.
- Просмотр отправленных работ.
- Выставление оценки и комментария преподавателем.

### Тестирование знаний

- Создание тестов.
- Добавление вопросов и вариантов ответов.
- Прохождение теста студентом.
- Автоматическая проверка ответов.
- Подсчёт правильных ответов и итогового процента.
- Определение успешности прохождения.
- Сохранение результатов в PostgreSQL.
- Получение результатов по студенту и тесту.

### Отзывы и теги

- Добавление отзывов на курсы.
- Оценка курсов от 1 до 5.
- Проверка повторных отзывов.
- Добавление и удаление тегов.
- Связывание курсов с несколькими тегами.

## Архитектура проекта

Приложение построено по многослойной архитектуре.

Основные пакеты находятся в `src/main/java/com/example/learnhub/`.

| Пакет | Назначение |
|---|---|
| `entity` | JPA-сущности, поля и связи |
| `repository` | Spring Data JPA и запросы к PostgreSQL |
| `service` | Бизнес-логика и преобразование данных |
| `controller` | REST API и обработка HTTP-запросов |
| `exception` | Централизованная обработка ошибок |
| `config` | Инициализация демонстрационных данных |

Контроллеры принимают HTTP-запросы, сервисы выполняют бизнес-логику, репозитории обеспечивают доступ к данным, а Hibernate управляет отображением объектов Java на таблицы PostgreSQL.

## Модель данных

В LearnHub реализованы **16 JPA-сущностей**:

1. `User` — пользователь.
2. `Profile` — профиль пользователя.
3. `Category` — категория курса.
4. `Course` — учебный курс.
5. `Module` — модуль курса.
6. `Lesson` — урок.
7. `Enrollment` — запись студента на курс.
8. `Assignment` — домашнее задание.
9. `Submission` — решение задания.
10. `Quiz` — тест.
11. `Question` — вопрос теста.
12. `AnswerOption` — вариант ответа.
13. `QuizSubmission` — результат прохождения теста.
14. `QuizAnswer` — выбранный студентом ответ.
15. `CourseReview` — отзыв на курс.
16. `Tag` — тег курса.

Hibernate создаёт 16 таблиц сущностей и промежуточную таблицу `course_tags`.

Всего в базе данных **17 таблиц**.

### Связи между сущностями

В проекте реализованы основные типы JPA-связей:

- **OneToOne:** `User` и `Profile`.
- **OneToMany:** `Course` и `Module`.
- **OneToMany:** `Module` и `Lesson`.
- **ManyToOne:** `Course` и `Category`.
- **ManyToOne:** `Course` и `User` (преподаватель).
- **ManyToOne:** `Submission` и `Assignment`.
- **ManyToMany:** `Course` и `Tag`.

Связь `Course` и `Tag` реализована через таблицу `course_tags`.

Сущность `Enrollment` связывает студентов и курсы, позволяя хранить информацию о регистрации на курс.

Для связанных коллекций используется ленивая загрузка JPA. Работа со связанными объектами организована через репозитории и сервисный слой с учётом транзакций.

## Быстрый запуск через Docker Compose

Рекомендуемый способ запуска LearnHub — **Docker Compose**.

### Требования

Необходимо установить:

- Docker Desktop.
- Git — для получения проекта из GitHub.

Java, Maven и PostgreSQL отдельно устанавливать не требуется, поскольку сборка и запуск происходят внутри Docker.

### 1. Получение проекта

Клонируйте репозиторий:

```bash
git clone https://github.com/Xanabel/learnhub.git
```

Перейдите в папку проекта:

```bash
cd learnhub
```

### 2. Настройка переменных окружения

В корне проекта создайте `.env` на основе `.env.example`.

Пример:

```dotenv
DB_NAME=learnhub_db
DB_USER=learnhub_user
DB_PASSWORD=YOUR_LOCAL_PASSWORD
```

Замените `YOUR_LOCAL_PASSWORD` своим паролем PostgreSQL.

**Файл `.env` не должен публиковаться в GitHub.**

Если база уже создавалась ранее, пароль в `.env` должен соответствовать паролю существующего пользователя PostgreSQL.

### 3. Сборка и запуск

Из корневой папки проекта выполните:

```bash
docker compose up -d --build
```

Проверьте состояние контейнеров:

```bash
docker compose ps
```

Ожидаемые сервисы:

- `learnhub-app` — приложение Spring Boot.
- `learnhub-postgres` — база данных PostgreSQL.

### 4. Проверка приложения

После запуска REST API доступен по адресу:

`http://localhost:8080/api`

Например:

```bash
curl http://localhost:8080/api/courses
```

### Порты

| Сервис | Порт |
|---|---|
| Spring Boot | `localhost:8080` |
| PostgreSQL внутри Docker | `5432` |
| PostgreSQL на компьютере | `localhost:5434` |

Данные PostgreSQL сохраняются в именованном Docker-томе `learnhub_pgdata`.

### Просмотр логов

```bash
docker compose logs --tail=100 app
```

### Остановка контейнеров

```bash
docker compose down
```

При обычной остановке данные сохраняются в Docker-томе.

**Не используйте `docker compose down -v`, если хотите сохранить данные базы.**

## Профили конфигурации

В LearnHub предусмотрены профили `dev`, `test` и `demo`.

### Основные файлы

- `src/main/resources/application.properties` — общие настройки приложения.
- `src/main/resources/application-dev.properties` — конфигурация локальной разработки.
- `src/test/resources/application-test.properties` — конфигурация интеграционных тестов.
- `DemoDataInitializer.java` — автоматическое создание демонстрационных записей при включённом профиле `demo`.

Профиль `dev` используется по умолчанию, если другой профиль не указан.

### Переменные окружения

| Переменная | Назначение |
|---|---|
| `DB_PASSWORD` | Пароль пользователя PostgreSQL |
| `DB_USER` | Пользователь PostgreSQL |
| `DB_URL` | JDBC-адрес для локального профиля `dev` |
| `SPRING_PROFILES_ACTIVE` | Активные профили Spring Boot |

Секретные данные не должны храниться непосредственно в Java-коде или публиковаться в репозитории.

## Локальный запуск без Docker

Для локального запуска необходимы:

- JDK 25.
- PostgreSQL.
- Maven Wrapper, включённый в проект.

### Настройка PostgreSQL

Создайте базу данных:

`learnhub_db`

Создайте пользователя:

`learnhub_user`

Предоставьте пользователю необходимые права для работы с базой.

По умолчанию локальный профиль `dev` использует:

```text
jdbc:postgresql://localhost:5433/learnhub_db
```

При необходимости адрес можно изменить через переменную окружения `DB_URL`.

### Запуск в Windows CMD

Если JDK 25 находится в `C:\Program Files\Java\jdk-25`, выполните:

```cmd
set "JAVA_HOME=C:\Program Files\Java\jdk-25"
```

Укажите пароль PostgreSQL:

```cmd
set /p "DB_PASSWORD=PostgreSQL password: "
```

Запустите приложение:

```cmd
mvnw.cmd spring-boot:run
```

Команда `set /p` отображает вводимые символы. Не публикуйте пароль или скриншоты с ним.

### Запуск в Linux/macOS

После настройки Java 25 и переменных окружения:

```bash
./mvnw spring-boot:run
```

## Автоматическое заполнение демонстрационными данными

В проекте реализован класс:

`config/DemoDataInitializer.java`

Он используется для подготовки демонстрационной базы и активируется только при включённом профиле `demo`.

### Какие данные создаются

**Пользователи:**

- Ivan Petrov — `STUDENT`.
- Anna Smirnova — `TEACHER`.
- Petr Sidorov — `STUDENT`.

**Категория:** Programming.

**Курс:** Java Fundamentals.

**Модуль:** Introduction to Java.

**Урок:** Hello World in Java.

**Домашнее задание:** Write Your First Java Program.

**Решение:** работа студента Petr Sidorov с оценкой 95/100.

**Тест:** Java Basics Test.

**Результат тестирования:** 100%, тест пройден.

**Теги:**

- Java.
- Programming.
- Beginner.

**Отзыв:** Petr Sidorov, рейтинг 5/5.

### Запуск демо-режима

После запуска Docker Compose можно выполнить:

```bash
docker compose run --rm --no-deps -e SPRING_PROFILES_ACTIVE=dev,demo app --spring.main.web-application-type=none
```

Команда запускает временный экземпляр LearnHub и выполняет автоматическое заполнение базы.

Для новой пустой базы ожидается сообщение:

```text
LearnHub demo data created successfully.
```

При повторном запуске:

```text
Existing database detected. Demo data skipped.
```

Инициализатор проверяет наличие пользователей и категорий. Если база уже содержит эти записи, повторное заполнение пропускается.

**Важно:** автоматическое заполнение предназначено для новой пустой базы. Оно не дополняет произвольно частично заполненные базы.

### Проверка демонстрационных данных

Например, количество пользователей можно проверить командой:

```bash
docker compose exec -T db psql -U learnhub_user -d learnhub_db -c "SELECT COUNT(*) FROM users;"
```

В новой демонстрационной базе ожидаются три пользователя.

## REST API

Все маршруты начинаются с префикса `/api`.

Формат передачи данных — JSON.

### Пользователи и профили

| HTTP-метод | Эндпойнт | Назначение |
|---|---|---|
| GET | `/api/users` | Получить пользователей |
| POST | `/api/users` | Создать пользователя |
| GET | `/api/users/{id}` | Получить пользователя |
| PUT | `/api/users/{id}` | Обновить пользователя |
| DELETE | `/api/users/{id}` | Удалить пользователя |
| GET | `/api/users/{userId}/profile` | Получить профиль |
| POST | `/api/users/{userId}/profile` | Создать профиль |
| PUT | `/api/users/{userId}/profile` | Изменить профиль |
| DELETE | `/api/users/{userId}/profile` | Удалить профиль |

### Категории и курсы

| HTTP-метод | Эндпойнт | Назначение |
|---|---|---|
| GET | `/api/categories` | Список категорий |
| POST | `/api/categories` | Создание категории |
| GET | `/api/categories/{id}` | Получение категории |
| PUT | `/api/categories/{id}` | Изменение категории |
| DELETE | `/api/categories/{id}` | Удаление категории |
| GET | `/api/courses` | Список курсов |
| POST | `/api/courses` | Создание курса |
| GET | `/api/courses/{id}` | Получение курса |
| PUT | `/api/courses/{id}` | Изменение курса |
| DELETE | `/api/courses/{id}` | Удаление курса |

### Модули и уроки

| HTTP-метод | Эндпойнт | Назначение |
|---|---|---|
| GET | `/api/courses/{courseId}/modules` | Модули курса |
| POST | `/api/courses/{courseId}/modules` | Создать модуль |
| GET | `/api/modules/{id}` | Получить модуль |
| PUT | `/api/modules/{id}` | Обновить модуль |
| DELETE | `/api/modules/{id}` | Удалить модуль |
| GET | `/api/modules/{moduleId}/lessons` | Уроки модуля |
| POST | `/api/modules/{moduleId}/lessons` | Создать урок |
| GET | `/api/lessons/{id}` | Получить урок |
| PUT | `/api/lessons/{id}` | Обновить урок |
| DELETE | `/api/lessons/{id}` | Удалить урок |

### Запись на курс

| HTTP-метод | Эндпойнт | Назначение |
|---|---|---|
| POST | `/api/courses/{courseId}/enrollments` | Записать студента |
| GET | `/api/courses/{courseId}/enrollments` | Список записей на курс |
| GET | `/api/students/{studentId}/enrollments` | Курсы студента |
| DELETE | `/api/courses/{courseId}/enrollments/{studentId}` | Отписать студента |

Пример тела запроса записи на курс:

```json
{
  "studentId": 3
}
```

### Домашние задания

| HTTP-метод | Эндпойнт | Назначение |
|---|---|---|
| GET | `/api/courses/{courseId}/assignments` | Задания курса |
| POST | `/api/courses/{courseId}/assignments` | Создать задание |
| GET | `/api/assignments/{id}` | Получить задание |
| PUT | `/api/assignments/{id}` | Изменить задание |
| DELETE | `/api/assignments/{id}` | Удалить задание |

### Решения и оценивание

| HTTP-метод | Эндпойнт | Назначение |
|---|---|---|
| POST | `/api/assignments/{assignmentId}/submissions` | Отправить решение |
| GET | `/api/assignments/{assignmentId}/submissions` | Решения задания |
| GET | `/api/students/{studentId}/submissions` | Решения студента |
| GET | `/api/submissions/{id}` | Получить решение |
| PUT | `/api/submissions/{id}/grade` | Выставить оценку |

Пример отправки решения:

```json
{
  "studentId": 3,
  "content": "public class Main { }"
}
```

Пример оценивания:

```json
{
  "teacherId": 2,
  "score": 95,
  "feedback": "Excellent work!"
}
```

### Тесты и викторины

| HTTP-метод | Эндпойнт | Назначение |
|---|---|---|
| GET | `/api/modules/{moduleId}/quizzes` | Тесты модуля |
| POST | `/api/modules/{moduleId}/quizzes` | Создать тест |
| GET | `/api/quizzes/{id}` | Получить тест |
| PUT | `/api/quizzes/{id}` | Изменить тест |
| DELETE | `/api/quizzes/{id}` | Удалить тест |
| GET | `/api/quizzes/{quizId}/questions` | Вопросы теста |
| POST | `/api/quizzes/{quizId}/questions` | Добавить вопрос |
| GET | `/api/questions/{id}` | Получить вопрос |
| PUT | `/api/questions/{id}` | Изменить вопрос |
| DELETE | `/api/questions/{id}` | Удалить вопрос |
| GET | `/api/questions/{questionId}/options` | Варианты ответа |
| POST | `/api/questions/{questionId}/options` | Добавить вариант |
| GET | `/api/answer-options/{id}` | Получить вариант ответа |
| PUT | `/api/answer-options/{id}` | Изменить вариант |
| DELETE | `/api/answer-options/{id}` | Удалить вариант |
| GET | `/api/quizzes/{quizId}/take` | Получить тест для прохождения |
| POST | `/api/quizzes/{quizId}/submit` | Отправить ответы |
| GET | `/api/quiz-submissions/{id}` | Получить результат |
| GET | `/api/students/{studentId}/quiz-results` | Результаты студента |
| GET | `/api/quizzes/{quizId}/results` | Результаты теста |

Пример прохождения теста:

```json
{
  "studentId": 3,
  "answers": [
    {
      "questionId": 1,
      "optionId": 1
    }
  ]
}
```

Для выбора варианта ответа используется поле `optionId`.

Результаты определённого теста доступны через:

```http
GET /api/quizzes/{quizId}/results
```

### Отзывы

| HTTP-метод | Эндпойнт | Назначение |
|---|---|---|
| POST | `/api/courses/{courseId}/reviews` | Добавить отзыв |
| GET | `/api/courses/{courseId}/reviews` | Отзывы курса |
| GET | `/api/students/{studentId}/reviews` | Отзывы студента |
| GET | `/api/reviews/{id}` | Получить отзыв |
| PUT | `/api/reviews/{id}` | Изменить отзыв |
| DELETE | `/api/reviews/{id}?studentId={studentId}` | Удалить отзыв |

### Теги

| HTTP-метод | Эндпойнт | Назначение |
|---|---|---|
| GET | `/api/tags` | Получить все теги |
| POST | `/api/tags` | Создать тег |
| GET | `/api/tags/{id}` | Получить тег |
| PUT | `/api/tags/{id}` | Изменить тег |
| DELETE | `/api/tags/{id}` | Удалить тег |
| GET | `/api/courses/{courseId}/tags` | Теги курса |
| POST | `/api/courses/{courseId}/tags/{tagId}` | Добавить тег курсу |
| DELETE | `/api/courses/{courseId}/tags/{tagId}` | Удалить тег курса |
| GET | `/api/tags/{tagId}/courses` | Курсы по тегу |

## Валидация и обработка ошибок

LearnHub использует Jakarta Bean Validation для проверки входящих данных.

Применяются аннотации:

- `@Valid`
- `@NotNull`
- `@NotBlank`
- `@Email`
- `@Min`
- `@Max`
- `@Positive`
- `@Future`

Централизованная обработка исключений реализована в `GlobalExceptionHandler` через Spring `@RestControllerAdvice`.

Основные HTTP-статусы:

| Статус | Значение |
|---|---|
| `200 OK` | Успешная операция |
| `201 Created` | Ресурс создан |
| `204 No Content` | Успешное удаление |
| `400 Bad Request` | Некорректные данные |
| `403 Forbidden` | Операция запрещена бизнес-правилами |
| `404 Not Found` | Ресурс не найден |
| `409 Conflict` | Конфликт или повторная запись |

Формат JSON-ошибки включает поля:

- `timestamp`
- `status`
- `error`
- `message`
- `path`

## Автоматические тесты

В проекте реализованы **22 автоматических теста**.

### Модульные тесты

`EnrollmentServiceTest` — 8 тестов.

Проверяет бизнес-логику записи студентов на курсы.

`SubmissionServiceTest` — 8 тестов.

Проверяет бизнес-логику отправки и оценивания домашних заданий.

### Интеграционные тесты

`LearnHubJpaIntegrationTest` — 6 тестов.

Используется Spring Boot Test и настоящая база PostgreSQL.

Проверяются сохранение и получение данных, работа репозиториев и связи JPA.

### Дополнительные интеграционные CRUD-тесты

LearnHubCrudIntegrationTest — 4 теста:

- Обновление курса и проверка сохранённых изменений.
- Удаление записи на курс без удаления студента и курса.
- Каскадное удаление модулей и уроков.
- Проверка orphanRemoval при удалении урока из модуля.

### Тестовая база данных

Интеграционные тесты используют отдельную базу:

`learnhub_test_db`

Настройки:

`src/test/resources/application-test.properties`

Адрес базы по умолчанию:

```text
jdbc:postgresql://localhost:5433/learnhub_test_db
```

Режим Hibernate:

```properties
spring.jpa.hibernate.ddl-auto=create-drop
```

**Не используйте рабочую базу данных для интеграционных тестов.** Режим `create-drop` создаёт и удаляет тестовую схему.

### Запуск тестов

Windows CMD:

```cmd
mvnw.cmd clean verify
```

Linux/macOS:

```bash
./mvnw clean verify
```

Для интеграционных тестов PostgreSQL должен быть доступен, а переменная окружения `DB_PASSWORD` — настроена.

Последний локальный результат проверки:

```text
Tests run: 22, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS
```

## CI — GitHub Actions

В проекте создан workflow:

`.github/workflows/ci.yml`

Он предназначен для автоматической проверки проекта на GitHub.

Основные действия:

1. Получение исходного кода.
2. Настройка Java 25.
3. Запуск временного PostgreSQL 18.
4. Подготовка тестовых переменных окружения.
5. Выполнение Maven-команды `clean verify`.

Workflow запускается при:

- `push`;
- `pull_request`;
- ручном запуске через GitHub Actions.

После публикации репозитория необходимо убедиться, что workflow успешно выполняется во вкладке **Actions**.

## Проверка демонстрационного сценария

После заполнения пустой базы данными можно проверить REST API.

### Пользователи

```http
GET http://localhost:8080/api/users
```

### Курсы

```http
GET http://localhost:8080/api/courses
```

### Модули курса

```http
GET http://localhost:8080/api/courses/1/modules
```

### Записи студентов

```http
GET http://localhost:8080/api/courses/1/enrollments
```

### Теги курса

```http
GET http://localhost:8080/api/courses/1/tags
```

### Отзывы о курсе

```http
GET http://localhost:8080/api/courses/1/reviews
```

### Результаты тестирования

```http
GET http://localhost:8080/api/students/3/quiz-results
```

Идентификаторы `1` и `3` приведены для новой демонстрационной базы. В существующих базах значения могут отличаться.

Для создания и изменения данных можно использовать Postman или другой REST-клиент.

## Текущие ограничения

LearnHub является учебным проектом и не предназначен для эксплуатации в качестве полноценной коммерческой платформы без дополнительной доработки.

- Аутентификация и авторизация через Spring Security не реализованы.
- Идентификаторы пользователей в некоторых запросах передаются клиентом.
- Проверки ролей в бизнес-логике не заменяют полноценную проверку личности пользователя.
- Административные методы тестирования не защищены системой авторизации.
- Пользовательский веб-интерфейс отсутствует.
- Взаимодействие с системой осуществляется через REST API.
- Демонстрационное заполнение рассчитано на пустую базу.
- Для управления изменениями схемы используется Hibernate `ddl-auto`; Flyway или Liquibase не подключены.

## Публикация проекта на GitHub

В репозитории должны находиться:

- Исходный Java-код.
- Автоматические тесты.
- `pom.xml`.
- Maven Wrapper.
- `Dockerfile`.
- `compose.yaml`.
- `.dockerignore`.
- `.gitignore`.
- `.env.example`.
- `.github/workflows/ci.yml`.
- `README.md`.

### Файлы, которые нельзя публиковать

- `.env` с настоящими паролями.
- Резервные копии PostgreSQL (`*.dump`).
- Папка `target/`.
- Служебные файлы IntelliJ IDEA.
- Личные ключи, токены и другие секреты.

Перед отправкой проекта необходимо проверить отсутствие секретов как в текущих файлах, так и в истории Git.

## Назначение проекта

LearnHub разработан для практического освоения:

- Java и Spring Boot.
- Многослойной архитектуры приложений.
- Проектирования реляционных баз данных.
- Spring Data JPA и Hibernate.
- Связей OneToOne, OneToMany, ManyToOne и ManyToMany.
- Разработки REST API.
- Валидации данных и обработки ошибок.
- Модульного и интеграционного тестирования.
- Docker Compose.
- Автоматизации сборки через GitHub Actions.

Проект демонстрирует полный учебный цикл: **создание курса → запись студента → обучение → отправка домашнего задания → оценивание → прохождение теста → сохранение результатов**.