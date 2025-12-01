package org.serega;

import java.util.Optional;

public class OrderService {
    private final OrderRepository orderRepo;

    public OrderService(OrderRepository orderRepo) {
        this.orderRepo = orderRepo;
    }

    public String processOrder(Order order){
        try {
            int saveId = orderRepo.saveOrder(order);
            return "Order processed successfully with ID:" + saveId;
        }catch (Exception e) {
            return "Order processing failed";
        }
    }

    public double calculateTotal( int id) {
        Optional<Order> optionalOrder = orderRepo.getOrderBiId(id);
        if (optionalOrder.isPresent()){
            return optionalOrder.get().getTotalPrice();
        }else {
            throw  new IllegalArgumentException("No such order found");
        }
    }
}
