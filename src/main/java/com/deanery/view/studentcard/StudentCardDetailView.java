package com.deanery.view.studentcard;

import com.deanery.entity.StudentCard;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.EditedEntityContainer;
import io.jmix.flowui.view.StandardDetailView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "students/:id", layout = MainView.class)
@ViewController("StudentCard.detail")
@ViewDescriptor("student-card-detail-view.xml")
@EditedEntityContainer("studentCardDc")
public class StudentCardDetailView extends StandardDetailView<StudentCard> {
}
