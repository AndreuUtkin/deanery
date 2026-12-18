# Аналитическая платформа «Деканат»

Бэк-офис деканата для **аналитического мониторинга успеваемости**, назначения и учёта
**курсовых проектов** и работы с **академическими задолженностями**.

Учебный проект на платформе **Jmix 2.8.6** (Spring Boot 3.5, Java 21, PostgreSQL 16, Vaadin Flow).

![Главное окно](docs/screenshots/02-main.png)

## Модель данных (Вариант 8)

`AcademicGroup`, `StudentCard`, `Discipline`, `Curriculum`, `Grade`, `CourseProject`,
`ProjectAssignment`, `DebtList`, `ExamSchedule`, `AcademicLeave` (+ `CalendarEvent` для календаря).

## Возможности

- **Справочники**: учебные группы, дисциплины, студенты, пользователи.
- **Учёт оценок** и **вычисляемый средний балл** студента (без хранения в БД).
- **Ведомость** по группе/дисциплине/семестру в виде таблицы (DataGrid).
- **Курсовые проекты**: назначение, руководитель, срок сдачи, статус, оценка.
- **Экзамены** с **автоматическим созданием события в календаре** при назначении.
- **Учёт задолженностей**: выявление по неудовлетворительным оценкам и незащищённым курсовым.
- **PDF-отчёт по задолженностям** (OpenPDF, поддержка кириллицы).
- **Разграничение доступа** (Spring Security + Jmix), миграции схемы (Liquibase).
- **Доступ по строкам (row-level)**: преподаватель видит только свои дисциплины, оценки и экзамены; студент — только свои данные.

## Технологии

| Технология | Версия |
|---|---|
| Jmix | 2.8.6 |
| Spring Boot | 3.5.16 |
| Java | 21 (LTS) |
| PostgreSQL | 16 |
| Vaadin Flow | 24.x |
| EclipseLink | 4.0.6 |
| OpenPDF | 1.3.43 |
| Gradle | 8.14.3 |

## Запуск

Требуются **JDK 21** и **Docker** (для PostgreSQL) либо PostgreSQL на `localhost:5433`.

```bash
# поднимет контейнер PostgreSQL (5433), создаст БД deanery и запустит приложение
./run.sh
```

Приложение: <http://localhost:8080> — логин **admin / admin**.

Запуск вручную:

```bash
docker run -d --name jmix-postgres -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_USER=postgres -p 5433:5432 postgres:16
./gradlew bootRun
```

> Параметры подключения — в `src/main/resources/application.properties`.
> Схема БД создаётся автоматически через Liquibase при старте.

## Скриншоты

| Студенты (средний балл) | Ведомость |
|---|---|
| ![Студенты](docs/screenshots/03-students.png) | ![Ведомость](docs/screenshots/10-vedomost.png) |

| Календарь событий | Задолженности + PDF |
|---|---|
| ![Календарь](docs/screenshots/09-calendar.png) | ![Задолженности](docs/screenshots/08-debts.png) |

## Документация

- **Отчёт по ГОСТ 7.32-2017**: `docs/ОТЧЁТ_Деканат.docx`, `docs/report.html`, `docs/ОТЧЁТ.md`
- **Диаграммы** (PlantUML + PNG/SVG): `docs/diagrams/` — ERD, классы, компоненты, последовательности, use case, activity
- **Скриншоты**: `docs/screenshots/`
- **Глоссарий** и описание классов/таблиц — в отчёте (разделы 7–8, приложение Б)

## Структура проекта

```
src/main/java/com/deanery/
├─ DeaneryApplication.java     # точка входа
├─ DemoDataInitializer.java    # демонстрационные данные
├─ entity/                     # BaseEntity + 10 сущностей + перечисления
├─ service/                    # GPA, Exam, CourseWork, Debt, Calendar, PDF
├─ security/                   # роли, DatabaseUserRepository
└─ view/                       # экраны (CRUD, ведомость, календарь)

src/main/resources/
├─ application.properties
├─ com/deanery/menu.xml
├─ com/deanery/messages.properties
├─ com/deanery/liquibase/      # миграции схемы
└─ fonts/                      # шрифты DejaVu (кириллица в PDF)
```

---
Учётные записи (демо):

| Логин | Пароль | Роль | Доступ |
|---|---|---|---|
| `admin` | `admin` | Administrator | полный доступ + управление пользователями |
| `dean` | `dean` | Декан | учебные данные и отчёты (без пользователей) |
| `teacher` | `teacher` | Преподаватель | просмотр данных, выставление оценок |
| `student` | `student` | Студент | только просмотр учебных данных |
