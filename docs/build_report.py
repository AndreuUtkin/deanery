#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Генератор отчёта по проекту «Деканат» (Вариант 8) по ГОСТ 7.32-2017.
Формирует: ОТЧЁТ.md, report.html, ОТЧЁТ_Деканат.docx.
"""
import base64
import html as _html
import os

from docx import Document
from docx.shared import Pt, Cm, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

BASE = "/home/user/deanery"
DOCS = f"{BASE}/docs"
DIAG = f"{DOCS}/diagrams"
SHOTS = f"{DOCS}/screenshots"
OUT_MD = f"{DOCS}/ОТЧЁТ.md"
OUT_HTML = f"{DOCS}/report.html"
OUT_DOCX = f"{DOCS}/ОТЧЁТ_Деканат.docx"

B = []
def h1(t): B.append(("h1", t))
def h2(t): B.append(("h2", t))
def h3(t): B.append(("h3", t))
def p(t=""): B.append(("p", t))
def ul(items): B.append(("ul", items))
def ol(items): B.append(("ol", items))
def code(text): B.append(("code", text))
def img(path, caption=""): B.append(("img", (path, caption)))
def table(headers, rows, caption=""): B.append(("table", (headers, rows, caption)))
def note(t): B.append(("note", t))
def titlepage(lines): B.append(("titlepage", lines))
def toc(): B.append(("toc", None))
def pagebreak(): B.append(("pagebreak", None))

titlepage([
    "МИНИСТЕРСТВО НАУКИ И ВЫСШЕГО ОБРАЗОВАНИЯ РОССИЙСКОЙ ФЕДЕРАЦИИ",
    "____________________________________________________",
    "(наименование образовательной организации)",
    "",
    "Кафедра _______________________________________",
    "",
    "",
    "ОТЧЁТ",
    "о выполнении практической (лабораторной) работы",
    "Вариант 8. Аналитическая платформа для мониторинга успеваемости",
    "и курсовой подготовки (Деканат)",
    "",
    "Выполнил(а): студент(ка) группы __________",
    "__________________________________________",
    "(Ф.И.О.)",
    "",
    "Проверил(а): ______________________________",
    "",
    "",
    "________________ 2026 г.",
])
pagebreak()

h1("РЕФЕРАТ")
p("Отчёт описывает разработку бэк-офисного сервиса деканата, агрегирующего данные об "
  "успеваемости, поддерживающего назначение курсовых проектов и автоматическое формирование "
  "отчётов по задолженностям. Реализовано на платформе Jmix 2.8.6 (Spring Boot 3.5, Java 21, "
  "PostgreSQL 16, Vaadin Flow).")
p("Ключевые слова: Jmix, Spring Boot, Java, PostgreSQL, Vaadin Flow, ORM, Liquibase, "
  "вычисляемый атрибут, средний балл, ведомость, задолженность, курсовой проект, календарь, PDF.")
p("__ABSTRACT_STATS__")
ol([
    "Создать вычисляемый атрибут «Средний балл» в сущности StudentCard (пересчёт при изменении оценок).",
    "Создать экран с DataGrid и группировкой для ведомости по группе (строки — студенты, столбцы — дисциплины).",
    "Настроить генерацию сводного PDF-отчёта «Отчёт по задолженностям» с группировкой по группам и дисциплинам.",
    "Реализовать автоматическое создание события в календаре при выставлении даты экзамена.",
])

h1("ВВЕДЕНИЕ")
p("Учёт успеваемости и академических задолженностей — одна из ключевых задач деканата. "
  "Ручная обработка ведомостей и курсовых проектов трудоёмка и подвержена ошибкам, а "
  "своевременное выявление задолженностей напрямую влияет на качество учебного процесса.")
p("В настоящей работе разработано приложение «Деканат», автоматизирующее ведение справочников, "
  "учёт оценок, назначение курсовых проектов, составление расписания экзаменов и формирование "
  "отчётности по задолженностям. Модель данных соответствует варианту 8 (10 сущностей).")

# ------------------------------------------------------------------ 1
h1("1 Технологический стек и архитектура")
h2("1.1 Технологический стек")
table(
    ["Технология", "Версия", "Роль в проекте"],
    [
        ["Jmix", "2.8.6", "ORM-обвязка, UI-кит, безопасность, миграции, вычисляемые атрибуты"],
        ["Spring Boot", "3.5.16", "Контейнер, автоконфигурация, транзакции"],
        ["Java", "21 (LTS)", "Язык разработки"],
        ["PostgreSQL", "16", "Реляционная СУБД"],
        ["Vaadin Flow", "24.x", "Веб-интерфейс"],
        ["EclipseLink", "4.0.6", "JPA-провайдер (ORM)"],
        ["Liquibase", "—", "Версионирование схемы БД"],
        ["OpenPDF", "1.3.43", "Генерация PDF-отчёта"],
        ["Gradle", "8.14.3", "Система сборки"],
    ],
    caption="Технологический стек",
)
h2("1.2 Архитектура")
p("Приложение построено по многослойной схеме: слой представления (Flow UI), слой бизнес-логики "
  "(сервисы), слой доступа к данным (Jmix DataManager), слой хранения (PostgreSQL, Liquibase) и "
  "слой безопасности (Spring Security + Jmix).")
img(f"{DIAG}/Architecture.png", "Компонентная диаграмма приложения")

# ------------------------------------------------------------------ 2
h1("2 Модель данных")
h2("2.1 Диаграмма «сущность — связь»")
p("Модель данных соответствует варианту 8 и включает десять предметных сущностей; "
  "дополнительно используются сущности CalendarEvent (календарь) и User (аутентификация). "
  "Все сущности наследуют аудитные поля от BaseEntity.")
img(f"{DIAG}/ERD_Деканат.png", "ERD предметной области (нотация «вороньи лапки»)")
h2("2.2 Сущности и назначение")
table(
    ["№", "Сущность", "Таблица", "Назначение", "Ключевые поля"],
    [
        ["1", "AcademicGroup", "ACADEMIC_GROUP", "Учебная группа", "name, enrollmentYear, curator"],
        ["2", "StudentCard", "STUDENT_CARD", "Студенческая карточка", "group, user (учётная запись), ФИО, scholarship, benefits, averageGrade (вычисляемый)"],
        ["3", "Discipline", "DISCIPLINE", "Дисциплина", "name, department, workload, semester, teacher (учётная запись)"],
        ["4", "Curriculum", "CURRICULUM", "Учебный план", "group, discipline, semester"],
        ["5", "Grade", "GRADE", "Оценка/экзамен", "student, discipline, score, gradeDate"],
        ["6", "CourseProject", "COURSE_PROJECT", "Курсовой проект", "topic, discipline, requirements (файл)"],
        ["7", "ProjectAssignment", "PROJECT_ASSIGNMENT", "Назначение проекта", "student, courseProject, status"],
        ["8", "DebtList", "DEBT_LIST", "Список должников", "student, discipline, detectedDate, resolved"],
        ["9", "ExamSchedule", "EXAM_SCHEDULE", "Расписание экзаменов", "discipline, group, examDate, examTime, room, teacher"],
        ["10", "AcademicLeave", "ACADEMIC_LEAVE", "Академический отпуск", "student, reason, startDate, endDate"],
    ],
    caption="Предметные сущности (Вариант 8)",
)
p("Основные связи: группа 1—* студенты; группа 1—* учебный план; дисциплина 1—* учебный план; "
  "студент 1—* оценки; дисциплина 1—* оценки; дисциплина 1—* курсовые; студент и курсовой проект "
  "связаны через назначения (many-to-many с атрибутом status); студент 1—* задолженности; "
  "студент 1—* академические отпуска; экзамен 0..1—0..1 событие календаря.")
h2("2.3 Базовый класс и вычисляемый атрибут")
p("Класс BaseEntity (@MappedSuperclass, @JmixEntity) добавляет UUID-идентификатор, версию и "
  "аудитные поля. В сущности StudentCard реализован вычисляемый атрибут «Средний балл».")
code("""@OneToMany(mappedBy = "student")
private List<Grade> grades;

