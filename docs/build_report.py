#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Генератор отчёта по проекту «Деканат» (Jmix 2.8.6) по ГОСТ 7.32-2017.
Из одного источника формирует:
  - ОТЧЁТ.md          (Markdown)
  - report.html       (self-contained HTML, картинки в base64)
  - ОТЧЁТ_Деканат.docx (Word, оформление по ГОСТ: Times New Roman 14, интервал 1,5,
                        поля 30/15/20/20 мм, титульный лист, содержание, нумерация страниц)
Запуск: python3 build_report.py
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

# ================================================================== БЛОКИ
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

# ============================================================ ТИТУЛ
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
    "по дисциплине «____________________________»",
    "",
    "Тема: «Аналитическая платформа „Деканат“ на платформе Jmix»",
    "",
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

# ============================================================ РЕФЕРАТ
h1("РЕФЕРАТ")
p("Отчёт содержит описание разработки учебного веб-приложения «Деканат» — бэк-офиса "
  "деканата для аналитического мониторинга успеваемости, учёта курсовых проектов и "
  "академических задолженностей.")
p("Ключевые слова: Jmix, Spring Boot, Java, PostgreSQL, Vaadin Flow, ORM, EclipseLink, "
  "Liquibase, CRUD, средний балл, ведомость, задолженность, курсовой проект, календарь, PDF.")
# числа (рис./табл.) подставим в pre-pass
p("__ABSTRACT_STATS__")
p("Цель работы — освоить полный цикл разработки корпоративного приложения: проектирование "
  "предметной области, слой доступа к данным, бизнес-логику, пользовательский интерфейс, "
  "разграничение прав, миграции базы данных и формирование отчётности.")
pagebreak()
toc()
pagebreak()

# ============================================================ ВВЕДЕНИЕ
h1("ВВЕДЕНИЕ")
p("Учёт успеваемости и академических задолженностей — одна из ключевых задач деканата. "
  "Ручная обработка ведомостей и курсовых проектов трудоёмка и подвержена ошибкам, а "
  "своевременное выявление задолженностей напрямую влияет на качество учебного процесса.")
p("В настоящей работе разработано приложение «Деканат», автоматизирующее следующие процессы:")
ul([
    "ведение справочников (группы, дисциплины, студенты);",
    "учёт оценок и вычисление среднего балла;",
    "формирование ведомости по дисциплине;",
    "назначение и сопровождение курсовых проектов;",
    "назначение экзаменов с автоматическим созданием события в календаре;",
    "выявление и учёт задолженностей;",
    "формирование PDF-отчёта по задолженностям.",
])
h3("Задачи работы")
ol([
    "Спроектировать модель данных (студенты, группы, дисциплины, оценки, курсовые, экзамены, задолженности).",
    "Реализовать вычисляемый средний балл студента.",
    "Реализовать ведомость с выводом в таблицу (DataGrid).",
    "Реализовать PDF-отчёт по задолженностям.",
    "Реализовать автоматическое создание события в календаре при назначении экзамена.",
    "Разграничить доступ пользователей и подготовить миграции базы данных.",
])

# ============================================================ 1
h1("1 Технологический стек и архитектура")
h2("1.1 Технологический стек")
table(
    ["Технология", "Версия", "Роль в проекте"],
    [
        ["Jmix", "2.8.6", "Платформа: ORM-обвязка, UI-кит, безопасность, миграции"],
        ["Spring Boot", "3.5.16", "Контейнер, автоконфигурация, транзакции"],
        ["Java", "21 (LTS)", "Язык разработки"],
        ["PostgreSQL", "16", "Реляционная СУБД"],
        ["Vaadin Flow", "24.x", "Веб-интерфейс (серверный рендеринг, web components)"],
        ["EclipseLink", "4.0.6", "JPA-провайдер (ORM)"],
        ["Liquibase", "—", "Версионирование схемы базы данных"],
        ["OpenPDF", "1.3.43", "Генерация PDF-отчёта"],
        ["Gradle", "8.14.3", "Система сборки"],
    ],
    caption="Технологический стек проекта",
)
h2("1.2 Архитектура приложения")
p("Приложение построено по многослойной схеме, принятой в Jmix.")
ul([
    "Слой представления (Flow UI) — экраны (View): XML-дескриптор и Java-контроллер.",
    "Слой бизнес-логики — сервисы (@Service), транзакции через @Transactional.",
    "Слой доступа к данным — Jmix DataManager (единая точка работы с сущностями).",
    "Слой хранения — PostgreSQL; схема создаётся Liquibase при старте приложения.",
    "Слой безопасности — Spring Security и Jmix (роли, DatabaseUserRepository).",
])
img(f"{DIAG}/Architecture.png", "Компонентная диаграмма приложения")
note("Доступ к базе данных осуществляется исключительно через DataManager: он обеспечивает "
     "аудит, мягкое удаление, проверку прав и загрузку по fetch-планам.")

# ============================================================ 2
h1("2 Модель данных")
h2("2.1 Диаграмма «сущность — связь» (ERD)")
p("Модель данных включает десять предметных таблиц. Все сущности наследуют аудитные поля "
  "от базового класса BaseEntity.")
img(f"{DIAG}/ERD_Деканат.png", "ERD предметной области (нотация «вороньи лапки»)")
h2("2.2 Сущности и связи")
table(
    ["Сущность", "Таблица", "Назначение", "Ключевые поля"],
    [
        ["StudentGroup", "STUDENT_GROUP", "Учебная группа", "name, courseYear, specialty, faculty"],
        ["Student", "STUDENT", "Студент", "lastName, firstName, status, group, user"],
        ["Discipline", "DISCIPLINE", "Дисциплина", "name, code, credits, department"],
        ["Grade", "GRADE", "Оценка (ведомость)", "student, discipline, semester, controlType, value"],
        ["CourseWork", "COURSE_WORK", "Курсовой проект", "student, discipline, topic, dueDate, status"],
        ["Exam", "EXAM", "Экзамен", "discipline, group, examDateTime, room, examiner"],
        ["Debt", "DEBT", "Задолженность", "student, discipline, kind, resolved, note"],
        ["CalendarEvent", "CALENDAR_EVENT", "Событие календаря", "title, startDateTime, eventType, group"],
        ["TeachingAssignment", "TEACHING_ASSIGNMENT", "Назначение преподавателя", "teacher, discipline, group, semester"],
        ["User", "USER_", "Пользователь", "username, password, active"],
    ],
    caption="Предметные сущности",
)
p("Основные связи: группа 1—* студенты; студент 1—* оценки; дисциплина 1—* оценки; "
  "студент 1—* курсовые; группа 1—* экзамены; экзамен 0..1—0..1 событие календаря; "
  "студент 1—* задолженности. Аккаунт User связан со студентом (0..1—1); преподаватель (User) "
  "через TeachingAssignment закреплён за дисциплиной и группой (1—*).")
