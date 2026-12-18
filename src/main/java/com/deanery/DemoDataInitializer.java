package com.deanery;

import com.deanery.entity.AcademicGroup;
import com.deanery.entity.AcademicLeave;
import com.deanery.entity.CourseProject;
import com.deanery.entity.Curriculum;
import com.deanery.entity.Discipline;
import com.deanery.entity.ExamSchedule;
import com.deanery.entity.Grade;
import com.deanery.entity.ProjectAssignment;
import com.deanery.entity.ProjectStatus;
import com.deanery.entity.StudentCard;
import com.deanery.entity.User;
import com.deanery.service.DebtListService;
import com.deanery.service.ExamScheduleService;
import io.jmix.core.DataManager;
import io.jmix.core.security.SystemAuthenticator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Наполняет базу демонстрационными данными при первом запуске.
 */
@Component("deanery_DemoDataInitializer")
public class DemoDataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);

    private final DataManager dataManager;
    private final SystemAuthenticator systemAuthenticator;
    private final ExamScheduleService examScheduleService;
    private final DebtListService debtListService;

    public DemoDataInitializer(DataManager dataManager,
                               SystemAuthenticator systemAuthenticator,
                               ExamScheduleService examScheduleService,
                               DebtListService debtListService) {
        this.dataManager = dataManager;
        this.systemAuthenticator = systemAuthenticator;
        this.examScheduleService = examScheduleService;
        this.debtListService = debtListService;
    }

    @EventListener
    public void onApplicationStarted(ApplicationStartedEvent event) {
        systemAuthenticator.runWithSystem(this::initData);
    }

    private void initData() {
        Long count = dataManager.loadValue("select count(s) from StudentCard s", Long.class).one();
        if (count != null && count > 0) {
            return;
        }
        log.info("Инициализация демонстрационных данных деканата...");

        AcademicGroup g1 = createGroup("ПИ-21-1", 2021, "Иванова Т.П.");
        AcademicGroup g2 = createGroup("ПИ-22-2", 2022, "Соколов А.А.");

        Discipline d1 = createDiscipline("Математический анализ", "Высшая математика", 144, 1);
        Discipline d2 = createDiscipline("Программирование", "ИВТ", 180, 1);
        Discipline d3 = createDiscipline("Базы данных", "ИВТ", 144, 2);
        Discipline d4 = createDiscipline("Физика", "Общая физика", 108, 1);

        createCurriculum(g1, d1, 1);
        createCurriculum(g1, d2, 1);
        createCurriculum(g1, d3, 2);
        createCurriculum(g2, d1, 1);
        createCurriculum(g2, d4, 1);

        StudentCard s1 = createStudent(g1, "Иванов", "Иван", "Иванович", new BigDecimal("5000"), null);
        StudentCard s2 = createStudent(g1, "Петров", "Пётр", "Петрович", new BigDecimal("5000"), null);
        StudentCard s3 = createStudent(g1, "Сидорова", "Анна", "Сергеевна", new BigDecimal("7000"), "Сирота");
        StudentCard s4 = createStudent(g1, "Кузнецов", "Дмитрий", "Алексеевич", BigDecimal.ZERO, null);
        StudentCard s5 = createStudent(g2, "Смирнова", "Ольга", "Игоревна", new BigDecimal("5000"), null);
        StudentCard s6 = createStudent(g2, "Волков", "Сергей", "Николаевич", BigDecimal.ZERO, null);

        createGrade(s1, d1, 5);
        createGrade(s1, d2, 4);
        createGrade(s1, d3, 5);
        createGrade(s2, d1, 4);
        createGrade(s2, d2, 3);
        createGrade(s2, d3, 4);
        createGrade(s3, d1, 5);
        createGrade(s3, d2, 5);
        createGrade(s3, d3, 5);
        createGrade(s4, d1, 2);
        createGrade(s4, d2, 3);
        createGrade(s4, d3, 2);
        createGrade(s5, d1, 4);
        createGrade(s5, d4, 5);
        createGrade(s6, d1, 3);
        createGrade(s6, d4, 2);

        // Курсовые проекты и назначения
        CourseProject p1 = createProject("Разработка базы данных деканата", d3);
        CourseProject p2 = createProject("Веб-приложение для учёта успеваемости", d2);
        createAssignment(s1, p1, ProjectStatus.DEFENDED);
        createAssignment(s2, p2, ProjectStatus.IN_PROGRESS);
        createAssignment(s3, p1, ProjectStatus.ISSUED);

        // Расписание экзаменов (автоматически создаётся событие календаря)
        scheduleExam(d3, g1, LocalDate.now().plusDays(3), LocalTime.of(10, 0), "305", "Орлов О.О.");
        scheduleExam(d1, g1, LocalDate.now().plusDays(5), LocalTime.of(9, 0), "201", "Иванова Т.П.");
        scheduleExam(d4, g2, LocalDate.now().plusDays(7), LocalTime.of(11, 0), "201", "Морозов В.В.");

        // Академический отпуск
        createLeave(s5, "Медицинские показания", LocalDate.now().minusMonths(1), LocalDate.now().plusMonths(5));

        // Привязка учётных записей к данным (для row-level доступа)
        User studentUser = findUser("student");
        User teacherUser = findUser("teacher");
        if (studentUser != null) {
            s1.setUser(studentUser);
            dataManager.save(s1);
        }
        if (teacherUser != null) {
            for (Discipline d : new Discipline[]{d2, d3, d4}) {
                d.setTeacher(teacherUser);
                dataManager.save(d);
            }
        }

        // Формирование списка должников (оценки < 3)
        debtListService.generateDebts(null);

        log.info("Демонстрационные данные деканата созданы.");
    }

    private AcademicGroup createGroup(String name, int year, String curator) {
        AcademicGroup g = dataManager.create(AcademicGroup.class);
        g.setName(name);
        g.setEnrollmentYear(year);
        g.setCurator(curator);
        return dataManager.save(g);
    }

    private Discipline createDiscipline(String name, String department, int workload, int semester) {
        Discipline d = dataManager.create(Discipline.class);
        d.setName(name);
        d.setDepartment(department);
        d.setWorkload(workload);
        d.setSemester(semester);
        return dataManager.save(d);
    }

    private void createCurriculum(AcademicGroup group, Discipline discipline, int semester) {
        Curriculum c = dataManager.create(Curriculum.class);
        c.setGroup(group);
        c.setDiscipline(discipline);
        c.setSemester(semester);
        dataManager.save(c);
    }

    private StudentCard createStudent(AcademicGroup group, String last, String first, String middle,
                                      BigDecimal scholarship, String benefits) {
        StudentCard s = dataManager.create(StudentCard.class);
        s.setGroup(group);
        s.setLastName(last);
        s.setFirstName(first);
        s.setMiddleName(middle);
        s.setScholarship(scholarship);
        s.setBenefits(benefits);
        return dataManager.save(s);
    }

    private void createGrade(StudentCard student, Discipline discipline, int score) {
        Grade grade = dataManager.create(Grade.class);
        grade.setStudent(student);
        grade.setDiscipline(discipline);
        grade.setScore(score);
        grade.setGradeDate(LocalDate.now().minusDays(20));
        dataManager.save(grade);
    }

    private CourseProject createProject(String topic, Discipline discipline) {
        CourseProject p = dataManager.create(CourseProject.class);
        p.setTopic(topic);
        p.setDiscipline(discipline);
        return dataManager.save(p);
    }

    private void createAssignment(StudentCard student, CourseProject project, ProjectStatus status) {
        ProjectAssignment a = dataManager.create(ProjectAssignment.class);
        a.setStudent(student);
        a.setCourseProject(project);
        a.setStatus(status);
        dataManager.save(a);
    }

    private void scheduleExam(Discipline discipline, AcademicGroup group, LocalDate date,
                              LocalTime time, String room, String teacher) {
        ExamSchedule exam = dataManager.create(ExamSchedule.class);
        exam.setDiscipline(discipline);
        exam.setGroup(group);
        exam.setExamDate(date);
        exam.setExamTime(time);
        exam.setRoom(room);
        exam.setTeacher(teacher);
        examScheduleService.scheduleExam(exam);
    }

    private void createLeave(StudentCard student, String reason, LocalDate start, LocalDate end) {
        AcademicLeave leave = dataManager.create(AcademicLeave.class);
        leave.setStudent(student);
        leave.setReason(reason);
        leave.setStartDate(start);
        leave.setEndDate(end);
        dataManager.save(leave);
    }

    private User findUser(String username) {
        return dataManager.load(User.class)
                .query("select u from User u where u.username = :u")
                .parameter("u", username)
                .optional()
                .orElse(null);
    }
}
