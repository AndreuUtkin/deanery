package com.deanery.service;

import com.deanery.entity.ControlType;
import com.deanery.entity.CourseWork;
import com.deanery.entity.CourseWorkStatus;
import com.deanery.entity.Debt;
import com.deanery.entity.DebtKind;
import com.deanery.entity.Grade;
import com.deanery.entity.StudentGroup;
import io.jmix.core.DataManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Сервис учёта академических задолженностей.
 */
@Service
public class DebtService {

    private final DataManager dataManager;

    public DebtService(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    public List<Debt> findOpenDebts() {
        return dataManager.load(Debt.class)
                .query("select d from Debt d where (d.resolved = false or d.resolved is null) " +
                        "order by d.student.lastName")
                .list();
    }

    public List<Debt> findAllDebts() {
        return dataManager.load(Debt.class)
                .query("select d from Debt d order by d.student.lastName")
                .list();
    }

    /**
     * Сканирует оценки и курсовые проекты группы и создаёт отсутствующие записи
     * о задолженностях. Возвращает список созданных задолженностей.
     */
    @Transactional
    public List<Debt> generateDebts(StudentGroup group, Integer semester) {
        List<Debt> created = new ArrayList<>();
        created.addAll(generateExamDebts(group, semester));
        created.addAll(generateCourseWorkDebts(group, semester));
        return created;
    }

    private List<Debt> generateExamDebts(StudentGroup group, Integer semester) {
        StringBuilder query = new StringBuilder(
                "select g from Grade g where g.student.group = :group and g.value < 3");
        if (semester != null) {
            query.append(" and g.semester = :semester");
        }
        var loader = dataManager.load(Grade.class)
                .query(query.toString())
                .parameter("group", group);
        if (semester != null) {
            loader = loader.parameter("semester", semester);
        }

        List<Debt> created = new ArrayList<>();
        for (Grade grade : loader.list()) {
            DebtKind kind = toDebtKind(grade.getControlType());
            if (existsDebt(grade.getStudent().getId(), grade.getDiscipline().getId(),
                    grade.getSemester(), kind)) {
                continue;
            }
            Debt debt = dataManager.create(Debt.class);
            debt.setStudent(grade.getStudent());
            debt.setDiscipline(grade.getDiscipline());
            debt.setSemester(grade.getSemester());
            debt.setKind(kind);
            debt.setDetectedDate(LocalDate.now());
            debt.setResolved(false);
            debt.setNote("Неудовлетворительная оценка: " + grade.getValue());
            created.add(dataManager.save(debt));
        }
        return created;
    }

    private List<Debt> generateCourseWorkDebts(StudentGroup group, Integer semester) {
        StringBuilder query = new StringBuilder(
                "select cw from CourseWork cw where cw.student.group = :group " +
                        "and (cw.status = :failed or cw.grade < 3)");
        if (semester != null) {
            query.append(" and cw.semester = :semester");
        }
        var loader = dataManager.load(CourseWork.class)
                .query(query.toString())
                .parameter("group", group)
                .parameter("failed", CourseWorkStatus.FAILED.getId());
        if (semester != null) {
            loader = loader.parameter("semester", semester);
        }

        List<Debt> created = new ArrayList<>();
        for (CourseWork cw : loader.list()) {
            if (existsDebt(cw.getStudent().getId(), cw.getDiscipline().getId(),
                    cw.getSemester(), DebtKind.COURSEWORK)) {
                continue;
            }
            Debt debt = dataManager.create(Debt.class);
            debt.setStudent(cw.getStudent());
            debt.setDiscipline(cw.getDiscipline());
            debt.setSemester(cw.getSemester());
            debt.setKind(DebtKind.COURSEWORK);
            debt.setDetectedDate(LocalDate.now());
            debt.setResolved(false);
            debt.setNote("Курсовая работа не защищена: " + cw.getTopic());
            created.add(dataManager.save(debt));
        }
        return created;
    }

    private boolean existsDebt(java.util.UUID studentId, java.util.UUID disciplineId,
                               Integer semester, DebtKind kind) {
        Long count = dataManager.loadValue(
                        "select count(d) from Debt d where d.student.id = :studentId " +
                                "and d.discipline.id = :disciplineId and d.kind = :kind " +
                                "and (d.resolved = false or d.resolved is null)", Long.class)
                .parameter("studentId", studentId)
                .parameter("disciplineId", disciplineId)
                .parameter("kind", kind.getId())
                .one();
        return count != null && count > 0;
    }

    private DebtKind toDebtKind(ControlType controlType) {
        if (controlType == null) {
            return DebtKind.EXAM;
        }
        return switch (controlType) {
            case CREDIT, DIFFERENTIATED_CREDIT -> DebtKind.CREDIT;
            case COURSEWORK -> DebtKind.COURSEWORK;
            default -> DebtKind.EXAM;
        };
    }

    @Transactional
    public Debt resolve(Debt debt) {
        debt.setResolved(true);
        return dataManager.save(debt);
    }
}
