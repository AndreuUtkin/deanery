package com.deanery.view.coursework;

import com.deanery.entity.CourseWork;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.DialogMode;
import io.jmix.flowui.view.LookupComponent;
import io.jmix.flowui.view.StandardListView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "courseworks", layout = MainView.class)
@ViewController("CourseWork.list")
@ViewDescriptor("course-work-list-view.xml")
@LookupComponent("courseWorksDataGrid")
@DialogMode(width = "70em")
public class CourseWorkListView extends StandardListView<CourseWork> {
}
