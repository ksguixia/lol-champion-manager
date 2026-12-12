package com.example.lol.dto.guide;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record GuideRequest(
        @NotNull(message = "请选择关联英雄") Long championId,
        @NotBlank(message = "攻略标题不能为空") @Size(max = 100, message = "标题最多 100 个字符") String title,
        @NotBlank(message = "攻略正文不能为空") @Size(max = 5000, message = "正文最多 5000 个字符") String content
) {
}
