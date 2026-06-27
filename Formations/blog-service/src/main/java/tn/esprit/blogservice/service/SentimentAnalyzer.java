package tn.esprit.blogservice.service;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;
import edu.stanford.nlp.ling.CoreAnnotations;
import edu.stanford.nlp.neural.rnn.RNNCoreAnnotations;
import edu.stanford.nlp.pipeline.Annotation;
import edu.stanford.nlp.pipeline.StanfordCoreNLP;
import edu.stanford.nlp.sentiment.SentimentCoreAnnotations;
import edu.stanford.nlp.trees.Tree;
import edu.stanford.nlp.util.CoreMap;
import tn.esprit.blogservice.entity.enums.SentimentType;

import java.util.List;
import java.util.Properties;

@Service
public class SentimentAnalyzer {
    private final StanfordCoreNLP pipeline;
    public SentimentAnalyzer() {
        Properties props = new Properties();
        props.setProperty("annotators", "tokenize, ssplit, parse, sentiment");
        this.pipeline=new StanfordCoreNLP(props);
    }
    @Getter
    @Setter
    @AllArgsConstructor
    public static final class DetailedSentiment{
        private final SentimentType sentiment;
        private final int finalScore;
        private final double rawScore;
        private final int positiveEvidence;
        private final int negativeEvidence;
        private final double confidence;
    }
    public int computeScore(String text){
        return analyzeDetailed(text).getFinalScore();
    }
    public SentimentType analyze(String text){
        return analyzeDetailed(text).getSentiment();
    }
    //"The first lesson is confusing and bad. But the final module is excellent and very helpful."
    public DetailedSentiment analyzeDetailed(String text){
        if(text==null || text.isBlank()){
            return new DetailedSentiment(SentimentType.NEUTRAL,0,0.0,0,0,0.0);
        }
        Annotation document = new Annotation(text);
        try{
            synchronized (pipeline) {
                pipeline.annotate(document);
            }
        }catch(Exception ex){
            return new DetailedSentiment(SentimentType.NEUTRAL,0,0.0,0,0,0.0);
        }
        List<CoreMap> sentences=document.get(CoreAnnotations.SentencesAnnotation.class);
        if(sentences==null || sentences.isEmpty()){
            return new DetailedSentiment(SentimentType.NEUTRAL,0,0.0,0,0,0.0);
        }
        double weightedClassSum=0.0;
        int totalTokenWeight=0;
        int positiveEvidence=0;
        int negativeEvidence=0;
        double mean=0.0;
        int analyzedSentences=0;
        for(CoreMap sentence:sentences){
            Tree tree=sentence.get(SentimentCoreAnnotations.SentimentAnnotatedTree.class);
            if(tree==null){
                continue;
            }
            int sentenceClass=RNNCoreAnnotations.getPredictedClass(tree);//0..4
            List<?> tokens=sentence.get(CoreAnnotations.TokensAnnotation.class);
            int tokenWeight=tokens==null?1:tokens.size();
            if(tokenWeight<=0){
                tokenWeight=1;
            }
            weightedClassSum+=sentenceClass*tokenWeight;
            totalTokenWeight+=tokenWeight;
            mean+=sentenceClass;
            analyzedSentences++;
            if(sentenceClass>=3){
                positiveEvidence++;
            }else if(sentenceClass<=1){
                negativeEvidence++;
            }
        }
        if(analyzedSentences==0 || totalTokenWeight==0){
            return new DetailedSentiment(SentimentType.NEUTRAL,0,0.0,0,0,0.0);
        }
        double weightedClass=weightedClassSum/totalTokenWeight;
        double rawScore=(weightedClass-2.0)*2.0;//[-4..+4]
        int finalScore= (int)Math.round(rawScore);
        SentimentType sentiment=classify(finalScore);
        //Confidence calculation
        mean/=analyzedSentences;
        double variance=0.0;
        for(CoreMap sentence:sentences){
            Tree tree=sentence.get(SentimentCoreAnnotations.SentimentAnnotatedTree.class);
            if(tree==null){
                continue;
            }
            int sentenceClass=RNNCoreAnnotations.getPredictedClass(tree);
            double delta=sentenceClass-mean;
            variance+=delta*delta;
        }
        variance /= analyzedSentences;
        double stddev=Math.sqrt(variance);
        double agreement=1.0-Math.min(1.0, stddev/2.0);
        double distance=Math.min(1.0,Math.abs(weightedClass-2.0)/2.0);
        double confidence=(distance*0.6)+((agreement*0.4));
        return new DetailedSentiment(
                sentiment,
                finalScore,
                rawScore,
                positiveEvidence,
                negativeEvidence,
                confidence
        );
    }
    private SentimentType classify(int score){
        if(score>=1){
            return SentimentType.POSITIVE;
        }
        if(score<=-1){
            return SentimentType.NEGATIVE;
        }
        return SentimentType.NEUTRAL;
    }
}
