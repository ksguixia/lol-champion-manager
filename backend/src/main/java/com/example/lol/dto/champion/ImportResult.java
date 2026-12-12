package com.example.lol.dto.champion;

import java.util.List;

public record ImportResult(int imported, int updated, List<String> errors) {
}
