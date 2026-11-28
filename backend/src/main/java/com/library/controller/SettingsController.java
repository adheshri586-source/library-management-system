package com.library.controller;

import com.library.dto.SettingsDtos.LibrarySettingsDto;
import com.library.service.SettingsService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    private final SettingsService settingsService;

    public SettingsController(SettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @GetMapping
    public ResponseEntity<LibrarySettingsDto> get() {
        return ResponseEntity.ok(settingsService.getSettingsDto());
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LibrarySettingsDto> update(@Valid @RequestBody LibrarySettingsDto dto) {
        return ResponseEntity.ok(settingsService.updateSettings(dto));
    }
}
