package com.example.proxnet.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.proxnet.domain.rtc.RtcLog;

@Repository
public interface RtcLogRepository extends JpaRepository<RtcLog, Long> {
}
