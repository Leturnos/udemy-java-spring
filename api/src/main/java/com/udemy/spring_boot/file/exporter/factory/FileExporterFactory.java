package com.udemy.spring_boot.file.exporter.factory;

import com.udemy.spring_boot.exception.BadRequestException;
import com.udemy.spring_boot.file.exporter.MediaTypes;
import com.udemy.spring_boot.file.exporter.contract.PersonExporter;
import com.udemy.spring_boot.file.exporter.impl.CsvExporter;
import com.udemy.spring_boot.file.exporter.impl.PdfExporter;
import com.udemy.spring_boot.file.exporter.impl.XlsxExporter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class FileExporterFactory {
    private Logger logger = LoggerFactory.getLogger(FileExporterFactory.class);

    @Autowired
    private ApplicationContext context;

    public PersonExporter getExporter(String acceptHeader) throws Exception {
        if (acceptHeader == null || acceptHeader.isBlank()) {
            throw new BadRequestException("Invalid Accept header");
        }

        String mediaType = acceptHeader.trim();
        if (mediaType.equalsIgnoreCase(MediaTypes.APPLICATION_XLSX_VALUE)) {
            return context.getBean(XlsxExporter.class);
        } else if (mediaType.equalsIgnoreCase(MediaTypes.APPLICATION_CSV_VALUE)) {
            return context.getBean(CsvExporter.class);
        } else if (mediaType.equalsIgnoreCase(MediaTypes.APPLICATION_PDF_VALUE)) {
            return context.getBean(PdfExporter.class);
        } else {
            logger.info("Invalid file format: {}", acceptHeader);
            throw new BadRequestException("Invalid file format: " + acceptHeader);
        }
    }
}
