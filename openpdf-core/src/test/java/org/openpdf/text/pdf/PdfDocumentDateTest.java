package org.openpdf.text.pdf;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.openpdf.text.Document;
import org.openpdf.text.Paragraph;

class PdfDocumentDateTest {

    private static final String CREATION_DATE = "D:20010203040506+07'00'";

    private static final String MODIFICATION_DATE = "D:20020304050607-05'30'";

    @Test
    void givenDatesAreWrittenToTheInfoDictionaryAndTheXmpMetadata() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter writer = PdfWriter.getInstance(document, baos);
        assertThat(document.addCreationDate(new PdfDate(CREATION_DATE))).isTrue();
        assertThat(document.addModificationDate(new PdfDate(MODIFICATION_DATE))).isTrue();
        document.open();
        document.add(new Paragraph("Hello World"));
        writer.createXmpMetadata();
        document.close();

        try (PdfReader reader = new PdfReader(baos.toByteArray())) {
            assertThat(reader.getInfo())
                    .containsEntry("CreationDate", CREATION_DATE)
                    .containsEntry("ModDate", MODIFICATION_DATE);
            assertThat(new String(reader.getMetadata(), StandardCharsets.UTF_8))
                    .contains("2001-02-03T04:05:06+07:00", "2002-03-04T05:06:07-05:30");
        }
    }

    @Test
    void addCreationDateWithoutDateResetsItToTheCurrentTime() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, baos);
        long before = System.currentTimeMillis() / 1000 * 1000; // a PDF date has no milliseconds
        document.addCreationDate(new PdfDate(CREATION_DATE));
        document.addCreationDate();
        document.open();
        document.add(new Paragraph("Hello World"));
        document.close();

        try (PdfReader reader = new PdfReader(baos.toByteArray())) {
            assertThat(PdfDate.decode(reader.getInfo().get("CreationDate")).getTimeInMillis())
                    .isBetween(before, System.currentTimeMillis());
        }
    }
}
