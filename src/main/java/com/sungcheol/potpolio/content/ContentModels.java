package com.sungcheol.potpolio.content;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public final class ContentModels {
    private ContentModels() {}
    public record Link(@NotBlank @Size(max=80) String label, @NotBlank @Size(max=2000) String url) {}
    public record PostInput(
        @NotBlank @Pattern(regexp="about|awards|activities|leadership|projects|etc|contact|video|photos") String section,
        @NotBlank @Size(max=180) String title,
        @NotNull @Size(max=220) String subtitle,
        @NotNull @Size(max=600) String summary,
        @NotBlank @Size(max=50000) String body,
        @NotNull @Size(max=80) String period,
        @NotNull LocalDate sortDate,
        boolean inProgress,
        @NotNull @Size(max=10) List<@Valid Link> links,
        @NotNull @Size(max=20) List<@NotNull UUID> imageIds,
        @PositiveOrZero long version
    ) {}
    public record Media(UUID id, String url, String name, String contentType, long size, long usageCount) {}
    public record Post(UUID id, String section, String title, String subtitle, String summary, String body,
                       String period, LocalDate sortDate, boolean inProgress, List<Link> links,
                       List<Media> images, long version, Instant createdAt, Instant updatedAt) {}
}
