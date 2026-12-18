package com.deanery.view.debtlist;

import com.deanery.entity.DebtList;
import com.deanery.view.main.MainView;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.view.EditedEntityContainer;
import io.jmix.flowui.view.StandardDetailView;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;

@Route(value = "debts/:id", layout = MainView.class)
@ViewController("DebtList.detail")
@ViewDescriptor("debt-list-detail-view.xml")
@EditedEntityContainer("debtListDc")
public class DebtListDetailView extends StandardDetailView<DebtList> {
}
