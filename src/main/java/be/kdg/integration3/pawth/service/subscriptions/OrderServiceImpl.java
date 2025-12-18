package be.kdg.integration3.pawth.service.subscriptions;

import be.kdg.integration3.pawth.domain.order.Order;
import be.kdg.integration3.pawth.repository.subscriptions.OrderRepository;
import org.springframework.stereotype.Service;

@Service
public class OrderServiceImpl implements OrderService {
    private OrderRepository orderRepository;

    public OrderServiceImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public void saveOrder(Order order) {
        orderRepository.save(order);
    }
}
