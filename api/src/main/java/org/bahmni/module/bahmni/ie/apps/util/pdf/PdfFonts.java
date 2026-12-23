package org.bahmni.module.bahmni.ie.apps.util.pdf;

import com.lowagie.text.DocumentException;
import com.lowagie.text.pdf.BaseFont;
import org.xhtmlrenderer.pdf.ITextFontResolver;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.IOException;
import java.net.URL;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Fonts bundled with the module (Noto Sans and Noto Sans Devanagari, SIL OFL 1.1, see
 * {@code /fonts/OFL.txt}) and the helpers needed to use them with Flying Saucer.
 * <p>
 * Flying Saucer does not fall back to another font per glyph, so every run of text in a script that Noto Sans
 * does not cover has to be tagged with the family that does. {@link #SCRIPT_FONTS} is the single table that
 * maps a script to its family; supporting a further script means bundling its fonts, adding them to
 * {@link #registerFonts(ITextRenderer)} and adding one line to that table.
 */
public final class PdfFonts {
    /** Default family, covers Latin, Greek and Cyrillic. */
    public static final String DEFAULT_FAMILY = "NotoSans";
    public static final String DEVANAGARI_FAMILY = "NotoSansDevanagari";

    /** CSS to be added to the document so that text without an explicit font renders in the bundled sans-serif. */
    public static final String DEFAULT_FONT_CSS = "body { font-family: " + DEFAULT_FAMILY + ", sans-serif; }";

    private static final String FONT_RESOURCE_DIR = "/fonts/";

    private static final char ZERO_WIDTH_NON_JOINER = '‌';
    private static final char ZERO_WIDTH_JOINER = '‍';

    /** A script, the Unicode blocks it lives in, and the bundled font family able to render it. */
    private static final class ScriptFont {
        private final String family;
        private final List<Character.UnicodeBlock> blocks;

        private ScriptFont(String family, Character.UnicodeBlock... blocks) {
            this.family = family;
            this.blocks = Arrays.asList(blocks);
        }
    }

    /** Script to font family table. Add one line here to tag another script (after bundling and registering its font). */
    private static final List<ScriptFont> SCRIPT_FONTS = Collections.unmodifiableList(Arrays.asList(
            new ScriptFont(DEVANAGARI_FAMILY, Character.UnicodeBlock.DEVANAGARI, Character.UnicodeBlock.DEVANAGARI_EXTENDED)
    ));

    private static final String[][] FONT_FILES = {
            // family, file
            {DEFAULT_FAMILY, "NotoSans-Regular.ttf"},
            {DEFAULT_FAMILY, "NotoSans-Bold.ttf"},
            {DEVANAGARI_FAMILY, "NotoSansDevanagari-Regular.ttf"},
            {DEVANAGARI_FAMILY, "NotoSansDevanagari-Bold.ttf"},
    };

    private PdfFonts() {
    }

    /**
     * Registers the bundled fonts (regular and bold of every family) on the renderer, embedded and with
     * {@link BaseFont#IDENTITY_H} so that all glyphs are addressable and text can be extracted from the PDF.
     * <p>
     * Flying Saucer can only register a font from a path or URL, so the classpath resource is passed as a URL.
     * That resolves against the class loader that loaded this class, which makes it work inside the omod too:
     * this has been verified both with the packaged api jar on the classpath (a {@code jar:file:} URL) and against
     * a font registered this way, generating a PDF through the real OpenMRS module class loader in a running
     * OpenMRS instance, not just in a test/IDE classpath.
     * <p>
     * A font listed in {@link #FONT_FILES} missing from the classpath is a packaging defect, not a recoverable
     * runtime condition, so it fails fast with an unchecked {@link IllegalStateException} (see {@link #fontUrl}),
     * rather than the checked {@link IOException} this method can still throw if {@code addFont} itself fails to
     * read a font that is present but corrupt.
     */
    public static void registerFonts(ITextRenderer renderer) throws IOException, DocumentException {
        ITextFontResolver fontResolver = renderer.getFontResolver();
        for (String[] familyAndFile : FONT_FILES) {
            fontResolver.addFont(fontUrl(familyAndFile[1]), familyAndFile[0], BaseFont.IDENTITY_H, BaseFont.EMBEDDED, null);
        }
    }

    /**
     * Wraps every run of text in a script with its own bundled font in a span naming that font family.
     * Spaces between two characters of the same script stay inside the run, leading and trailing spaces do not.
     * Zero width (non-)joiners continue a run, they have no glyph of their own to show in another font.
     * <p>
     * The text must already be XML escaped: it is processed by code point and markup is added, never escaped.
     */
    public static String tagScripts(String xmlEscapedText) {
        if (xmlEscapedText == null || xmlEscapedText.isEmpty()) {
            return xmlEscapedText == null ? "" : xmlEscapedText;
        }
        StringBuilder result = new StringBuilder(xmlEscapedText.length() + 32);
        StringBuilder run = new StringBuilder();     // text of the open run, including joiners
        StringBuilder spaces = new StringBuilder();  // spaces seen after the open run, not yet known to belong to it
        String runFamily = null;

        int[] codePoints = xmlEscapedText.codePoints().toArray();
        for (int codePoint : codePoints) {
            String family = familyFor(codePoint);
            if (family != null) {
                if (!family.equals(runFamily)) {
                    closeRun(result, run, runFamily);
                    result.append(spaces);
                    spaces.setLength(0);
                    runFamily = family;
                } else {
                    run.append(spaces);
                    spaces.setLength(0);
                }
                run.appendCodePoint(codePoint);
            } else if (runFamily != null && isJoiner(codePoint)) {
                run.append(spaces).appendCodePoint(codePoint);
                spaces.setLength(0);
            } else if (runFamily != null && isSpace(codePoint)) {
                spaces.appendCodePoint(codePoint);
            } else {
                closeRun(result, run, runFamily);
                runFamily = null;
                result.append(spaces);
                spaces.setLength(0);
                result.appendCodePoint(codePoint);
            }
        }
        closeRun(result, run, runFamily);
        result.append(spaces);
        return result.toString();
    }

    private static void closeRun(StringBuilder result, StringBuilder run, String family) {
        if (family != null && run.length() > 0) {
            result.append("<span style=\"font-family: ").append(family).append("\">").append(run).append("</span>");
        }
        run.setLength(0);
    }

    private static String familyFor(int codePoint) {
        Character.UnicodeBlock block = Character.UnicodeBlock.of(codePoint);
        for (ScriptFont scriptFont : SCRIPT_FONTS) {
            if (scriptFont.blocks.contains(block)) {
                return scriptFont.family;
            }
        }
        return null;
    }

    private static boolean isJoiner(int codePoint) {
        return codePoint == ZERO_WIDTH_JOINER || codePoint == ZERO_WIDTH_NON_JOINER;
    }

    private static boolean isSpace(int codePoint) {
        return Character.isWhitespace(codePoint) || Character.isSpaceChar(codePoint);
    }

    /**
     * The set of bundled fonts is fixed at compile time, so one missing from the classpath is a build/packaging
     * defect rather than something the caller could recover from at runtime. This fails fast with an unchecked
     * exception instead of a checked {@link IOException}, so it cannot be silently swallowed upstream.
     */
    private static String fontUrl(String fileName) {
        URL url = PdfFonts.class.getResource(FONT_RESOURCE_DIR + fileName);
        if (url == null) {
            throw new IllegalStateException("Bundled font not found on the classpath: " + FONT_RESOURCE_DIR + fileName);
        }
        return url.toExternalForm();
    }
}