h2("2.3 Базовый класс и аудитные поля")
p("Класс BaseEntity — это @MappedSuperclass, от которого наследуются все сущности. "
  "Он добавляет UUID-идентификатор, версию (оптимистичные блокировки) и поля аудита/мягкого удаления.")
code("""@JmixEntity
@MappedSuperclass
public abstract class BaseEntity {
    @Id @JmixGeneratedValue
    @Column(name = "ID", nullable = false)
    private UUID id;

    @Version @Column(name = "VERSION", nullable = false)
    private Integer version;

    @CreatedBy        @Column(name = "CREATED_BY")        private String createdBy;
    @CreatedDate      @Column(name = "CREATED_DATE")      private OffsetDateTime createdDate;
    @LastModifiedBy   @Column(name = "LAST_MODIFIED_BY")  private String lastModifiedBy;
    @LastModifiedDate @Column(name = "LAST_MODIFIED_DATE")private OffsetDateTime lastModifiedDate;
    @DeletedBy        @Column(name = "DELETED_BY")        private String deletedBy;
    @DeletedDate      @Column(name = "DELETED_DATE")      private OffsetDateTime deletedDate;
    // геттеры/сеттеры...
}""")
note("Аннотация @JmixEntity обязательна и на @MappedSuperclass-классе: иначе свойства базового "
     "класса не попадут в метамодель Jmix и при старте возникнет ошибка вида "
     "«Property 'lastModifiedDate' not found in ...».")

# ============================================================ 3
h1("3 Диаграммы классов")
h2("3.1 Предметные сущности и перечисления")
p("Сущности наследуются от BaseEntity; перечисления реализуют интерфейс EnumClass<String> — "
  "в базе данных хранится строковый код, а публичные аксессоры работают с типом-перечислением.")
img(f"{DIAG}/Domain_Classes.png", "Диаграмма классов предметной области")
h2("3.2 Сервисный слой")
img(f"{DIAG}/Service_Classes.png", "Диаграмма классов сервисов")

# ============================================================ 4
h1("4 Реализация ключевых функций")
h2("4.1 Вычисляемый средний балл")
p("Средний балл не хранится в базе данных, а вычисляется на лету сервисом StudentGpaService "
  "как среднее арифметическое непустых значений поля Grade.value.")
code("""public Double calculateAverageGrade(Student student) {
    List<Grade> grades = dataManager.load(Grade.class)
        .query("select g from Grade g where g.student = :student and g.value is not null")
        .parameter("student", student)
        .list();
    int sum = 0, count = 0;
    for (Grade g : grades) {
        Integer v = g.getValue();
        if (v != null) { sum += v; count++; }
    }
    return count == 0 ? null : (double) sum / count;
}""")
p("В списке студентов средний балл и признак задолженности добавлены как вычисляемые колонки DataGrid.")
code("""studentsDataGrid.addColumn(s -> gpaService.formatAverage(gpaService.calculateAverageGrade(s)))
        .setHeader(messageBundle.getMessage("Student.averageGrade"))
        .setAutoWidth(true).setSortable(false);""")
img(f"{SHOTS}/03-students.png", "Список студентов с колонками «Средний балл» и «Задолженность»")
img(f"{SHOTS}/04-student-detail.png", "Карточка студента со средним баллом")

h2("4.2 Ведомость")
p("Экран «Ведомость» формирует таблицу по выбранной группе, дисциплине и семестру: "
  "для каждого студента выводится оценка по дисциплине и общий средний балл.")
code("""@Subscribe("buildBtn")
public void onBuild(final ClickEvent<JmixButton> event) {
    StudentGroup group = groupField.getValue();
    Discipline discipline = disciplineField.getValue();
    Integer semester = parseSemester(semesterField.getValue());
    if (group == null || discipline == null) return;

    List<Student> students = dataManager.load(Student.class)
        .query("select s from Student s where s.group = :group order by s.lastName")
        .parameter("group", group).list();
    Map<UUID, Grade> grades = loadGradesByStudent(group, discipline, semester);

    List<VedomostRow> rows = new ArrayList<>();
    for (Student s : students) {
        Grade g = grades.get(s.getId());
        rows.add(new VedomostRow(s.getFullName(), group.getName(),
                g != null ? g.getValue() : null,
                gpaService.formatAverage(gpaService.calculateAverageGrade(s))));
    }
    vedomostGrid.setItems(rows);
}""")
img(f"{SHOTS}/10-vedomost.png", "Ведомость (группа ПИ-21-1, дисциплина «Базы данных», 1 семестр)")

h2("4.3 PDF-отчёт по задолженностям")
p("Отчёт формируется сервисом DebtReportService с помощью библиотеки OpenPDF. Для поддержки "
  "кириллицы в ресурсы проекта добавлен шрифт DejaVu Sans, подключаемый как IDENTITY_H-шрифт.")
code("""public byte[] generateOpenDebtsReport(StudentGroup group) {
    List<Debt> debts = debtService.findOpenDebts();
    if (group != null)
        debts.removeIf(d -> !group.getId().equals(d.getStudent().getGroup().getId()));
    return buildPdf(debts, group);   // Document(A4 landscape) -> PdfPTable -> byte[]
}

private BaseFont loadFont(String resource) throws IOException {
    try (InputStream in = getClass().getClassLoader().getResourceAsStream(resource)) {
        return BaseFont.createFont(resource, BaseFont.IDENTITY_H,
                BaseFont.EMBEDDED, true, in.readAllBytes(), null);
    }
}""")
p("Выгрузка инициируется кнопкой «Отчёт PDF» в списке задолженностей через Jmix Downloader.")
img(f"{DIAG}/Sequence_Debt_PDF.png", "Последовательность формирования PDF-отчёта")
img(f"{SHOTS}/debt-report-1.png", "Сформированный PDF-отчёт (первая страница)")

