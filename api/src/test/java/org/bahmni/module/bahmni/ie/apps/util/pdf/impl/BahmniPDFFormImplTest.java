package org.bahmni.module.bahmni.ie.apps.util.pdf.impl;

import com.lowagie.text.DocumentException;
import com.lowagie.text.pdf.PdfArray;
import com.lowagie.text.pdf.PdfDictionary;
import com.lowagie.text.pdf.PdfName;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import org.apache.commons.io.FileUtils;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;

public class BahmniPDFFormImplTest {
    BahmniPDFFormImpl bahmniPDFForm;

    @BeforeClass
    public static void beforeClass() {
        System.setProperty("bahmni.pdf.directory", "target/test/temp/");
    }

    @AfterClass
    public static void afterClass() throws IOException {
        FileUtils.deleteDirectory(new File("target/test/temp/"));
    }

    @Before
    public void setUp() throws IOException, DocumentException {
        bahmniPDFForm = new BahmniPDFFormImpl();
    }

    @Test
    public void shouldCreatePdfFileWithTitle() throws IOException {
        bahmniPDFForm.setTitle("MyTitle");
        String filename = bahmniPDFForm.create();
        PdfReader reader = new PdfReader(filename);

        String textFromPage = new PdfTextExtractor(reader).getTextFromPage(1);

        assertThat(new File(filename).exists(), is(true));
        assertThat(textFromPage, containsString("MyTitle"));
    }

    @Test
    public void shouldAddTextField() throws IOException {
        bahmniPDFForm.addTextField("random");
        String filename = bahmniPDFForm.create();
        PdfReader reader = new PdfReader(filename);

        String textFromPage = new PdfTextExtractor(reader).getTextFromPage(1);

        assertThat(textFromPage, containsString("random"));
    }

    @Test
    public void shouldAddLabel() throws IOException {
        bahmniPDFForm.addLabel("randomLabel");
        String filename = bahmniPDFForm.create();
        PdfReader reader = new PdfReader(filename);

        String textFromPage = new PdfTextExtractor(reader).getTextFromPage(1);

        assertThat(textFromPage, containsString("randomLabel"));
    }

    @Test
    public void shouldAddNumericField() throws IOException {
        bahmniPDFForm.addNumericField("Weight", "kg");
        String filename = bahmniPDFForm.create();
        PdfReader reader = new PdfReader(filename);

        String textFromPage = new PdfTextExtractor(reader).getTextFromPage(1);

        assertThat(textFromPage, containsString("Weight"));
        assertThat(textFromPage, containsString("kg"));
    }

    @Test
    public void shouldAddSection() throws IOException {
        bahmniPDFForm.beginSection("MySection");
        bahmniPDFForm.addTextField("textField");
        bahmniPDFForm.endSection();
        String filename = bahmniPDFForm.create();
        PdfReader reader = new PdfReader(filename);

        String textFromPage = new PdfTextExtractor(reader).getTextFromPage(1);

        assertThat(textFromPage, containsString("MySection"));
    }

    @Test
    public void shouldAddDateTimeField() throws IOException {
        bahmniPDFForm.addDateTimeField("DateTime");
        String filename = bahmniPDFForm.create();
        PdfReader reader = new PdfReader(filename);

        String textFromPage = new PdfTextExtractor(reader).getTextFromPage(1);

        assertThat(textFromPage, containsString("DateTime"));
        assertThat(textFromPage, containsString("AM/PM"));
    }

    @Test
    public void shouldAddDateField() throws IOException {
        bahmniPDFForm.addDateField("Date");
        String filename = bahmniPDFForm.create();
        PdfReader reader = new PdfReader(filename);

        String textFromPage = new PdfTextExtractor(reader).getTextFromPage(1);

        assertThat(textFromPage, containsString("Date"));
    }

    @Test
    public void shouldAddBooleanField() throws IOException {
        bahmniPDFForm.addBooleanField("Boolean");
        String filename = bahmniPDFForm.create();
        PdfReader reader = new PdfReader(filename);

        String textFromPage = new PdfTextExtractor(reader).getTextFromPage(1);

        assertThat(textFromPage, containsString("Yes"));
        assertThat(textFromPage, containsString("No"));
    }

