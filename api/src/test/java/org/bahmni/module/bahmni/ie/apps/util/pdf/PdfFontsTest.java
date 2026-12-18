package org.bahmni.module.bahmni.ie.apps.util.pdf;

import org.apache.commons.io.IOUtils;
import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.fail;

public class PdfFontsTest {
    private static final String[] BUNDLED_FONTS = {
            "NotoSans-Regular.ttf",
            "NotoSans-Bold.ttf",
            "NotoSansDevanagari-Regular.ttf",
            "NotoSansDevanagari-Bold.ttf"
    };

    // Unicode is written as escapes so the tests do not depend on the source file encoding
    private static final String HINDI_PATIENT = "रोगी";            // रोगी
    private static final String HINDI_NAME = "नाम";                     // नाम
    private static final String ZWJ = "‍";
    private static final String ZWNJ = "‌";
    private static final String DANDA = "।";
    private static final String GRINNING_FACE = new String(Character.toChars(0x1F600));
    private static final String MATHEMATICAL_A = new String(Character.toChars(0x1D49C));

    private static String devanagari(String text) {
        return "<span style=\"font-family: NotoSansDevanagari\">" + text + "</span>";
    }

    @Test
    public void bundledFontsAreOnTheClasspathAndValidTrueTypeFonts() throws IOException {
        for (String font : BUNDLED_FONTS) {
            InputStream stream = PdfFonts.class.getResourceAsStream("/fonts/" + font);
            assertThat(font + " is on the classpath", stream != null, is(true));
            byte[] bytes;
            try {
                bytes = IOUtils.toByteArray(stream);
            } finally {
                stream.close();
            }
            assertThat(font + " is not empty", bytes.length, greaterThan(100000));
            String magic = new String(bytes, 0, 4, "ISO-8859-1");
            boolean trueTypeOutlines = magic.equals("\u0000\u0001\u0000\u0000");
            boolean appleTrueType = magic.equals("true");
            assertThat(font + " starts with a TrueType header", trueTypeOutlines || appleTrueType, is(true));
        }
    }

    @Test
    public void fontUrlFailsFastWhenABundledFontFileIsMissingFromTheClasspath() throws Exception {
        // a font missing from FONT_FILES / the classpath is a packaging defect, not a recoverable runtime
        // condition, so it must fail loudly with an unchecked exception rather than a swallowable IOException
        Method fontUrl = PdfFonts.class.getDeclaredMethod("fontUrl", String.class);
        fontUrl.setAccessible(true);
        try {
            fontUrl.invoke(null, "NoSuchFont-Regular.ttf");
            fail("expected an IllegalStateException");
        } catch (InvocationTargetException e) {
            assertThat(e.getCause(), instanceOf(IllegalStateException.class));
            assertThat(e.getCause().getMessage(), containsString("NoSuchFont-Regular.ttf"));
        }
    }

    @Test
    public void fontLicenceIsBundledWithTheFonts() throws IOException {
        InputStream stream = PdfFonts.class.getResourceAsStream("/fonts/OFL.txt");
        assertThat(stream != null, is(true));
        String licence;
        try {
            licence = IOUtils.toString(stream, "UTF-8");
        } finally {
            stream.close();
        }
        assertThat(licence, containsString("SIL OPEN FONT LICENSE Version 1.1"));
        assertThat(licence, containsString("The Noto Project Authors"));
    }

    @Test
    public void tagScriptsReturnsEmptyStringForNullAndEmpty() {
        assertThat(PdfFonts.tagScripts(null), is(""));
        assertThat(PdfFonts.tagScripts(""), is(""));
    }

    @Test
    public void tagScriptsLeavesLatinTextUntouched() {
        assertThat(PdfFonts.tagScripts("Patient name"), is("Patient name"));
        assertThat(PdfFonts.tagScripts("café résumé, Größe"), is("café résumé, Größe"));
        assertThat(PdfFonts.tagScripts("  spaced  "), is("  spaced  "));
    }

    @Test
    public void tagScriptsWrapsPureDevanagariOnce() {
        assertThat(PdfFonts.tagScripts(HINDI_PATIENT), is(devanagari(HINDI_PATIENT)));
    }

