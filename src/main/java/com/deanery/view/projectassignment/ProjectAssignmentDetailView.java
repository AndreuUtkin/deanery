package com.deanery.view.projectassignment;

import com.deanery.entity.ProjectAssignment;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.EditedEntityContainer;
import io.jmix.flowui.view.StandardDetailView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "assignments/:id", layout = MainView.class)
@ViewController("ProjectAssignment.detail")
@ViewDescriptor("project-assignment-detail-view.xml")
@EditedEntityContainer("projectAssignmentDc")
public class ProjectAssignmentDetailView extends StandardDetailView<ProjectAssignment> {
}
