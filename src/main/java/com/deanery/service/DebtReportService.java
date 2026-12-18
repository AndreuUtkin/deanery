package com.deanery.service;

import com.deanery.entity.DebtList;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Формирование PDF-отчёта «Отчёт по задолженностям» с группировкой
 * по учебным группам и дисциплинам.
 */
@Service
public class DebtReportService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final DebtListService debtListService;

    private Font baseFont;
    private Font boldFont;
    private Font titleFont;
    private Font groupFont;

    public DebtReportService(DebtListService debtListService) {
        this.debtListService = debtListService;
    }

    public byte[] generateDebtsReport() {
        List<DebtList> debts = debtListService.findOpenDebts();
        Document document = new Document(PageSize.A4.rotate(), 36, 36, 48, 36);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            PdfWriter.getInstance(document, out);
            document.open();
            initFonts();

            Paragraph title = new Paragraph("Отчёт по задолженностям", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph subtitle = new Paragraph(
                    "Дата формирования: " + LocalDate.now().format(DATE_FORMAT), baseFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(16f);
            document.add(subtitle);

            if (debts.isEmpty()) {
                document.add(new Paragraph("Задолженности отсутствуют.", baseFont));
            } else {
                // Группировка: группа -> дисциплина -> список должников
                Map<String, Map<String, List<DebtList>>> grouped = debts.stream()
                        .collect(Collectors.groupingBy(
                                d -> d.getStudent().getGroup() != null
                                        ? d.getStudent().getGroup().getName() : "Без группы",
                                LinkedHashMap::new,
                                Collectors.groupingBy(
                                        d -> d.getDiscipline() != null ? d.getDiscipline().getName() : "—",
                                        LinkedHashMap::new,
                                        Collectors.toList())));

                for (Map.Entry<String, Map<String, List<DebtList>>> groupEntry : grouped.entrySet()) {
                    Paragraph groupHeader = new Paragraph("Группа: " + groupEntry.getKey(), groupFont);
                    groupHeader.setSpacingBefore(12f);
                    groupHeader.setSpacingAfter(4f);
                    document.add(groupHeader);

                    for (Map.Entry<String, List<DebtList>> discEntry : groupEntry.getValue().entrySet()) {
                        Paragraph discHeader = new Paragraph("Дисциплина: " + discEntry.getKey(), boldFont);
                        discHeader.setSpacingBefore(6f);
                        discHeader.setSpacingAfter(2f);
                        document.add(discHeader);
                        document.add(buildTable(discEntry.getValue()));
                    }
                }
                Paragraph total = new Paragraph("Всего должников: " + debts.size(), boldFont);
                total.setSpacingBefore(12f);
                document.add(total);
            }

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Не удалось сформировать PDF-отчёт по задолженностям", e);
        }
    }

    private PdfPTable buildTable(List<DebtList> debts) {
        PdfPTable table = new PdfPTable(new float[]{1f, 5f, 1.5f, 4f, 2.5f});
        table.setWidthPercentage(100);
        addHeader(table, "№");
        addHeader(table, "Студент");
        addHeader(table, "Балл");
        addHeader(table, "Примечание");
        addHeader(table, "Обнаружена");

        int index = 1;
        for (DebtList debt : debts) {
            addCell(table, String.valueOf(index++));
            addCell(table, debt.getStudent() != null ? debt.getStudent().getFullName() : "");
            addCell(table, debt.getNote() != null && debt.getNote().contains(":")
                    ? debt.getNote().substring(debt.getNote().indexOf(':') + 1).trim() : "");
            addCell(table, debt.getNote() != null ? debt.getNote() : "");
            addCell(table, debt.getDetectedDate() != null ? debt.getDetectedDate().format(DATE_FORMAT) : "");
        }
        return table;
    }

    private void addHeader(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, boldFont));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(6f);
        table.addCell(cell);
    }

    private void addCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, baseFont));
        cell.setPadding(5f);
        table.addCell(cell);
    }

    private void initFonts() throws IOException {
        if (baseFont != null) {
            return;
        }
        BaseFont regular = loadFont("fonts/DejaVuSans.ttf");
        BaseFont bold = loadFont("fonts/DejaVuSans-Bold.ttf");
        baseFont = new Font(regular, 10);
        boldFont = new Font(bold, 10);
        groupFont = new Font(bold, 13);
        titleFont = new Font(bold, 16);
    }

    private BaseFont loadFont(String resource) throws IOException {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new IOException("Не найден шрифт ресурса: " + resource);
            }
            return BaseFont.createFont(resource, BaseFont.IDENTITY_H, BaseFont.EMBEDDED,
                    true, in.readAllBytes(), null);
        }
    }
}
