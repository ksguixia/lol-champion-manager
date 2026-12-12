package com.example.lol.dto.champion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SpellInput(
        @NotBlank(message = "技能按键不能为空") @Size(max = 30) String key,
        @NotBlank(message = "技能名称不能为空") @Size(max = 80) String name,
        @Size(max = 100) String file,
        @Size(max = 500) String tip
) {
}