@JmixProperty
@DependsOnProperties({"grades"})
public Double getAverageGrade() {
    if (grades == null || grades.isEmpty()) return null;
    int sum = 0, count = 0;
    for (Grade g : grades) {
        if (g.getScore() != null) { sum += g.getScore(); count++; }
    }
    return count == 0 ? null : (double) sum / count;
}""")
note("Аннотация @JmixProperty помечает атрибут как неперсистентный (вычисляемый), а "
     "@DependsOnProperties указывает зависимость от коллекции оценок — при её изменении "
     "значение пересчитывается. @JmixEntity обязательна и на @MappedSuperclass-классе.")

# ------------------------------------------------------------------ 3
h1("3 Диаграммы классов")
img(f"{DIAG}/Domain_Classes.png", "Диаграмма классов предметной области")
img(f"{DIAG}/Service_Classes.png", "Диаграмма классов сервисов")

# ------------------------------------------------------------------ 4
h1("4 Реализация ключевых задач")
h2("4.1 Вычисляемый атрибут «Средний балл»")
p("Средний балл вычисляется в сущности StudentCard (см. п. 2.3) и выводится в списке студентов "
  "отдельной колонкой. Значение пересчитывается по коллекции оценок при загрузке карточки.")
img(f"{SHOTS}/03-students.png", "Список студентов с колонкой «Средний балл»")

h2("4.2 Ведомость с группировкой")
p("Экран «Ведомость» отображает успеваемость группы в виде матрицы: строки — студенты, "
  "столбцы — дисциплины учебного плана; в ячейках — баллы. Столбцы строятся динамически по "
  "дисциплинам выбранной группы (и семестра).")
code("""// Дисциплины учебного плана группы
for (Curriculum c : curriculaOf(group, semester))
    disciplines.put(c.getDiscipline().getId(), c.getDiscipline());

// Оценки (студент, дисциплина) -> балл
scoreByKey.put(studentId + ":" + disciplineId, grade.getScore());

