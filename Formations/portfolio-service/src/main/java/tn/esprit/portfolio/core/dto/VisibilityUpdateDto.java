package tn.esprit.portfolio.core.dto;

import jakarta.validation.constraints.NotNull;
import tn.esprit.portfolio.core.entity.Visibility;

public class VisibilityUpdateDto {

    @NotNull(message = "Visibility is mandatory")
    private Visibility visibility;

    public Visibility getVisibility() { return visibility; }
    public void setVisibility(Visibility visibility) { this.visibility = visibility; }
}
