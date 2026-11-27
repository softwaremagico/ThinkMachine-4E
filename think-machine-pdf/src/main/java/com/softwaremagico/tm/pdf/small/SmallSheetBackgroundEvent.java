package com.softwaremagico.tm.pdf.small;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Image;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;
import com.softwaremagico.tm.log.PdfExporterLog;
import com.softwaremagico.tm.pdf.complete.FadingSunsTheme;

import java.io.IOException;

/** The legacy decorations, with the right corner at the bottom of an A5 sheet. */
final class SmallSheetBackgroundEvent extends PdfPageEventHelper {
    private static final int IMAGE_HEIGHT = 100;
    private static final int IMAGE_WIDTH = 125;
    private static final int BORDER = 10;
    private static final int TITLE_BORDER = 3;
    private static final int BAR_HEIGHT = 17;
    private Image left;
    private Image right;
    private Image title;

    @Override
    public void onOpenDocument(PdfWriter writer, Document document) {
        try {
            left = Image.getInstance(getClass().getResource("/" + FadingSunsTheme.LEFT_CORNER_IMAGE));
            left.scaleToFit(IMAGE_WIDTH, IMAGE_HEIGHT);
            left.setAbsolutePosition(BORDER, document.getPageSize().getHeight() - IMAGE_HEIGHT - BORDER);
            right = Image.getInstance(getClass().getResource("/" + FadingSunsTheme.RIGHT_CORNER_IMAGE));
            right.scaleToFit(IMAGE_WIDTH, IMAGE_HEIGHT);
            right.setAbsolutePosition(document.getPageSize().getWidth() - IMAGE_WIDTH, BORDER);
            title = Image.getInstance(getClass().getResource("/" + FadingSunsTheme.MAIN_TITLE_IMAGE));
            title.scaleAbsolute(document.getPageSize().getWidth() - IMAGE_WIDTH * 2, BAR_HEIGHT);
            title.setAbsolutePosition(IMAGE_HEIGHT + BORDER * 2f + TITLE_BORDER,
                    document.getPageSize().getHeight() - BAR_HEIGHT - BORDER);
        } catch (IOException | DocumentException e) {
            PdfExporterLog.errorMessage(getClass().getName(), e);
        }
    }

    @Override
    public void onEndPage(PdfWriter writer, Document document) {
        try {
            if (left != null) {
                writer.getDirectContent().addImage(left);
            }
            if (right != null) {
                writer.getDirectContent().addImage(right);
            }
            if (title != null) {
                writer.getDirectContent().addImage(title);
            }
        } catch (DocumentException e) {
            PdfExporterLog.errorMessage(getClass().getName(), e);
        }
    }
}
