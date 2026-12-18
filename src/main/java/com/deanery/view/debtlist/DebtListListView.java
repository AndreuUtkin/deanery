package com.deanery.view.debtlist;

import com.deanery.entity.DebtList;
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
@ViewController("DebtList.list")
@ViewDescriptor("debt-list-list-view.xml")
@LookupComponent("debtsDcDataGrid")
@DialogMode(width = "70em")
public class DebtListListView extends StandardListView<DebtList> {

    @Autowired
    private DebtReportService debtReportService;
    @Autowired
    private Downloader downloader;

    @Subscribe("printDebtsBtn")
    public void onPrintDebts(final ClickEvent<JmixButton> event) {
        byte[] pdf = debtReportService.generateDebtsReport();
        downloader.download(pdf, "debts-report-" + LocalDate.now() + ".pdf", DownloadFormat.PDF);
    }
}
