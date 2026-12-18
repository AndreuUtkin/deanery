package com.deanery.view.studentcard;

import com.deanery.entity.StudentCard;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.DialogMode;
import io.jmix.flowui.view.LookupComponent;
import io.jmix.flowui.view.StandardListView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "students", layout = MainView.class)
@ViewController("StudentCard.list")
@ViewDescriptor("student-card-list-view.xml")
@LookupComponent("studentsDcDataGrid")
@DialogMode(width = "70em")
public class StudentCardListView extends StandardListView<StudentCard> {
}
