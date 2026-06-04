package com.aidocscanner.ai;

import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class LocalResumeAnalysisService {

    private static final Pattern KEYWORD_PATTERN = Pattern.compile(
            "\\b(java|spring|spring boot|microservices|rest|react|angular|sql|mysql|postgresql|mongodb|docker|kubernetes|aws|azure|gcp|html|css|javascript|typescript|python|linux|git|ci\\/cd|devops|hibernate|jpa|api|testing|junit|selenium)\\b",
            Pattern.CASE_INSENSITIVE);

    public String analyze(String resumeText) {
        String lower = resumeText.toLowerCase(Locale.ROOT);
        Set<String> keywords = extractKeywords(resumeText);

        int score = 40;
        score += contains(lower, "experience") ? 8 : 0;
        score += contains(lower, "education") ? 6 : 0;
        score += contains(lower, "skills") ? 8 : 0;
        score += Math.min(keywords.size() * 3, 24);
        score = Math.min(score, 100);

        StringBuilder builder = new StringBuilder();
        builder.append("Resume title / candidate role: ATS fallback analysis").append(System.lineSeparator());
        builder.append("ATS score out of 100: ").append(score).append(System.lineSeparator());
        builder.append("Strengths:").append(System.lineSeparator());
        builder.append("- Resume text extracted successfully").append(System.lineSeparator());
        builder.append("- Contains ").append(keywords.size()).append(" detected keywords").append(System.lineSeparator());
        builder.append("Weaknesses or missing information:").append(System.lineSeparator());
        if (!contains(lower, "experience")) {
            builder.append("- Experience section not clearly detected").append(System.lineSeparator());
        }
        if (!contains(lower, "education")) {
            builder.append("- Education section not clearly detected").append(System.lineSeparator());
        }
        if (!contains(lower, "skills")) {
            builder.append("- Skills section not clearly detected").append(System.lineSeparator());
        }
        builder.append("Keywords detected: ")
                .append(keywords.isEmpty() ? "none detected" : String.join(", ", keywords))
                .append(System.lineSeparator());
        builder.append("ATS keyword gaps:").append(System.lineSeparator());
        builder.append("- Add stronger job-specific keywords matching target roles").append(System.lineSeparator());
        builder.append("- Include tools, frameworks, and cloud/platform skills explicitly").append(System.lineSeparator());
        builder.append("Suggested improvements:").append(System.lineSeparator());
        builder.append("- Add a clear skills section").append(System.lineSeparator());
        builder.append("- Add measurable achievements with numbers").append(System.lineSeparator());
        builder.append("- Add role-specific keywords from the job description").append(System.lineSeparator());
        builder.append("Short summary: The resume was processed, but Gemini was unavailable so this local ATS fallback was used.");
        return builder.toString();
    }

    private Set<String> extractKeywords(String text) {
        LinkedHashSet<String> keywords = new LinkedHashSet<>();
        Matcher matcher = KEYWORD_PATTERN.matcher(text);
        while (matcher.find()) {
            keywords.add(matcher.group().toLowerCase(Locale.ROOT));
        }
        return keywords;
    }

    private boolean contains(String text, String needle) {
        return text.contains(needle);
    }
}
