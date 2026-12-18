package com.deanery.view.discipline;

import com.deanery.entity.Discipline;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.DialogMode;
import io.jmix.flowui.view.LookupComponent;
import io.jmix.flowui.view.StandardListView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "disciplines", layout = MainView.class)
@ViewController("Discipline.list")
@ViewDescriptor("discipline-list-view.xml")
@LookupComponent("disciplinesDcDataGrid")
@DialogMode(width = "70em")
public class DisciplineListView extends StandardListView<Discipline> {
}
