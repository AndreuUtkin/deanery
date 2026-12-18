package com.deanery.view.academicleave;

import com.deanery.entity.AcademicLeave;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.DialogMode;
import io.jmix.flowui.view.LookupComponent;
import io.jmix.flowui.view.StandardListView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "leaves", layout = MainView.class)
@ViewController("AcademicLeave.list")
@ViewDescriptor("academic-leave-list-view.xml")
@LookupComponent("leavesDcDataGrid")
@DialogMode(width = "70em")
public class AcademicLeaveListView extends StandardListView<AcademicLeave> {
}
