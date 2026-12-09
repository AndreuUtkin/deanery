package com.deanery;

import com.deanery.entity.ControlType;
import com.deanery.entity.CourseWork;
import com.deanery.entity.CourseWorkStatus;
import com.deanery.entity.Discipline;
import com.deanery.entity.Exam;
import com.deanery.entity.Grade;
import com.deanery.entity.Student;
import com.deanery.entity.StudentGroup;
import com.deanery.entity.StudentStatus;
import com.deanery.entity.TeachingAssignment;
import com.deanery.entity.User;
import com.deanery.service.CourseWorkService;
import com.deanery.service.DebtService;
import com.deanery.service.ExamService;
import io.jmix.core.DataManager;
import io.jmix.core.security.SystemAuthenticator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Наполняет базу демонстрационными данными при первом запуске.
 */
@Component("deanery_DemoDataInitializer")
public class DemoDataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);

    private final DataManager dataManager;
    private final SystemAuthenticator systemAuthenticator;
    private final CourseWorkService courseWorkService;
    private final ExamService examService;
    private final DebtService debtService;

    public DemoDataInitializer(DataManager dataManager,
                               SystemAuthenticator systemAuthenticator,
                               CourseWorkService courseWorkService,
                               ExamService examService,
                               DebtService debtService) {
        this.dataManager = dataManager;
        this.systemAuthenticator = systemAuthenticator;
        this.courseWorkService = courseWorkService;
        this.examService = examService;
        this.debtService = debtService;
    }

    @EventListener
    public void onApplicationStarted(ApplicationStartedEvent event) {
        systemAuthenticator.runWithSystem(() -> {
            initData();
            initAccounts();
        });
    }

    private void initData() {
        Long studentCount = dataManager.loadValue("select count(s) from Student s", Long.class).one();
        if (studentCount != null && studentCount > 0) {
            return;
        }
        log.info("Инициализация демонстрационных данных деканата...");

        StudentGroup g1 = createGroup("ПИ-21-1", 3, "Программная инженерия", "ФИТ");
        StudentGroup g2 = createGroup("ПИ-22-2", 2, "Программная инженерия", "ФИТ");

        Discipline d1 = createDiscipline("Математический анализ", "MATH101", 4, "Высшая математика");
        Discipline d2 = createDiscipline("Программирование", "PROG201", 5, "ИВТ");
        Discipline d3 = createDiscipline("Базы данных", "DB301", 4, "ИВТ");
        Discipline d4 = createDiscipline("Физика", "PHY102", 3, "Общая физика");

        Student s1 = createStudent("Иванов", "Иван", "Иванович", "21-0001", g1);
        Student s2 = createStudent("Петров", "Пётр", "Петрович", "21-0002", g1);
        Student s3 = createStudent("Сидорова", "Анна", "Сергеевна", "21-0003", g1);
        Student s4 = createStudent("Кузнецов", "Дмитрий", "Алексеевич", "21-0004", g1);
        Student s5 = createStudent("Смирнова", "Ольга", "Игоревна", "22-0005", g2);
        Student s6 = createStudent("Волков", "Сергей", "Николаевич", "22-0006", g2);

        // Оценки первого семестра
        createGrade(s1, d1, 1, ControlType.EXAM, 5, "Иванова Т.П.");
        createGrade(s1, d2, 1, ControlType.EXAM, 4, "Соколов А.А.");
        createGrade(s1, d4, 1, ControlType.CREDIT, 5, "Морозов В.В.");
        createGrade(s2, d1, 1, ControlType.EXAM, 4, "Иванова Т.П.");
        createGrade(s2, d2, 1, ControlType.EXAM, 3, "Соколов А.А.");
        createGrade(s3, d1, 1, ControlType.EXAM, 5, "Иванова Т.П.");
        createGrade(s3, d2, 1, ControlType.EXAM, 5, "Соколов А.А.");
        createGrade(s3, d4, 1, ControlType.CREDIT, 4, "Морозов В.В.");
        // У Кузнецова — задолженности
        createGrade(s4, d1, 1, ControlType.EXAM, 2, "Иванова Т.П.");
        createGrade(s4, d2, 1, ControlType.EXAM, 3, "Соколов А.А.");
        createGrade(s4, d4, 1, ControlType.CREDIT, 2, "Морозов В.В.");

        // Оценки второго семестра
        createGrade(s1, d3, 2, ControlType.EXAM, 5, "Орлов О.О.");
        createGrade(s2, d3, 2, ControlType.EXAM, 4, "Орлов О.О.");
        createGrade(s3, d3, 2, ControlType.DIFFERENTIATED_CREDIT, 5, "Орлов О.О.");
        createGrade(s4, d3, 2, ControlType.EXAM, 2, "Орлов О.О.");
        createGrade(s5, d1, 2, ControlType.EXAM, 4, "Иванова Т.П.");
        createGrade(s6, d1, 2, ControlType.EXAM, 3, "Иванова Т.П.");

        // Курсовые проекты (создаются через сервис — событие календаря по сроку сдачи)
        CourseWork cw1 = dataManager.create(CourseWork.class);
        cw1.setStudent(s1);
        cw1.setDiscipline(d3);
        cw1.setSemester(2);
        cw1.setTopic("Разработка базы данных деканата");
        cw1.setSupervisor("Орлов О.О.");
        cw1.setIssueDate(LocalDate.now().minusDays(20));
        cw1.setDueDate(LocalDate.now().plusDays(14));
        cw1.setStatus(CourseWorkStatus.ASSIGNED);
        courseWorkService.assignCourseWork(cw1);

        CourseWork cw2 = dataManager.create(CourseWork.class);
        cw2.setStudent(s2);
        cw2.setDiscipline(d2);
        cw2.setSemester(2);
        cw2.setTopic("Веб-приложение для учёта успеваемости");
        cw2.setSupervisor("Соколов А.А.");
        cw2.setIssueDate(LocalDate.now().minusDays(40));
        cw2.setDueDate(LocalDate.now().minusDays(5));
        cw2.setStatus(CourseWorkStatus.FAILED);
        courseWorkService.assignCourseWork(cw2);

        // Экзамены (создаются через сервис — автоматически событие календаря)
        createExam(d3, g1, LocalDateTime.now().plusDays(3).withHour(10).withMinute(0),
                "305", "Орлов О.О.", ControlType.EXAM);
        createExam(d1, g1, LocalDateTime.now().plusDays(5).withHour(9).withMinute(0),
                "201", "Иванова Т.П.", ControlType.EXAM);
        createExam(d1, g2, LocalDateTime.now().plusDays(7).withHour(11).withMinute(0),
                "201", "Иванова Т.П.", ControlType.EXAM);

        // Формирование задолженностей по данным
        debtService.generateDebts(g1, null);
        debtService.generateDebts(g2, null);

        log.info("Демонстрационные данные деканата созданы.");
    }

    private StudentGroup createGroup(String name, int courseYear, String specialty, String faculty) {
        StudentGroup group = dataManager.create(StudentGroup.class);
        group.setName(name);
        group.setCourseYear(courseYear);
        group.setSpecialty(specialty);
        group.setFaculty(faculty);
        return dataManager.save(group);
    }

    private Discipline createDiscipline(String name, String code, int credits, String department) {
        Discipline discipline = dataManager.create(Discipline.class);
        discipline.setName(name);
        discipline.setCode(code);
        discipline.setCredits(credits);
        discipline.setDepartment(department);
        return dataManager.save(discipline);
    }

    private Student createStudent(String lastName, String firstName, String middleName,
                                  String recordBook, StudentGroup group) {
        Student student = dataManager.create(Student.class);
        student.setLastName(lastName);
        student.setFirstName(firstName);
        student.setMiddleName(middleName);
        student.setRecordBookNumber(recordBook);
        student.setEnrollmentYear(group.getCourseYear() != null
                ? LocalDate.now().getYear() - group.getCourseYear() + 1 : LocalDate.now().getYear());
        student.setStatus(StudentStatus.ACTIVE);
        student.setGroup(group);
        return dataManager.save(student);
    }

    private void createGrade(Student student, Discipline discipline, int semester,
                             ControlType controlType, int value, String teacher) {
        Grade grade = dataManager.create(Grade.class);
        grade.setStudent(student);
        grade.setDiscipline(discipline);
        grade.setSemester(semester);
        grade.setControlType(controlType);
        grade.setValue(value);
        grade.setGradeDate(LocalDate.now().minusDays(30));
        grade.setTeacher(teacher);
        dataManager.save(grade);
    }

    private void createExam(Discipline discipline, StudentGroup group, LocalDateTime dateTime,
                            String room, String examiner, ControlType controlType) {
        Exam exam = dataManager.create(Exam.class);
        exam.setDiscipline(discipline);
        exam.setGroup(group);
        exam.setExamDateTime(dateTime);
        exam.setRoom(room);
        exam.setExaminer(examiner);
        exam.setControlType(controlType);
        examService.scheduleExam(exam);
    }

    // ---------------------------------------------------------------- аккаунты

    /**
     * Тестовые аккаунты студентов (связаны с записями Student) и преподаватель
     * с назначениями. Идемпотентно: если преподаватель уже создан — выход.
     */
    private void initAccounts() {
        if (findUser("teacher") != null) {
            return;
        }
        log.info("Инициализация тестовых аккаунтов и назначений преподавателей...");

        User teacher = findOrCreateUser("teacher", "teacher", "Алексей", "Соколов");

        linkStudent("21-0001", findOrCreateUser("student", "student", "Иван", "Иванов"));
        linkStudent("21-0002", findOrCreateUser("petrov", "student", "Пётр", "Петров"));
        linkStudent("21-0003", findOrCreateUser("sidorova", "student", "Анна", "Сидорова"));
        linkStudent("21-0004", findOrCreateUser("kuznetsov", "student", "Дмитрий", "Кузнецов"));
        linkStudent("22-0005", findOrCreateUser("smirnova", "student", "Ольга", "Смирнова"));
        linkStudent("22-0006", findOrCreateUser("volkov", "student", "Сергей", "Волков"));

        StudentGroup g1 = findGroup("ПИ-21-1");
        StudentGroup g2 = findGroup("ПИ-22-2");
        Discipline prog = findDiscipline("PROG201");
        Discipline db = findDiscipline("DB301");

        createAssignment(teacher, prog, g1, 1);
        createAssignment(teacher, prog, g2, 1);
        createAssignment(teacher, db, g1, 2);

        log.info("Тестовые аккаунты и назначения созданы.");
    }

    private User findUser(String username) {
        return dataManager.load(User.class)
                .query("select u from User u where u.username = :u")
                .parameter("u", username)
                .optional().orElse(null);
    }

    private User findOrCreateUser(String username, String password, String firstName, String lastName) {
        User existing = findUser(username);
        if (existing != null) {
            return existing;
        }
        User user = dataManager.create(User.class);
        user.setUsername(username);
        user.setPassword("{noop}" + password);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setActive(true);
        return dataManager.save(user);
    }

    private void linkStudent(String recordBook, User user) {
        Student student = dataManager.load(Student.class)
                .query("select s from Student s where s.recordBookNumber = :rb")
                .parameter("rb", recordBook)
                .optional().orElse(null);
        if (student != null && student.getUser() == null) {
            student.setUser(user);
            dataManager.save(student);
        }
    }

    private StudentGroup findGroup(String name) {
        return dataManager.load(StudentGroup.class)
                .query("select g from StudentGroup g where g.name = :n")
                .parameter("n", name)
                .optional().orElse(null);
    }

    private Discipline findDiscipline(String code) {
        return dataManager.load(Discipline.class)
                .query("select d from Discipline d where d.code = :c")
                .parameter("c", code)
                .optional().orElse(null);
    }

    private void createAssignment(User teacher, Discipline discipline, StudentGroup group, int semester) {
        if (discipline == null || group == null) {
            return;
        }
        TeachingAssignment ta = dataManager.create(TeachingAssignment.class);
        ta.setTeacher(teacher);
        ta.setDiscipline(discipline);
        ta.setGroup(group);
        ta.setSemester(semester);
        dataManager.save(ta);
    }
}
