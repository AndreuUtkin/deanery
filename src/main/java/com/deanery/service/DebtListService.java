package com.deanery.service;

import com.deanery.entity.AcademicGroup;
import com.deanery.entity.DebtList;
import com.deanery.entity.Grade;
import io.jmix.core.DataManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Сервис формирования списка должников. Должником считается студент,
 * имеющий оценку ниже 3 баллов.
 */
@Service
public class DebtListService {

    private final DataManager dataManager;

    public DebtListService(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    public List<DebtList> findOpenDebts() {
        return dataManager.load(DebtList.class)
                .query("select d from DebtList d where (d.resolved = false or d.resolved is null) " +
                        "order by d.student.lastName")
                .list();
    }

    public List<DebtList> findAllDebts() {
        return dataManager.load(DebtList.class)
                .query("select d from DebtList d order by d.student.lastName")
                .list();
    }

    /**
     * Сканирует оценки и создаёт отсутствующие записи о задолженностях
     * для студентов с оценкой ниже 3.
     */
    @Transactional
    public List<DebtList> generateDebts(AcademicGroup group) {
        String query = "select g from Grade g where g.score < 3"
                + (group != null ? " and g.student.group = :group" : "");
        var loader = dataManager.load(Grade.class).query(query);
        if (group != null) {
            loader = loader.parameter("group", group);
        }

        List<DebtList> created = new ArrayList<>();
        for (Grade grade : loader.list()) {
            if (existsDebt(grade.getStudent().getId(), grade.getDiscipline().getId())) {
                continue;
            }
            DebtList debt = dataManager.create(DebtList.class);
            debt.setStudent(grade.getStudent());
            debt.setDiscipline(grade.getDiscipline());
            debt.setDetectedDate(LocalDate.now());
            debt.setResolved(false);
            debt.setNote("Неудовлетворительная оценка: " + grade.getScore());
            created.add(dataManager.save(debt));
        }
        return created;
    }

    private boolean existsDebt(UUID studentId, UUID disciplineId) {
        Long count = dataManager.loadValue(
                        "select count(d) from DebtList d where d.student.id = :studentId " +
                                "and d.discipline.id = :disciplineId " +
                                "and (d.resolved = false or d.resolved is null)", Long.class)
                .parameter("studentId", studentId)
                .parameter("disciplineId", disciplineId)
                .one();
        return count != null && count > 0;
    }

    @Transactional
    public DebtList resolve(DebtList debt) {
        debt.setResolved(true);
        return dataManager.save(debt);
    }
}
