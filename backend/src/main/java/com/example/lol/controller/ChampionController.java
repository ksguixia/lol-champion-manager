package com.example.lol.controller;

import com.example.lol.dto.PageResponse;
import com.example.lol.dto.champion.ChampionDetail;
import com.example.lol.dto.champion.ChampionRequest;
import com.example.lol.dto.champion.ChampionSummary;
import com.example.lol.dto.champion.ImportResult;
import com.example.lol.service.ChampionService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/heroes")
public class ChampionController {

    private final ChampionService championService;

    public ChampionController(ChampionService championService) {
        this.championService = championService;
    }

    @GetMapping
    public PageResponse<ChampionSummary> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long forceId,
            @RequestParam(required = false) Long roleId,
            @RequestParam(required = false) Long laneId,
            @RequestParam(required = false) Integer minDifficulty,
            @RequestParam(required = false) Integer maxDifficulty,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "12") Integer size) {
        return championService.list(
                keyword, forceId, roleId, laneId, minDifficulty, maxDifficulty, page, size);
    }

    @GetMapping("/featured")
    public List<ChampionSummary> featured(@RequestParam(defaultValue = "4") Integer limit) {
        return championService.featured(limit);
    }

    @GetMapping("/export.csv")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> exportCsv(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long forceId,
            @RequestParam(required = false) Long roleId,
            @RequestParam(required = false) Long laneId,
            @RequestParam(required = false) Integer minDifficulty,
            @RequestParam(required = false) Integer maxDifficulty) {
        byte[] content = championService.exportCsv(
                keyword, forceId, roleId, laneId, minDifficulty, maxDifficulty);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("champions.csv", StandardCharsets.UTF_8)
                .build());
        return ResponseEntity.ok().headers(headers).body(content);
    }

    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN')")
    public ImportResult importCsv(@RequestPart("file") MultipartFile file) {
        return championService.importCsv(file);
    }

    @GetMapping("/{id}")
    public ChampionDetail detail(@PathVariable Long id) {
        return championService.detail(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ChampionDetail> create(@Valid @RequestBody ChampionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(championService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ChampionDetail update(@PathVariable Long id, @Valid @RequestBody ChampionRequest request) {
        return championService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        championService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
