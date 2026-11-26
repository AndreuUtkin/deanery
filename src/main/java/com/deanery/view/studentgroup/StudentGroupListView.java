package com.deanery.view.studentgroup;

import com.deanery.entity.StudentGroup;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.DialogMode;
import io.jmix.flowui.view.LookupComponent;
import io.jmix.flowui.view.StandardListView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "groups", layout = MainView.class)
@ViewController("StudentGroup.list")
@ViewDescriptor("student-group-list-view.xml")
@LookupComponent("groupsDataGrid")
@DialogMode(width = "50em")
public class StudentGroupListView extends StandardListView<StudentGroup> {
}
