package com.bank.bms.service;

import com.bank.bms.entity.ActivityLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ActivityLogService {
    void log(String username, String action, String details);
    Page<ActivityLog> findAll(Pageable pageable);
}
