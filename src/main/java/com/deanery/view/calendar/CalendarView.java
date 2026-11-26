package com.deanery.view.calendar;

import com.deanery.entity.CalendarEvent;
import com.deanery.view.main.MainView;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.kit.component.button.JmixButton;
import io.jmix.flowui.model.CollectionLoader;
import io.jmix.flowui.view.StandardView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.View.InitEvent;
import io.jmix.flowui.view.ViewComponent;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

import java.time.LocalDate;

@Route(value = "calendar", layout = MainView.class)
@ViewController("CalendarView")
@ViewDescriptor("calendar-view.xml")
public class CalendarView extends StandardView {

    @ViewComponent
    private DatePicker monthPicker;

    @ViewComponent
    private CollectionLoader<CalendarEvent> eventsDl;

    @Subscribe
    public void onInit(final InitEvent event) {
        monthPicker.setValue(LocalDate.now());
        refresh();
    }

    @Subscribe("refreshBtn")
    public void onRefresh(final ClickEvent<JmixButton> event) {
        refresh();
    }

    private void refresh() {
        LocalDate selected = monthPicker.getValue() != null ? monthPicker.getValue() : LocalDate.now();
        LocalDate from = selected.withDayOfMonth(1);
        LocalDate to = from.plusMonths(1);
        eventsDl.setParameter("from", from.atStartOfDay());
        eventsDl.setParameter("to", to.atStartOfDay());
        eventsDl.load();
    }
}
