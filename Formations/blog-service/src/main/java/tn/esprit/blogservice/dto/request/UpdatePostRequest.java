package tn.esprit.blogservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdatePostRequest {

    @NotBlank(message = "Le contenu du post ne peut pas être vide")
    @Size(min = 3, max = 5000, message = "Le contenu doit contenir entre 3 et 5000 caractères")
    private String content;

    @Size(max = 255, message = "Le titre ne peut pas dépasser 255 caractères")
    private String title;
    @Size(max = 10000000, message = "Image payload is too large")
    private String imageUrl;
    private Boolean removeImage;
}
