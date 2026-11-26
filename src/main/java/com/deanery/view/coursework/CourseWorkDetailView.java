package com.deanery.view.coursework;

import com.deanery.entity.CourseWork;
import com.deanery.service.CourseWorkService;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.core.EntityStates;
import io.jmix.flowui.view.EditedEntityContainer;
import io.jmix.flowui.view.StandardDetailView;
import io.jmix.flowui.view.StandardDetailView.BeforeSaveEvent;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import org.springframework.beans.factory.annotation.Autowired;

@Route(value = "courseworks/:id", layout = MainView.class)
@ViewController("CourseWork.detail")
@ViewDescriptor("course-work-detail-view.xml")
@EditedEntityContainer("courseWorkDc")
public class CourseWorkDetailView extends StandardDetailView<CourseWork> {

    @Autowired
    private CourseWorkService courseWorkService;
    @Autowired
    private EntityStates entityStates;

    @Subscribe
    public void onBeforeSave(final BeforeSaveEvent event) {
        if (entityStates.isNew(getEditedEntity())) {
            courseWorkService.createDeadlineEvent(getEditedEntity());
        }
    }
}