// Динамические столбцы: имя студента + по одному на дисциплину
vedomostGrid.removeAllColumns();
vedomostGrid.addColumn(VedomostRow::getStudentName).setHeader("Студент").setFrozen(true);
for (Discipline d : disciplines.values())
    vedomostGrid.addColumn(row -> row.getScore(d.getId())).setHeader(d.getName());""")
img(f"{SHOTS}/10-vedomost.png", "Ведомость: строки — студенты, столбцы — дисциплины")

h2("4.3 Сводный PDF-отчёт по задолженностям")
p("Отчёт формируется сервисом DebtReportService (OpenPDF) и группируется по учебным группам и "
  "дисциплинам. Для кириллицы используется встроенный шрифт DejaVu Sans.")
code("""Map<String, Map<String, List<DebtList>>> grouped = debts.stream()
    .collect(Collectors.groupingBy(
        d -> d.getStudent().getGroup().getName(),      // группа
        LinkedHashMap::new,
        Collectors.groupingBy(
            d -> d.getDiscipline().getName(),          // дисциплина
            LinkedHashMap::new, Collectors.toList())));""")
img(f"{DIAG}/Sequence_Debt_PDF.png", "Последовательность формирования PDF-отчёта")
img(f"{SHOTS}/v8-debts-report-1.png", "Сформированный PDF-отчёт по задолженностям")

h2("4.4 Автоматическое событие календаря при выставлении даты экзамена")
p("При сохранении расписания экзамена сервис ExamScheduleService создаёт (или обновляет) событие "
  "календаря: начало — из даты и времени экзамена, окончание — +1 ч 30 мин.")
code("""public void syncCalendarEvent(ExamSchedule exam) {
    if (exam.getExamDate() == null) return;
    LocalTime time = exam.getExamTime() != null ? exam.getExamTime() : LocalTime.of(9, 0);
    LocalDateTime start = LocalDateTime.of(exam.getExamDate(), time);
    LocalDateTime end = start.plusHours(1).plusMinutes(30);
    CalendarEvent event = exam.getCalendarEvent();
    if (event == null) {
        event = calendarService.createEvent(title, desc, start, end,
                    CalendarEventType.EXAM, exam.getGroup(), exam.getDiscipline());
        exam.setCalendarEvent(event);
    } else {
        calendarService.updateEvent(event, title, desc, start, end);
    }
}""")
img(f"{DIAG}/Sequence_Exam_Calendar.png", "Последовательность «Экзамен — событие календаря»")
img(f"{SHOTS}/09-calendar.png", "Календарь: события, созданные по экзаменам")

# ------------------------------------------------------------------ 5
h1("5 Пользовательский интерфейс")
p("Интерфейс реализован на Flow UI: каждый экран — XML-дескриптор и Java-класс; навигация — "
  "через боковое меню.")
img(f"{DIAG}/UseCases.png", "Диаграмма вариантов использования")
img(f"{SHOTS}/01-login.png", "Страница входа")
img(f"{SHOTS}/02-main.png", "Главное окно с меню")
img(f"{SHOTS}/11-groups.png", "Справочник учебных групп")
img(f"{SHOTS}/05-grades.png", "Учёт оценок")
img(f"{SHOTS}/14-courseprojects.png", "Курсовые проекты")
img(f"{SHOTS}/15-assignments.png", "Назначения курсовых проектов")
img(f"{SHOTS}/07-exams.png", "Расписание экзаменов")
img(f"{SHOTS}/16-leaves.png", "Академические отпуска")
img(f"{SHOTS}/08-debts.png", "Список должников с кнопкой «Отчёт PDF»")

# ------------------------------------------------------------------ 6
h1("6 Разграничение доступа")
p("Аутентификация построена на Spring Security и Jmix. Пользователи хранятся в таблице USER_ "
  "(сущность User реализует JmixUserDetails). Доступ к данным ограничивается ролевой моделью: "
  "ресурсные роли задают права на сущности/экраны, а роли уровня строк (row-level) фильтруют "
  "набор видимых записей.")
h2("6.1 Учётные записи")
table(["Логин", "Пароль", "Роль", "Доступ"], [
    ["admin", "admin", "Administrator", "Полный доступ + управление пользователями"],
    ["dean", "dean", "Декан", "Учебные данные и отчёты (без раздела «Пользователи»)"],
    ["teacher", "teacher", "Преподаватель", "Только свои дисциплины, оценки, экзамены"],
    ["student", "student", "Студент", "Только свои данные (просмотр)"],
], caption="Демонстрационные учётные записи")
h2("6.2 Роли и права")
table(["Роль", "Тип", "Назначение"], [
    ["Administrator (system-full-access)", "ресурсная", "Полный доступ ко всем сущностям, экранам и меню"],
    ["Декан (dean)", "ресурсная", "Полный доступ к учебным данным; экраны User.* запрещены"],
    ["Преподаватель (teacher)", "ресурсная", "Просмотр данных; изменение — только оценки (Grade)"],
    ["Студент (student)", "ресурсная", "Только чтение учебных данных"],
    ["Преподаватель: только свои предметы", "row-level", "Фильтрация строк по текущему пользователю"],
    ["Студент: только свои данные", "row-level", "Фильтрация строк по текущему пользователю"],
    ["UI: минимальный доступ (ui-minimal)", "ресурсная", "Вход и главное окно"],
], caption="Роли приложения")
h2("6.3 Доступ по строкам (row-level)")
p("Связи «пользователь ↔ данные»: StudentCard.user — учётная запись студента, "
  "Discipline.teacher — преподаватель дисциплины. На их основе роли уровня строк (Jmix "
  "@JpqlRowLevelPolicy) автоматически добавляют условие выборки.")
table(["Роль", "Сущность", "Условие (JPQL)"], [
    ["Студент", "StudentCard", "{E}.user.username = :current_user_username"],
    ["Студент", "Grade", "{E}.student.user.username = :current_user_username"],
    ["Студент", "ExamSchedule", "группа студента (подзапрос по StudentCard)"],
    ["Студент", "Discipline / Curriculum", "дисциплины учебного плана группы студента"],
    ["Преподаватель", "Discipline", "{E}.teacher.username = :current_user_username"],
    ["Преподаватель", "Grade", "{E}.discipline.teacher.username = :current_user_username"],
    ["Преподаватель", "ExamSchedule / CourseProject / DebtList", "{E}.discipline.teacher.username = :current_user_username"],
    ["Преподаватель", "StudentCard / AcademicGroup", "группы, где преподаватель ведёт дисциплины"],
], caption="Правила доступа по строкам")
p("Проверено на демонстрационных данных: преподаватель видит 3 свои дисциплины, 10 оценок и "
  "2 экзамена; студент видит только свои оценки, дисциплины и экзамены своей группы.")
h2("6.4 Результат ограничений (скриншоты)")
img(f"{SHOTS}/rls-teacher-disciplines.png", "Преподаватель: видны только свои дисциплины")
img(f"{SHOTS}/rls-teacher-grades.png", "Преподаватель: только оценки по своим дисциплинам")
img(f"{SHOTS}/rls-student-grades.png", "Студент: только свои оценки")
img(f"{SHOTS}/rls-student-students.png", "Студент: в списке студентов — только он сам")

# ------------------------------------------------------------------ 7
h1("7 Описание классов")
h2("7.1 Точка входа и инициализация")
table(["Класс", "Стереотип", "Назначение", "Ключевые элементы"], [
    ["DeaneryApplication", "@SpringBootApplication", "Точка входа; конфигурация UI и источника данных",
     "@Theme(\"jmix-lumo\"), @Push, @PWA, бины DataSource (префикс main.datasource)"],
    ["DemoDataInitializer", "@Component", "Демонстрационные данные при первом запуске",
     "onApplicationStarted(); создаёт данные через сервисы (календарь, задолженности)"],
], caption="Классы точки входа")
h2("7.2 Пакет com.deanery.entity — предметная область")
table(["Класс", "Тип", "Назначение", "Ключевые элементы"], [
    ["BaseEntity", "abstract @MappedSuperclass", "Базовые поля всех сущностей", "id (UUID), version, аудит (7 полей)"],
    ["AcademicGroup", "entity", "Учебная группа", "name, enrollmentYear, curator"],
    ["StudentCard", "entity", "Студенческая карточка", "group, user, lastName, firstName, middleName, scholarship, benefits, grades; getAverageGrade() (@JmixProperty), getFullName()"],
    ["Discipline", "entity", "Дисциплина", "name, department, workload, semester, teacher"],
    ["Curriculum", "entity", "Учебный план", "group, discipline, semester"],
    ["Grade", "entity", "Оценка/экзамен", "student, discipline, score, gradeDate"],
    ["CourseProject", "entity", "Курсовой проект", "topic, discipline, requirements (FileRef)"],
    ["ProjectAssignment", "entity", "Назначение проекта", "student, courseProject, status (ProjectStatus)"],
    ["DebtList", "entity", "Список должников", "student, discipline, detectedDate, resolved, note"],
    ["ExamSchedule", "entity", "Расписание экзаменов", "discipline, group, examDate, examTime, room, teacher, calendarEvent"],
    ["CalendarEvent", "entity", "Событие календаря", "title, startDateTime, endDateTime, eventType, group, discipline"],
    ["AcademicLeave", "entity", "Академический отпуск", "student, reason, startDate, endDate"],
    ["User", "entity", "Пользователь системы", "реализует JmixUserDetails, HasTimeZone"],
    ["ProjectStatus", "enum (EnumClass)", "Статус проекта", "ISSUED (Выдан), IN_PROGRESS (В работе), DEFENDED (Защищён)"],
    ["CalendarEventType", "enum (EnumClass)", "Тип события", "EXAM, COURSEWORK_DEADLINE, OTHER"],
], caption="Сущности и перечисления")
h2("7.3 Пакет com.deanery.service — бизнес-логика")
table(["Класс", "Назначение", "Ключевые методы"], [
    ["StudentGpaService", "Вычисление среднего балла, признак задолженности",
     "getGrades(), calculateAverageGrade(), formatAverage(), hasDebt()"],
    ["ExamScheduleService", "Назначение экзаменов и событие календаря",
     "scheduleExam(), syncCalendarEvent()"],
    ["CalendarService", "Работа с событиями календаря",
     "createEvent(), updateEvent(), findEvents()"],
    ["DebtListService", "Формирование списка должников (score < 3)",
     "findOpenDebts(), findAllDebts(), generateDebts(), resolve()"],
    ["DebtReportService", "PDF-отчёт по задолженностям с группировкой (OpenPDF)",
     "generateDebtsReport(), buildTable(), loadFont()"],
], caption="Сервисы")
h2("7.4 Пакет com.deanery.security — безопасность")
table(["Класс", "Тип", "Назначение"], [
    ["DatabaseUserRepository", "@Component", "Загрузка пользователей из БД (AbstractDatabaseUserRepository<User>)"],
    ["FullAccessRole", "@ResourceRole", "Полный доступ ко всем сущностям, экранам и меню"],
    ["DeanRole", "@ResourceRole", "Декан: полный доступ к учебным данным, без управления пользователями"],
    ["TeacherRole", "@ResourceRole", "Преподаватель: чтение данных, изменение только оценок"],
    ["StudentRole", "@ResourceRole", "Студент: только чтение учебных данных"],
    ["UiMinimalRole", "@ResourceRole", "Минимальные права: вход и главное окно"],
    ["TeacherRowLevelRole", "@RowLevelRole", "Фильтрация строк по преподавателю (свои дисциплины/оценки/экзамены)"],
    ["StudentRowLevelRole", "@RowLevelRole", "Фильтрация строк по студенту (только свои данные)"],
], caption="Классы безопасности")
h2("7.5 Пакет com.deanery.view — экраны")
table(["Класс(ы)", "Маршрут", "Назначение"], [
    ["LoginView, MainView", "/login, /", "Вход и главное окно"],
    ["AcademicGroupListView/DetailView", "/groups", "Учебные группы"],
    ["StudentCardListView/DetailView", "/students", "Студенты (средний балл)"],
    ["DisciplineListView/DetailView", "/disciplines", "Дисциплины"],
    ["CurriculumListView/DetailView", "/curricula", "Учебные планы"],
    ["GradeListView/DetailView", "/grades", "Оценки"],
    ["CourseProjectListView/DetailView", "/courseprojects", "Курсовые проекты"],
    ["ProjectAssignmentListView/DetailView", "/assignments", "Назначения проектов"],
    ["DebtListListView/DetailView", "/debts", "Должники (кнопка «Отчёт PDF»)"],
    ["ExamScheduleListView/DetailView", "/exams", "Расписание экзаменов"],
    ["AcademicLeaveListView/DetailView", "/leaves", "Академические отпуска"],
    ["VedomostView, VedomostRow", "/vedomost", "Ведомость (матрица)"],
    ["CalendarView", "/calendar", "Календарь событий"],
    ["UserListView/DetailView", "/users", "Пользователи"],
], caption="Экраны приложения")

# ------------------------------------------------------------------ 8
h1("8 Описание таблиц базы данных")
p("Общие аудитные столбцы (VERSION, CREATED_BY, CREATED_DATE, LAST_MODIFIED_BY, "
  "LAST_MODIFIED_DATE, DELETED_BY, DELETED_DATE) присутствуют во всех предметных таблицах.")

def db_table(code_id, name, purpose, cols):
    h3(f"8.{code_id} Таблица {name}")
    p(purpose)
    table(["Столбец", "Тип", "Ограничения", "Описание"],
          [[c, t, con, d] for (c, t, con, d) in cols],
          caption=f"Структура таблицы {name}")

db_table(1, "ACADEMIC_GROUP", "Учебные группы.", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("NAME", "varchar(100)", "NOT NULL", "Название группы"),
    ("ENROLLMENT_YEAR", "int", "—", "Год поступления"),
    ("CURATOR", "varchar(255)", "—", "Куратор"),
])
db_table(2, "STUDENT_CARD", "Студенческие карточки.", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("GROUP_ID", "uuid", "FK -> ACADEMIC_GROUP", "Учебная группа"),
    ("USER_ID", "uuid", "FK -> USER_", "Учётная запись студента (row-level)"),
    ("LAST_NAME", "varchar(100)", "NOT NULL", "Фамилия"),
    ("FIRST_NAME", "varchar(100)", "NOT NULL", "Имя"),
    ("MIDDLE_NAME", "varchar(100)", "—", "Отчество"),
    ("SCHOLARSHIP", "numeric(12,2)", "—", "Стипендия"),
    ("BENEFITS", "varchar(1000)", "—", "Льготы"),
    ("— (вычисляемый)", "—", "—", "Средний балл (не хранится)"),
])
db_table(3, "DISCIPLINE", "Дисциплины.", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("TEACHER_ID", "uuid", "FK -> USER_", "Преподаватель дисциплины (row-level)"),
    ("NAME", "varchar(255)", "NOT NULL", "Название"),
    ("DEPARTMENT", "varchar(255)", "—", "Кафедра"),
    ("WORKLOAD", "int", "—", "Трудоёмкость (часы)"),
    ("SEMESTER", "int", "—", "Семестр"),
])
db_table(4, "CURRICULUM", "Учебные планы (группа + дисциплина + семестр).", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("GROUP_ID", "uuid", "FK -> ACADEMIC_GROUP, NOT NULL", "Группа"),
    ("DISCIPLINE_ID", "uuid", "FK -> DISCIPLINE, NOT NULL", "Дисциплина"),
    ("SEMESTER", "int", "—", "Семестр изучения"),
])
db_table(5, "GRADE", "Оценки студентов.", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("STUDENT_ID", "uuid", "FK -> STUDENT_CARD, NOT NULL", "Студент"),
    ("DISCIPLINE_ID", "uuid", "FK -> DISCIPLINE, NOT NULL", "Дисциплина"),
    ("SCORE", "int", "—", "Баллы (2–5)"),
    ("GRADE_DATE", "date", "—", "Дата сдачи"),
])
db_table(6, "COURSE_PROJECT", "Курсовые проекты.", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("TOPIC", "varchar(500)", "NOT NULL", "Тема"),
    ("DISCIPLINE_ID", "uuid", "FK -> DISCIPLINE", "Дисциплина"),
    ("REQUIREMENTS", "varchar(255)", "—", "Ссылка на файл с требованиями (FileRef)"),
])
db_table(7, "PROJECT_ASSIGNMENT", "Назначения курсовых проектов студентам.", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("STUDENT_ID", "uuid", "FK -> STUDENT_CARD, NOT NULL", "Студент"),
    ("COURSE_PROJECT_ID", "uuid", "FK -> COURSE_PROJECT, NOT NULL", "Курсовой проект"),
    ("STATUS", "varchar(50)", "—", "Статус (ProjectStatus)"),
])
db_table(8, "DEBT_LIST", "Список должников (оценки < 3).", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("STUDENT_ID", "uuid", "FK -> STUDENT_CARD, NOT NULL", "Студент"),
    ("DISCIPLINE_ID", "uuid", "FK -> DISCIPLINE", "Дисциплина"),
    ("DETECTED_DATE", "date", "—", "Дата обнаружения"),
    ("RESOLVED", "boolean", "—", "Признак погашения"),
    ("NOTE", "varchar(1000)", "—", "Примечание"),
])
db_table(9, "EXAM_SCHEDULE", "Расписание экзаменов.", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("DISCIPLINE_ID", "uuid", "FK -> DISCIPLINE", "Дисциплина"),
    ("GROUP_ID", "uuid", "FK -> ACADEMIC_GROUP", "Группа"),
    ("EXAM_DATE", "date", "—", "Дата экзамена"),
    ("EXAM_TIME", "time", "—", "Время экзамена"),
    ("ROOM", "varchar(100)", "—", "Аудитория"),
    ("TEACHER", "varchar(255)", "—", "Преподаватель"),
    ("CALENDAR_EVENT_ID", "uuid", "FK -> CALENDAR_EVENT", "Созданное событие календаря"),
])
db_table(10, "CALENDAR_EVENT", "События календаря (создаются по экзаменам).", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("TITLE", "varchar(255)", "NOT NULL", "Заголовок"),
    ("START_DATE_TIME", "timestamp", "NOT NULL", "Начало"),
    ("END_DATE_TIME", "timestamp", "—", "Окончание"),
    ("ALL_DAY", "boolean", "—", "Весь день"),
    ("EVENT_TYPE", "varchar(50)", "—", "Тип (CalendarEventType)"),
    ("GROUP_ID", "uuid", "FK -> ACADEMIC_GROUP", "Группа"),
    ("DISCIPLINE_ID", "uuid", "FK -> DISCIPLINE", "Дисциплина"),
])
db_table(11, "ACADEMIC_LEAVE", "Академические отпуска.", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("STUDENT_ID", "uuid", "FK -> STUDENT_CARD, NOT NULL", "Студент"),
    ("REASON", "varchar(500)", "NOT NULL", "Основание"),
    ("START_DATE", "date", "—", "Дата начала"),
    ("END_DATE", "date", "—", "Дата окончания"),
])
p("Также создаётся таблица USER_ (пользователи) и служебные таблицы Jmix "
  "(SEC_*, FLOWUI_*, DATABASECHANGELOG).")

# ------------------------------------------------------------------ 9
h1("9 Запуск и конфигурация")
code("""main.datasource.url=jdbc:postgresql://localhost:5433/deanery
main.liquibase.change-log=com/deanery/liquibase/changelog.xml
jmix.ui.login-view-id=LoginView
jmix.ui.main-view-id=MainView
jmix.ui.menu-config=com/deanery/menu.xml
ui.login.defaultUsername=admin
ui.login.defaultPassword=admin""")
code("""/home/user/deanery/run.sh   # приложение: http://localhost:8080 (admin/admin)""")

