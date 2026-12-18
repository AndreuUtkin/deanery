package com.deanery.view.academicgroup;

import com.deanery.entity.AcademicGroup;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.EditedEntityContainer;
import io.jmix.flowui.view.StandardDetailView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "groups/:id", layout = MainView.class)
@ViewController("AcademicGroup.detail")
@ViewDescriptor("academic-group-detail-view.xml")
@EditedEntityContainer("academicGroupDc")
public class AcademicGroupDetailView extends StandardDetailView<AcademicGroup> {
}
