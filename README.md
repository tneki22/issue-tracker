## Issue Tracker (Журнал багов)

Простой **REST-бэкенд на Spring Boot** для лабораторной работы по предмету «Интернет‑приложения».  
Реализованы сущности `Issue`, `Project`, `User`, `Comment`, `Attachment`, базовые операции с багами, фильтрация и миграции БД через Liquibase.

### Технологии

- **Java 17**
- **Spring Boot 3** (Web, Data JPA, Validation)
- **H2** (по умолчанию, in-memory)  
- **PostgreSQL** (опционально, через профиль)
- **Liquibase** (миграции схемы)

---

## Как запустить (H2, самый простой вариант)

Требуется установленный **JDK 17+** и **Maven**.

1. Открыть терминал в папке `issue-tracker`.
2. Собрать и запустить приложение:

   ```bash
   mvn spring-boot:run
   ```

3. Приложение поднимется на `http://localhost:8383`.
4. Консоль H2 (если нужно посмотреть таблицы):
   - URL: `http://localhost:8383/h2-console`
   - JDBC URL: `jdbc:h2:mem:issuetracker`
   - User: `sa`, Password: пусто

При запуске Liquibase создаст таблицы `projects`, `users`, `issues`, `comments`, `attachments`.

---

## Работа с PostgreSQL (опционально)

Если хотите использовать **PostgreSQL** вместо H2:

1. Создайте базу данных, например:

   ```sql
   CREATE DATABASE issue_tracker;
   ```

2. Отредактируйте файл `src/main/resources/application-postgres.yaml` под свои логин/пароль.
3. Запустите приложение с профилем `postgres`:

   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=postgres
   ```

Liquibase применит те же миграции и создаст таблицы в PostgreSQL.

---

## Основные сущности

- **Project**
  - `id`, `name`, `code`, `description`.
- **User**
  - `id`, `username`, `fullName`, `email`.
- **Issue**
  - `id`, `title`, `description`
  - `status` (`OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`)
  - `priority` (`LOW`, `MEDIUM`, `HIGH`)
  - `progress` (0–100)
  - связи: `project`, `reporter` (автор), `assignee` (исполнитель), `comments`, `attachments`.
- **Comment**
  - `id`, `text`, `createdAt`, `issue`, `author`.
- **Attachment**
  - `id`, `fileName`, `contentType`, `url`, `issue`.

---

## REST API (основные эндпойнты)

### Статусы и приоритеты

- **Статусы задачи (`IssueStatus`)**, которые можно передавать в `PUT /api/issues/{id}/status` (поле `status`):
  - `OPEN`
  - `IN_PROGRESS`
  - `RESOLVED`
  - `CLOSED`
- Регистр не важен (`open`, `Open` и т.п. тоже принимаются, внутри приводится к верхнему регистру).

### Project

- **Создать проект**
  - `POST /api/projects`
  - Пример тела:
    ```json
    {
      "name": "Main Project",
      "code": "MAIN",
      "description": "Test project"
    }
    ```
- **Список проектов**: `GET /api/projects`
- **Получить проект по id**: `GET /api/projects/{id}`

### User

- **Создать пользователя**
  - `POST /api/users`
  - Тело:
    ```json
    {
      "username": "ivan",
      "fullName": "Ivan Ivanov",
      "email": "ivan@example.com"
    }
    ```
- **Список пользователей**: `GET /api/users`
- **Получить пользователя**: `GET /api/users/{id}`

### Issue (баги)

- **Создать баг**
  - `POST /api/issues`
  - Тело:
    ```json
    {
      "title": "Ошибка логина",
      "description": "Падает 500 при входе",
      "projectId": 1,
      "reporterId": 1,
      "assigneeId": 2,
      "priority": "HIGH",
      "progress": 0
    }
    ```
  - Статус по умолчанию: `OPEN`.

- **Получить баг по id**: `GET /api/issues/{id}`

- **Список багов с фильтрацией**
  - `GET /api/issues`
  - Параметры (все опциональные):
    - `status` — фильтр по статусу (`OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`)
    - `projectId` — по проекту
    - `assigneeId` — по исполнителю
    - `text` — поиск по заголовку/описанию (substring, регистр не важен)
  - Примеры:
    - `GET /api/issues?status=OPEN`
    - `GET /api/issues?projectId=1`
    - `GET /api/issues?assigneeId=2`
    - `GET /api/issues?text=логин`

- **Обновить баг (title/description/priority/progress)**
  - `PUT /api/issues/{id}`
  - Тело:
    ```json
    {
      "title": "Ошибка логина (обновлено)",
      "description": "Подробнее описание",
      "priority": "MEDIUM",
      "progress": 50
    }
    ```

- **Назначить исполнителя**
  - `PUT /api/issues/{id}/assign`
  - Тело:
    ```json
    {
      "assigneeId": 2
    }
    ```

- **Сменить статус**
  - `PUT /api/issues/{id}/status`
  - Тело:
    ```json
    {
      "status": "IN_PROGRESS"
    }
    ```

- **Удалить баг**
  - `DELETE /api/issues/{id}`

### Comment

- **Добавить комментарий к багу**
  - `POST /api/issues/{issueId}/comments`
  - Тело:
    ```json
    {
      "authorId": 1,
      "text": "Проверил, воспроизводится"
    }
    ```
- **Список комментариев к багу**
  - `GET /api/issues/{issueId}/comments`

### Attachment

- **Добавить вложение (метаданные)**
  - `POST /api/issues/{issueId}/attachments`
  - Тело:
    ```json
    {
      "fileName": "error-log.txt",
      "contentType": "text/plain",
      "url": "http://example.com/error-log.txt"
    }
    ```
- **Список вложений**
  - `GET /api/issues/{issueId}/attachments`

---

## Валидация и ошибки

- Используется `spring-boot-starter-validation` и аннотации `@NotBlank`, `@NotNull`, `@Size`, `@Email`, `@Min`, `@Max` на DTO.
- Глобальный обработчик (`GlobalExceptionHandler`) возвращает JSON вида:
  ```json
  {
    "timestamp": "2025-01-01T12:00:00",
    "message": "Validation failed",
    "details": [
      "title: must not be blank"
    ]
  }
  ```

---

## Тесты и демонстрация

- В проекте есть простой тест `IssueTrackerApplicationTests` с проверкой старта контекста Spring Boot.
- Скриншоты для отчёта:
  - создание проекта в Postman:  
    ![Создание проекта](images/create-project.png)
  - создание бага:  
    ![Создание бага](images/post-issue.png)
  - смена статуса бага:  
    ![Смена статуса](images/change-status.png)
  - список пользователей:  
    ![Список пользователей](images/get-users.png)
  - фильтрация задач по проекту (пример 1):  
    ![Фильтр по проекту 1](images/filter-by-project-ID-1.png)
  - фильтрация задач по проекту (пример 2):  
    ![Фильтр по проекту 2](images/filter-by-project-ID-2.png)
  - таблицы в H2-консоли:  
    ![Таблицы H2 (1)](images/h2-console-tables1.png)  
    ![Таблицы H2 (2)](images/h2-console-tables2.png)
  - таблицы `projects` и `issues` в H2:  
    ![Таблица projects](images/h2-projects-table.png)  
    ![Таблица issues](images/h2-issues-table.png)