h2("4.4 Автоматическое создание события календаря при назначении экзамена")
p("При сохранении экзамена сервис ExamService синхронизирует событие календаря: если события "
  "нет — создаёт, если есть — обновляет. Метод syncCalendarEvent() вызывается и из карточки "
  "экзамена (перед сохранением), и из демо-инициализатора.")
code("""@Transactional
public Exam scheduleExam(Exam exam) {
    Exam saved = dataManager.save(exam);
    syncCalendarEvent(saved);
    return dataManager.save(saved);         // сохраняем ссылку на событие
}

public void syncCalendarEvent(Exam exam) {
    if (exam.getExamDateTime() == null) return;
    String title = "Экзамен: " + exam.getDiscipline().getName()
                 + " (" + exam.getGroup().getName() + ")";
    LocalDateTime start = exam.getExamDateTime();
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
p("Аналогично CourseWorkService при указании срока сдачи создаёт событие-дедлайн.")
img(f"{DIAG}/Sequence_Exam_Calendar.png", "Последовательность «Назначение экзамена — событие календаря»")
img(f"{SHOTS}/09-calendar.png", "Экран календаря (события за месяц)")
img(f"{SHOTS}/07-exams.png", "Список экзаменов")

h2("4.5 Учёт задолженностей")
p("Сервис DebtService сканирует оценки со значением ниже 3 и курсовые работы со статусом FAILED "
  "(или оценкой ниже 3) и создаёт записи Debt, не допуская дублей.")
code("""@Transactional
public List<Debt> generateDebts(StudentGroup group, Integer semester) {
    List<Debt> created = new ArrayList<>();
    for (Grade g : loadFailingGrades(group, semester)) {          // value < 3
        DebtKind kind = toDebtKind(g.getControlType());           // EXAM / CREDIT / COURSEWORK
        if (existsDebt(g.getStudent().getId(), g.getDiscipline().getId(), kind)) continue;
        Debt d = dataManager.create(Debt.class);
        d.setStudent(g.getStudent());
        d.setDiscipline(g.getDiscipline());
        d.setSemester(g.getSemester());
        d.setKind(kind);
        d.setDetectedDate(LocalDate.now());
        d.setResolved(false);
        d.setNote("Неудовлетворительная оценка: " + g.getValue());
        created.add(dataManager.save(d));
    }
    // далее — курсовые (status = FAILED или grade < 3)
    return created;
}""")
img(f"{DIAG}/Activity_Debts.png", "Алгоритм формирования задолженностей")
img(f"{SHOTS}/08-debts.png", "Список задолженностей с кнопкой «Отчёт PDF»")

# ============================================================ 5
h1("5 Пользовательский интерфейс")
p("Интерфейс реализован на Flow UI: каждый экран — это XML-дескриптор и Java-класс; "
  "навигация — через боковое меню (menu.xml).")
img(f"{DIAG}/UseCases.png", "Диаграмма вариантов использования")
img(f"{SHOTS}/01-login.png", "Страница входа")
img(f"{SHOTS}/02-main.png", "Главное окно с меню")
code("""<view xmlns="http://jmix.io/schema/flowui/view" title="msg://StudentGroupListView.title">
    <data readOnly="true">
        <collection id="groupsDc" class="com.deanery.entity.StudentGroup">
            <fetchPlan extends="_base"/>
            <loader id="groupsDl">
                <query><![CDATA[select e from StudentGroup e order by e.name]]></query>
            </loader>
        </collection>
    </data>
    <layout>
        <genericFilter id="genericFilter" dataLoader="groupsDl"><properties include=".*"/></genericFilter>
        <hbox id="buttonsPanel" classNames="buttons-panel">
            <button id="createBtn" action="groupsDataGrid.create"/>
            <button id="editBtn"   action="groupsDataGrid.edit"/>
            <button id="removeBtn" action="groupsDataGrid.remove"/>
            <simplePagination id="pagination" dataLoader="groupsDl"/>
        </hbox>
        <dataGrid id="groupsDataGrid" dataContainer="groupsDc" width="100%" minHeight="20em">
            <columns>
                <column property="name"/><column property="courseYear"/>
                <column property="specialty"/><column property="faculty"/>
            </columns>
        </dataGrid>
    </layout>
</view>""")
img(f"{SHOTS}/11-groups.png", "Справочник групп")
img(f"{SHOTS}/05-grades.png", "Учёт оценок")
img(f"{SHOTS}/06-courseworks.png", "Курсовые работы")

# ============================================================ 6
h1("6 Разграничение доступа")
p("Аутентификация построена на Spring Security и Jmix. Пользователи хранятся в таблице USER_ "
  "(сущность User реализует JmixUserDetails), роли объявляются интерфейсами-аннотациями. "
  "Используются ресурсные роли (что разрешено) и row-level роли (фильтрация строк данных).")
table(
    ["Роль", "Тип", "Scope", "Назначение"],
    [
        ["Administrator (system-full-access)", "ResourceRole", "UI, API", "Полный доступ ко всем сущностям, экранам, меню"],
        ["Teacher (teacher)", "ResourceRole", "UI", "Преподаватель: ставит оценки и назначает экзамены; видит ведомость, оценки, экзамены, календарь, студентов и дисциплины"],
        ["Student (student)", "ResourceRole", "UI", "Студент: просмотр своих оценок и календаря (только чтение)"],
        ["UI: minimal access (ui-minimal)", "ResourceRole", "UI", "Базовые права: вход и главное окно"],
        ["Teacher (own subjects) (teacher-rows)", "RowLevelRole", "—", "Преподаватель видит только свои дисциплины, группы и их студентов (по TeachingAssignment)"],
        ["Student (own data) (student-rows)", "RowLevelRole", "—", "Студент видит только свою запись и свои оценки"],
    ],
    caption="Роли доступа",
)
p("Row-level роли ограничивают выборку строк на уровне DataManager с использованием параметра "
  ":current_user_username. Например, студент видит оценки по условию "
  "{E}.student.user.username = :current_user_username, а преподаватель — по условию "
  "{E}.discipline.id in (select ta.discipline.id from TeachingAssignment ta where "
  "ta.teacher.username = :current_user_username).")
ul([
    "DatabaseUserRepository — загрузка пользователей из БД, назначение ролей системному пользователю;",
    "учётные записи для тестирования: admin/admin, teacher/teacher, student/student и др. "
    "(пароли в формате {noop}, только для учебного проекта).",
])

# ============================================================ 7
h1("7 Описание классов")
p("Ниже приведён состав классов приложения по пакетам с указанием назначения и ключевых элементов.")
h2("7.1 Точка входа и инициализация")
table(
    ["Класс", "Стереотип", "Назначение", "Ключевые элементы"],
    [
        ["DeaneryApplication", "@SpringBootApplication", "Точка входа приложения, конфигурация UI и источника данных",
         "@Theme(\"jmix-lumo\"), @Push, @PWA, бины DataSourceProperties и DataSource (префикс main.datasource)"],
        ["DemoDataInitializer", "@Component", "Наполнение базы демонстрационными данными при первом запуске",
         "onApplicationStarted(), initData(), initAccounts(); создаёт данные и тестовые аккаунты через сервисы (календарь, задолженности)"],
    ],
    caption="Классы точки входа и инициализации",
)
h2("7.2 Пакет com.deanery.entity — предметная область")
table(
    ["Класс", "Тип", "Назначение", "Ключевые элементы"],
    [
        ["BaseEntity", "abstract @MappedSuperclass", "Базовые поля всех сущностей",
         "id (UUID), version, createdBy/Date, lastModifiedBy/Date, deletedBy/Date"],
        ["StudentGroup", "entity", "Учебная группа", "name, courseYear, specialty, faculty"],
        ["Student", "entity", "Студент", "lastName, firstName, middleName, recordBookNumber, enrollmentYear, status, group, user; getFullName() (@InstanceName)"],
        ["Discipline", "entity", "Дисциплина", "name, code, credits, department"],
        ["Grade", "entity", "Оценка (запись ведомости)", "student, discipline, semester, controlType, value, gradeDate, teacher"],
        ["CourseWork", "entity", "Курсовой проект", "student, discipline, semester, topic, supervisor, issueDate, dueDate, status, grade"],
        ["Exam", "entity", "Экзамен", "discipline, group, examDateTime, room, examiner, controlType, calendarEvent"],
        ["Debt", "entity", "Академическая задолженность", "student, discipline, semester, kind, detectedDate, resolved, note"],
        ["CalendarEvent", "entity", "Событие календаря", "title, description, startDateTime, endDateTime, allDay, eventType, group, discipline"],
        ["TeachingAssignment", "entity", "Назначение преподавателя", "teacher (User), discipline, group, semester; getInstanceName()"],
        ["User", "entity", "Пользователь системы", "реализует JmixUserDetails, HasTimeZone; username, password, firstName, lastName, email, active, timeZoneId"],
        ["StudentStatus", "enum (EnumClass)", "Статус студента", "ACTIVE, ACADEMIC_LEAVE, EXPELLED, GRADUATED"],
        ["ControlType", "enum (EnumClass)", "Вид аттестации", "EXAM, CREDIT, DIFFERENTIATED_CREDIT, COURSEWORK"],
        ["CourseWorkStatus", "enum (EnumClass)", "Статус курсовой", "ASSIGNED, SUBMITTED, DEFENDED, FAILED"],
        ["DebtKind", "enum (EnumClass)", "Вид задолженности", "EXAM, CREDIT, COURSEWORK"],
        ["CalendarEventType", "enum (EnumClass)", "Тип события календаря", "EXAM, COURSEWORK_DEADLINE, OTHER"],
    ],
    caption="Сущности и перечисления",
)
h2("7.3 Пакет com.deanery.service — бизнес-логика")
table(
    ["Класс", "Назначение", "Ключевые методы"],
    [
        ["StudentGpaService", "Вычисление среднего балла и признака задолженности",
         "getGrades(), calculateAverageGrade(), calculateGroupAverage(), formatAverage(), hasDebt()"],
        ["ExamService", "Назначение экзаменов и синхронизация события календаря",
         "scheduleExam(), syncCalendarEvent()"],
        ["CourseWorkService", "Назначение курсовых и создание события-дедлайна",
         "assignCourseWork(), createDeadlineEvent()"],
        ["DebtService", "Выявление и учёт задолженностей",
         "findOpenDebts(), findAllDebts(), generateDebts(), resolve()"],
        ["CalendarService", "Работа с событиями календаря",
         "createEvent(), updateEvent(), findEvents(), findAllEvents()"],
        ["DebtReportService", "Формирование PDF-отчёта по задолженностям (OpenPDF)",
         "generateOpenDebtsReport(), buildPdf(), loadFont()"],
    ],
    caption="Сервисы бизнес-логики",
)
h2("7.4 Пакет com.deanery.security — безопасность")
table(
    ["Класс", "Тип", "Назначение"],
    [
        ["DatabaseUserRepository", "@Component", "Загрузка пользователей из БД, назначение ролей (AbstractDatabaseUserRepository<User>)"],
        ["FullAccessRole", "@ResourceRole", "Роль Administrator: полный доступ ко всем сущностям, экранам и меню (system-full-access)"],
        ["TeacherRole", "@ResourceRole", "Роль Teacher: выставление оценок и назначение экзаменов (scope UI)"],
        ["StudentRole", "@ResourceRole", "Роль Student: просмотр своих оценок и календаря (scope UI)"],
        ["UiMinimalRole", "@ResourceRole", "Минимальные права: вход и главное окно"],
        ["TeacherRowLevelRole", "@RowLevelRole", "Ограничение строк: только свои дисциплины/группы/студенты (teacher-rows)"],
        ["StudentRowLevelRole", "@RowLevelRole", "Ограничение строк: только своя запись и свои оценки (student-rows)"],
    ],
    caption="Классы безопасности",
)
h2("7.5 Пакет com.deanery.view — пользовательский интерфейс")
table(
    ["Класс", "ID/маршрут", "Назначение"],
    [
        ["LoginView", "LoginView / login", "Форма входа"],
        ["MainView", "MainView /", "Главное окно с боковым меню"],
        ["UserListView / UserDetailView", "User.list / users", "Список и карточка пользователей"],
        ["StudentListView / StudentDetailView", "Student.list / students", "Список (со средним баллом) и карточка студента"],
        ["StudentGroupListView / StudentGroupDetailView", "StudentGroup.list / groups", "Справочник групп"],
        ["DisciplineListView / DisciplineDetailView", "Discipline.list / disciplines", "Справочник дисциплин"],
        ["TeachingAssignmentListView / TeachingAssignmentDetailView", "TeachingAssignment.list / assignments", "Назначения преподавателей (преподаватель ↔ дисциплина ↔ группа)"],
        ["GradeListView / GradeDetailView", "Grade.list / grades", "Учёт оценок"],
        ["CourseWorkListView / CourseWorkDetailView", "CourseWork.list / courseworks", "Курсовые работы"],
        ["ExamListView / ExamDetailView", "Exam.list / exams", "Экзамены (создание события календаря)"],
        ["DebtListView / DebtDetailView", "Debt.list / debts", "Задолженности (кнопка «Отчёт PDF»)"],
        ["VedomostView", "VedomostView / vedomost", "Ведомость (DataGrid)"],
        ["VedomostRow", "(вспомогательный класс)", "Строка ведомости для таблицы"],
        ["CalendarView", "CalendarView / calendar", "Календарь событий по месяцу"],
    ],
    caption="Экраны приложения",
)

# ============================================================ 8
h1("8 Описание таблиц базы данных")
p("Схема базы данных создаётся Liquibase. Общие аудитные столбцы (VERSION, CREATED_BY, "
  "CREATED_DATE, LAST_MODIFIED_BY, LAST_MODIFIED_DATE, DELETED_BY, DELETED_DATE) присутствуют "
  "во всех предметных таблицах и ниже опущены для краткости, если не указано иное.")

def db_table(name, purpose, cols):
    h3(f"8.x Таблица {name}")
    p(purpose)
    rows = [[c, t, con, d] for (c, t, con, d) in cols]
    table(["Столбец", "Тип", "Ограничения", "Описание"], rows, caption=f"Структура таблицы {name}")

db_table("USER_", "Пользователи системы (аутентификация и разграничение доступа).", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("VERSION", "int", "NOT NULL", "Версия (оптимистичные блокировки)"),
    ("USERNAME", "varchar(255)", "NOT NULL, UNIQUE", "Логин"),
    ("PASSWORD", "varchar(255)", "—", "Хэш пароля (формат {noop} для admin)"),
    ("FIRST_NAME", "varchar(255)", "—", "Имя"),
    ("LAST_NAME", "varchar(255)", "—", "Фамилия"),
    ("EMAIL", "varchar(255)", "—", "Адрес электронной почты"),
    ("ACTIVE", "boolean", "—", "Признак активности учётной записи"),
    ("TIME_ZONE_ID", "varchar(255)", "—", "Часовой пояс"),
    ("CREATED_BY … DELETED_DATE", "см. BaseEntity", "—", "Аудитные столбцы"),
])
db_table("STUDENT_GROUP", "Учебные группы.", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("NAME", "varchar(100)", "NOT NULL", "Название группы (например, ПИ-21-1)"),
    ("COURSE_YEAR", "int", "—", "Курс"),
    ("SPECIALTY", "varchar(255)", "—", "Специальность"),
    ("FACULTY", "varchar(255)", "—", "Факультет"),
    ("VERSION, аудит", "—", "NOT NULL / —", "Служебные и аудитные столбцы"),
])
db_table("STUDENT", "Студенты.", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("LAST_NAME", "varchar(100)", "NOT NULL", "Фамилия"),
    ("FIRST_NAME", "varchar(100)", "NOT NULL", "Имя"),
    ("MIDDLE_NAME", "varchar(100)", "—", "Отчество"),
    ("RECORD_BOOK_NUMBER", "varchar(50)", "—", "Номер зачётной книжки"),
    ("ENROLLMENT_YEAR", "int", "—", "Год поступления"),
    ("STATUS", "varchar(50)", "—", "Статус (StudentStatus: ACTIVE и др.)"),
    ("GROUP_ID", "uuid", "FK -> STUDENT_GROUP", "Ссылка на учебную группу"),
    ("USER_ID", "uuid", "FK -> USER_", "Аккаунт студента (может быть пусто)"),
    ("VERSION, аудит", "—", "NOT NULL / —", "Служебные и аудитные столбцы"),
])
db_table("DISCIPLINE", "Дисциплины учебного плана.", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("NAME", "varchar(255)", "NOT NULL", "Название дисциплины"),
    ("CODE", "varchar(50)", "—", "Код дисциплины"),
    ("CREDITS", "int", "—", "Зачётные единицы"),
    ("DEPARTMENT", "varchar(255)", "—", "Кафедра"),
    ("VERSION, аудит", "—", "NOT NULL / —", "Служебные и аудитные столбцы"),
])
db_table("GRADE", "Оценки студентов (записи ведомости).", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("STUDENT_ID", "uuid", "FK -> STUDENT, NOT NULL", "Обучающийся"),
    ("DISCIPLINE_ID", "uuid", "FK -> DISCIPLINE, NOT NULL", "Дисциплина"),
    ("SEMESTER", "int", "—", "Семестр"),
    ("CONTROL_TYPE", "varchar(50)", "—", "Вид аттестации (ControlType)"),
    ("VALUE_", "int", "—", "Оценка (2–5); для незачёта — 2"),
    ("GRADE_DATE", "date", "—", "Дата выставления"),
    ("TEACHER", "varchar(255)", "—", "Преподаватель"),
    ("VERSION, аудит", "—", "NOT NULL / —", "Служебные и аудитные столбцы"),
])
db_table("COURSE_WORK", "Курсовые проекты студентов.", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("STUDENT_ID", "uuid", "FK -> STUDENT, NOT NULL", "Обучающийся"),
    ("DISCIPLINE_ID", "uuid", "FK -> DISCIPLINE, NOT NULL", "Дисциплина"),
    ("SEMESTER", "int", "—", "Семестр"),
    ("TOPIC", "varchar(500)", "NOT NULL", "Тема курсовой работы"),
    ("SUPERVISOR", "varchar(255)", "—", "Научный руководитель"),
    ("ISSUE_DATE", "date", "—", "Дата выдачи задания"),
    ("DUE_DATE", "date", "—", "Срок сдачи"),
    ("STATUS", "varchar(50)", "—", "Статус (CourseWorkStatus)"),
    ("GRADE", "int", "—", "Оценка за защиту"),
    ("VERSION, аудит", "—", "NOT NULL / —", "Служебные и аудитные столбцы"),
])
db_table("EXAM", "Назначенные экзамены по группам и дисциплинам.", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("DISCIPLINE_ID", "uuid", "FK -> DISCIPLINE, NOT NULL", "Дисциплина"),
    ("GROUP_ID", "uuid", "FK -> STUDENT_GROUP, NOT NULL", "Учебная группа"),
    ("EXAM_DATE_TIME", "timestamp", "NOT NULL", "Дата и время экзамена"),
    ("ROOM", "varchar(100)", "—", "Аудитория"),
    ("EXAMINER", "varchar(255)", "—", "Экзаменатор"),
    ("CONTROL_TYPE", "varchar(50)", "—", "Вид аттестации"),
    ("CALENDAR_EVENT_ID", "uuid", "FK -> CALENDAR_EVENT", "Связанное событие календаря"),
    ("VERSION, аудит", "—", "NOT NULL / —", "Служебные и аудитные столбцы"),
])
db_table("DEBT", "Академические задолженности.", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("STUDENT_ID", "uuid", "FK -> STUDENT, NOT NULL", "Обучающийся"),
    ("DISCIPLINE_ID", "uuid", "FK -> DISCIPLINE, NOT NULL", "Дисциплина"),
    ("SEMESTER", "int", "—", "Семестр"),
    ("KIND", "varchar(50)", "—", "Вид задолженности (DebtKind)"),
    ("DETECTED_DATE", "date", "—", "Дата обнаружения"),
    ("RESOLVED", "boolean", "—", "Признак погашения"),
    ("NOTE", "varchar(1000)", "—", "Примечание"),
    ("VERSION, аудит", "—", "NOT NULL / —", "Служебные и аудитные столбцы"),
])
db_table("CALENDAR_EVENT", "События календаря (экзамены, дедлайны курсовых).", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("TITLE", "varchar(255)", "NOT NULL", "Заголовок события"),
    ("DESCRIPTION", "varchar(1000)", "—", "Описание (аудитория, экзаменатор и т. п.)"),
    ("START_DATE_TIME", "timestamp", "NOT NULL", "Начало события"),
    ("END_DATE_TIME", "timestamp", "—", "Окончание события"),
    ("ALL_DAY", "boolean", "—", "Событие на весь день"),
    ("EVENT_TYPE", "varchar(50)", "—", "Тип (CalendarEventType)"),
    ("GROUP_ID", "uuid", "FK -> STUDENT_GROUP", "Связанная группа (может быть пусто)"),
    ("DISCIPLINE_ID", "uuid", "FK -> DISCIPLINE", "Связанная дисциплина (может быть пусто)"),
    ("VERSION, аудит", "—", "NOT NULL / —", "Служебные и аудитные столбцы"),
])
db_table("TEACHING_ASSIGNMENT", "Назначения преподавателей (кто ведёт какую дисциплину у какой группы).", [
    ("ID", "uuid", "PK", "Идентификатор"),
    ("TEACHER_ID", "uuid", "FK -> USER_, NOT NULL", "Преподаватель (аккаунт)"),
    ("DISCIPLINE_ID", "uuid", "FK -> DISCIPLINE, NOT NULL", "Дисциплина"),
    ("GROUP_ID", "uuid", "FK -> STUDENT_GROUP, NOT NULL", "Учебная группа"),
    ("SEMESTER", "int", "—", "Семестр"),
    ("VERSION, аудит", "—", "NOT NULL / —", "Служебные и аудитные столбцы"),
])
h3("8.x Служебные таблицы Jmix")
p("Помимо предметных таблиц, платформа создаёт служебные таблицы безопасности и пользовательских "
  "настроек интерфейса: SEC_RESOURCE_ROLE, SEC_ROW_LEVEL_ROLE, SEC_RESOURCE_POLICY, "
  "SEC_ROW_LEVEL_POLICY, SEC_ROLE_ASSIGNMENT, SEC_USER_SUBSTITUTION, FLOWUI_FILTER_CONFIGURATION, "
  "FLOWUI_USER_SETTINGS, DATABASECHANGELOG (журнал миграций Liquibase).")

# ============================================================ 9
h1("9 Запуск и конфигурация")
p("Основные параметры заданы в application.properties.")
code("""main.datasource.url=jdbc:postgresql://localhost:5433/deanery
main.datasource.username=postgres
main.datasource.password=postgres

main.liquibase.change-log=com/deanery/liquibase/changelog.xml
jmix.ui.login-view-id=LoginView
jmix.ui.main-view-id=MainView
jmix.ui.menu-config=com/deanery/menu.xml
ui.login.defaultUsername=admin
ui.login.defaultPassword=admin""")
p("Запуск выполняется скриптом run.sh: поднимается контейнер PostgreSQL (порт 5433), создаётся "
  "база deanery, определяется JDK 21 и запускается ./gradlew bootRun.")
code("""/home/user/deanery/run.sh          # приложение: http://localhost:8080 (admin/admin)""")

# ============================================================ 10
h1("10 Тестовые данные")
p("Демонстрационные данные создаются компонентом DemoDataInitializer при первом запуске "
  "(если студентов ещё нет) и формируются через сервисы, что сразу демонстрирует автосоздание "
  "событий календаря и генерацию задолженностей.")
table(
    ["Данные", "Количество"],
    [
        ["Учебные группы", "2 (ПИ-21-1, ПИ-22-2)"],
        ["Дисциплины", "4"],
        ["Студенты", "6"],
        ["Оценки", "17"],
        ["Курсовые работы", "2 (одна со статусом FAILED)"],
        ["Экзамены", "3"],
        ["События календаря", "5 (3 экзамена + 2 дедлайна курсовых)"],
        ["Задолженности", "4 (по оценкам и по курсовой)"],
    ],
    caption="Состав демонстрационных данных",
)
p("Дополнительно метод initAccounts() создаёт тестовые аккаунты (привязка аккаунта к записи "
  "студента через Student.user, преподавателя и его назначения) — для ручной проверки "
  "разграничения доступа.")
table(
    ["Роль", "Логин", "Пароль", "Кто / что видит"],
    [
        ["Administrator", "admin", "admin", "Полный доступ"],
        ["Teacher", "teacher", "teacher", "Соколов А.А.; свои дисциплины (Программирование, Базы данных), свои группы и их студенты"],
        ["Student", "student", "student", "Иванов Иван (ПИ-21-1); только свои оценки + календарь"],
        ["Student", "petrov", "student", "Петров Пётр (ПИ-21-1)"],
        ["Student", "sidorova", "student", "Сидорова Анна (ПИ-21-1)"],
        ["Student", "kuznetsov", "student", "Кузнецов Дмитрий (ПИ-21-1)"],
        ["Student", "smirnova", "student", "Смирнова Ольга (ПИ-22-2)"],
        ["Student", "volkov", "student", "Волков Сергей (ПИ-22-2)"],
    ],
    caption="Тестовые учётные записи",
)

# ============================================================ ЗАКЛЮЧЕНИЕ
h1("ЗАКЛЮЧЕНИЕ")
p("В ходе работы разработано веб-приложение «Деканат» на платформе Jmix 2.8.6. Реализованы: "
  "модель данных из десяти сущностей, вычисляемый средний балл, ведомость на DataGrid, "
  "PDF-отчёт по задолженностям, автоматическое создание событий календаря при назначении "
  "экзаменов и курсовых, разграничение доступа с ролями (администратор, преподаватель, студент) "
  "и row-level фильтрацией данных, а также миграции базы данных.")
p("Приложение собрано, запущено и проверено на демонстрационных данных. В ходе отладки выявлены "
  "и устранены типовые ошибки Jmix: отсутствие @JmixEntity на базовом классе и необходимость "
  "явной привязки данных (metaClass / dataContainer) для компонентов DataGrid и EntityPicker.")

# ============================================================ ИСТОЧНИКИ
h1("СПИСОК ИСПОЛЬЗОВАННЫХ ИСТОЧНИКОВ")
ol([
    "Jmix Documentation. — URL: https://docs.jmix.io (дата обращения: 2026).",
    "Spring Boot Reference Documentation. — URL: https://spring.io/projects/spring-boot.",
    "Vaadin Flow Documentation. — URL: https://vaadin.com/docs.",
    "PostgreSQL 16 Documentation. — URL: https://www.postgresql.org/docs/16/.",
    "Liquibase Documentation. — URL: https://docs.liquibase.com.",
    "OpenPDF Project. — URL: https://github.com/LibrePDF/OpenPDF.",
    "EclipseLink Documentation. — URL: https://eclipse.dev/eclipselink/.",
    "ГОСТ 7.32-2017. Отчёт о научно-исследовательской работе. Структура и правила оформления.",
    "ГОСТ 2.105-95. Общие требования к текстовым документам.",
])

# ============================================================ ПРИЛОЖЕНИЯ
h1("ПРИЛОЖЕНИЕ А. Структура проекта")
code("""deanery/
├─ build.gradle                  # Jmix 2.8.6, Spring Boot 3.5, зависимости
├─ settings.gradle
├─ gradle/wrapper/…              # Gradle wrapper
├─ run.sh                        # скрипт запуска (PostgreSQL + JDK + bootRun)
└─ src/main/
   ├─ java/com/deanery/
   │  ├─ DeaneryApplication.java         # точка входа
   │  ├─ DemoDataInitializer.java        # демо-данные
   │  ├─ entity/                         # BaseEntity + 10 сущностей + 5 перечислений
   │  ├─ service/                        # 6 сервисов
   │  ├─ security/                       # роли, DatabaseUserRepository
   │  └─ view/                           # экраны
   └─ resources/
      ├─ application.properties
      ├─ com/deanery/menu.xml            # навигация
      ├─ com/deanery/messages.properties # русские подписи
      ├─ com/deanery/liquibase/          # миграции схемы
      ├─ com/deanery/view/…              # XML-дескрипторы экранов
      └─ fonts/DejaVuSans*.ttf           # шрифты для PDF (кириллица)""")

h1("ПРИЛОЖЕНИЕ Б. Глоссарий")
GLOSSARY = [
    ("Jmix", "Платформа для быстрой разработки корпоративных веб-приложений на Spring Boot; предоставляет ORM-обвязку, UI-кит, безопасность и миграции."),
    ("Spring Boot", "Фреймворк для создания приложений на Java с автоконфигурацией и встроенным сервером."),
    ("Java", "Объектно-ориентированный язык программирования; в проекте используется версия 21 (LTS)."),
    ("PostgreSQL", "Свободная объектно-реляционная СУБД, используемая для хранения данных."),
    ("Vaadin Flow", "Фреймворк для построения веб-интерфейса на Java (серверный рендеринг, web components)."),
    ("EclipseLink", "Реализация спецификации JPA (ORM-провайдер), применяемая в Jmix."),
    ("JPA", "Java Persistence API — стандарт объектно-реляционного отображения в Java."),
    ("ORM", "Object-Relational Mapping — отображение объектов на таблицы базы данных."),
    ("Liquibase", "Инструмент версионирования и применения миграций схемы базы данных."),
    ("DataManager", "Сервис Jmix для загрузки и сохранения сущностей (единая точка доступа к данным)."),
    ("Сущность (Entity)", "Java-класс, отображаемый на таблицу базы данных; помечается @JmixEntity."),
    ("@MappedSuperclass", "Аннотация JPA: класс не имеет своей таблицы, а его поля наследуются сущностями."),
    ("MetaClass / метамодель", "Модель описания сущностей и их свойств, используемая Jmix для UI и запросов."),
    ("Fetch-план (FetchPlan)", "Описание набора загружаемых свойств сущности (для оптимизации запросов)."),
    ("View (экран)", "Единица интерфейса Flow UI: XML-дескриптор и Java-класс-контроллер."),
    ("ViewController", "Аннотация, задающая строковый идентификатор экрана (используется в меню и навигации)."),
    ("DataGrid", "Компонент табличного вывода данных в Jmix Flow UI."),
    ("EntityPicker", "Компонент выбора связанной сущности (с кнопкой поиска)."),
    ("@Subscribe", "Аннотация Jmix, связывающая метод-обработчик с событием экрана или действием компонента."),
    ("EnumClass", "Интерфейс Jmix для перечислений, хранимых в БД в виде строкового кода."),
    ("JmixUserDetails", "Интерфейс, реализуемый сущностью-пользователем для интеграции с безопасностью."),
    ("Аудитные поля", "Служебные поля (кто/когда создал и изменил), заполняемые автоматически."),
    ("Мягкое удаление (soft delete)", "Пометка записи как удалённой без физического удаления из БД."),
    ("Оптимистичная блокировка", "Механизм контроля параллельного изменения через поле версии (VERSION)."),
    ("Средний балл (GPA)", "Среднее арифметическое значений оценок студента."),
    ("Ведомость", "Таблица успеваемости группы по дисциплине за семестр."),
    ("Задолженность", "Несданный экзамен/зачёт или незащищённая курсовая работа."),
    ("Курсовой проект", "Учебная работа студента по дисциплине под руководством преподавателя."),
    ("PDF", "Portable Document Format — формат электронного документа для печати отчётов."),
    ("OpenPDF", "Библиотека генерации PDF-документов на Java (используется для отчёта)."),
    ("UUID", "Универсальный уникальный идентификатор (128-бит), применяется как первичный ключ."),
    ("PK / FK", "Первичный ключ (Primary Key) / внешний ключ (Foreign Key)."),
    ("Gradle", "Система сборки проекта; используется Gradle Wrapper версии 8.14.3."),
    ("GOST (ГОСТ)", "Государственный стандарт; оформление отчёта выполнено по ГОСТ 7.32-2017."),
]
table(["Термин", "Определение"], [list(x) for x in GLOSSARY], caption="Глоссарий терминов")

h1("ПРИЛОЖЕНИЕ В. Перечень экранов")
table(
    ["Экран", "Маршрут", "Назначение"],
    [
        ["LoginView", "/login", "Вход в систему"],
        ["MainView", "/", "Главное окно (меню)"],
        ["StudentListView / StudentDetailView", "/students", "Студенты (средний балл, задолженность)"],
        ["StudentGroupListView / StudentGroupDetailView", "/groups", "Группы"],
        ["DisciplineListView / DisciplineDetailView", "/disciplines", "Дисциплины"],
        ["TeachingAssignmentListView / TeachingAssignmentDetailView", "/assignments", "Назначения преподавателей"],
        ["GradeListView / GradeDetailView", "/grades", "Оценки"],
        ["CourseWorkListView / CourseWorkDetailView", "/courseworks", "Курсовые работы"],
        ["ExamListView / ExamDetailView", "/exams", "Экзамены"],
        ["DebtListView / DebtDetailView", "/debts", "Задолженности (кнопка PDF)"],
        ["VedomostView", "/vedomost", "Ведомость"],
        ["CalendarView", "/calendar", "Календарь событий"],
        ["UserListView / UserDetailView", "/users", "Пользователи"],
    ],
    caption="Перечень экранов приложения",
)

# ================================================================== PRE-PASS (подсчёт рисунков/таблиц)
def count_assets():
    figs = sum(1 for k, _ in B if k == "img")
    tabs = sum(1 for k, _ in B if k == "table")
    return figs, tabs

FIGS, TABS = count_assets()
for i, (k, v) in enumerate(B):
    if k == "p" and v == "__ABSTRACT_STATS__":
        B[i] = ("p", f"Отчёт содержит {FIGS} рисунков, {TABS} таблиц, 9 источников, "
                      f"3 приложения. Графическая часть включает ERD, диаграммы классов, "
                      f"компонентов, последовательностей, вариантов использования и алгоритма.")

# ================================================================== РЕНДЕР MD
def render_md():
    out = []; fig = 0; tab = 0
    for kind, payload in B:
        if kind == "titlepage":
            out.append("::: titlepage\n" + "\n".join(payload) + "\n:::\n")
        elif kind == "toc":
            out.append("**СОДЕРЖАНИЕ**\n")
        elif kind == "pagebreak":
            out.append("\n---\n")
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

# ================================================================== РЕНДЕР HTML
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
           '<title>Отчёт — Аналитическая платформа «Деканат»</title>',
           f'<style>{CSS}</style></head><body><div class="page">']
    fig = 0; tab = 0
    for kind, payload in B:
        if kind == "titlepage":
            out.append('<div class="title">' + "<br>".join(_html.escape(x) if x else "&nbsp;" for x in payload) + "</div>")
        elif kind == "toc":
            out.append("<h1>СОДЕРЖАНИЕ</h1>")
        elif kind == "pagebreak":
            out.append('<hr style="border:none;border-top:1px dashed #cbd5e1;margin:30px 0">')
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