    @Test
    public void tagScriptsOnlyWrapsTheDevanagariPartOfMixedText() {
        assertThat(PdfFonts.tagScripts("Patient name / " + HINDI_PATIENT + " " + HINDI_NAME),
                is("Patient name / " + devanagari(HINDI_PATIENT + " " + HINDI_NAME)));
        assertThat(PdfFonts.tagScripts(HINDI_PATIENT + " (age)"), is(devanagari(HINDI_PATIENT) + " (age)"));
        assertThat(PdfFonts.tagScripts(HINDI_PATIENT + "abc" + HINDI_NAME),
                is(devanagari(HINDI_PATIENT) + "abc" + devanagari(HINDI_NAME)));
    }

    @Test
    public void tagScriptsKeepsSpacesBetweenDevanagariWordsInsideOneRun() {
        assertThat(PdfFonts.tagScripts(HINDI_PATIENT + "  " + HINDI_NAME + " " + HINDI_PATIENT),
                is(devanagari(HINDI_PATIENT + "  " + HINDI_NAME + " " + HINDI_PATIENT)));
    }

    @Test
    public void tagScriptsKeepsLeadingAndTrailingSpacesOutsideTheRun() {
        assertThat(PdfFonts.tagScripts(" " + HINDI_PATIENT + "  "), is(" " + devanagari(HINDI_PATIENT) + "  "));
    }

    @Test
    public void tagScriptsKeepsJoinersInsideTheRun() {
        String withZwj = "क्" + ZWJ + "ष";
        String withZwnj = "क्" + ZWNJ + "ष";
        assertThat(PdfFonts.tagScripts(withZwj), is(devanagari(withZwj)));
        assertThat(PdfFonts.tagScripts(withZwnj), is(devanagari(withZwnj)));
        // a joiner closing a word belongs to that word
        assertThat(PdfFonts.tagScripts("क्" + ZWJ + " " + HINDI_NAME),
                is(devanagari("क्" + ZWJ + " " + HINDI_NAME)));
    }

    @Test
    public void tagScriptsDoesNotWrapAJoinerWithoutDevanagariBeforeIt() {
        assertThat(PdfFonts.tagScripts("a" + ZWJ + HINDI_NAME), is("a" + ZWJ + devanagari(HINDI_NAME)));
    }

    @Test
    public void tagScriptsTreatsDandaAndDevanagariDigitsAndExtendedBlockAsDevanagari() {
        String text = HINDI_NAME + " " + DANDA + " १२३ ꣠";
        assertThat(PdfFonts.tagScripts(text), is(devanagari(text)));
    }

    @Test
    public void tagScriptsLeavesAlreadyEscapedEntitiesAlone() {
        assertThat(PdfFonts.tagScripts("Tom &amp; Jerry &lt;report&gt; &quot;x&quot; &apos;y&apos;"),
                is("Tom &amp; Jerry &lt;report&gt; &quot;x&quot; &apos;y&apos;"));
        assertThat(PdfFonts.tagScripts("&lt;" + HINDI_PATIENT + "&gt; &amp; " + HINDI_NAME),
                is("&lt;" + devanagari(HINDI_PATIENT) + "&gt; &amp; " + devanagari(HINDI_NAME)));
    }

    @Test
    public void tagScriptsWorksOnCodePointsSoSupplementaryCharactersSurvive() {
        assertThat(PdfFonts.tagScripts(GRINNING_FACE + HINDI_NAME + GRINNING_FACE),
                is(GRINNING_FACE + devanagari(HINDI_NAME) + GRINNING_FACE));
        assertThat(PdfFonts.tagScripts(HINDI_NAME + MATHEMATICAL_A + HINDI_NAME),
                is(devanagari(HINDI_NAME) + MATHEMATICAL_A + devanagari(HINDI_NAME)));
        assertThat(PdfFonts.tagScripts(MATHEMATICAL_A), is(MATHEMATICAL_A));
        assertThat(PdfFonts.tagScripts(MATHEMATICAL_A).contains("span"), is(false));
    }

    @Test
    public void tagScriptsDoesNotLeaveASpanOpenOrEmpty() {
        assertThat(PdfFonts.tagScripts(" "), is(" "));
        assertThat(PdfFonts.tagScripts(ZWJ), is(ZWJ));
        assertThat(PdfFonts.tagScripts("abc"), not(containsString("<span")));
        assertThat(PdfFonts.tagScripts(null), is(not(nullValue())));
    }
}
