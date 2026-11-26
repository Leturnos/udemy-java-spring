package com.udemy.spring_boot.unittests.file.exporter;

import com.udemy.spring_boot.data.dto.PersonDTO;
import com.udemy.spring_boot.file.exporter.impl.PdfExporter;
import com.udemy.spring_boot.model.Book;
import com.udemy.spring_boot.services.QRCodeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class PdfExporterTest {

    @Spy
    private QRCodeService qrCodeService = new QRCodeService();

    @InjectMocks
    private PdfExporter pdfExporter;

    @Test
    void testExportPeopleShouldGenerateValidPdfBytes() throws Exception {
        PersonDTO person = createSamplePerson();

        Resource resource = pdfExporter.exportPeople(List.of(person));
        byte[] bytes = resource.getContentAsByteArray();

        assertNotNull(bytes);
        assertTrue(bytes.length > 0);
        assertTrue(new String(bytes, 0, 5, StandardCharsets.US_ASCII).startsWith("%PDF-"));
    }

    @Test
    void testExportPersonShouldGenerateValidPdfWithSubReportAndQrCode() throws Exception {
        PersonDTO person = createSamplePerson();

        Resource resource = pdfExporter.exportPerson(person);
        byte[] bytes = resource.getContentAsByteArray();

        assertNotNull(bytes);
        assertTrue(bytes.length > 0);
        assertTrue(new String(bytes, 0, 5, StandardCharsets.US_ASCII).startsWith("%PDF-"));
    }

    private PersonDTO createSamplePerson() {
        Book book = new Book();
        book.setId(1L);
        book.setTitle("Clean Code");
        book.setAuthor("Robert C. Martin");
        book.setLaunchDate(new Date());
        book.setPrice(99.90);

        PersonDTO person = new PersonDTO();
        person.setId(1L);
        person.setFirstName("Ada");
        person.setLastName("Lovelace");
        person.setAddress("London");
        person.setGender("Female");
        person.setEnabled(true);
        person.setProfileUrl("https://en.wikipedia.org/wiki/Ada_Lovelace");
        person.setPhotoUrl(null);
        person.setBooks(List.of(book));
        return person;
    }
}
