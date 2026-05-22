package com.example.proxnet.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.proxnet.domain.log.ProximityLogSQL;

@Repository
public interface ProximityLogSQLRepository extends JpaRepository<ProximityLogSQL, Long> {
}
