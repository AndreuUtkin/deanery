package com.deanery.view.curriculum;

import com.deanery.entity.Curriculum;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.DialogMode;
import io.jmix.flowui.view.LookupComponent;
import io.jmix.flowui.view.StandardListView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "curricula", layout = MainView.class)
@ViewController("Curriculum.list")
@ViewDescriptor("curriculum-list-view.xml")
@LookupComponent("curriculaDcDataGrid")
@DialogMode(width = "70em")
public class CurriculumListView extends StandardListView<Curriculum> {
}