    @Test
    public void shouldEscapeSpecialCharactersInLabel() throws IOException {
        bahmniPDFForm.addLabel("Tom & Jerry's <report> \"draft\"");
        String filename = bahmniPDFForm.create();
        PdfReader reader = new PdfReader(filename);

        String textFromPage = new PdfTextExtractor(reader).getTextFromPage(1);

        assertThat(textFromPage, containsString("Tom & Jerry's <report> \"draft\""));
    }

    @Test
    public void shouldRenderAccentedLatinLabelWithoutFailing() throws IOException {
        bahmniPDFForm.addLabel("café résumé été");
        String filename = bahmniPDFForm.create();
        PdfReader reader = new PdfReader(filename);

        String textFromPage = new PdfTextExtractor(reader).getTextFromPage(1);

        assertThat(textFromPage, containsString("café résumé été"));
    }

    @Test
    public void shouldAddCodedField() throws IOException {
        bahmniPDFForm.addCodedField("Coded", Arrays.asList("code1", "code2", "code3", "code4", "code5"));
        String filename = bahmniPDFForm.create();
        PdfReader reader = new PdfReader(filename);

        String textFromPage = new PdfTextExtractor(reader).getTextFromPage(1);

        assertThat(textFromPage, containsString("code1"));
        assertThat(textFromPage, containsString("code2"));
        assertThat(textFromPage, containsString("code3"));
        assertThat(textFromPage, containsString("code4"));
        assertThat(textFromPage, containsString("code5"));
    }

    private static final String HINDI_PATIENT_NAME = "\u0930\u094B\u0917\u0940 \u0915\u093E \u0928\u093E\u092E";   // रोगी का नाम
    private static final String HINDI_WEIGHT = "\u0935\u091C\u093C\u0928";                                            // वज़न
    private static final String HINDI_TITLE = "\u092A\u0902\u091C\u0940\u0915\u0930\u0923 \u092B\u0949\u0930\u094D\u092E"; // पंजीकरण फॉर्म
    private static final String HINDI_SECTION = "\u0935\u093F\u0935\u0930\u0923";                                    // विवरण
    private static final String HINDI_OPTION = "\u0939\u093E\u0901";                                                  // हाँ

    private String textOfFirstPage(String filename) throws IOException {
        PdfReader reader = new PdfReader(filename);
        try {
            return new PdfTextExtractor(reader).getTextFromPage(1);
        } finally {
            reader.close();
        }
    }

    /**
     * Fonts referenced by the resources of page 1: base font name (without the subset prefix) to whether the
     * font program is embedded. Looks through Type0 fonts to their descendant font.
     * <p>
     * Embedding is checked only via {@code FONTFILE2} (a TrueType program), which is correct for all four fonts
     * bundled today ({@code PdfFonts.FONT_FILES} are all {@code .ttf}). A future non-TrueType bundled font (which
     * would carry its program in {@code FONTFILE} or {@code FONTFILE3} instead) would show as not embedded here
     * even if it were; widen this check if that ever happens.
     */
    private Map<String, Boolean> fontsOfFirstPage(String filename) throws IOException {
        PdfReader reader = new PdfReader(filename);
        try {
            Map<String, Boolean> fonts = new LinkedHashMap<String, Boolean>();
            PdfDictionary resources = reader.getPageN(1).getAsDict(PdfName.RESOURCES);
            PdfDictionary fontDictionary = resources.getAsDict(PdfName.FONT);
            for (PdfName key : fontDictionary.getKeys()) {
                PdfDictionary font = fontDictionary.getAsDict(key);
                PdfDictionary fontWithDescriptor = font;
                PdfArray descendants = font.getAsArray(PdfName.DESCENDANTFONTS);
                if (descendants != null) {
                    fontWithDescriptor = descendants.getAsDict(0);
                }
                PdfDictionary descriptor = fontWithDescriptor.getAsDict(PdfName.FONTDESCRIPTOR);
                boolean embedded = descriptor != null && descriptor.get(PdfName.FONTFILE2) != null;
                String baseFont = PdfName.decodeName(font.getAsName(PdfName.BASEFONT).toString());
                fonts.put(baseFont.replaceFirst("^[A-Z]{6}\\+", ""), embedded);
            }
            return fonts;
        } finally {
            reader.close();
        }
    }

