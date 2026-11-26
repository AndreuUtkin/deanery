package com.deanery.view.studentgroup;

import com.deanery.entity.StudentGroup;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.EditedEntityContainer;
import io.jmix.flowui.view.StandardDetailView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "groups/:id", layout = MainView.class)
@ViewController("StudentGroup.detail")
@ViewDescriptor("student-group-detail-view.xml")
@EditedEntityContainer("groupDc")
public class StudentGroupDetailView extends StandardDetailView<StudentGroup> {
}
