package com.deanery.view.courseproject;

import com.deanery.entity.CourseProject;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.EditedEntityContainer;
import io.jmix.flowui.view.StandardDetailView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "courseprojects/:id", layout = MainView.class)
@ViewController("CourseProject.detail")
@ViewDescriptor("course-project-detail-view.xml")
@EditedEntityContainer("courseProjectDc")
public class CourseProjectDetailView extends StandardDetailView<CourseProject> {
}
