package be.kdg.integration3.pawth.repository.subscriptions;

import be.kdg.integration3.pawth.domain.order.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
}
