package org.bahmni.module.bahmni.ie.apps.util.pdf.impl;

import com.lowagie.text.DocumentException;
import com.lowagie.text.pdf.PdfName;
import com.lowagie.text.pdf.PdfString;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.log4j.Logger;
import org.bahmni.module.bahmni.ie.apps.config.PdfFormConfig;
import org.bahmni.module.bahmni.ie.apps.util.json.impl.ParserImpl;
import org.bahmni.module.bahmni.ie.apps.util.pdf.BahmniPDFForm;
import org.bahmni.module.bahmni.ie.apps.util.pdf.PdfFonts;
import org.xhtmlrenderer.pdf.DefaultPDFCreationListener;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

public class BahmniPDFFormImpl implements BahmniPDFForm {
    private static final String DEFAULT_PDF_FOLDER_PATH = "/home/bahmni/pdf/";
    private static final String BAHMNI_FORM_PATH_PDF = "bahmni.pdf.directory";
    private static final String PDF_PRODUCER = "Bahmni PDF Form (OpenPDF/Flying Saucer)";
    // Widened from 35% (the pre-OpenPDF-migration value) because Noto Sans' slightly wider average glyph
    // metrics could wrap a long label (e.g. a date/time label with its "(dd/mm/yyyy)" suffix) that fit on one
    // line in the old renderer. Every content column below is narrowed by the same amount to keep the row at 100%.
    private static final int LABEL_COLUMN_WIDTH = 38;

    private String title;
    private final String filename;
    private String html = "";

    PdfFormConfig pdfFormConfig;
    private Logger logger = Logger.getLogger(ParserImpl.class);

    public BahmniPDFFormImpl() throws IOException {
        filename = createDirsAndGetFilePath();
        pdfFormConfig = new PdfFormConfig();
    }

    @Override
    public String create() throws IOException, DocumentException {
        addTitle();

        ITextRenderer renderer = new ITextRenderer();
        renderer.setListener(new DefaultPDFCreationListener() {
            @Override
            public void preWrite(ITextRenderer renderer, int pageCount) {
                PdfWriter writer = renderer.getWriter();
                if (writer != null) {
                    writer.getInfo().put(PdfName.PRODUCER, new PdfString(PDF_PRODUCER));
                }
            }
        });

        try {
            PdfFonts.registerFonts(renderer);
            renderer.setDocumentFromString(wrapAsXhtml(html));
            renderer.layout();
            try (OutputStream outputStream = new FileOutputStream(filename)) {
                renderer.createPDF(outputStream);
            }
        } catch (IOException e) {
            // covers a font registration failure that is a genuine I/O problem (e.g. a corrupt bundled font);
            // a missing bundled font file is a packaging defect and is instead an unchecked failure, see PdfFonts
            logger.error("PDF generation failed for form " + title, e);
            throw e;
        } catch (DocumentException e) {
            logger.error("PDF generation failed for form " + title, e);
            throw new IOException("PDF generation failed", e);
        } catch (RuntimeException e) {
            logger.error("PDF layout failed for form " + title, e);
            throw new IOException("PDF generation failed: malformed document", e);
        }
        return filename;
    }

    private String wrapAsXhtml(String bodyHtml) {
        return "<html><head><meta http-equiv=\"Content-Type\" content=\"text/html; charset=UTF-8\"/>" +
                "<style>@page { size: A4; margin: 36pt; } " + PdfFonts.DEFAULT_FONT_CSS + "</style></head><body>" + bodyHtml + "</body></html>";
    }

    private String createDirsAndGetFilePath() throws IOException {
        String pathPrefix = System.getProperty(BAHMNI_FORM_PATH_PDF, DEFAULT_PDF_FOLDER_PATH);
        String filename = UUID.randomUUID().toString();
        String pathSuffix = ".pdf";
        String fullPath = pathPrefix + filename + pathSuffix;

        Files.createDirectories(Paths.get(pathPrefix));

        return fullPath;
    }

    private void addTitle() {
        if (title != null) {
            html = "<center><h2>" + escapeAndTagScripts(title) + "</h2></center>" + html;
        }
    }

    @Override
    public void setTitle(String title) {
        this.title = title;
    }

    @Override
    public void addLabel(String labelText) {
        html += "<p>" + escapeAndTagScripts(labelText) + "</p>";
        html += addLineBreak();
    }

