package com.bank.bms.service.impl;

import com.bank.bms.entity.ActivityLog;
import com.bank.bms.repository.ActivityLogRepository;
import com.bank.bms.service.ActivityLogService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ActivityLogServiceImpl implements ActivityLogService {

    private final ActivityLogRepository repository;

    public ActivityLogServiceImpl(ActivityLogRepository repository) {
        this.repository = repository;
    }

    @Override
    public void log(String username, String action, String details) {
        repository.save(ActivityLog.builder()
                .username(username)
                .action(action)
                .details(details)
                .build());
    }

    @Override
    public Page<ActivityLog> findAll(Pageable pageable) {
        return repository.findAllByOrderByCreatedAtDesc(pageable);
    }
}
