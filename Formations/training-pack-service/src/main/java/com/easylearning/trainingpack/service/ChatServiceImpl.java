package com.easylearning.trainingpack.service;

import com.easylearning.trainingpack.dto.ChatContentRequest;
import com.easylearning.trainingpack.dto.ChatContentResponse;
import com.easylearning.trainingpack.dto.ChatConversationResponse;
import com.easylearning.trainingpack.entity.ChatContent;
import com.easylearning.trainingpack.entity.ChatConversation;
import com.easylearning.trainingpack.entity.Sender;
import com.easylearning.trainingpack.repository.ChatContentRepository;
import com.easylearning.trainingpack.repository.ChatConversationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatConversationRepository chatConversationRepository;
    private final ChatContentRepository chatContentRepository;

    @Override
    @Transactional
    public ChatConversationResponse startConversation(Long idUser) {
        ChatConversation conversation = ChatConversation.builder()
                .idUser(idUser)
                .build();
        conversation = chatConversationRepository.save(conversation);
        return toConversationResponse(conversation, false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatConversationResponse> getConversationsByUser(Long idUser) {
        return chatConversationRepository.findByIdUserOrderByStartedAtDesc(idUser).stream()
                .map(c -> toConversationResponse(c, false))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatContentResponse> getMessagesByConversation(Long idConversation) {
        return chatContentRepository.findByChatConversation_IdConversationOrderByTimestampAsc(idConversation).stream()
                .map(this::toContentResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ChatContentResponse addMessage(Long idConversation, ChatContentRequest request) {
        ChatConversation conversation = chatConversationRepository.findById(idConversation)
                .orElseThrow(() -> new RuntimeException("Conversation introuvable"));

        // Sauvegarder le message de l'utilisateur
        ChatContent userMessage = ChatContent.builder()
                .chatConversation(conversation)
                .senderMessage(request.getSenderMessage())
                .messageText(request.getMessageText())
                .build();
        
        userMessage = chatContentRepository.save(userMessage);

        // Si l'utilisateur a envoyé un message, on simule une réponse du BOT automatiquement
        if (request.getSenderMessage() == Sender.USER) {
            String autoResponse = generateBotResponse(request.getMessageText());
            
            ChatContent botMessage = ChatContent.builder()
                    .chatConversation(conversation)
                    .senderMessage(Sender.BOT)
                    .messageText(autoResponse)
                    .build();
            chatContentRepository.save(botMessage);
        }

        return toContentResponse(userMessage);
    }

    @Override
    @Transactional
    public void deleteConversation(Long idConversation) {
        if (!chatConversationRepository.existsById(idConversation)) {
            throw new RuntimeException("Conversation introuvable");
        }
        chatConversationRepository.deleteById(idConversation);
    }

    private String generateBotResponse(String userMessage) {
        String msg = userMessage.toLowerCase().trim();
        
        // Greeting responses
        if (msg.contains("bonjour") || msg.contains("salut") || msg.contains("hello") || msg.contains("hi")) {
            return "Bonjour! 👋 Bienvenue sur EZ-Learning. Je suis votre assistant personnel. Comment puis-je vous aider aujourd'hui? Vous cherchez des formations, des certifications ou des conseils de carrière?";
        }
        
        // Courses/Training questions
        if (msg.contains("cours") || msg.contains("formation") || msg.contains("offrez") || msg.contains("offreurs")) {
            return "📚 Nous proposons des formations certifiantes dans plusieurs domaines:\n\n✅ Développement (Angular, Spring Boot, React, Node.js)\n✅ DevOps & Cloud (Docker, Kubernetes, AWS)\n✅ Business (Gestion de projet, Agile)\n✅ Marketing Digital\n✅ Data Science & IA\n\nQuel domaine vous intéresse?";
        }
        
        // Certification questions
        if (msg.contains("certificat") || msg.contains("diplôme") || msg.contains("certification")) {
            return "🎓 Excellente question! Avec EZ-Learning, vous obtenez:\n\n• Certificats reconnus par l'industrie\n• Validations de compétences pratiques\n• Projets réels en portfolio\n• Support d'un mentor\n\nQuel type de certification vous intéresse?";
        }
        
        // Pricing questions
        if (msg.contains("prix") || msg.contains("combien") || msg.contains("tarif") || msg.contains("coût") || msg.contains("cost")) {
            return "💰 Les tarifs dépendent du pack choisi:\n\n• Pack Starter: Accès à 5 formations - À partir de 99€\n• Pack Pro: Accès illimité + Mentor - À partir de 299€/mois\n• Pack Entreprise: Solutions personnalisées\n\nQuel pack correspond à vos besoins?";
        }
        
        // How it works
        if (msg.contains("comment") || msg.contains("fonctionne") || msg.contains("marche") || msg.contains("process")) {
            return "🚀 Voici comment ça marche:\n\n1️⃣ S'inscrire et choisir votre parcours\n2️⃣ Suivre les modules interactifs\n3️⃣ Réaliser des projets pratiques\n4️⃣ Passer les évaluations\n5️⃣ Recevoir votre certificat\n\nVoulez-vous commencer maintenant?";
        }
        
        // Recommended paths
        if (msg.contains("recommand") || msg.contains("parcours") || msg.contains("path") || msg.contains("suggér")) {
            return "🏆 Voici nos parcours les plus populaires:\n\n🥇 Développeur Full Stack (8 semaines)\n🥈 Cloud & DevOps Specialist (6 semaines)\n🥉 Data Scientist Pro (10 semaines)\n⭐ Agile Project Manager (4 semaines)\n\nLequel vous intéresse?";
        }
        
        // Contact/Support
        if (msg.contains("contact") || msg.contains("support") || msg.contains("aide") || msg.contains("problem")) {
            return "📞 Vous avez besoin d'aide?\n\n✉️ Contactez notre équipe support - Nous répondons en moins de 24h\n💬 Chat en direct - Disponible du lun-ven 9h-18h\n📧 Email: support@ez-learning.com\n\nComment puisse-je vous aider davantage?";
        }
        
        // General questions about success
        if (msg.contains("succès") || msg.contains("success") || msg.contains("réussi") || msg.contains("emploi") || msg.contains("job")) {
            return "✨ Nos apprenants réussissent!\n\n📊 Rate de placement: 92%\n⏱️ Temps moyen: 3 mois après certification\n💼 Salaire moyen: +40% après certification\n🌍 15,000+ apprenants satisfaits\n\nPrêt à rejoindre notre communauté?";
        }
        
        // Duration/timeline questions
        if (msg.contains("durée") || msg.contains("combien de temps") || msg.contains("combien temps") || msg.contains("semaine") || msg.contains("mois")) {
            return "⏱️ La durée dépend de votre formation:\n\n🟢 Formations courtes: 4-6 semaines\n🔵 Formations intermédiaires: 8-10 semaines  \n🔴 Formations intensives: 12-16 semaines\n\nVous pouvez étudier à votre rythme. Quel domaine?";
        }
        
        // Prerequisites
        if (msg.contains("prérequis") || msg.contains("prerequisite") || msg.contains("besoin") || msg.contains("requirement")) {
            return "📋 Les prérequis dépendent de la formation:\n\n✅ Aucun prérequis pour les niveaux débutants\n⭐ Expérience basique requise pour niveau intermédiaire\n🚀 2+ ans d'expérience pour niveau avancé\n\nQuel est votre niveau?";
        }
        
        // Thank you / positive feedback
        if (msg.contains("merci") || msg.contains("merci") || msg.contains("thank") || msg.contains("super") || msg.contains("excellent") || msg.contains("great")) {
            return "🎉 Merci! C'est super! N'hésitez pas si vous avez d'autres questions. Je suis là pour vous aider!\n\nY a-t-il autre chose que vous aimeriez savoir?";
        }
        
        // Default response - asking for clarification
        return "👍 Merci pour votre question! Pour mieux vous aider, pouvez-vous préciser?\n\n💡 Vous cherchez information sur:\n• Les formations disponibles?\n• Les tarifs et packs?\n• Comment commencer?\n• Les certifications?\n\nDites-moi et je vous aide! 😊";
    }

    private ChatConversationResponse toConversationResponse(ChatConversation entity, boolean includeMessages) {
        List<ChatContentResponse> messages = null;
        String title = "Conversation #" + entity.getIdConversation();
        
        if (includeMessages) {
            messages = entity.getMessages().stream()
                    .map(this::toContentResponse)
                    .collect(Collectors.toList());
        } else if (entity.getMessages() != null && !entity.getMessages().isEmpty()) {
            title = entity.getMessages().get(0).getMessageText();
            if (title.length() > 25) {
                title = title.substring(0, 25) + "...";
            }
        }

        return ChatConversationResponse.builder()
                .idConversation(entity.getIdConversation())
                .idUser(entity.getIdUser())
                .title(title)
                .startedAt(entity.getStartedAt())
                .endedAt(entity.getEndedAt())
                .messages(messages)
                .build();
    }

    private ChatContentResponse toContentResponse(ChatContent entity) {
        return ChatContentResponse.builder()
                .idMessage(entity.getIdMessage())
                .idConversation(entity.getChatConversation().getIdConversation())
                .senderMessage(entity.getSenderMessage())
                .messageText(entity.getMessageText())
                .timestamp(entity.getTimestamp())
                .build();
    }
}