    @Override
    public void addTextField(String textFieldLabel) {
        pdfFormConfig.setMaximumWidth(100);
        pdfFormConfig.setWidth(100);
        String TableStyles = pdfFormConfig.getStyles();

        pdfFormConfig.setWidth(LABEL_COLUMN_WIDTH);
        String labelColumnStyles = pdfFormConfig.getStyles();

        pdfFormConfig.setWidth(5);
        String emptyColumnStyles = pdfFormConfig.getStyles();

        pdfFormConfig.setMinimumWidth(57);
        pdfFormConfig.setWidth(57);
        pdfFormConfig.setContentFieldBox(1, "ridge", "black");
        String contentColumnStyles = pdfFormConfig.getStyles();


        String labelColumn = "<td " + labelColumnStyles + ">" + escapeAndTagScripts(textFieldLabel) + "</td>";
        String emptyColumn = "<td " + emptyColumnStyles + "></td>";
        String contentColumn = "<td " + contentColumnStyles + "></td>";

        html += "<table " + TableStyles + "><tr>" + labelColumn + emptyColumn + contentColumn + "</tr></table>";

        html += addLineBreak();

        logger.warn(html);
    }

    @Override
    public void addNumericField(String numericFieldLabel, String unit) {
        pdfFormConfig.setMaximumWidth(100);
        pdfFormConfig.setWidth(100);
        String TableStyles = pdfFormConfig.getStyles();

        pdfFormConfig.setWidth(LABEL_COLUMN_WIDTH);
        String labelColumnStyles = pdfFormConfig.getStyles();

        pdfFormConfig.setWidth(5);
        String emptyColumnStyles = pdfFormConfig.getStyles();

        pdfFormConfig.setWidth(47);
        pdfFormConfig.setMinimumWidth(47);
        pdfFormConfig.setContentFieldBox(1, "ridge", "black");
        String contentColumnStyles = pdfFormConfig.getStyles();

        pdfFormConfig.setMinimumWidth(10);
        pdfFormConfig.setWidth(10);
        String unitColumnStyles = pdfFormConfig.getStyles();

        String labelColumn = "<td " + labelColumnStyles + ">" + escapeAndTagScripts(numericFieldLabel) + "</td>";
        String emptyColumn = "<td " + emptyColumnStyles + "></td>";
        String contentColumn = "<td " + contentColumnStyles + "></td>";
        String unitColumn = "<td " + unitColumnStyles + ">" + escapeAndTagScripts(unit) + "</td>";

        html += "<table " + TableStyles + "><tr>" + labelColumn + emptyColumn + contentColumn + unitColumn + "</tr></table>";
        html += addLineBreak();

        logger.warn(html);
    }

    @Override
    public void beginSection(String sectionTitle) {
        html += "<h4>" + escapeAndTagScripts(sectionTitle) + "</h4>";
        html += "<table style=\"width: 100%; border: 1px solid black;\"><tr><td>";
        html += addLineBreak();
    }

    @Override
    public void endSection() {
        html += "</td></tr></table>";
        html += addLineBreak();
    }

    @Override
    public void addDateTimeField(String dateTimeFieldLabel) {
        pdfFormConfig.setMaximumWidth(100);
        pdfFormConfig.setWidth(100);
        String TableStyles = pdfFormConfig.getStyles();

        pdfFormConfig.setWidth(LABEL_COLUMN_WIDTH);
        String labelColumnStyles = pdfFormConfig.getStyles();

        pdfFormConfig.setWidth(5);
        String emptyColumnStyles = pdfFormConfig.getStyles();

        pdfFormConfig.setWidth(57);
        pdfFormConfig.setMinimumWidth(57);
        String dateTimeBlankColumnLStyles = pdfFormConfig.getStyles();

        String labelColumn = "<td " + labelColumnStyles + ">" + escapeAndTagScripts(dateTimeFieldLabel) +" (dd/mm/yyyy)"+ "</td>";
        String emptyColumn = "<td " + emptyColumnStyles + "></td>";
        String dateTimeBlankColumn  = "<td "+dateTimeBlankColumnLStyles+">__/___/____ , __:__ AM/PM</td>";

        html += "<table  " +TableStyles+"><tr>"+labelColumn  + emptyColumn + dateTimeBlankColumn +  "</tr></table>";
        html += addLineBreak();
    }

