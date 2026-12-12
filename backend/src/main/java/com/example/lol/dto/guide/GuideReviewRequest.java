package com.example.lol.dto.guide;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record GuideReviewRequest(
        @NotNull(message = "请选择审核结果") Boolean approved,
        @Size(max = 500, message = "驳回原因最多 500 个字符") String reason
) {
}
