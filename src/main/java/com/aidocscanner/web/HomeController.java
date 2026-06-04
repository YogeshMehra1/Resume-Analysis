package com.aidocscanner.web;

import com.aidocscanner.ai.DocumentAnalysisService;
import com.aidocscanner.ai.DocumentTextExtractor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class HomeController {

    private static final Logger log = LoggerFactory.getLogger(HomeController.class);

    private final DocumentTextExtractor textExtractor;
    private final DocumentAnalysisService analysisService;

    public HomeController(DocumentTextExtractor textExtractor, DocumentAnalysisService analysisService) {
        this.textExtractor = textExtractor;
        this.analysisService = analysisService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("productName", "Resume Analyzer AI");
        model.addAttribute("headline", "Upload a resume and get ATS-friendly analysis.");
        model.addAttribute("subheadline", "Upload a resume, extract its text, and get structured ATS feedback from Gemini.");
        model.addAttribute("stats", List.of(
                new Stat("ATS", "resume score"),
                new Stat("Keywords", "gap check"),
                new Stat("Gemini", "analysis")
        ));
        return "index";
    }

    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file,
                         Model model) {
        log.info("Upload request received: name={}, contentType={}, sizeBytes={}",
                file.getOriginalFilename(), file.getContentType(), file.getSize());

        if (file.isEmpty()) {
            log.warn("Upload rejected because file is empty");
            populateHome(model);
            model.addAttribute("error", "Please choose a resume file first.");
            return "index";
        }

        String extractedText;
        try {
            extractedText = textExtractor.extract(file);
        } catch (IllegalStateException ex) {
            log.warn("Extraction failed for file name={}", file.getOriginalFilename(), ex);
            populateHome(model);
            model.addAttribute("error", "Could not read this resume file. Try a text-based PDF, DOCX, or TXT resume.");
            return "index";
        }

        if (extractedText.isBlank()) {
            log.warn("Extraction returned blank text for file name={}", file.getOriginalFilename());
            populateHome(model);
            model.addAttribute("error", "Could not extract text from this resume.");
            return "index";
        }

        log.info("Sending extracted resume text to Gemini. chars={}", extractedText.length());
        String analysis = analysisService.analyze(extractedText);
        log.info("Gemini analysis completed for file name={}", file.getOriginalFilename());

        populateHome(model);
        model.addAttribute("stats", List.of(
                new Stat(file.getOriginalFilename() == null ? "resume" : file.getOriginalFilename(), "uploaded file"),
                new Stat(String.format(Locale.ROOT, "%d chars", extractedText.length()), "extracted text"),
                new Stat("ATS", "analysis output")
        ));
        model.addAttribute("extractedText", extractedText);
        model.addAttribute("analysis", analysis);
        model.addAttribute("fileName", file.getOriginalFilename());
        return "index";
    }

    private void populateHome(Model model) {
        model.addAttribute("productName", "Resume Analyzer AI");
        model.addAttribute("headline", "Upload a resume and get ATS-friendly analysis.");
        model.addAttribute("subheadline", "Upload a resume, extract its text, and get structured ATS feedback from Gemini.");
        model.addAttribute("stats", List.of(
                new Stat("ATS", "resume score"),
                new Stat("Keywords", "gap check"),
                new Stat("Gemini", "analysis")
        ));
    }

    public record Stat(String value, String label) {
    }
}
