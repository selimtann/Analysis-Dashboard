package com.sistek.sos.analysis_dashboard.repositories;

import com.sistek.sos.analysis_dashboard.entities.SecurityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// security_log tablosu icin standart Spring Data CRUD ve sayfalama islemlerini saglar.
@Repository
public interface SecurityLogRepository
        extends JpaRepository<SecurityLog, Long> {
}
