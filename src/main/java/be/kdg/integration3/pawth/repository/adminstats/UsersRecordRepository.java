package be.kdg.integration3.pawth.repository.adminstats;

import be.kdg.integration3.pawth.domain.record.UsersRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UsersRecordRepository extends JpaRepository<UsersRecord, Long> {
    List<UsersRecord> findTop18ByOrderByCapturedOnDesc();
}