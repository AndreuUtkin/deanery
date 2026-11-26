package com.deanery.view.debt;

import com.deanery.entity.Debt;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.EditedEntityContainer;
import io.jmix.flowui.view.StandardDetailView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "debts/:id", layout = MainView.class)
@ViewController("Debt.detail")
@ViewDescriptor("debt-detail-view.xml")
@EditedEntityContainer("debtDc")
public class DebtDetailView extends StandardDetailView<Debt> {
}
