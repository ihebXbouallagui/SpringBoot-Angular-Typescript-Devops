package tn.esprit.ezlearning.ticketservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.ezlearning.ticketservice.dto.request.CreateTicketRequest;
import tn.esprit.ezlearning.ticketservice.entity.Ticket;
import tn.esprit.ezlearning.ticketservice.exceptions.DuplicateTicketException;
import tn.esprit.ezlearning.ticketservice.repository.TicketRepository;

import java.text.Normalizer;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TicketDuplicationService {
    private final TicketRepository ticketRepository;
    private static final double DUPLICATE_THRESHOLD = 0.82d;
    private static final Set<String> STOP_WORDS = Set.of(
            "the", "a", "an", "and", "or", "to", "for", "of", "in", "on", "is", "are",
            "le", "la", "les", "de", "des", "et", "du", "un", "une"
    );
    public void assertNoDuplicate(CreateTicketRequest request) {
        DuplicateMatch bestMatch= findBestDuplicate(request);
        if(bestMatch!=null && bestMatch.getScore()>= DUPLICATE_THRESHOLD){
            throw new DuplicateTicketException(buildDuplicateMessage(bestMatch));
        }
    }
    private DuplicateMatch findBestDuplicate(CreateTicketRequest request){
        String incomingTitle=normalizeText(request.getTitle());
        String incomingDescription = normalizeText(request.getDescription());
        String incommingGlobal = mergeText(incomingTitle,incomingDescription);
        if(incommingGlobal.isBlank()){
            return null;
        }
        List<Ticket> candidates=ticketRepository.findAll();
        DuplicateMatch bestMatch=null;
        for(Ticket candidate:candidates){
            String candidateTitle = normalizeText(candidate.getTitle());
            String candidateDescription = normalizeText(candidate.getDescription());
            String candidateGlobal = mergeText(candidateTitle, candidateDescription);
            if (candidateGlobal.isBlank()) {
                continue;
            }
            double score = computeDuplicateScore(request,
                    candidate,
                    incomingTitle,
                    incomingDescription,
                    incommingGlobal,
                    candidateTitle,
                    candidateDescription,
                    candidateGlobal);
            if(bestMatch==null || score >bestMatch.getScore()){
                bestMatch=new DuplicateMatch(candidate,score);
            }
        }
        return bestMatch;
    }
    private double computeDuplicateScore(
            CreateTicketRequest req,
            Ticket candidate,
            String incomingTitle,
            String incomingDescription,
            String incomingGlobal,
            String candidateTitle,
            String candidateDescription,
            String candidateGlobal
    ){
        double titleScore = computeTextSimilarity(incomingTitle, candidateTitle);
        double descriptionScore = computeTextSimilarity(incomingDescription, candidateDescription);
        double globalScore = computeTextSimilarity(incomingGlobal, candidateGlobal);

        double score= (titleScore*0.45d)+(descriptionScore*0.25d)+(globalScore*0.30d);
        if (!incomingTitle.isBlank() && incomingTitle.equals(candidateTitle)) {
            score = Math.max(score, 0.95d);
        }
        if (req.getTicketType() != null && req.getTicketType().equals(candidate.getType())) {
            score += 0.03d;
        }

        if (req.getCreatedById() != null && req.getCreatedById().equals(candidate.getCreatedById())) {
            score += 0.02d;
        }
        return Math.min(score, 1.0d);
    }
    private double computeTextSimilarity(String left, String right) {
        if (left.isBlank() || right.isBlank()) {
            return 0.0d;
        }

        if (left.equals(right)) {
            return 1.0d;
        }
        Set<String> leftTokens = extractTokens(left);
        Set<String> rightTokens = extractTokens(right);
        double tokenScore = jaccardSimilarity(leftTokens, rightTokens);

        Set<String> leftNgrams = buildCharacterNgrams(left, 3);
        Set<String> rightNgrams = buildCharacterNgrams(right, 3);
        double ngramScore = diceSimilarity(leftNgrams, rightNgrams);
        return (tokenScore * 0.6d) + (ngramScore * 0.4d);
    }
    private double jaccardSimilarity(Set<String> left, Set<String> right) {
        if (left.isEmpty() || right.isEmpty()) {
            return 0.0d;
        }
        Set<String> union = new HashSet<>(left);
        union.addAll(right);
        Set<String> intersection = new HashSet<>(left);
        intersection.retainAll(right);
        return union.isEmpty() ? 0.0d: (double)intersection.size()/union.size();
    }
    private Set<String> buildCharacterNgrams(String value, int n) {
        String compact = value.replace(" ", "");
        if (compact.isBlank()) {
            return Set.of();
        }

        if (compact.length() <= n) {
            return Set.of(compact);
        }

        Set<String> ngrams = new HashSet<>();
        for (int i = 0; i <= compact.length() - n; i++) {
            ngrams.add(compact.substring(i, i + n));
        }

        return ngrams;
    }
    private double diceSimilarity(Set<String> left, Set<String> right) {
        if (left.isEmpty() || right.isEmpty()) {
            return 0.0d;
        }

        Set<String> intersection = new HashSet<>(left);
        intersection.retainAll(right);

        return (2.0d * (double) intersection.size()) / ((double) left.size() + (double) right.size());
    }
    private Set<String> extractTokens(String value) {
        Set<String> tokens = new HashSet<>();
        for (String token : value.split(" ")) {
            if (token.isBlank() || token.length() <= 2 || STOP_WORDS.contains(token)) {
                continue;
            }
            tokens.add(token);
        }
        return tokens;
    }
    private String normalizeText(String text){
        if(text==null || text.isBlank()){
            return "";
        }
        return Normalizer.normalize(text, Normalizer.Form.NFD)// é -> e + ´
                .replaceAll("\\p{M}+", "")//e+´-> e
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s]", "")
                .replaceAll("\\s+", " ")//"hello       world"->"hello world"
                .trim();//"     hello"->"hello"

    }
    private String mergeText(String left, String right){
        if(left.isBlank()){
            return right;
        }
        if(right.isBlank()){
            return left;
        }
        return left+" "+right;
    }
    private String buildDuplicateMessage(DuplicateMatch match) {
        Ticket candidate = match.getTicket();
        String ticketRef = candidate.getTicketKey();
        if (ticketRef == null || ticketRef.isBlank()) {
            ticketRef = "ID " + candidate.getId();
        }
        long similarityPercent = Math.round(match.getScore() * 100.0d);

        return "Potential duplicate detected with " + ticketRef
                + " (" + similarityPercent + "% similarity).";
    }
    private static class DuplicateMatch{
        private final Ticket ticket;
        private final double score;
        public DuplicateMatch(Ticket ticket, double score){
            this.ticket=ticket;
            this.score=score;
        }
        public Ticket getTicket() {
            return ticket;
        }
        public double getScore() {
            return score;
        }
    }
}

