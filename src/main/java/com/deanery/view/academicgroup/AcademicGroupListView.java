package com.deanery.view.academicgroup;

import com.deanery.entity.AcademicGroup;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.DialogMode;
import io.jmix.flowui.view.LookupComponent;
import io.jmix.flowui.view.StandardListView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "groups", layout = MainView.class)
@ViewController("AcademicGroup.list")
@ViewDescriptor("academic-group-list-view.xml")
@LookupComponent("groupsDcDataGrid")
@DialogMode(width = "70em")
public class AcademicGroupListView extends StandardListView<AcademicGroup> {
}
