package com.deanery.view.vedomost;

import com.deanery.entity.AcademicGroup;
import com.deanery.entity.Curriculum;
import com.deanery.entity.Discipline;
import com.deanery.entity.Grade;
import com.deanery.entity.StudentCard;
import com.deanery.view.main.MainView;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import io.jmix.core.DataManager;
import io.jmix.flowui.component.valuepicker.EntityPicker;
import io.jmix.flowui.kit.component.button.JmixButton;
import io.jmix.flowui.view.MessageBundle;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.View.InitEvent;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Ведомость успеваемости по группе: строки — студенты, столбцы — дисциплины.
 */
@Route(value = "vedomost", layout = MainView.class)
@ViewController("VedomostView")
@ViewDescriptor("vedomost-view.xml")
public class VedomostView extends StandardView {

    @Autowired
    private DataManager dataManager;

    @ViewComponent
    private MessageBundle messageBundle;
    @ViewComponent
    private VerticalLayout gridBox;
    @ViewComponent
    private EntityPicker<AcademicGroup> groupField;
    @ViewComponent
    private TextField semesterField;

    private Grid<VedomostRow> vedomostGrid;

    @Subscribe
    public void onInit(final InitEvent event) {
        vedomostGrid = new Grid<>(VedomostRow.class, false);
        vedomostGrid.setSizeFull();
        gridBox.add(vedomostGrid);
    }

    @Subscribe("buildBtn")
    public void onBuild(final ClickEvent<JmixButton> event) {
        AcademicGroup group = groupField.getValue();
        Integer semester = parseSemester(semesterField.getValue());
        if (group == null) {
            return;
        }

        // Дисциплины учебного плана группы (при необходимости — только выбранного семестра)
        String currQuery = "select c from Curriculum c where c.group = :group"
                + (semester != null ? " and c.semester = :semester" : "")
                + " order by c.discipline.name";
        var currLoader = dataManager.load(Curriculum.class).query(currQuery).parameter("group", group);
        if (semester != null) {
            currLoader = currLoader.parameter("semester", semester);
        }
        Map<UUID, Discipline> disciplines = new LinkedHashMap<>();
        for (Curriculum c : currLoader.list()) {
            if (c.getDiscipline() != null) {
                disciplines.put(c.getDiscipline().getId(), c.getDiscipline());
            }
        }

        // Студенты группы
        List<StudentCard> students = dataManager.load(StudentCard.class)
                .query("select s from StudentCard s where s.group = :group order by s.lastName, s.firstName")
                .parameter("group", group)
                .list();

        // Оценки: (студент, дисциплина) -> балл
        Map<String, Integer> scoreByKey = new HashMap<>();
        String gradeQuery = "select g from Grade g where g.student.group = :group";
        for (Grade g : dataManager.load(Grade.class).query(gradeQuery).parameter("group", group).list()) {
            scoreByKey.put(g.getStudent().getId() + ":" + g.getDiscipline().getId(), g.getScore());
        }

        List<VedomostRow> rows = new ArrayList<>();
        for (StudentCard s : students) {
            Map<UUID, Integer> scores = new HashMap<>();
            for (UUID discId : disciplines.keySet()) {
                scores.put(discId, scoreByKey.get(s.getId() + ":" + discId));
            }
            rows.add(new VedomostRow(s.getFullName(), scores));
        }

        // Динамические столбцы: имя студента + по одному на дисциплину
        vedomostGrid.removeAllColumns();
        vedomostGrid.addColumn(VedomostRow::getStudentName)
                .setHeader(messageBundle.getMessage("Vedomost.student"))
                .setAutoWidth(true).setFrozen(true);
        for (Discipline d : disciplines.values()) {
            vedomostGrid.addColumn(row -> row.getScore(d.getId()))
                    .setHeader(d.getName())
                    .setAutoWidth(true);
        }
        vedomostGrid.setItems(rows);
    }

    private Integer parseSemester(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
