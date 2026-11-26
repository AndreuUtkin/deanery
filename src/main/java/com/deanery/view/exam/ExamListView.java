package com.deanery.view.exam;

import com.deanery.entity.Exam;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.DialogMode;
import io.jmix.flowui.view.LookupComponent;
import io.jmix.flowui.view.StandardListView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "exams", layout = MainView.class)
@ViewController("Exam.list")
@ViewDescriptor("exam-list-view.xml")
@LookupComponent("examsDataGrid")
@DialogMode(width = "70em")
public class ExamListView extends StandardListView<Exam> {
}
