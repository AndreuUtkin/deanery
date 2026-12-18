package com.deanery.view.courseproject;

import com.deanery.entity.CourseProject;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.DialogMode;
import io.jmix.flowui.view.LookupComponent;
import io.jmix.flowui.view.StandardListView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "courseprojects", layout = MainView.class)
@ViewController("CourseProject.list")
@ViewDescriptor("course-project-list-view.xml")
@LookupComponent("projectsDcDataGrid")
@DialogMode(width = "70em")
public class CourseProjectListView extends StandardListView<CourseProject> {
}
