package com.deanery.view.teachingassignment;

import com.deanery.entity.TeachingAssignment;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.DialogMode;
import io.jmix.flowui.view.LookupComponent;
import io.jmix.flowui.view.StandardListView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "assignments", layout = MainView.class)
@ViewController("TeachingAssignment.list")
@ViewDescriptor("teaching-assignment-list-view.xml")
@LookupComponent("assignmentsDataGrid")
@DialogMode(width = "60em")
public class TeachingAssignmentListView extends StandardListView<TeachingAssignment> {
}