    @Test
    public void shouldRenderHindiLabelAndReadItBackFromThePdf() throws IOException {
        bahmniPDFForm.addLabel(HINDI_PATIENT_NAME);
        String filename = bahmniPDFForm.create();

        assertThat(textOfFirstPage(filename), containsString(HINDI_PATIENT_NAME));
    }

    @Test
    public void shouldRenderHindiInTitleSectionFieldLabelUnitAndCodedOption() throws IOException {
        bahmniPDFForm.setTitle(HINDI_TITLE);
        bahmniPDFForm.beginSection(HINDI_SECTION);
        bahmniPDFForm.addTextField(HINDI_PATIENT_NAME);
        bahmniPDFForm.addNumericField("Weight", HINDI_WEIGHT);
        bahmniPDFForm.addCodedField("Coded", Arrays.asList("Yes", HINDI_OPTION));
        bahmniPDFForm.endSection();
        String filename = bahmniPDFForm.create();

        String textFromPage = textOfFirstPage(filename);

        assertThat(textFromPage, containsString(HINDI_TITLE));
        assertThat(textFromPage, containsString(HINDI_SECTION));
        assertThat(textFromPage, containsString(HINDI_PATIENT_NAME));
        assertThat(textFromPage, containsString(HINDI_WEIGHT));
        assertThat(textFromPage, containsString(HINDI_OPTION));
    }

    @Test
    public void shouldRenderHindiLabelOnADateField() throws IOException {
        bahmniPDFForm.addDateField(HINDI_PATIENT_NAME);
        String filename = bahmniPDFForm.create();

        assertThat(textOfFirstPage(filename), containsString(HINDI_PATIENT_NAME));
    }

    @Test
    public void shouldRenderHindiLabelOnADateTimeField() throws IOException {
        bahmniPDFForm.addDateTimeField(HINDI_PATIENT_NAME);
        String filename = bahmniPDFForm.create();

        assertThat(textOfFirstPage(filename), containsString(HINDI_PATIENT_NAME));
    }

    @Test
    public void shouldRenderHindiLabelOnABooleanField() throws IOException {
        bahmniPDFForm.addBooleanField(HINDI_PATIENT_NAME);
        String filename = bahmniPDFForm.create();

        String textFromPage = textOfFirstPage(filename);
        assertThat(textFromPage, containsString(HINDI_PATIENT_NAME));
        assertThat(textFromPage, containsString("Yes"));
        assertThat(textFromPage, containsString("No"));
    }

    @Test
    public void shouldRenderLabelMixingLatinAndHindi() throws IOException {
        bahmniPDFForm.addLabel("Patient name / " + HINDI_PATIENT_NAME);
        String filename = bahmniPDFForm.create();

        String textFromPage = textOfFirstPage(filename);

        assertThat(textFromPage, containsString("Patient name"));
        assertThat(textFromPage, containsString(HINDI_PATIENT_NAME));
    }

    @Test
    public void shouldEscapeSpecialCharactersNextToHindi() throws IOException {
        bahmniPDFForm.addLabel("<" + HINDI_PATIENT_NAME + "> & Tom");
        String filename = bahmniPDFForm.create();

        // text extraction may order the Hindi run (own font) differently from the surrounding Latin text on the same
        // line, so the parts are checked separately; the visual order was checked by eye on the rasterised PDF
        String textFromPage = textOfFirstPage(filename);
        assertThat(textFromPage, containsString(HINDI_PATIENT_NAME));
        assertThat(textFromPage, containsString("< >"));
        assertThat(textFromPage, containsString("& Tom"));
    }

    @Test
    public void shouldRenderFrenchAndGermanLabels() throws IOException {
        bahmniPDFForm.addLabel("caf\u00E9 r\u00E9sum\u00E9 \u00E9t\u00E9");
        bahmniPDFForm.addLabel("Gr\u00F6\u00DFe Stra\u00DFe \u00C4rzte \u00DCbung");
        String filename = bahmniPDFForm.create();

        String textFromPage = textOfFirstPage(filename);

        assertThat(textFromPage, containsString("caf\u00E9 r\u00E9sum\u00E9 \u00E9t\u00E9"));
        assertThat(textFromPage, containsString("Gr\u00F6\u00DFe Stra\u00DFe \u00C4rzte \u00DCbung"));
    }

