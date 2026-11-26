package com.deanery.view.debt;

import com.deanery.entity.Debt;
import com.deanery.service.DebtReportService;
import com.deanery.view.main.MainView;
import com.vaadin.flow.component.ClickEvent;
import com.vaadin.flow.router.Route;
import io.jmix.flowui.download.DownloadFormat;
import io.jmix.flowui.download.Downloader;
import io.jmix.flowui.kit.component.button.JmixButton;
import io.jmix.flowui.view.DialogMode;
import io.jmix.flowui.view.LookupComponent;
import io.jmix.flowui.view.StandardListView;
import io.jmix.flowui.view.Subscribe;
import io.jmix.flowui.view.ViewController;
import io.jmix.flowui.view.ViewDescriptor;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;

@Route(value = "debts", layout = MainView.class)
@ViewController("Debt.list")
@ViewDescriptor("debt-list-view.xml")
@LookupComponent("debtsDataGrid")
@DialogMode(width = "70em")
public class DebtListView extends StandardListView<Debt> {

    @Autowired
    private DebtReportService debtReportService;
    @Autowired
    private Downloader downloader;

    @Subscribe("printDebtsBtn")
    public void onPrintDebts(final ClickEvent<JmixButton> event) {
        byte[] pdf = debtReportService.generateOpenDebtsReport(null);
        downloader.download(pdf, "academic-debts-" + LocalDate.now() + ".pdf", DownloadFormat.PDF);
    }
}