# ------------------------------------------------------------------ 10
h1("10 Тестовые данные")
p("Демонстрационные данные создаются компонентом DemoDataInitializer при первом запуске и "
  "формируются через сервисы (сразу видны автоматические события календаря и задолженности).")
table(["Данные", "Количество"], [
    ["Учебные группы", "2"], ["Дисциплины", "4"], ["Учебный план", "5 записей"],
    ["Студенты", "6"], ["Оценки", "16"], ["Курсовые проекты", "2"],
    ["Назначения проектов", "3"], ["Расписание экзаменов", "3"],
    ["События календаря", "3 (по экзаменам)"],
    ["Задолженности", "3 (оценки < 3)"], ["Академические отпуска", "1"],
], caption="Состав демонстрационных данных")

h1("ЗАКЛЮЧЕНИЕ")
p("Разработано приложение «Деканат» на платформе Jmix 2.8.6 в соответствии с вариантом 8. "
  "Реализованы все ключевые задачи: вычисляемый атрибут «Средний балл», ведомость-матрица "
  "(строки — студенты, столбцы — дисциплины), сводный PDF-отчёт по задолженностям с группировкой "
  "по группам и дисциплинам, автоматическое создание события календаря при выставлении даты "
  "экзамена. Приложение собрано, запущено и проверено на демонстрационных данных.")

