package com.aidocscanner.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class DocumentAnalysisService {

    private final ChatClient chatClient;
    private final LocalResumeAnalysisService localResumeAnalysisService;

    public DocumentAnalysisService(ChatClient.Builder builder, LocalResumeAnalysisService localResumeAnalysisService) {
        this.chatClient = builder.build();
        this.localResumeAnalysisService = localResumeAnalysisService;
    }

    public String analyze(String documentText) {
        String prompt = """
                You are an expert ATS resume reviewer and recruiter assistant.
                Analyze the resume text and return a clean, structured review with these sections:
                1. Resume title / candidate role
                2. ATS score out of 100
                3. Strengths
                4. Weaknesses or missing information
                5. Keywords detected
                6. ATS keyword gaps
                7. Suggested improvements
                8. Short summary

                Rules:
                - Be concise, practical, and ATS-focused.
                - Prefer bullet points.
                - If information is missing, say so clearly.
                - Do not invent skills or experience not present in the resume.

                Resume text:
                %s
                """.formatted(documentText);

        try {
            return chatClient.prompt(prompt).call().content();
        } catch (RuntimeException ex) {
            return localResumeAnalysisService.analyze(documentText);
        }
    }
}