    @Override
    public void addDateField(String dateFieldLabel) {
        pdfFormConfig.setMaximumWidth(100);
        pdfFormConfig.setWidth(100);
        String TableStyles = pdfFormConfig.getStyles();

        pdfFormConfig.setWidth(LABEL_COLUMN_WIDTH);
        String labelColumnStyles = pdfFormConfig.getStyles();

        pdfFormConfig.setWidth(5);
        String emptyColumnStyles = pdfFormConfig.getStyles();

        pdfFormConfig.setWidth(57);
        pdfFormConfig.setMinimumWidth(57);
        String dateBlankColumnLStyles = pdfFormConfig.getStyles();

        String labelColumn = "<td " + labelColumnStyles + ">" + escapeAndTagScripts(dateFieldLabel) +" (dd/mm/yyyy)"+ "</td>";
        String emptyColumn = "<td " + emptyColumnStyles + "></td>";
        String dateBlankColumn  = "<td "+dateBlankColumnLStyles+">__/___/____ </td>";

        html += "<table  " +TableStyles+"><tr>"+labelColumn  + emptyColumn + dateBlankColumn +  "</tr></table>";
        html += addLineBreak();
    }

    @Override
    public void addBooleanField(String booleanFieldLabel) {

        pdfFormConfig.setMaximumWidth(100);
        pdfFormConfig.setWidth(100);
        String TableStyles = pdfFormConfig.getStyles();

        pdfFormConfig.setWidth(LABEL_COLUMN_WIDTH);
        String labelColumnStyles = pdfFormConfig.getStyles();

        pdfFormConfig.setWidth(5);
        String emptyColumnStyles = pdfFormConfig.getStyles();

        pdfFormConfig.setWidth(60);
        pdfFormConfig.setCheckBox(20, 20, 50, 1);
        String checkBoxStyle = pdfFormConfig.getStyles();

        String labelColumn = "<td " + labelColumnStyles + ">" + escapeAndTagScripts(booleanFieldLabel) + "</td>";
        String emptyColumn = "<td " + emptyColumnStyles + "></td>";
        String contentColumn = "<td " + checkBoxStyle + "> </td> <td>Yes</td> <td " + checkBoxStyle + "> </td> <td>No</td>";

        html += "<table " + TableStyles + "><tr>" + labelColumn + emptyColumn + contentColumn + "</tr></table>";

        html += addLineBreak();
    }

    @Override
    public void addCodedField(String codedFieldLabel, List<String> codes) {

        pdfFormConfig.setMaximumWidth(100);
        pdfFormConfig.setWidth(100);
        String TableStyles = pdfFormConfig.getStyles();

        pdfFormConfig.setWidth(LABEL_COLUMN_WIDTH);
        String labelColumnStyles = pdfFormConfig.getStyles();

        pdfFormConfig.setWidth(5);
        String emptyColumnStyles = pdfFormConfig.getStyles();

        pdfFormConfig.setWidth(60);
        pdfFormConfig.setCheckBox(20, 20, 50, 1);
        String checkBoxStyle = pdfFormConfig.getStyles();

        String labelColumn = "<td " + labelColumnStyles + ">" + escapeAndTagScripts(codedFieldLabel) + "</td>";
        String emptyColumn = "<td " + emptyColumnStyles + "></td>";

        html += "<table " + TableStyles + "><tr>" + labelColumn + emptyColumn + "</tr>";
        for (int index = 0; index < codes.size(); index++) {
            html += "<tr>" + emptyColumn + "<td " + checkBoxStyle + " ></td><td><label>" + escapeAndTagScripts(codes.get(index)) + "</label></td></tr>";
            html += "<tr>" + emptyColumn + "</tr>";
        }
        html += "</table>";
        html += addLineBreak();
    }

    private String addLineBreak() {
        return "<br/>";
    }

    /**
     * XML-escapes {@code text} and then wraps each run that needs a non-default font (see {@link PdfFonts}) in a
     * span naming that font family. Named for both things it does, since it is the single choke point every piece
     * of user-supplied text (title, labels, field labels, units, section titles, coded options) goes through.
     */
    private static String escapeAndTagScripts(String text) {
        if (text == null) {
            return "";
        }
        String xmlEscaped = text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
        // tagging has to follow the escaping, the markup it adds must not be escaped
        return PdfFonts.tagScripts(xmlEscaped);
    }
}
