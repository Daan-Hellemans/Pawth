package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.DailyDistanceDto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
/*
@Repository
public class WalkStatisticsRepositoryImpl implements WalkStatisticsRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<DailyDistanceDto> findDailyDistances(Long userId, LocalDate startDate, LocalDate endDate) {
        String sql = """
            SELECT
                wr.user_id AS user_id,
                DATE(wr.started_at) AS walk_date,
                SUM(s.distance) AS total_distance_m
            FROM walked_route wr
            JOIN leg l   ON l.route_id = wr.id
            JOIN step s  ON s.leg_id   = l.id
            WHERE wr.user_id = :userId
              AND wr.started_at >= :startDate
              AND wr.started_at < :endDatePlusOne
            GROUP BY wr.user_id, DATE(wr.started_at)
            ORDER BY walk_date
            """;

        @SuppressWarnings("unchecked")
        List<Object[]> rows = em.createNativeQuery(sql)
                .setParameter("userId", userId)
                .setParameter("startDate", startDate.atStartOfDay())
                .setParameter("endDatePlusOne", endDate.plusDays(1).atStartOfDay())
                .getResultList();

        List<DailyDistanceDto> result = new ArrayList<>();
        for (Object[] r : rows) {
            Long uid = ((Number) r[0]).longValue();
            LocalDate date = ((java.sql.Date) r[1]).toLocalDate();
            double dist = ((Number) r[2]).doubleValue();
            result.add(new DailyDistanceDto(uid, date, dist));
        }
        return result;
    }
}
*/