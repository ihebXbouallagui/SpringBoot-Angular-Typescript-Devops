package com.easylearning.trainingpack.service;

import com.easylearning.trainingpack.dto.ChatResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@Slf4j
public class ChatbotService {

    private final GeminiService geminiService;
    private final Random random = new Random();
    private final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    // Réponses courtes et détaillées
    private final Map<String, ResponsePair> responses = new HashMap<>();

    private static class ResponsePair {
        String[] shortResponses;
        String[] detailedResponses;

        ResponsePair(String[] shortResponses, String[] detailedResponses) {
            this.shortResponses = shortResponses;
            this.detailedResponses = detailedResponses;
        }
    }

    public ChatbotService(GeminiService geminiService) {
        this.geminiService = geminiService;
        initializeResponses();
    }

    private void initializeResponses() {
        // Salutations
        responses.put("greeting", new ResponsePair(
            new String[]{
                "Bonjour! 👋",
                "Salut! Comment puis-je vous aider?",
                "Bienvenue sur EzLearning! 🎓"
            },
            new String[]{
                "Bonjour! Je suis l'assistant virtuel d'EzLearning. Je peux vous renseigner sur nos formations, certifications, packs, tarifs et bien plus. Que souhaitez-vous savoir?",
                "Salut! Bienvenue sur EzLearning, votre plateforme d'apprentissage en ligne. Je suis là pour répondre à toutes vos questions sur nos services. Comment puis-je vous aider aujourd'hui?"
            }
        ));

        // EzLearning général
        responses.put("ezlearning", new ResponsePair(
            new String[]{
                "EzLearning est une plateforme d'apprentissage en ligne avec formations, certifications et packs.",
                "Nous proposons des formations tech avec certifications reconnues.",
                "EzLearning: votre partenaire pour apprendre les technologies modernes! 🚀"
            },
            new String[]{
                "EzLearning est une plateforme d'apprentissage en ligne complète qui propose:\n• Des formations dans les technologies les plus demandées\n• Des certifications reconnues par l'industrie\n• Des packs de formation à tarifs avantageux\n• Un support technique et pédagogique\n• Des hackathons et projets pratiques\n• Un portfolio pour valoriser vos compétences",
                "EzLearning est votre partenaire de formation professionnelle. Nous offrons des cours de qualité en développement web, mobile, data science, DevOps et plus encore. Nos instructeurs experts vous accompagnent tout au long de votre parcours d'apprentissage."
            }
        ));

        // Formations
        responses.put("formations", new ResponsePair(
            new String[]{
                "Nous avons des formations en dev web, mobile, data science, DevOps...",
                "Formations disponibles: React, Angular, Spring Boot, Python, etc.",
                "Consultez notre catalogue pour voir toutes les formations! 📚"
            },
            new String[]{
                "Nos formations couvrent:\n• Développement Web: React, Angular, Vue.js, Node.js\n• Backend: Spring Boot, Django, Express\n• Mobile: React Native, Flutter, Android, iOS\n• Data Science: Python, Machine Learning, IA\n• DevOps: Docker, Kubernetes, CI/CD\n• Cloud: AWS, Azure, GCP\n\nChaque formation inclut des projets pratiques et un certificat.",
                "EzLearning propose plus de 100 formations dans les domaines les plus demandés du marché. Nos cours sont structurés en modules progressifs avec des exercices pratiques, des quiz et des projets réels. Vous apprenez à votre rythme avec l'accompagnement de nos instructeurs experts."
            }
        ));

        // Certifications
        responses.put("certifications", new ResponsePair(
            new String[]{
                "Obtenez des certifications reconnues après vos formations! 🎓",
                "Passez un examen pour valider vos compétences.",
                "Nos certifications boostent votre employabilité!"
            },
            new String[]{
                "Nos certifications:\n• Reconnues par l'industrie\n• Validées par un examen pratique\n• Ajoutables à votre CV et LinkedIn\n• Valables à vie\n• Incluent un badge numérique\n\nAprès avoir terminé une formation, vous pouvez passer l'examen de certification. Le taux de réussite moyen est de 85%.",
                "Les certifications EzLearning sont conçues pour valider vos compétences techniques de manière concrète. Chaque certification comprend un examen théorique et un projet pratique. Une fois obtenue, votre certification est ajoutée à votre portfolio et vous recevez un badge numérique partageable."
            }
        ));

        // Packs
        responses.put("packs", new ResponsePair(
            new String[]{
                "Les packs combinent plusieurs formations à prix réduit! 💰",
                "Économisez jusqu'à 30% avec nos packs.",
                "Packs disponibles: Full Stack, Data Science, DevOps..."
            },
            new String[]{
                "Nos packs de formation:\n• Pack Full Stack: Frontend + Backend + Database\n• Pack Data Science: Python + ML + IA\n• Pack DevOps: Docker + Kubernetes + CI/CD\n• Pack Mobile: React Native + Flutter\n\nAvantages:\n• Économie de 20-30%\n• Parcours structuré\n• Certifications incluses\n• Support prioritaire",
                "Les packs de formation EzLearning sont conçus pour vous offrir un parcours d'apprentissage complet à un tarif avantageux. Chaque pack regroupe des formations complémentaires qui vous permettent de maîtriser un domaine en profondeur. Vous économisez jusqu'à 30% par rapport à l'achat séparé des formations."
            }
        ));

        // Inscription
        responses.put("inscription", new ResponsePair(
            new String[]{
                "Cliquez sur 'S'inscrire' en haut à droite! ✍️",
                "L'inscription est gratuite et rapide.",
                "Créez votre compte en 2 minutes!"
            },
            new String[]{
                "Pour vous inscrire sur EzLearning:\n1. Cliquez sur 'S'inscrire' en haut à droite\n2. Remplissez le formulaire (nom, email, mot de passe)\n3. Validez votre email\n4. Complétez votre profil\n5. Commencez à apprendre!\n\nL'inscription est 100% gratuite et vous donne accès à des cours d'introduction sans frais.",
                "L'inscription sur EzLearning est simple et gratuite. Vous créez votre compte en quelques clics, puis vous pouvez explorer notre catalogue, accéder à des cours gratuits, et vous inscrire aux formations payantes. Aucune carte bancaire n'est requise pour créer un compte."
            }
        ));

        // Support
        responses.put("support", new ResponsePair(
            new String[]{
                "Contactez-nous via la messagerie ou créez un ticket! 🆘",
                "Notre support est disponible 24/7.",
                "Besoin d'aide? On est là!"
            },
            new String[]{
                "Notre support technique:\n• Messagerie directe avec les instructeurs\n• Système de tickets pour les problèmes techniques\n• Forum communautaire\n• FAQ complète\n• Temps de réponse: < 24h\n• Support en français et anglais\n\nPour nous contacter, utilisez la section 'Messagerie' ou créez un ticket dans 'Support'.",
                "L'équipe support d'EzLearning est à votre disposition pour répondre à toutes vos questions. Que ce soit pour un problème technique, une question sur une formation, ou de l'aide pour un exercice, nous sommes là pour vous accompagner. Notre temps de réponse moyen est de moins de 24 heures."
            }
        ));

        // Prix
        responses.put("prix", new ResponsePair(
            new String[]{
                "Les prix varient de 29€ à 199€ selon les formations.",
                "Certaines formations sont gratuites! 🎁",
                "Consultez chaque formation pour voir son prix."
            },
            new String[]{
                "Nos tarifs:\n• Formations courtes: 29€ - 49€\n• Formations complètes: 79€ - 149€\n• Packs: 199€ - 399€\n• Certifications: incluses dans les formations\n\nMoyens de paiement:\n• Carte bancaire\n• PayPal\n• Virement bancaire\n• Paiement en plusieurs fois disponible\n\nCertaines formations d'introduction sont entièrement gratuites!",
                "EzLearning propose des tarifs compétitifs et transparents. Chaque formation affiche clairement son prix. Nous offrons également des réductions régulières, des codes promo, et la possibilité de payer en plusieurs fois sans frais. Les entreprises peuvent bénéficier de tarifs de groupe."
            }
        ));

        // Aide
        responses.put("aide", new ResponsePair(
            new String[]{
                "Je peux vous aider! Que voulez-vous savoir? 🤔",
                "Posez-moi vos questions sur EzLearning.",
                "Formations, certifications, packs, prix... Je suis là!"
            },
            new String[]{
                "Je peux vous renseigner sur:\n• Les formations disponibles et leur contenu\n• Les certifications et comment les obtenir\n• Les packs de formation et leurs avantages\n• Les tarifs et moyens de paiement\n• Le processus d'inscription\n• Le support technique\n• Les hackathons et événements\n• Votre portfolio et CV\n\nN'hésitez pas à me poser des questions spécifiques!",
                "En tant qu'assistant virtuel d'EzLearning, je suis programmé pour vous aider dans votre parcours d'apprentissage. Je peux répondre à vos questions sur nos services, vous guider dans le choix d'une formation, vous expliquer comment fonctionne la plateforme, et bien plus encore. Posez-moi n'importe quelle question!"
            }
        ));

        // Remerciements
        responses.put("merci", new ResponsePair(
            new String[]{
                "De rien! 😊",
                "Avec plaisir!",
                "Content de vous aider! 🎉"
            },
            new String[]{
                "De rien! N'hésitez pas si vous avez d'autres questions. Je suis là pour vous accompagner dans votre parcours d'apprentissage sur EzLearning. Bonne formation! 🚀",
                "Avec grand plaisir! C'est toujours un plaisir d'aider les apprenants d'EzLearning. Si vous avez besoin de plus d'informations ou d'aide pour démarrer, je reste à votre disposition. Bon apprentissage!"
            }
        ));

        // Hackathons
        responses.put("hackathon", new ResponsePair(
            new String[]{
                "Participez à nos hackathons pour pratiquer! 🏆",
                "Hackathons réguliers avec prix à gagner.",
                "Mettez vos compétences en pratique!"
            },
            new String[]{
                "Nos hackathons:\n• Événements mensuels\n• Thèmes variés (web, mobile, IA...)\n• Travail en équipe\n• Prix et récompenses\n• Networking avec des professionnels\n• Projets ajoutés à votre portfolio\n\nC'est l'occasion parfaite de pratiquer, apprendre et se faire remarquer par des recruteurs!",
                "Les hackathons EzLearning sont des événements de programmation intensive où vous travaillez en équipe sur un projet concret. C'est une excellente opportunité de mettre en pratique vos compétences, de collaborer avec d'autres développeurs, et de créer des projets impressionnants pour votre portfolio. Les meilleurs projets remportent des prix!"
            }
        ));

        // Par défaut
        responses.put("default", new ResponsePair(
            new String[]{
                "Je n'ai pas bien compris. Reformulez? 🤔",
                "Pouvez-vous préciser votre question?",
                "Essayez: formations, certifications, packs, prix..."
            },
            new String[]{
                "Je ne suis pas sûr de comprendre votre question. Voici ce que je peux vous expliquer:\n• Les formations et leur contenu\n• Les certifications\n• Les packs de formation\n• Les tarifs\n• L'inscription\n• Le support\n\nPouvez-vous reformuler votre question en utilisant ces mots-clés?",
                "Désolé, je n'ai pas bien compris votre demande. Je suis spécialisé dans les questions concernant EzLearning: nos formations, certifications, packs, tarifs, inscription et support. Pourriez-vous reformuler votre question de manière plus spécifique? Par exemple: 'Quelles formations proposez-vous?' ou 'Comment m'inscrire?'"
            }
        ));
    }

