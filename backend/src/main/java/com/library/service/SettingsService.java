package com.library.service;

import com.library.dto.SettingsDtos.LibrarySettingsDto;
import com.library.entity.LibrarySettings;
import com.library.repository.LibrarySettingsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class SettingsService {

    private final LibrarySettingsRepository settingsRepository;

    public SettingsService(LibrarySettingsRepository settingsRepository) {
        this.settingsRepository = settingsRepository;
    }

    @Transactional
    public LibrarySettings getOrCreateSettings() {
        return settingsRepository.findById(1L).orElseGet(() -> {
            LibrarySettings defaults = new LibrarySettings();
            defaults.setId(1L);
            defaults.setLoanDurationDays(14);
            defaults.setMaxLoansPerMember(5);
            defaults.setMaxRenewals(2);
            defaults.setDailyFineRate(new BigDecimal("1.50"));
            defaults.setReservationHoldDays(3);
            return settingsRepository.save(defaults);
        });
    }

    public LibrarySettingsDto getSettingsDto() {
        LibrarySettings s = getOrCreateSettings();
        return new LibrarySettingsDto(
                s.getLoanDurationDays(),
                s.getMaxLoansPerMember(),
                s.getMaxRenewals(),
                s.getDailyFineRate(),
                s.getReservationHoldDays()
        );
    }

    @Transactional
    public LibrarySettingsDto updateSettings(LibrarySettingsDto dto) {
        LibrarySettings s = getOrCreateSettings();
        s.setLoanDurationDays(dto.loanDurationDays());
        s.setMaxLoansPerMember(dto.maxLoansPerMember());
        s.setMaxRenewals(dto.maxRenewals());
        s.setDailyFineRate(dto.dailyFineRate());
        s.setReservationHoldDays(dto.reservationHoldDays());
        LibrarySettings saved = settingsRepository.save(s);
        return new LibrarySettingsDto(
                saved.getLoanDurationDays(),
                saved.getMaxLoansPerMember(),
                saved.getMaxRenewals(),
                saved.getDailyFineRate(),
                saved.getReservationHoldDays()
        );
    }
}
