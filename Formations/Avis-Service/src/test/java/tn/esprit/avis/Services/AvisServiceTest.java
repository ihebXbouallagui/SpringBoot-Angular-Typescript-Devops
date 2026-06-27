package tn.esprit.avis.Services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import tn.esprit.avis.Entities.Avis;
import tn.esprit.avis.Repositories.AvisRepository;
import tn.esprit.avis.Repositories.EnrollmentRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AvisServiceTest {

    @Mock
    private AvisRepository repository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private AvisService avisService;

    private Avis avis;

    @BeforeEach
    void setUp() {
        avis = Avis.builder()
                .id(1L)
                .formationId(100L)
                .studentEmail("john@esprit.tn")
                .studentName("John Doe")
                .rating(5)
                .comment("Excellent course!")
                .likes(0)
                .dislikes(0)
                .build();
    }

    @Test
    void create_ShouldSetDefaultValuesAndSave() {
        Avis newAvis = new Avis();
        newAvis.setRating(4);
        newAvis.setStudentEmail("john@esprit.tn");
        newAvis.setFormationId(100L);

        when(enrollmentRepository.existsByEmailAndFormationIdAndStatus(
                "john@esprit.tn", 100L, "COMPLETED")).thenReturn(true);
        when(repository.save(any(Avis.class))).thenReturn(avis);

        Avis saved = avisService.create(newAvis);

        assertThat(saved).isNotNull();
        verify(repository, times(1)).save(newAvis);
        assertThat(newAvis.getLikes()).isEqualTo(0);
        assertThat(newAvis.getDislikes()).isEqualTo(0);
    }

    @Test
    void filterProfanity_ShouldReplaceBadWords() {
        String input = "This course is stupid and the instructor is bad.";
        String expected = "This course is ***** and the instructor is bad.";
        
        String result = avisService.filterProfanity(input);
        
        assertThat(result).isEqualTo(expected);
    }

    @Test
    void create_ShouldTriggerAutoReplyForExcellentRating() {
        Avis newAvis = new Avis();
        newAvis.setRating(5);
        newAvis.setStudentEmail("john@esprit.tn");
        newAvis.setFormationId(100L);

        when(enrollmentRepository.existsByEmailAndFormationIdAndStatus(any(), any(), any())).thenReturn(true);
        when(repository.save(any(Avis.class))).thenAnswer(i -> i.getArguments()[0]);

        Avis result = avisService.create(newAvis);

        assertThat(result.getReponse()).contains("Merci pour votre retour positif");
    }

    @Test
    void create_ShouldTriggerAutoReplyForBadRating() {
        Avis newAvis = new Avis();
        newAvis.setRating(1);
        newAvis.setStudentEmail("john@esprit.tn");
        newAvis.setFormationId(100L);

        when(enrollmentRepository.existsByEmailAndFormationIdAndStatus(any(), any(), any())).thenReturn(true);
        when(repository.save(any(Avis.class))).thenAnswer(i -> i.getArguments()[0]);

        Avis result = avisService.create(newAvis);

        assertThat(result.getReponse()).contains("Nous sommes désolés");
    }

    @Test
    void getByFormation_ShouldSetTopReviewerBadgeIfLikesGE5() {
        Avis popularAvis = Avis.builder().likes(8).studentName("Expert").studentEmail("ex@ex.com").build();
        Avis normalAvis = Avis.builder().likes(2).studentName("Newbie").studentEmail("new@ex.com").build();
        
        when(repository.findByFormationIdOrderByCreatedAtDesc(100L))
                .thenReturn(Arrays.asList(popularAvis, normalAvis));

        List<Avis> result = avisService.getByFormation(100L);

        assertThat(result.get(0).getHasTopReviewerBadge()).isTrue();
        assertThat(result.get(1).getHasTopReviewerBadge()).isFalse();
    }

    @Test
    void getByFormation_ShouldReturnList() {
        when(repository.findByFormationIdOrderByCreatedAtDesc(100L))
                .thenReturn(Arrays.asList(avis));

        List<Avis> result = avisService.getByFormation(100L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStudentName()).isEqualTo("John Doe");
    }

    @Test
    void getAverageRating_ShouldCalculateCorrectly() {
        Avis avis2 = Avis.builder().rating(3).build();
        when(repository.findByFormationIdOrderByCreatedAtDesc(100L))
                .thenReturn(Arrays.asList(avis, avis2));

        Double avg = avisService.getAverageRating(100L);

        assertThat(avg).isEqualTo(4.0); // (5+3)/2
    }

    @Test
    void getRatingDistribution_ShouldReturnMap() {
        when(repository.findByFormationIdOrderByCreatedAtDesc(100L))
                .thenReturn(Arrays.asList(avis));

        Map<Integer, Long> distribution = avisService.getRatingDistribution(100L);

        assertThat(distribution.get(5)).isEqualTo(1L);
        assertThat(distribution.get(1)).isEqualTo(0L);
    }

    @Test
    void likeAvis_ShouldIncrementLikes() {
        when(repository.findById(1L)).thenReturn(Optional.of(avis));
        when(repository.save(any(Avis.class))).thenReturn(avis);

        Avis updated = avisService.likeAvis(1L);

        assertThat(updated.getLikes()).isEqualTo(1);
        verify(repository).save(avis);
    }

    @Test
    void reply_ShouldUpdateResponse() {
        when(repository.findById(1L)).thenReturn(Optional.of(avis));
        when(repository.save(any(Avis.class))).thenReturn(avis);

        Avis updated = avisService.reply(1L, "Thank you!");

        assertThat(updated.getReponse()).isEqualTo("Thank you!");
        verify(repository).save(avis);
    }

    @Test
    void reply_WhenIdDoesNotExist_ShouldThrowException() {
        when(repository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> avisService.reply(2L, "Nope"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Avis not found");
    }
}
