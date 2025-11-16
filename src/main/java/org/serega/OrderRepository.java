package org.serega;

import java.util.Optional;

public interface OrderRepository {
    public int saveOrder(Order order);
    public Optional<Order> getOrderBiId(int id);
}