h1("СПИСОК ИСПОЛЬЗОВАННЫХ ИСТОЧНИКОВ")
ol([
    "Jmix Documentation. — URL: https://docs.jmix.io.",
    "Spring Boot Reference Documentation. — URL: https://spring.io/projects/spring-boot.",
    "Vaadin Flow Documentation. — URL: https://vaadin.com/docs.",
    "PostgreSQL 16 Documentation. — URL: https://www.postgresql.org/docs/16/.",
    "Liquibase Documentation. — URL: https://docs.liquibase.com.",
    "OpenPDF Project. — URL: https://github.com/LibrePDF/OpenPDF.",
    "ГОСТ 7.32-2017. Отчёт о научно-исследовательской работе.",
])

h1("ПРИЛОЖЕНИЕ А. Структура проекта")
code("""deanery/
├─ build.gradle                  # Jmix 2.8.6, Spring Boot 3.5, зависимости
├─ run.sh                        # скрипт запуска (PostgreSQL + JDK + bootRun)
└─ src/main/
   ├─ java/com/deanery/
   │  ├─ DeaneryApplication.java         # точка входа
   │  ├─ DemoDataInitializer.java        # демо-данные
   │  ├─ entity/                         # BaseEntity + 10 сущностей + перечисления
   │  ├─ service/                        # 5 сервисов
   │  ├─ security/                       # роли, DatabaseUserRepository
   │  └─ view/                           # экраны
   └─ resources/
      ├─ application.properties
      ├─ com/deanery/menu.xml
      ├─ com/deanery/messages.properties
      ├─ com/deanery/liquibase/          # миграции схемы
      └─ fonts/DejaVuSans*.ttf           # шрифты для PDF""")