# ================================================================== РЕНДЕР DOCX (ГОСТ)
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
                para(line, align=WD_ALIGN_PARAGRAPH.CENTER, indent=False, size=13,
                     bold=line in ("ОТЧЁТ",) )
            doc.add_page_break()
        elif kind == "toc":
            h = doc.add_heading("СОДЕРЖАНИЕ", level=1)
            for r in h.runs: _set_font(r, size=14, bold=True)
            add_toc_field(doc)
            doc.add_page_break()
        elif kind == "pagebreak":
            doc.add_page_break()
        elif kind == "h1":
            h = doc.add_heading(payload, level=1)
            for r in h.runs: _set_font(r, size=14, bold=True)
        elif kind == "h2":
            h = doc.add_heading(payload, level=2)
            for r in h.runs: _set_font(r, size=14, bold=True)
        elif kind == "h3":
            h = doc.add_heading(payload, level=3)
            for r in h.runs: _set_font(r, size=14, bold=True)
        elif kind == "p":
            para(payload)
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

# ================================================================== MAIN
if __name__ == "__main__":
    with open(OUT_MD, "w", encoding="utf-8") as f:
        f.write(render_md())
    with open(OUT_HTML, "w", encoding="utf-8") as f:
        f.write(render_html())
    render_docx()
    figs, tabs = FIGS, TABS
    print("OK:")
    print(f"   рисунков: {figs}, таблиц: {tabs}")
    print("  ", OUT_MD)
    print("  ", OUT_HTML)
    print("  ", OUT_DOCX)
