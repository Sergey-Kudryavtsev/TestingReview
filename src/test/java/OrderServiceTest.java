import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.serega.Order;
import org.serega.OrderRepository;
import org.serega.OrderService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class OrderServiceTest {
    @Mock
    private OrderRepository orderRepository;
    private OrderService orderService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        orderService = new OrderService(orderRepository);
    }

    @Test
    public void testProcessOrder_Successful() {
        Order order = new Order(1, "Игрушка", 2, 100.0);
        when(orderRepository.saveOrder(order)).thenReturn(1);
        String result = orderService.processOrder(order);
        assertEquals("Order processed successfully with ID: 1", result);
        verify(orderRepository,times(1)).saveOrder(order);
    }

    @Test
    public void testProcessOrder_Failure() {
        Order order = new Order(2,"Книга", 1, 50.0);
        doThrow(RuntimeException.class).when(orderRepository).saveOrder(order);
        String result = orderService.processOrder(order);
        assertEquals("Сбой в обработке заказа", result);
        verify(orderRepository,times(1)).saveOrder(order);
    }

    @Test
    public void testCalculateTotal_Successful() {
        Order expectedOrder = new Order(3, "Шарик", 5,20.0);
        when(orderRepository.getOrderBiId(1)).thenReturn(Optional.of(expectedOrder));
        double result = orderService.calculateTotal(1);
        assertEquals(100.0,result);
        verify(orderRepository,times(1)).getOrderBiId(1);
    }

    @Test
    public void testCalculateToyal_OrderNotFound() {
        when(orderRepository.getOrderBiId(4)).thenReturn(Optional.empty());
        Exception exception = assertThrows(IllegalArgumentException.class, () -> orderService.calculateTotal(2));
        assertEquals("Такой заказ не найден", exception.getMessage());
        verify(orderRepository,times(1)).getOrderBiId(2);
    }

    @Test
    public void testCalculateTotal_EmptyValues() {
        Order zeroCountOrder = new Order(5,"Ручка", 0,30.0);
        Order zeroPriceOrder = new Order(6,"Блокнот", 2,0.0);
        when(orderRepository.getOrderBiId(zeroCountOrder.getId())).thenReturn(Optional.of(zeroCountOrder));
        when(orderRepository.getOrderBiId(zeroPriceOrder.getId())).thenReturn(Optional.of(zeroPriceOrder));
        assertEquals(0.0, orderService.calculateTotal(zeroCountOrder.getId()));
        assertEquals(0.0, orderService.calculateTotal(zeroPriceOrder.getId()));
        verify(orderRepository, times(2)).getOrderBiId(anyInt());
    }
}
