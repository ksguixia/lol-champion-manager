package com.example.lol.dto.guide;

import com.example.lol.entity.Guide;

import java.time.LocalDateTime;

public record GuideResponse(
        Long id,
        String title,
        String content,
        Long championId,
        String championName,
        String championCid,
        Long authorId,
        String authorName,
        String status,
        String rejectReason,
        String reviewerName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime submittedAt,
        LocalDateTime reviewedAt
) {
    public static GuideResponse from(Guide guide) {
        return new GuideResponse(
                guide.getId(),
                guide.getTitle(),
                guide.getContent(),
                guide.getChampion().getId(),
                guide.getChampion().getName(),
                guide.getChampion().getCid(),
                guide.getAuthor().getId(),
                guide.getAuthor().getDisplayName(),
                guide.getStatus().name(),
                guide.getRejectReason(),
                guide.getReviewer() == null ? null : guide.getReviewer().getDisplayName(),
                guide.getCreatedAt(),
                guide.getUpdatedAt(),
                guide.getSubmittedAt(),
                guide.getReviewedAt()
        );
    }
}
