package tn.esprit.portfolio.core.dto;

import jakarta.validation.constraints.NotNull;

public class FeatureUpdateDto {

    @NotNull(message = "Featured status is mandatory")
    private Boolean featured;

    public Boolean getFeatured() { return featured; }
    public void setFeatured(Boolean featured) { this.featured = featured; }
}
