package com.example.lol.dto.champion;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ChampionRequest(
        @Size(max = 50, message = "图片标识最多 50 个字符") String cid,
        @NotBlank(message = "英雄名称不能为空") @Size(max = 50, message = "英雄名称最多 50 个字符") String name,
        @Size(max = 80, message = "英雄称号最多 80 个字符") String title,
        @NotNull(message = "请选择所属地区") Long forceId,
        @NotNull(message = "请选择英雄定位") Long roleId,
        @NotNull(message = "请选择推荐分路") Long laneId,
        @NotNull(message = "请填写操作难度") @Min(value = 1, message = "难度不能小于 1") @Max(value = 10, message = "难度不能大于 10") Integer difficulty,
        @Size(max = 1000, message = "英雄简介最多 1000 个字符") String description,
        List<@Valid SpellInput> spells
) {
}