    public ChatResponse processMessage(String userMessage) {
        String responseMessage;
        String intent = "ai";
        
        // Essayer d'abord avec Gemini AI
        if (geminiService.isConfigured()) {
            log.info("Using Gemini AI for response");
            responseMessage = geminiService.generateResponse(userMessage);
            
            // Si Gemini échoue, utiliser le fallback
            if (responseMessage == null || responseMessage.isEmpty()) {
                log.warn("Gemini failed, using fallback");
                intent = detectIntent(userMessage.toLowerCase());
                boolean needsDetails = needsDetailedResponse(userMessage.toLowerCase());
                responseMessage = getResponse(intent, needsDetails);
            }
        } else {
            // Utiliser le système de réponses prédéfinies
            log.info("Gemini not configured, using predefined responses");
            intent = detectIntent(userMessage.toLowerCase());
            boolean needsDetails = needsDetailedResponse(userMessage.toLowerCase());
            responseMessage = getResponse(intent, needsDetails);
        }

        return ChatResponse.builder()
                .message(responseMessage)
                .timestamp(LocalDateTime.now().format(formatter))
                .intent(intent)
                .build();
    }

    private boolean needsDetailedResponse(String message) {
        // Détecte si l'utilisateur demande des détails
        return message.matches(".*(détail|expliqu|comment|pourquoi|plus d'info|en savoir plus|décri|liste|tout|complet).*");
    }