h1("ПРИЛОЖЕНИЕ Б. Глоссарий")
GLOSSARY = [
    ("Jmix", "Платформа для разработки корпоративных веб-приложений на Spring Boot."),
    ("Spring Boot", "Фреймворк для Java-приложений с автоконфигурацией и встроенным сервером."),
    ("Java", "Язык программирования; используется версия 21 (LTS)."),
    ("PostgreSQL", "Свободная объектно-реляционная СУБД."),
    ("Vaadin Flow", "Фреймворк веб-интерфейса на Java (серверный рендеринг, web components)."),
    ("EclipseLink", "Реализация JPA (ORM-провайдер) в Jmix."),
    ("JPA", "Java Persistence API — стандарт объектно-реляционного отображения."),
    ("ORM", "Object-Relational Mapping — отображение объектов на таблицы БД."),
    ("Liquibase", "Инструмент миграций схемы базы данных."),
    ("DataManager", "Сервис Jmix для загрузки и сохранения сущностей."),
    ("Сущность (Entity)", "Java-класс, отображаемый на таблицу БД; помечается @JmixEntity."),
    ("@MappedSuperclass", "Аннотация JPA: поля класса наследуются сущностями без своей таблицы."),
    ("Вычисляемый атрибут", "Неперсистентное значение (@JmixProperty), вычисляемое по зависимостям (@DependsOnProperties)."),
    ("Средний балл", "Среднее арифметическое баллов оценок студента."),
    ("MetaClass / метамодель", "Описание сущностей и их свойств в Jmix."),
    ("Fetch-план (FetchPlan)", "Набор загружаемых свойств сущности."),
    ("View (экран)", "Единица интерфейса Flow UI: XML-дескриптор и Java-класс."),
    ("DataGrid", "Компонент табличного вывода данных."),
    ("EntityPicker", "Компонент выбора связанной сущности."),
    ("@Subscribe", "Аннотация-обработчик события экрана или действия компонента."),
    ("EnumClass", "Интерфейс Jmix для перечислений, хранимых как строковый код."),
    ("Ресурсная роль", "Роль Jmix, задающая права на сущности, атрибуты, экраны и меню."),
    ("Row-level роль", "Роль Jmix, добавляющая условие выборки (JPQL) для ограничения видимых строк."),
    ("Ведомость", "Матрица успеваемости: строки — студенты, столбцы — дисциплины."),
    ("Задолженность", "Несданный экзамен/зачёт или незащищённый курсовой проект."),
    ("Курсовой проект", "Учебная работа студента по дисциплине."),
    ("Назначение проекта", "Связь студента и проекта со статусом выполнения."),
    ("PDF", "Portable Document Format — формат печатного документа."),
    ("OpenPDF", "Библиотека генерации PDF на Java."),
    ("UUID", "Универсальный уникальный идентификатор (первичный ключ)."),
    ("PK / FK", "Первичный ключ / внешний ключ."),
    ("Gradle", "Система сборки проекта (Gradle Wrapper 8.14.3)."),
]
table(["Термин", "Определение"], [list(x) for x in GLOSSARY], caption="Глоссарий терминов")

h1("ПРИЛОЖЕНИЕ В. Перечень экранов")
table(["Экран", "Маршрут", "Назначение"], [
    ["LoginView", "/login", "Вход"],
    ["MainView", "/", "Главное окно"],
    ["StudentCardListView/DetailView", "/students", "Студенты (средний балл)"],
    ["AcademicGroupListView/DetailView", "/groups", "Учебные группы"],
    ["DisciplineListView/DetailView", "/disciplines", "Дисциплины"],
    ["CurriculumListView/DetailView", "/curricula", "Учебные планы"],
    ["GradeListView/DetailView", "/grades", "Оценки"],
    ["CourseProjectListView/DetailView", "/courseprojects", "Курсовые проекты"],
    ["ProjectAssignmentListView/DetailView", "/assignments", "Назначения проектов"],
    ["DebtListListView/DetailView", "/debts", "Должники (PDF)"],
    ["ExamScheduleListView/DetailView", "/exams", "Расписание экзаменов"],
    ["AcademicLeaveListView/DetailView", "/leaves", "Академические отпуска"],
    ["VedomostView", "/vedomost", "Ведомость"],
    ["CalendarView", "/calendar", "Календарь"],
    ["UserListView/DetailView", "/users", "Пользователи"],
], caption="Перечень экранов")

# ================================================================== PRE-PASS
FIGS = sum(1 for k, _ in B if k == "img")
TABS = sum(1 for k, _ in B if k == "table")
for i, (k, v) in enumerate(B):
    if k == "p" and v == "__ABSTRACT_STATS__":
        B[i] = ("p", f"Отчёт содержит рисунков — {FIGS}, таблиц — {TABS}, источников — 7, "
                      f"приложений — 3. Графическая часть включает ERD, диаграммы классов, "
                      f"компонентов, последовательностей, вариантов использования и алгоритма.")

# ================================================================== MD
def render_md():
    out = []; fig = 0; tab = 0
    for kind, payload in B:
        if kind == "titlepage":
            out.append("::: titlepage\n" + "\n".join(payload) + "\n:::\n")
        elif kind == "toc": out.append("**СОДЕРЖАНИЕ**\n")
        elif kind == "pagebreak": out.append("\n---\n")
        elif kind == "h1": out.append(f"\n# {payload}\n")
        elif kind == "h2": out.append(f"\n## {payload}\n")
        elif kind == "h3": out.append(f"\n### {payload}\n")
        elif kind == "p": out.append(payload + "\n")
        elif kind == "ul": out.append("\n".join(f"- {x}" for x in payload) + "\n")
        elif kind == "ol": out.append("\n".join(f"{i+1}. {x}" for i, x in enumerate(payload)) + "\n")
        elif kind == "code": out.append("```\n" + payload + "\n```\n")
        elif kind == "note": out.append(f"> {payload}\n")
        elif kind == "img":
            path, cap = payload; fig += 1
            rel = ("diagrams/" if "/diagrams/" in path else "screenshots/") + os.path.basename(path)
            out.append(f"\n![{cap}]({rel})\n\n*Рисунок {fig} — {cap}*\n")
        elif kind == "table":
            headers, rows, cap = payload; tab += 1
            if cap: out.append(f"\n**Таблица {tab} — {cap}**\n")
            out.append("| " + " | ".join(headers) + " |")
            out.append("|" + "|".join(["---"] * len(headers)) + "|")
            for r in rows: out.append("| " + " | ".join(str(c) for c in r) + " |")
            out.append("")
    return "\n".join(out)

