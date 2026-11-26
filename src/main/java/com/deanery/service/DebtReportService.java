package com.deanery.service;

import com.deanery.entity.Debt;
import com.deanery.entity.StudentGroup;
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
import java.util.List;

/**
 * Формирование PDF-отчёта по академическим задолженностям.
 */
@Service
public class DebtReportService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final DebtService debtService;

    private Font baseFont;
    private Font boldFont;
    private Font titleFont;

    public DebtReportService(DebtService debtService) {
        this.debtService = debtService;
    }

    /**
     * Генерирует PDF-отчёт по открытым (непогашенным) задолженностям.
     *
     * @param group если задана — отчёт только по указанной группе
     */
    public byte[] generateOpenDebtsReport(StudentGroup group) {
        List<Debt> debts = debtService.findOpenDebts();
        if (group != null) {
            debts.removeIf(d -> d.getStudent() == null
                    || d.getStudent().getGroup() == null
                    || !group.getId().equals(d.getStudent().getGroup().getId()));
        }
        return buildPdf(debts, group);
    }

    private byte[] buildPdf(List<Debt> debts, StudentGroup group) {
        Document document = new Document(PageSize.A4.rotate(), 36, 36, 48, 36);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            PdfWriter.getInstance(document, out);
            document.open();

            initFonts();

            Paragraph title = new Paragraph("Отчёт по академическим задолженностям", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            String subtitleText = "Дата формирования: " + LocalDate.now().format(DATE_FORMAT);
            if (group != null) {
                subtitleText += "     Группа: " + group.getName();
            }
            Paragraph subtitle = new Paragraph(subtitleText, baseFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(16f);
            document.add(subtitle);

            if (debts.isEmpty()) {
                document.add(new Paragraph("Задолженности отсутствуют.", baseFont));
            } else {
                document.add(buildTable(debts));
                Paragraph total = new Paragraph("Всего задолженностей: " + debts.size(), boldFont);
                total.setSpacingBefore(12f);
                document.add(total);
            }

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Не удалось сформировать PDF-отчёт по задолженностям", e);
        }
    }

    private PdfPTable buildTable(List<Debt> debts) {
        PdfPTable table = new PdfPTable(new float[]{1f, 5f, 2.5f, 5f, 1.5f, 4f, 2.5f});
        table.setWidthPercentage(100);

        addHeader(table, "№");
        addHeader(table, "Студент");
        addHeader(table, "Группа");
        addHeader(table, "Дисциплина");
        addHeader(table, "Семестр");
        addHeader(table, "Вид задолженности");
        addHeader(table, "Обнаружена");

        int index = 1;
        for (Debt debt : debts) {
            addCell(table, String.valueOf(index++), false);
            addCell(table, debt.getStudent() != null ? debt.getStudent().getFullName() : "", false);
            addCell(table, debt.getStudent() != null && debt.getStudent().getGroup() != null
                    ? debt.getStudent().getGroup().getName() : "", false);
            addCell(table, debt.getDiscipline() != null ? debt.getDiscipline().getName() : "", false);
            addCell(table, debt.getSemester() != null ? String.valueOf(debt.getSemester()) : "", false);
            addCell(table, debt.getKind() != null ? debt.getKind().getCaption() : "", false);
            addCell(table, debt.getDetectedDate() != null
                    ? debt.getDetectedDate().format(DATE_FORMAT) : "", false);
        }
        return table;
    }

    private void addHeader(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, boldFont));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(6f);
        table.addCell(cell);
    }

    private void addCell(PdfPTable table, String text, boolean bold) {
        PdfPCell cell = new PdfPCell(new Phrase(text, bold ? boldFont : baseFont));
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
        titleFont = new Font(bold, 16);
    }

    private BaseFont loadFont(String resource) throws IOException {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new IOException("Не найден шрифт ресурса: " + resource);
            }
            byte[] bytes = in.readAllBytes();
            return BaseFont.createFont(resource, BaseFont.IDENTITY_H, BaseFont.EMBEDDED,
                    true, bytes, null);
        }
    }
}
