package com.deanery.view.student;

import com.deanery.entity.Student;
import com.deanery.service.StudentGpaService;
import com.deanery.view.main.MainView;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.EditedEntityContainer;
import io.jmix.flowui.view.MessageBundle;
import io.jmix.flowui.view.View.ReadyEvent;
import io.jmix.flowui.view.StandardDetailView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import org.springframework.beans.factory.annotation.Autowired;

@Route(value = "students/:id", layout = MainView.class)
@ViewController("Student.detail")
@ViewDescriptor("student-detail-view.xml")
@EditedEntityContainer("studentDc")
public class StudentDetailView extends StandardDetailView<Student> {

    @Autowired
    private StudentGpaService gpaService;

    @ViewComponent
    private TextField averageGradeField;

    @ViewComponent
    private MessageBundle messageBundle;

    @Subscribe
    public void onReady(final ReadyEvent event) {
        Double average = gpaService.calculateAverageGrade(getEditedEntity());
        averageGradeField.setValue(gpaService.formatAverage(average));
    }
}
