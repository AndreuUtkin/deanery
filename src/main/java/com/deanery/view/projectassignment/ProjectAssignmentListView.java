package com.deanery.view.projectassignment;

import com.deanery.entity.ProjectAssignment;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.DialogMode;
import io.jmix.flowui.view.LookupComponent;
import io.jmix.flowui.view.StandardListView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "assignments", layout = MainView.class)
@ViewController("ProjectAssignment.list")
@ViewDescriptor("project-assignment-list-view.xml")
@LookupComponent("assignmentsDcDataGrid")
@DialogMode(width = "70em")
public class ProjectAssignmentListView extends StandardListView<ProjectAssignment> {
}