    private String detectIntent(String message) {
        // EzLearning général
        if (message.matches(".*(c'est quoi|qu'est-ce|ezlearning|ez learning|plateforme|site).*")) {
            return "ezlearning";
        }

        // Salutations
        if (message.matches(".*(bonjour|salut|hello|hi|hey|bonsoir|coucou).*")) {
            return "greeting";
        }

        // Formations
        if (message.matches(".*(formation|cours|apprendre|étudier|module|leçon|enseign|program).*")) {
            return "formations";
        }

        // Certifications
        if (message.matches(".*(certification|certifié|diplôme|examen|test|valider|compétence).*")) {
            return "certifications";
        }

        // Packs
        if (message.matches(".*(pack|bundle|offre|promotion|économ|réduction).*")) {
            return "packs";
        }

        // Inscription
        if (message.matches(".*(inscri|compte|créer|rejoindre|s'inscrire|enregistr).*")) {
            return "inscription";
        }

        // Support
        if (message.matches(".*(aide|support|problème|question|contact|ticket|besoin).*")) {
            return "support";
        }

        // Prix
        if (message.matches(".*(prix|tarif|coût|combien|payer|gratuit|cher).*")) {
            return "prix";
        }

        // Hackathons
        if (message.matches(".*(hackathon|compétition|concours|événement|challenge).*")) {
            return "hackathon";
        }

        // Aide
        if (message.matches(".*(aider|comment|quoi|que faire|peux-tu).*")) {
            return "aide";
        }

        // Remerciements
        if (message.matches(".*(merci|thanks|thank you|remercie|cool|super|génial).*")) {
            return "merci";
        }

        return "default";
    }

    private String getResponse(String intent, boolean detailed) {
        ResponsePair pair = responses.getOrDefault(intent, responses.get("default"));
        String[] responsesArray = detailed ? pair.detailedResponses : pair.shortResponses;
        return responsesArray[random.nextInt(responsesArray.length)];
    }
}