# ================================================================== HTML
CSS = """
:root{--bg:#eef2f7;--card:#fff;--ink:#1f2933;--muted:#5b6b7b;--accent:#2c5e9e;--accent2:#1b3d6b;--line:#dbe3ec;}
*{box-sizing:border-box}
body{margin:0;background:var(--bg);color:var(--ink);font:16px/1.65 "Times New Roman",Georgia,serif;}
.page{max-width:1000px;margin:0 auto;background:var(--card);padding:52px 60px;box-shadow:0 2px 24px rgba(20,40,70,.08);}
h1{font-size:24px;color:var(--accent2);margin:40px 0 12px;border-bottom:2px solid var(--accent);padding-bottom:10px;line-height:1.3;}
h2{font-size:20px;color:var(--accent);margin:30px 0 10px;}
h3{font-size:17px;color:var(--accent2);margin:22px 0 8px;}
p{text-align:justify;}
ul,ol{padding-left:26px;}
pre{background:#0f1b2d;color:#dbe7f3;padding:16px 18px;border-radius:10px;overflow:auto;font:13px/1.5 "JetBrains Mono",Consolas,monospace;border-left:4px solid var(--accent);}
p code{background:#eef3fa;color:#1b3d6b;padding:2px 6px;border-radius:5px;font-size:13.5px;font-family:Consolas,monospace;}
table{border-collapse:collapse;width:100%;margin:12px 0;font-size:14.5px;}
caption{caption-side:top;text-align:left;font-weight:600;color:var(--accent2);padding:8px 0;font-size:14.5px;}
th{background:var(--accent);color:#fff;text-align:left;padding:9px 11px;}
td{border:1px solid var(--line);padding:8px 11px;vertical-align:top;}
tr:nth-child(even) td{background:#f7fafd;}
figure{margin:20px 0;text-align:center;}
figure img{max-width:100%;border:1px solid var(--line);border-radius:10px;}
figcaption{color:var(--muted);font-size:14px;margin-top:8px;font-style:italic;}
blockquote{margin:14px 0;padding:12px 16px;background:#fff8e6;border-left:4px solid #e0a800;border-radius:8px;color:#5a4a12;}
.title{text-align:center;line-height:1.5;font-size:15px;border:1px solid var(--line);border-radius:12px;padding:34px;margin-bottom:10px;}
@media print{body{background:#fff}.page{box-shadow:none;max-width:none;padding:0}pre{background:#f4f6f9;color:#111}}
"""
def b64img(path):
    with open(path, "rb") as f:
        return "data:image/png;base64," + base64.b64encode(f.read()).decode("ascii")

def render_html():
    out = ['<!DOCTYPE html><html lang="ru"><head><meta charset="utf-8">',
           '<meta name="viewport" content="width=device-width, initial-scale=1">',
           '<title>Отчёт — Деканат (Вариант 8)</title>',
           f'<style>{CSS}</style></head><body><div class="page">']
    fig = 0; tab = 0
    for kind, payload in B:
        if kind == "titlepage":
            out.append('<div class="title">' + "<br>".join(_html.escape(x) if x else "&nbsp;" for x in payload) + "</div>")
        elif kind == "toc": out.append("<h1>СОДЕРЖАНИЕ</h1>")
        elif kind == "pagebreak": out.append('<hr style="border:none;border-top:1px dashed #cbd5e1;margin:30px 0">')
        elif kind == "h1": out.append(f"<h1>{_html.escape(payload)}</h1>")
        elif kind == "h2": out.append(f"<h2>{_html.escape(payload)}</h2>")
        elif kind == "h3": out.append(f"<h3>{_html.escape(payload)}</h3>")
        elif kind == "p": out.append(f"<p>{_html.escape(payload)}</p>")
        elif kind == "ul": out.append("<ul>" + "".join(f"<li>{_html.escape(x)}</li>" for x in payload) + "</ul>")
        elif kind == "ol": out.append("<ol>" + "".join(f"<li>{_html.escape(x)}</li>" for x in payload) + "</ol>")
        elif kind == "code": out.append(f"<pre>{_html.escape(payload)}</pre>")
        elif kind == "note": out.append(f"<blockquote>{_html.escape(payload)}</blockquote>")
        elif kind == "img":
            path, cap = payload; fig += 1
            out.append(f'<figure><img src="{b64img(path)}" alt=""><figcaption>Рисунок {fig} — {_html.escape(cap)}</figcaption></figure>')
        elif kind == "table":
            headers, rows, cap = payload; tab += 1
            th = "".join(f"<th>{_html.escape(str(h))}</th>" for h in headers)
            trs = "".join("<tr>" + "".join(f"<td>{_html.escape(str(c))}</td>" for c in r) + "</tr>" for r in rows)
            caphtml = f"<caption>Таблица {tab} — {_html.escape(cap)}</caption>" if cap else ""
            out.append(f"<table>{caphtml}<thead><tr>{th}</tr></thead><tbody>{trs}</tbody></table>")
    out.append("</div></body></html>")
    return "\n".join(out)

# ================================================================== DOCX
def _set_font(run, name="Times New Roman", size=14, bold=False, italic=False, color=None):
    run.font.name = name; run.font.size = Pt(size); run.bold = bold; run.italic = italic
    if color: run.font.color.rgb = color
    rpr = run._element.get_or_add_rPr(); rf = rpr.find(qn('w:rFonts'))
    if rf is None:
        rf = OxmlElement('w:rFonts'); rpr.append(rf)
    rf.set(qn('w:ascii'), name); rf.set(qn('w:hAnsi'), name); rf.set(qn('w:eastAsia'), name)

def add_page_number(section):
    p = section.footer.paragraphs[0]; p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run()
    for el, attrs, txt in (
        ('w:fldChar', {'w:fldCharType': 'begin'}, None),
        ('w:instrText', {'xml:space': 'preserve'}, 'PAGE'),
        ('w:fldChar', {'w:fldCharType': 'end'}, None),
    ):
        e = OxmlElement(el)
        for k, v in attrs.items(): e.set(qn(k), v)
        if txt is not None: e.text = txt
        run._r.append(e)
    _set_font(run, size=12)

