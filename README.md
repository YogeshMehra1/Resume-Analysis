# Resume Analyzer AI

Resume Analyzer AI is a Spring Boot application that lets users upload a resume and get ATS-friendly analysis from Gemini.

## What it does

- Upload a resume file
- Extract text from PDF, DOC, DOCX, TXT, or image files
- Send the extracted text to Gemini for analysis
- Return ATS score, strengths, weaknesses, keyword gaps, and improvement suggestions

## Stack

- Spring Boot
- Thymeleaf
- Spring AI with Google GenAI
- Apache Tika for text extraction

## Local Setup

1. Put your Gemini key in `.env`
2. Run the app

```env
GEMINI_API_KEY=your_gemini_key_here
```

```bash
set JAVA_HOME=C:\Program Files\Java\openlogic-openjdk-17.0.18+8-windows-x64
set PATH=%JAVA_HOME%\bin;%PATH%
mvn spring-boot:run
```

Open:

```text
http://localhost:8081
```

## API Flow

- User uploads resume
- App extracts text
- Gemini reviews the content
- Results render on the page

## ATS Output Includes

- Resume title or role
- ATS score out of 100
- Strengths
- Weaknesses
- Keywords detected
- Keyword gaps
- Suggested improvements
- Summary

## Notes

- The `.env` file is ignored by git.
- This project is designed as a resume-analysis product, not a scanner dashboard.
