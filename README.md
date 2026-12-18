# OpenMRS module Bahmni IE Apps

## Build


Clone the repository and build the omod
   
    https://github.com/Bahmni/openmrs-module-bahmni.ie.apps
    cd openmrs-module-bahmni.ie.apps
    ./mvnw clean install

## License

This module is licensed under the **GNU Affero General Public License v3.0 (AGPL-3.0)**.

It cannot be relicensed to Mozilla Public License (MPL) or any other license because it depends on
[iText](https://itextpdf.com/), which is itself licensed under AGPL-3.0. The AGPL license requires
that any software incorporating AGPL-licensed components must also be distributed under the AGPL.

### Bundled fonts

Blank-form PDFs are rendered with fonts bundled in this module (`api/src/main/resources/fonts/`), so they do not depend on
fonts installed on the server:

- **Noto Sans** (Regular, Bold) for Latin, Greek and Cyrillic text, used for all text by default
- **Noto Sans Devanagari** (Regular, Bold) for Devanagari text (e.g. Hindi), applied to each Devanagari run in a label

Both are licensed under the [SIL Open Font License 1.1](api/src/main/resources/fonts/OFL.txt) (copyright The Noto Project
Authors), which is shipped with the fonts. Other scripts need their own font to be bundled and added to `PdfFonts`.
Devanagari text is rendered without script shaping (conjuncts and some vowel signs are not positioned correctly).
