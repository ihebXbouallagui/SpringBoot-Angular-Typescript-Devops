package tn.esprit.portfolio.core.dto;

import jakarta.validation.constraints.NotNull;
import tn.esprit.portfolio.core.entity.Visibility;

public class AdminPortfolioUpdateDto {

    @NotNull(message = "Visibility is required")
    private Visibility visibility;

    @NotNull(message = "Featured flag is required")
    private Boolean featured;

    @NotNull(message = "Archived flag is required")
    private Boolean archived;

    private String skills;

    public Visibility getVisibility() {
        return visibility;
    }

    public void setVisibility(Visibility visibility) {
        this.visibility = visibility;
    }

    public Boolean getFeatured() {
        return featured;
    }

    public void setFeatured(Boolean featured) {
        this.featured = featured;
    }

    public Boolean getArchived() {
        return archived;
    }

    public void setArchived(Boolean archived) {
        this.archived = archived;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills != null ? skills.trim() : null;
    }
}
