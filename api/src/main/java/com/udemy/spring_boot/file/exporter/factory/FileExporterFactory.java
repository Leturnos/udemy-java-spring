package com.udemy.spring_boot.file.exporter.factory;

import com.udemy.spring_boot.exception.BadRequestException;
import com.udemy.spring_boot.file.exporter.MediaTypes;
import com.udemy.spring_boot.file.exporter.contract.PersonExporter;
import com.udemy.spring_boot.file.exporter.impl.CsvExporter;
import com.udemy.spring_boot.file.exporter.impl.PdfExporter;
import com.udemy.spring_boot.file.exporter.impl.XlsxExporter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FileExporterFactory {
    private Logger logger = LoggerFactory.getLogger(FileExporterFactory.class);

    private final ApplicationContext context;

    public FileExporterFactory(ApplicationContext context) {
        this.context = context;
    }

    public PersonExporter getExporter(String acceptHeader) throws Exception {
        String resolvedMediaType = resolveSupportedMediaType(acceptHeader);
        if (MediaTypes.APPLICATION_XLSX_VALUE.equals(resolvedMediaType)) {
            return context.getBean(XlsxExporter.class);
        } else if (MediaTypes.APPLICATION_CSV_VALUE.equals(resolvedMediaType)) {
            return context.getBean(CsvExporter.class);
        } else if (MediaTypes.APPLICATION_PDF_VALUE.equals(resolvedMediaType)) {
            return context.getBean(PdfExporter.class);
        } else {
            logger.info("Invalid file format: {}", acceptHeader);
            throw new BadRequestException("Invalid file format: " + acceptHeader);
        }
    }

    public static String resolveSupportedMediaType(String acceptHeader) {
        if (acceptHeader == null || acceptHeader.isBlank()) {
            throw new BadRequestException("Invalid Accept header");
        }

        List<MediaType> mediaTypes;
        try {
            mediaTypes = MediaType.parseMediaTypes(acceptHeader);
        } catch (InvalidMediaTypeException e) {
            throw new BadRequestException("Invalid file format: " + acceptHeader);
        }

        for (MediaType mediaType : mediaTypes) {
            if (mediaType.isWildcardType() || mediaType.isWildcardSubtype()) {
                continue;
            }
            String typeSubtype = mediaType.getType() + "/" + mediaType.getSubtype();
            if (typeSubtype.equalsIgnoreCase(MediaTypes.APPLICATION_XLSX_VALUE)) {
                return MediaTypes.APPLICATION_XLSX_VALUE;
            } else if (typeSubtype.equalsIgnoreCase(MediaTypes.APPLICATION_CSV_VALUE)) {
                return MediaTypes.APPLICATION_CSV_VALUE;
            } else if (typeSubtype.equalsIgnoreCase(MediaTypes.APPLICATION_PDF_VALUE)) {
                return MediaTypes.APPLICATION_PDF_VALUE;
            }
        }

        throw new BadRequestException("Invalid file format: " + acceptHeader);
    }
}
