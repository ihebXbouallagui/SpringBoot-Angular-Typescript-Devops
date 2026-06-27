package tn.esprit.blogservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.blogservice.entity.enums.SentimentType;
import tn.esprit.blogservice.service.SentimentAnalyzer;

import static org.junit.jupiter.api.Assertions.*;

class SentimentAnalyzerTest {

    private SentimentAnalyzer sentimentAnalyzer;

    @BeforeEach
    void setUp() {
        sentimentAnalyzer = new SentimentAnalyzer();
    }

    // ── Score tests ──────────────────────────────────────────

    @Test
    void shouldReturnPositive_whenTextIsClearlyPositive() {
        SentimentType result = sentimentAnalyzer.analyze(
                "I absolutely love this course. The explanation is excellent and very helpful."
        );
        assertEquals(SentimentType.POSITIVE, result);
    }

    @Test
    void shouldReturnNegative_whenTextIsClearlyNegative() {
        SentimentType result = sentimentAnalyzer.analyze(
                "I hate this update. It is terrible, confusing, and very frustrating."
        );
        assertEquals(SentimentType.NEGATIVE, result);
    }

    @Test
    void shouldReturnNeutral_whenTextIsObjective() {
        SentimentType result = sentimentAnalyzer.analyze(
                "The article contains three sections and two examples."
        );
        assertEquals(SentimentType.NEUTRAL, result);
    }

    @Test
    void shouldReturnNeutral_whenTextIsNull() {
        SentimentType result = sentimentAnalyzer.analyze(null);
        assertEquals(SentimentType.NEUTRAL, result);
    }
    @Test
    void shouldReturnNeutral_whenTextIsBlank() {
        SentimentType result = sentimentAnalyzer.analyze("   ");
        assertEquals(SentimentType.NEUTRAL, result);
    }
    @Test
    void shouldProducePositiveScore_whenTextIsPositive() {
        int score = sentimentAnalyzer.computeScore("This is wonderful and impressive.");
        assertTrue(score > 0, "Score should be positive");
    }
    @Test
    void shouldProduceNegativeScore_whenTextIsNegative() {
        int score = sentimentAnalyzer.computeScore("This is awful and disappointing.");
        assertTrue(score < 0, "Score should be negative");
    }

}
