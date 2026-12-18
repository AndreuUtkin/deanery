package com.deanery.view.curriculum;

import com.deanery.entity.Curriculum;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.EditedEntityContainer;
import io.jmix.flowui.view.StandardDetailView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "curricula/:id", layout = MainView.class)
@ViewController("Curriculum.detail")
@ViewDescriptor("curriculum-detail-view.xml")
@EditedEntityContainer("curriculumDc")
public class CurriculumDetailView extends StandardDetailView<Curriculum> {
}
