package com.deanery.view.exam;

import com.deanery.entity.Exam;
import com.deanery.service.ExamService;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.EditedEntityContainer;
import io.jmix.flowui.view.StandardDetailView;
import io.jmix.flowui.view.StandardDetailView.BeforeSaveEvent;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import org.springframework.beans.factory.annotation.Autowired;

@Route(value = "exams/:id", layout = MainView.class)
@ViewController("Exam.detail")
@ViewDescriptor("exam-detail-view.xml")
@EditedEntityContainer("examDc")
public class ExamDetailView extends StandardDetailView<Exam> {

    @Autowired
    private ExamService examService;

    @Subscribe
    public void onBeforeSave(final BeforeSaveEvent event) {
        examService.syncCalendarEvent(getEditedEntity());
    }
}
