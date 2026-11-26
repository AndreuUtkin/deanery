package com.deanery.view.student;

import com.deanery.entity.Student;
import com.deanery.service.StudentGpaService;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.component.grid.DataGrid;
import io.jmix.flowui.view.DialogMode;
import io.jmix.flowui.view.View.InitEvent;
import io.jmix.flowui.view.LookupComponent;
import io.jmix.flowui.view.MessageBundle;
import io.jmix.flowui.view.StandardListView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import org.springframework.beans.factory.annotation.Autowired;

@Route(value = "students", layout = MainView.class)
@ViewController("Student.list")
@ViewDescriptor("student-list-view.xml")
@LookupComponent("studentsDataGrid")
@DialogMode(width = "70em")
public class StudentListView extends StandardListView<Student> {

    @Autowired
    private StudentGpaService gpaService;

    @ViewComponent
    private DataGrid<Student> studentsDataGrid;

    @ViewComponent
    private MessageBundle messageBundle;

    @Subscribe
    public void onInit(final InitEvent event) {
        studentsDataGrid.addColumn(student ->
                        gpaService.formatAverage(gpaService.calculateAverageGrade(student)))
                .setHeader(messageBundle.getMessage("Student.averageGrade"))
                .setAutoWidth(true)
                .setSortable(false);

        studentsDataGrid.addColumn(student -> gpaService.hasDebt(student) ? "Да" : "Нет")
                .setHeader(messageBundle.getMessage("Student.hasDebt"))
                .setAutoWidth(true)
                .setSortable(false);
    }
}