    @Test
    public void shouldEmbedNotoSansAndNoSerifFontForEnglishOnlyForm() throws IOException {
        bahmniPDFForm.setTitle("MyTitle");
        bahmniPDFForm.addLabel("Just English");
        bahmniPDFForm.addTextField("Name");
        String filename = bahmniPDFForm.create();

        Map<String, Boolean> fonts = fontsOfFirstPage(filename);

        assertThat(fonts.isEmpty(), is(false));
        for (Map.Entry<String, Boolean> font : fonts.entrySet()) {
            assertThat("only the bundled sans-serif is used, found " + fonts.keySet(), font.getKey(), startsWith("NotoSans"));
            assertThat(font.getKey() + " is embedded", font.getValue(), is(true));
        }
        assertThat(fonts, not(hasKey("Times-Roman")));
        assertThat(fonts, hasKey("NotoSans-Regular"));
    }

    @Test
    public void shouldUseBoldFaceForTitleAndSectionHeadings() throws IOException {
        bahmniPDFForm.setTitle("MyTitle");
        bahmniPDFForm.beginSection("MySection");
        bahmniPDFForm.addLabel("plain label");
        bahmniPDFForm.endSection();
        String filename = bahmniPDFForm.create();

        Map<String, Boolean> fonts = fontsOfFirstPage(filename);

        assertThat(fonts, hasKey("NotoSans-Bold"));
        assertThat(fonts, hasKey("NotoSans-Regular"));
        assertThat(fonts.get("NotoSans-Bold"), is(true));
    }

    @Test
    public void shouldUseDevanagariFontOnlyWhenHindiIsPresent() throws IOException {
        bahmniPDFForm.addLabel("Patient name / " + HINDI_PATIENT_NAME);
        String filename = bahmniPDFForm.create();

        Map<String, Boolean> fonts = fontsOfFirstPage(filename);

        assertThat(fonts, hasKey("NotoSans-Regular"));
        assertThat(fonts, hasKey("NotoSansDevanagari-Regular"));
        assertThat(fonts.get("NotoSansDevanagari-Regular"), is(true));
        assertThat(fonts, not(hasKey("Times-Roman")));
    }

    @Test
    public void shouldNotWrapALongDateTimeFieldLabelOntoTwoLines() throws IOException {
        // Regression test for a review finding: Noto Sans' slightly wider average glyph metrics than the
        // pre-migration font caused this exact label (with its "(dd/mm/yyyy)" suffix) to wrap in the fixed-width
        // label column, where the old renderer kept it on one line. Wrapping breaks up the contiguous text in
        // extraction, so containsString on the full phrase also serves as the no-wrap assertion.
        bahmniPDFForm.addDateTimeField("Next appointment");
        String filename = bahmniPDFForm.create();

        String textFromPage = textOfFirstPage(filename);

        assertThat(textFromPage, containsString("Next appointment (dd/mm/yyyy)"));
    }

    @Test
    public void shouldNotWrapALongDateFieldLabelOntoTwoLines() throws IOException {
        bahmniPDFForm.addDateField("Next appointment");
        String filename = bahmniPDFForm.create();

        String textFromPage = textOfFirstPage(filename);

        assertThat(textFromPage, containsString("Next appointment (dd/mm/yyyy)"));
    }

    @Test
    public void shouldUseBoldDevanagariFaceForHindiHeadings() throws IOException {
        bahmniPDFForm.setTitle(HINDI_TITLE);
        bahmniPDFForm.beginSection(HINDI_SECTION);
        bahmniPDFForm.endSection();
        String filename = bahmniPDFForm.create();

        Map<String, Boolean> fonts = fontsOfFirstPage(filename);

        assertThat(fonts, hasKey("NotoSansDevanagari-Bold"));
        assertThat(fonts.get("NotoSansDevanagari-Bold"), is(true));
    }
}
