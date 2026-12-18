package com.deanery.view.examschedule;

import com.deanery.entity.ExamSchedule;
import com.deanery.service.ExamScheduleService;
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
@ViewController("ExamSchedule.detail")
@ViewDescriptor("exam-schedule-detail-view.xml")
@EditedEntityContainer("examScheduleDc")
public class ExamScheduleDetailView extends StandardDetailView<ExamSchedule> {

    @Autowired
    private ExamScheduleService examScheduleService;

    @Subscribe
    public void onBeforeSave(final BeforeSaveEvent event) {
        examScheduleService.syncCalendarEvent(getEditedEntity());
    }
}
