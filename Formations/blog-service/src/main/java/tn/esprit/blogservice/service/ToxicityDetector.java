package tn.esprit.blogservice.service;

import org.springframework.stereotype.Service;
import tn.esprit.blogservice.entity.enums.ToxicityLevel;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ToxicityDetector {

    // Mots toxiques avec leur niveau de sévérité
    private static final Map<String, ToxicityLevel> TOXIC_WORDS = Map.ofEntries(
            // MILD
            Map.entry("stupid", ToxicityLevel.MILD),
            Map.entry("dumb", ToxicityLevel.MILD),
            Map.entry("idiot", ToxicityLevel.MILD),
            Map.entry("fool", ToxicityLevel.MILD),
            Map.entry("loser", ToxicityLevel.MILD),
            Map.entry("moron", ToxicityLevel.MILD),
            Map.entry("lame", ToxicityLevel.MILD),
            Map.entry("pathetic", ToxicityLevel.MILD),
            Map.entry("trash", ToxicityLevel.MILD),
            Map.entry("jerk", ToxicityLevel.MILD),
            // MODERATE
            Map.entry("hate", ToxicityLevel.MODERATE),
            Map.entry("disgusting", ToxicityLevel.MODERATE),
            Map.entry("horrible", ToxicityLevel.MODERATE),
            Map.entry("worthless", ToxicityLevel.MODERATE),
            Map.entry("scum", ToxicityLevel.MODERATE),
            Map.entry("freak", ToxicityLevel.MODERATE),
            Map.entry("creep", ToxicityLevel.MODERATE),
            Map.entry("pig", ToxicityLevel.MODERATE),
            Map.entry("filth", ToxicityLevel.MODERATE),
            Map.entry("garbage", ToxicityLevel.MODERATE),
            // SEVERE
            Map.entry("kill", ToxicityLevel.SEVERE),
            Map.entry("die", ToxicityLevel.SEVERE),
            Map.entry("murder", ToxicityLevel.SEVERE),
            Map.entry("terrorist", ToxicityLevel.SEVERE),
            Map.entry("racist", ToxicityLevel.SEVERE),
            Map.entry("nazi", ToxicityLevel.SEVERE)
    );

    public static class ToxicityResult {
        private final boolean toxic;
        private final ToxicityLevel level;
        private final List<String> detectedWords;

        public ToxicityResult(boolean toxic, ToxicityLevel level, List<String> detectedWords) {
            this.toxic = toxic;
            this.level = level;
            this.detectedWords = detectedWords;
        }

        public boolean isToxic() { return toxic; }
        public ToxicityLevel getLevel() { return level; }
        public List<String> getDetectedWords() { return detectedWords; }
    }

    public ToxicityResult analyze(String text) {
        if (text == null || text.isBlank()) {
            return new ToxicityResult(false, ToxicityLevel.NONE, List.of());
        }

        String normalized = normalizeText(text);
        String[] words = normalized.split("\\s+");

        List<String> detectedWords = new ArrayList<>();
        ToxicityLevel maxLevel = ToxicityLevel.NONE;

        for (String word : words) {
            if (TOXIC_WORDS.containsKey(word)) {
                detectedWords.add(word);
                ToxicityLevel wordLevel = TOXIC_WORDS.get(word);
                if (wordLevel.ordinal() > maxLevel.ordinal()) {
                    maxLevel = wordLevel;
                }
            }
        }

        boolean toxic = !detectedWords.isEmpty();
        return new ToxicityResult(toxic, maxLevel, detectedWords);
    }

    private String normalizeText(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s]", "")
                .replaceAll("\\s+", " ")
                .trim();
    }
}