def add_toc_field(doc):
    p = doc.add_paragraph(); run = p.add_run()
    for el, attrs, txt in (
        ('w:fldChar', {'w:fldCharType': 'begin'}, None),
        ('w:instrText', {'xml:space': 'preserve'}, 'TOC \\o "1-2" \\h \\z \\u'),
        ('w:fldChar', {'w:fldCharType': 'separate'}, None),
        ('w:t', {}, 'Обновите поле (F9) для построения содержания.'),
        ('w:fldChar', {'w:fldCharType': 'end'}, None),
    ):
        e = OxmlElement(el)
        for k, v in attrs.items(): e.set(qn(k), v)
        if txt is not None: e.text = txt
        run._r.append(e)
    _set_font(run, size=12)

def render_docx():
    doc = Document()
    sec = doc.sections[0]
    sec.left_margin = Cm(3); sec.right_margin = Cm(1.5); sec.top_margin = Cm(2); sec.bottom_margin = Cm(2)
    sec.different_first_page_header_footer = True
    add_page_number(sec)

    normal = doc.styles["Normal"]
    normal.font.name = "Times New Roman"; normal.font.size = Pt(14)
    normal.element.rPr.rFonts.set(qn('w:eastAsia'), "Times New Roman")
    pf = normal.paragraph_format
    pf.line_spacing = 1.5; pf.first_line_indent = Cm(1.25)
    pf.space_after = Pt(0); pf.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    for name in ("Heading 1", "Heading 2", "Heading 3"):
        st = doc.styles[name]
        st.font.name = "Times New Roman"; st.font.size = Pt(14); st.font.bold = True
        st.font.color.rgb = RGBColor(0, 0, 0)
        st.paragraph_format.line_spacing = 1.5; st.paragraph_format.first_line_indent = Cm(0)
        st.paragraph_format.space_before = Pt(14); st.paragraph_format.space_after = Pt(6)
        st.paragraph_format.keep_with_next = True

    def para(text, align=None, indent=True, size=14, bold=False, italic=False):
        pr = doc.add_paragraph()
        if not indent: pr.paragraph_format.first_line_indent = Cm(0)
        if align is not None: pr.alignment = align
        r = pr.add_run(text); _set_font(r, size=size, bold=bold, italic=italic)
        return pr

    fig = 0; tab = 0
    for kind, payload in B:
        if kind == "titlepage":
            for line in payload:
                para(line, align=WD_ALIGN_PARAGRAPH.CENTER, indent=False, size=13, bold=(line == "ОТЧЁТ"))
            doc.add_page_break()
        elif kind == "toc":
            h = doc.add_heading("СОДЕРЖАНИЕ", level=1)
            for r in h.runs: _set_font(r, size=14, bold=True)
            add_toc_field(doc); doc.add_page_break()
        elif kind == "pagebreak": doc.add_page_break()
        elif kind == "h1":
            h = doc.add_heading(payload, level=1)
            for r in h.runs: _set_font(r, size=14, bold=True)
        elif kind == "h2":
            h = doc.add_heading(payload, level=2)
            for r in h.runs: _set_font(r, size=14, bold=True)
        elif kind == "h3":
            h = doc.add_heading(payload, level=3)
            for r in h.runs: _set_font(r, size=14, bold=True)
        elif kind == "p": para(payload)
        elif kind == "ul":
            for x in payload:
                pr = doc.add_paragraph(x, style="List Bullet"); pr.paragraph_format.line_spacing = 1.5
                for r in pr.runs: _set_font(r, size=14)
        elif kind == "ol":
            for x in payload:
                pr = doc.add_paragraph(x, style="List Number"); pr.paragraph_format.line_spacing = 1.5
                for r in pr.runs: _set_font(r, size=14)
        elif kind == "note":
            pr = doc.add_paragraph(); pr.paragraph_format.first_line_indent = Cm(0)
            r = pr.add_run(payload); _set_font(r, size=13, italic=True, color=RGBColor(0x8A, 0x6D, 0x12))
        elif kind == "code":
            pr = doc.add_paragraph(); pr.paragraph_format.first_line_indent = Cm(0)
            pr.paragraph_format.left_indent = Cm(0.5); pr.paragraph_format.line_spacing = 1.0
            r = pr.add_run(payload); _set_font(r, name="Consolas", size=9)
        elif kind == "img":
            path, cap = payload; fig += 1
            if os.path.exists(path):
                doc.add_picture(path, width=Cm(16))
                doc.paragraphs[-1].alignment = WD_ALIGN_PARAGRAPH.CENTER
                cap_p = doc.add_paragraph(); cap_p.alignment = WD_ALIGN_PARAGRAPH.CENTER
                cap_p.paragraph_format.first_line_indent = Cm(0)
                r = cap_p.add_run(f"Рисунок {fig} — {cap}"); _set_font(r, size=13, italic=True)
        elif kind == "table":
            headers, rows, cap = payload; tab += 1
            if cap:
                cap_p = doc.add_paragraph(); cap_p.paragraph_format.first_line_indent = Cm(0)
                cap_p.paragraph_format.space_before = Pt(8)
                r = cap_p.add_run(f"Таблица {tab} — {cap}"); _set_font(r, size=13)
            t = doc.add_table(rows=1, cols=len(headers))
            t.style = "Table Grid"; t.alignment = WD_TABLE_ALIGNMENT.CENTER
            for i, hc in enumerate(t.rows[0].cells):
                hc.paragraphs[0].paragraph_format.first_line_indent = Cm(0)
                r = hc.paragraphs[0].add_run(str(headers[i])); _set_font(r, size=12, bold=True)
            for row in rows:
                cells = t.add_row().cells
                for i, c in enumerate(row):
                    cells[i].paragraphs[0].paragraph_format.first_line_indent = Cm(0)
                    r = cells[i].paragraphs[0].add_run(str(c)); _set_font(r, size=11)
    doc.save(OUT_DOCX)

if __name__ == "__main__":
    with open(OUT_MD, "w", encoding="utf-8") as f:
        f.write(render_md())
    with open(OUT_HTML, "w", encoding="utf-8") as f:
        f.write(render_html())
    render_docx()
    print("OK: рисунков", FIGS, "таблиц", TABS)
    print(" ", OUT_MD, "\n ", OUT_HTML, "\n ", OUT_DOCX)
