package com.deanery.view.examschedule;

import com.deanery.entity.ExamSchedule;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.DialogMode;
import io.jmix.flowui.view.LookupComponent;
import io.jmix.flowui.view.StandardListView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "exams", layout = MainView.class)
@ViewController("ExamSchedule.list")
@ViewDescriptor("exam-schedule-list-view.xml")
@LookupComponent("examsDcDataGrid")
@DialogMode(width = "70em")
public class ExamScheduleListView extends StandardListView<ExamSchedule> {
}
