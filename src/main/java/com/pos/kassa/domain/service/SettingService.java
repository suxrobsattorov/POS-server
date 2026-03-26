package com.pos.kassa.domain.service;

import com.pos.kassa.domain.entity.Setting;
import com.pos.kassa.domain.repository.SettingRepository;
import com.pos.kassa.exception.ResourceNotFoundException;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SettingService {

    private final SettingRepository repository;

    @Transactional(readOnly = true)
    public Map<String, String> getAllAsMap() {
        return repository.findAll().stream()
                .collect(Collectors.toMap(Setting::getKey, s -> s.getValue() != null ? s.getValue() : ""));
    }

    @Transactional(readOnly = true)
    public String getValue(String key) {
        return repository.findByKey(key)
                .map(Setting::getValue)
                .orElseThrow(() -> new ResourceNotFoundException("Setting topilmadi: " + key));
    }

    @Transactional(readOnly = true)
    public String getValueOrDefault(String key, String defaultValue) {
        return repository.findByKey(key)
                .map(Setting::getValue)
                .orElse(defaultValue);
    }

    @Transactional
    public void updateBulk(Map<String, String> settings) {
        settings.forEach((key, value) -> {
            Setting setting = repository.findByKey(key)
                    .orElse(Setting.builder().key(key).build());
            setting.setValue(value);
            repository.save(setting);
        });
    }

    @Transactional
    public void update(String key, String value) {
        Setting setting = repository.findByKey(key)
                .orElse(Setting.builder().key(key).build());
        setting.setValue(value);
        repository.save(setting);
    }
}
