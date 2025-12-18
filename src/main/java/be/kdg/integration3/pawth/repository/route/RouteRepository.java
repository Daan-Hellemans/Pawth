package be.kdg.integration3.pawth.repository.route;

import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RouteRepository extends JpaRepository<WalkedRoute, Integer> {
    List<WalkedRoute> findByUserIdOrderByStartedAtDesc(Integer userId);

    @Modifying
    @Query("UPDATE WalkedRoute wr SET wr.note = :note WHERE wr.id = :id")
    void updateNoteById(@Param("id") Long id, @Param("note") String note);

    WalkedRoute findById(@Param("id") Long id);
}
