package com.deanery.view.grade;

import com.deanery.entity.Grade;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.EditedEntityContainer;
import io.jmix.flowui.view.StandardDetailView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "grades/:id", layout = MainView.class)
@ViewController("Grade.detail")
@ViewDescriptor("grade-detail-view.xml")
@EditedEntityContainer("gradeDc")
public class GradeDetailView extends StandardDetailView<Grade> {
}
