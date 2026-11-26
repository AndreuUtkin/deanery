package com.deanery.view.vedomost;

import com.deanery.entity.Discipline;
import com.deanery.entity.Grade;
import com.deanery.entity.Student;
import com.deanery.entity.StudentGroup;
import com.deanery.service.StudentGpaService;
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
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Route(value = "vedomost", layout = MainView.class)
@ViewController("VedomostView")
@ViewDescriptor("vedomost-view.xml")
public class VedomostView extends StandardView {

    @Autowired
    private DataManager dataManager;
    @Autowired
    private StudentGpaService gpaService;

    @ViewComponent
    private MessageBundle messageBundle;
    @ViewComponent
    private VerticalLayout gridBox;
    @ViewComponent
    private EntityPicker<StudentGroup> groupField;
    @ViewComponent
    private EntityPicker<Discipline> disciplineField;
    @ViewComponent
    private TextField semesterField;

    private Grid<VedomostRow> vedomostGrid;

    @Subscribe
    public void onInit(final InitEvent event) {
        vedomostGrid = new Grid<>(VedomostRow.class, false);
        vedomostGrid.setSizeFull();
        vedomostGrid.addColumn(VedomostRow::getStudentName)
                .setHeader(messageBundle.getMessage("Vedomost.student")).setAutoWidth(true);
        vedomostGrid.addColumn(VedomostRow::getGroupName)
                .setHeader(messageBundle.getMessage("Vedomost.group")).setAutoWidth(true);
        vedomostGrid.addColumn(VedomostRow::getControlType)
                .setHeader(messageBundle.getMessage("Vedomost.controlType")).setAutoWidth(true);
        vedomostGrid.addColumn(VedomostRow::getGradeValue)
                .setHeader(messageBundle.getMessage("Vedomost.grade")).setAutoWidth(true);
        vedomostGrid.addColumn(VedomostRow::getGradeDate)
                .setHeader(messageBundle.getMessage("Vedomost.date")).setAutoWidth(true);
        vedomostGrid.addColumn(VedomostRow::getTeacher)
                .setHeader(messageBundle.getMessage("Vedomost.teacher")).setAutoWidth(true);
        vedomostGrid.addColumn(VedomostRow::getAverage)
                .setHeader(messageBundle.getMessage("Vedomost.average")).setAutoWidth(true);
        gridBox.add(vedomostGrid);
    }

    @Subscribe("buildBtn")
    public void onBuild(final ClickEvent<JmixButton> event) {
        StudentGroup group = groupField.getValue();
        Discipline discipline = disciplineField.getValue();
        Integer semester = parseSemester(semesterField.getValue());

        if (group == null || discipline == null) {
            return;
        }

        List<Student> students = dataManager.load(Student.class)
                .query("select s from Student s where s.group = :group order by s.lastName, s.firstName")
                .parameter("group", group)
                .list();

        String query = "select g from Grade g where g.student.group = :group and g.discipline = :discipline"
                + (semester != null ? " and g.semester = :semester" : "");
        var loader = dataManager.load(Grade.class)
                .query(query)
                .parameter("group", group)
                .parameter("discipline", discipline);
        if (semester != null) {
            loader = loader.parameter("semester", semester);
        }

        Map<UUID, Grade> gradesByStudent = new HashMap<>();
        for (Grade grade : loader.list()) {
            gradesByStudent.put(grade.getStudent().getId(), grade);
        }

        List<VedomostRow> rows = new ArrayList<>();
        for (Student student : students) {
            Grade grade = gradesByStudent.get(student.getId());
            String average = gpaService.formatAverage(gpaService.calculateAverageGrade(student));
            rows.add(new VedomostRow(
                    student.getFullName(),
                    group.getName(),
                    grade != null ? grade.getValue() : null,
                    grade != null && grade.getControlType() != null ? grade.getControlType().getCaption() : "—",
                    grade != null && grade.getGradeDate() != null ? grade.getGradeDate().toString() : "—",
                    grade != null ? grade.getTeacher() : "—",
                    average));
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
