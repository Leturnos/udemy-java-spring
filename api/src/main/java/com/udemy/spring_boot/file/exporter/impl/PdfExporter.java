package com.udemy.spring_boot.file.exporter.impl;

import com.udemy.spring_boot.data.dto.PersonDTO;
import com.udemy.spring_boot.file.exporter.contract.PersonExporter;
import com.udemy.spring_boot.services.QRCodeService;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class PdfExporter implements PersonExporter {

    private static final String DEFAULT_PROFILE_URL = "https://github.com/Leturnos/udemy-java-spring";

    private final QRCodeService service;

    public PdfExporter(QRCodeService service) {
        this.service = service;
    }

    @Override
    public Resource exportPeople(List<PersonDTO> people) throws Exception {
        try (InputStream inputStream = getClass().getResourceAsStream("/templates/people.jrxml");
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            if (inputStream == null) {
                throw new RuntimeException("Template file not found: /templates/people.jrxml");
            }

            JasperReport jasperReport = JasperCompileManager.compileReport(inputStream);
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(people);
            Map<String, Object> parameters = new HashMap<>();

            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);
            JasperExportManager.exportReportToPdfStream(jasperPrint, outputStream);
            return new ByteArrayResource(outputStream.toByteArray());
        }
    }

    @Override
    public Resource exportPerson(PersonDTO person) throws Exception {
        String qrUrl = (person.getProfileUrl() != null && !person.getProfileUrl().isBlank())
                ? person.getProfileUrl()
                : DEFAULT_PROFILE_URL;

        try (InputStream mainTemplateStream = getClass().getResourceAsStream("/templates/person.jrxml");
             InputStream subReportStream = getClass().getResourceAsStream("/templates/books.jrxml");
             InputStream qrCodeStream = service.generateQRCode(qrUrl, 200, 200);
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            if (mainTemplateStream == null) {
                throw new RuntimeException("Template file not found: /templates/person.jrxml");
            }
            if (subReportStream == null) {
                throw new RuntimeException("Template file not found: /templates/books.jrxml");
            }

            JasperReport mainReport = JasperCompileManager.compileReport(mainTemplateStream);
            JasperReport subReport = JasperCompileManager.compileReport(subReportStream);

            var books = person.getBooks() != null ? person.getBooks() : Collections.emptyList();
            JRBeanCollectionDataSource subReportDataSource = new JRBeanCollectionDataSource(books);

            Map<String, Object> parameters = new HashMap<>();
            parameters.put("SUB_REPORT_DATA_SOURCE", subReportDataSource);
            parameters.put("BOOK_SUB_REPORT", subReport);
            parameters.put("QR_CODEIMAGE", qrCodeStream);

            JRBeanCollectionDataSource mainDataSource = new JRBeanCollectionDataSource(Collections.singletonList(person));

            JasperPrint jasperPrint = JasperFillManager.fillReport(mainReport, parameters, mainDataSource);
            JasperExportManager.exportReportToPdfStream(jasperPrint, outputStream);
            return new ByteArrayResource(outputStream.toByteArray());
        }
    }
}
