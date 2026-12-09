package com.deanery.view.teachingassignment;

import com.deanery.entity.TeachingAssignment;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.EditedEntityContainer;
import io.jmix.flowui.view.StandardDetailView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "assignments/:id", layout = MainView.class)
@ViewController("TeachingAssignment.detail")
@ViewDescriptor("teaching-assignment-detail-view.xml")
@EditedEntityContainer("assignmentDc")
public class TeachingAssignmentDetailView extends StandardDetailView<TeachingAssignment> {
}
