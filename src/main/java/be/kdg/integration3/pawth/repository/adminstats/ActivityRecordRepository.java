package be.kdg.integration3.pawth.repository.adminstats;

import be.kdg.integration3.pawth.domain.record.ActivityRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ActivityRecordRepository extends JpaRepository<ActivityRecord, Long> {
    List<ActivityRecord> findTop18ByOrderByCapturedOnDesc();
}