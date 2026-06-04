package com.aidocscanner.ai;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

@Service
public class DocumentTextExtractor {

    private static final Logger log = LoggerFactory.getLogger(DocumentTextExtractor.class);

    public String extract(MultipartFile file) {
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);

        log.info("Starting extraction for file name={}, contentType={}, sizeBytes={}",
                file.getOriginalFilename(), file.getContentType(), file.getSize());

        try (InputStream inputStream = file.getInputStream()) {
            String extracted;

            if (isPdf(name, contentType)) {
                extracted = extractPdf(inputStream);
            } else if (isDocx(name, contentType)) {
                extracted = extractDocx(inputStream);
            } else if (isText(name, contentType)) {
                extracted = new String(file.getBytes()).trim();
            } else {
                extracted = extractFallback(file);
            }

            String normalized = extracted == null ? "" : extracted.trim();

            log.info("Extraction finished for file name={}, extractedChars={}",
                    file.getOriginalFilename(), normalized.length());

            if (normalized.isBlank()) {
                log.warn("No text extracted from file name={}, contentType={}, sizeBytes={}",
                        file.getOriginalFilename(), file.getContentType(), file.getSize());
            }

            return normalized;
        } catch (Exception e) {
            log.error("Failed to extract text for file name={}, contentType={}, sizeBytes={}",
                    file.getOriginalFilename(), file.getContentType(), file.getSize(), e);
            throw new IllegalStateException("Failed to read uploaded document", e);
        }
    }

    private String extractPdf(InputStream inputStream) throws IOException {
        try (PDDocument document = PDDocument.load(inputStream)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    private String extractDocx(InputStream inputStream) throws IOException {
        try (XWPFDocument document = new XWPFDocument(inputStream)) {
            StringBuilder builder = new StringBuilder();
            document.getParagraphs().forEach(paragraph -> {
                String text = paragraph.getText();
                if (text != null && !text.isBlank()) {
                    builder.append(text).append(System.lineSeparator());
                }
            });
            return builder.toString();
        }
    }

    private String extractFallback(MultipartFile file) throws IOException {
        return new String(file.getBytes());
    }

    private boolean isPdf(String name, String contentType) {
        return name.endsWith(".pdf") || contentType.contains("pdf");
    }

    private boolean isDocx(String name, String contentType) {
        return name.endsWith(".docx") || contentType.contains("officedocument.wordprocessingml");
    }

    private boolean isText(String name, String contentType) {
        return name.endsWith(".txt") || contentType.startsWith("text/");
    }
}
