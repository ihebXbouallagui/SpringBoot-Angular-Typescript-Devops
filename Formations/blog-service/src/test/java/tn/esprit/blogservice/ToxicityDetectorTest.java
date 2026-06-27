package tn.esprit.blogservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.blogservice.entity.enums.ToxicityLevel;
import tn.esprit.blogservice.service.ToxicityDetector;

import static org.junit.jupiter.api.Assertions.*;

class ToxicityDetectorTest {

    private ToxicityDetector toxicityDetector;

    @BeforeEach
    void setUp() {
        toxicityDetector = new ToxicityDetector();
    }

    // ── Not toxic tests ──────────────────────────────────────

    @Test
    void shouldNotBeToxic_whenTextIsNormal() {
        ToxicityDetector.ToxicityResult result = toxicityDetector.analyze("Great article, very helpful!");
        assertFalse(result.isToxic());
        assertEquals(ToxicityLevel.NONE, result.getLevel());
        assertTrue(result.getDetectedWords().isEmpty());
    }

    @Test
    void shouldNotBeToxic_whenTextIsNull() {
        ToxicityDetector.ToxicityResult result = toxicityDetector.analyze(null);
        assertFalse(result.isToxic());
        assertEquals(ToxicityLevel.NONE, result.getLevel());
    }

    @Test
    void shouldNotBeToxic_whenTextIsBlank() {
        ToxicityDetector.ToxicityResult result = toxicityDetector.analyze("   ");
        assertFalse(result.isToxic());
        assertEquals(ToxicityLevel.NONE, result.getLevel());
    }

    // ── MILD toxicity tests ──────────────────────────────────

    @Test
    void shouldBeMild_whenTextContainsMildWord() {
        ToxicityDetector.ToxicityResult result = toxicityDetector.analyze("You are an idiot");
        assertTrue(result.isToxic());
        assertEquals(ToxicityLevel.MILD, result.getLevel());
        assertTrue(result.getDetectedWords().contains("idiot"));
    }

    @Test
    void shouldBeMild_whenTextContainsStupid() {
        ToxicityDetector.ToxicityResult result = toxicityDetector.analyze("This is stupid content");
        assertTrue(result.isToxic());
        assertEquals(ToxicityLevel.MILD, result.getLevel());
        assertTrue(result.getDetectedWords().contains("stupid"));
    }

    // ── MODERATE toxicity tests ──────────────────────────────

    @Test
    void shouldBeModerate_whenTextContainsModerateWord() {
        ToxicityDetector.ToxicityResult result = toxicityDetector.analyze("This is garbage and horrible");
        assertTrue(result.isToxic());
        assertEquals(ToxicityLevel.MODERATE, result.getLevel());
        assertTrue(result.getDetectedWords().contains("garbage"));
    }

    // ── SEVERE toxicity tests ────────────────────────────────

    @Test
    void shouldBeSevere_whenTextContainsSevereWord() {
        ToxicityDetector.ToxicityResult result = toxicityDetector.analyze("You should die");
        assertTrue(result.isToxic());
        assertEquals(ToxicityLevel.SEVERE, result.getLevel());
        assertTrue(result.getDetectedWords().contains("die"));
    }

    // ── Multiple words tests ─────────────────────────────────

    @Test
    void shouldDetectMultipleToxicWords() {
        ToxicityDetector.ToxicityResult result = toxicityDetector.analyze("You are an idiot and stupid");
        assertTrue(result.isToxic());
        assertEquals(2, result.getDetectedWords().size());
        assertTrue(result.getDetectedWords().contains("idiot"));
        assertTrue(result.getDetectedWords().contains("stupid"));
    }

    @Test
    void shouldReturnHighestLevel_whenMixedSeverity() {
        // idiot=MILD, horrible=MODERATE → max = MODERATE
        ToxicityDetector.ToxicityResult result = toxicityDetector.analyze("You are an idiot and horrible");
        assertEquals(ToxicityLevel.MODERATE, result.getLevel());
    }
}
