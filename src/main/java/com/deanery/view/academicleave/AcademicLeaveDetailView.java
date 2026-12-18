package com.deanery.view.academicleave;

import com.deanery.entity.AcademicLeave;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.EditedEntityContainer;
import io.jmix.flowui.view.StandardDetailView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "leaves/:id", layout = MainView.class)
@ViewController("AcademicLeave.detail")
@ViewDescriptor("academic-leave-detail-view.xml")
@EditedEntityContainer("academicLeaveDc")
public class AcademicLeaveDetailView extends StandardDetailView<AcademicLeave> {
}
