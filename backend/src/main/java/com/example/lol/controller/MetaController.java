package com.example.lol.controller;

import com.example.lol.dto.meta.DictionaryItem;
import com.example.lol.dto.meta.ForceResponse;
import com.example.lol.service.MetaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/meta")
public class MetaController {

    private final MetaService metaService;

    public MetaController(MetaService metaService) {
        this.metaService = metaService;
    }

    @GetMapping("/forces")
    public List<ForceResponse> forces() {
        return metaService.forces();
    }

    @GetMapping("/roles")
    public List<DictionaryItem> roles() {
        return metaService.roles();
    }

    @GetMapping("/lanes")
    public List<DictionaryItem> lanes() {
        return metaService.lanes();
    }
}
