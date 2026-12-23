package com.freshcart.order_service.service.order;

import com.freshcart.order_service.data.request.OrderItemRequest;
import com.freshcart.order_service.data.request.OrderRequest;
import com.freshcart.order_service.data.response.OrderCancelledEvent;
import com.freshcart.order_service.data.response.OrderPlacedEvent;
import com.freshcart.order_service.data.response.ProductLowStockEvent;
import com.freshcart.order_service.entity.delivery.DeliverySlotEntity;
import com.freshcart.order_service.entity.order.OrderEntity;
import com.freshcart.order_service.entity.order.OrderItemEntity;
import com.freshcart.order_service.entity.order.OrderStatus;
import com.freshcart.order_service.entity.product.ProductEntity;
import com.freshcart.order_service.entity.user.UserEntity;
import com.freshcart.order_service.exception.CustomException;
import com.freshcart.order_service.exception.ResourceNotFoundException;
import com.freshcart.order_service.repository.orderRepository.OrderRepository;
import com.freshcart.order_service.repository.productRepository.ProductRepository;
import com.freshcart.order_service.repository.slotRepository.DeliverySlotRepository;
import com.freshcart.order_service.repository.user.UserRepository;
import jakarta.validation.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {
    @InjectMocks
    private OrderService orderService;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private DeliverySlotRepository deliverySlotRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Test
    public void createOrder_throwsWhenSlotIsFull() {
        OrderItemRequest orderItemRequest = new OrderItemRequest(1, 1);
        List<OrderItemRequest> orderList = new ArrayList<OrderItemRequest>();
        orderList.add(orderItemRequest);
        OrderRequest orderRequest = new OrderRequest(1, orderList);
        String email = "c2test";
        when(userRepository.findFirstByEmailAndDeletedIsFalse(email)).thenReturn(
                new UserEntity()
        );
        when(deliverySlotRepository.findSlotForUpdate(orderRequest.getSlot())).thenReturn(
                new DeliverySlotEntity(LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(3), 1
                ));
        // there is already a order for this slot from before and now we want to add another order from top to this slot
        when(orderRepository.findActiveOrdersCount(orderRequest.getSlot(), OrderStatus.CANCELLED)).thenReturn(1L);

        var ex = assertThrows(CustomException.class, () -> orderService.createOrder(orderRequest, email));
        assertEquals("Slot is Full", ex.getMessage());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    public void createOrder_throwsWhenProductIsDuplicated() {
        OrderItemRequest orderItemRequest = new OrderItemRequest(1, 1);
        List<OrderItemRequest> orderList = new ArrayList<OrderItemRequest>();
        orderList.add(orderItemRequest);
        orderList.add(orderItemRequest);
        OrderRequest orderRequest = new OrderRequest(1, orderList);
        String email = "c2test";
        var ex = assertThrows(ValidationException.class, () -> orderService.createOrder(orderRequest, email));
        assertEquals("Duplicate products in order", ex.getMessage());
    }

    @Test
    public void createOrder_throwsWhenSlotAlreadyStarted() {
        OrderItemRequest orderItemRequest = new OrderItemRequest(1, 1);
        List<OrderItemRequest> orderList = new ArrayList<OrderItemRequest>();
        orderList.add(orderItemRequest);
        OrderRequest orderRequest = new OrderRequest(1, orderList);
        String email = "c2test";
        when(userRepository.findFirstByEmailAndDeletedIsFalse(email)).thenReturn(
                new UserEntity()
        );
        when(deliverySlotRepository.findSlotForUpdate(orderRequest.getSlot())).thenReturn(
                new DeliverySlotEntity(LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(3), 1
                ));

        var ex = assertThrows(ValidationException.class, () -> orderService.createOrder(orderRequest, email));
        assertEquals("you can not order,  because delivering already started ", ex.getMessage());
    }

    @Test
    public void createOrder_savesOrderWhenSlotHasRoom() {
        OrderItemRequest orderItemRequest = new OrderItemRequest(1, 1);
        List<OrderItemRequest> orderList = new ArrayList<OrderItemRequest>();
        orderList.add(orderItemRequest);
        OrderRequest orderRequest = new OrderRequest(1, orderList);
        String email = "c2test";
        when(userRepository.findFirstByEmailAndDeletedIsFalse(email)).thenReturn(
                new UserEntity()
        );
        when(deliverySlotRepository.findSlotForUpdate(orderRequest.getSlot())).thenReturn(
                new DeliverySlotEntity(LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(3), 1
                ));
        when(orderRepository.findActiveOrdersCount(orderRequest.getSlot(), OrderStatus.CANCELLED)).thenReturn(0L);
        ProductEntity product = new ProductEntity(
                "milk",
                1,
                BigDecimal.ONE
        );
        when(productRepository.findFirstByIdAndDeletedIsFalse(orderRequest.getOrderItems().getFirst().getProduct())).thenReturn(product);

        orderService.createOrder(orderRequest, email);
        verify(orderRepository).save(any());
        assertEquals(0, product.getStock());
        verify(eventPublisher).publishEvent(any(OrderPlacedEvent.class));
    }


    @Test
    public void createOrder_publishesLowStockWhenCrossingLimit() {
        OrderItemRequest orderItemRequest = new OrderItemRequest(2, 1);
        List<OrderItemRequest> orderList = new ArrayList<OrderItemRequest>();
        orderList.add(orderItemRequest);
        OrderRequest orderRequest = new OrderRequest(1, orderList);
        String email = "c2test";
        when(userRepository.findFirstByEmailAndDeletedIsFalse(email)).thenReturn(
                new UserEntity()
        );
        when(deliverySlotRepository.findSlotForUpdate(orderRequest.getSlot())).thenReturn(
                new DeliverySlotEntity(LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(3), 1
                ));
        when(orderRepository.findActiveOrdersCount(orderRequest.getSlot(), OrderStatus.CANCELLED)).thenReturn(0L);
        ProductEntity product = new ProductEntity(
                "milk",
                6,
                BigDecimal.ONE
        );
        when(productRepository.findFirstByIdAndDeletedIsFalse(orderRequest.getOrderItems().getFirst().getProduct())).thenReturn(product);

        orderService.createOrder(orderRequest, email);
        verify(orderRepository).save(any());
        assertEquals(4, product.getStock());
        verify(eventPublisher).publishEvent(any(OrderPlacedEvent.class));
        verify(eventPublisher).publishEvent(any(ProductLowStockEvent.class));
    }

    @Test
    public void createOrder_noLowStockWhenStockStaysHigh() {
        OrderItemRequest orderItemRequest = new OrderItemRequest(2, 1);
        List<OrderItemRequest> orderList = new ArrayList<OrderItemRequest>();
        orderList.add(orderItemRequest);
        OrderRequest orderRequest = new OrderRequest(1, orderList);
        String email = "c2test";
        when(userRepository.findFirstByEmailAndDeletedIsFalse(email)).thenReturn(
                new UserEntity()
        );
        when(deliverySlotRepository.findSlotForUpdate(orderRequest.getSlot())).thenReturn(
                new DeliverySlotEntity(LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(3), 1
                ));
        when(orderRepository.findActiveOrdersCount(orderRequest.getSlot(), OrderStatus.CANCELLED)).thenReturn(0L);
        ProductEntity product = new ProductEntity(
                "milk",
                60,
                BigDecimal.ONE
        );
        when(productRepository.findFirstByIdAndDeletedIsFalse(orderRequest.getOrderItems().getFirst().getProduct())).thenReturn(product);

        orderService.createOrder(orderRequest, email);
        verify(orderRepository).save(any());
        assertEquals(58, product.getStock());
        verify(eventPublisher).publishEvent(any(OrderPlacedEvent.class));
        verify(eventPublisher, never()).publishEvent(any(ProductLowStockEvent.class));
    }

    @Test
    public void createOrder_noLowStockWhenAlreadyLow() {
        OrderItemRequest orderItemRequest = new OrderItemRequest(2, 1);
        List<OrderItemRequest> orderList = new ArrayList<OrderItemRequest>();
        orderList.add(orderItemRequest);
        OrderRequest orderRequest = new OrderRequest(1, orderList);
        String email = "c2test";
        when(userRepository.findFirstByEmailAndDeletedIsFalse(email)).thenReturn(
                new UserEntity()
        );
        when(deliverySlotRepository.findSlotForUpdate(orderRequest.getSlot())).thenReturn(
                new DeliverySlotEntity(LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(3), 1
                ));
        when(orderRepository.findActiveOrdersCount(orderRequest.getSlot(), OrderStatus.CANCELLED)).thenReturn(0L);
        ProductEntity product = new ProductEntity(
                "milk",
                3,
                BigDecimal.ONE
        );
        when(productRepository.findFirstByIdAndDeletedIsFalse(orderRequest.getOrderItems().getFirst().getProduct())).thenReturn(product);

        orderService.createOrder(orderRequest, email);
        verify(orderRepository).save(any());
        assertEquals(1, product.getStock());
        verify(eventPublisher).publishEvent(any(OrderPlacedEvent.class));
        verify(eventPublisher, never()).publishEvent(any(ProductLowStockEvent.class));
    }


    @Test
    public void createOrder_throwsWhenQuantityIsMoreThanStock() {
        OrderItemRequest orderItemRequest = new OrderItemRequest(2, 1);
        List<OrderItemRequest> orderList = new ArrayList<OrderItemRequest>();
        orderList.add(orderItemRequest);
        OrderRequest orderRequest = new OrderRequest(1, orderList);
        String email = "c2test";
        when(userRepository.findFirstByEmailAndDeletedIsFalse(email)).thenReturn(
                new UserEntity()
        );
        when(deliverySlotRepository.findSlotForUpdate(orderRequest.getSlot())).thenReturn(
                new DeliverySlotEntity(LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(3), 1
                ));

        when(orderRepository.findActiveOrdersCount(orderRequest.getSlot(), OrderStatus.CANCELLED)).thenReturn(0L);
        ProductEntity product = new ProductEntity(
                "milk",
                1,
                BigDecimal.ONE
        );
        when(productRepository.findFirstByIdAndDeletedIsFalse(orderRequest.getOrderItems().getFirst().getProduct())).thenReturn(product);

        var ex = assertThrows(CustomException.class, () -> orderService.createOrder(orderRequest, email));
        assertEquals("Not enough products in stock", ex.getMessage());
        verify(orderRepository, never()).save(any());
        assertEquals(1, product.getStock());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    public void deleteOrder_cancelsAndPublishesEvent() {
        String email = "c2test";
        ProductEntity product = new ProductEntity("milk", 5, BigDecimal.ONE);
        OrderEntity order = orderInSlotStartingAt(LocalDateTime.now().plusDays(1), product);
        when(orderRepository.findFirstByIdAndUserEmailAndDeletedIsFalseAndOrderStatusNotIn(eq(1L), eq(email), any()))
                .thenReturn(order);

        orderService.deleteOrder(1L, email);

        assertEquals(OrderStatus.CANCELLED, order.getOrderStatus());
        assertEquals(7, product.getStock());
        verify(eventPublisher).publishEvent(any(OrderCancelledEvent.class));
    }

    @Test
    public void deleteOrder_throwsWhenOrderNotFound() {
        String email = "c2test";
        when(orderRepository.findFirstByIdAndUserEmailAndDeletedIsFalseAndOrderStatusNotIn(eq(1L), eq(email), any()))
                .thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> orderService.deleteOrder(1L, email));
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    public void deleteOrder_throwsWhenDeliveryStarted() {
        String email = "c2test";
        ProductEntity product = new ProductEntity("milk", 5, BigDecimal.ONE);
        OrderEntity order = orderInSlotStartingAt(LocalDateTime.now().minusHours(1), product);
        when(orderRepository.findFirstByIdAndUserEmailAndDeletedIsFalseAndOrderStatusNotIn(eq(1L), eq(email), any()))
                .thenReturn(order);

        var ex = assertThrows(CustomException.class, () -> orderService.deleteOrder(1L, email));
        assertEquals("You can  not cancel, because delivery already started", ex.getMessage());
        assertEquals(OrderStatus.ORDER_APPROVED, order.getOrderStatus());
        assertEquals(5, product.getStock());
        verify(eventPublisher, never()).publishEvent(any());
    }

    private OrderEntity orderInSlotStartingAt(LocalDateTime start, ProductEntity product) {
        DeliverySlotEntity slot = new DeliverySlotEntity(start, start.plusHours(2), 10);
        OrderEntity order = new OrderEntity(new UserEntity(), slot, OrderStatus.ORDER_APPROVED, BigDecimal.TWO);
        order.setOrderItems(new ArrayList<>(List.of(new OrderItemEntity(order, product, 2, BigDecimal.ONE))));
        return order;
    }

    @Test
    public void changeOrderStatus_successful() {
        ProductEntity product = new ProductEntity("milk", 5, BigDecimal.ONE);
        OrderEntity order = orderInSlotStartingAt(LocalDateTime.now().plusDays(1), product);
        order.setOrderStatus(OrderStatus.ON_THE_WAY);
        when(orderRepository.findFirstByIdAndDeletedIsFalse(1L)).thenReturn(order);
        orderService.changeStatus(1L, OrderStatus.DELIVERED);
        assertEquals(OrderStatus.DELIVERED, order.getOrderStatus());
    }

    @Test
    public void changeOrderStatus_throwsWhenStatusIsWrong() {
        ProductEntity product = new ProductEntity("milk", 5, BigDecimal.ONE);
        OrderEntity order = orderInSlotStartingAt(LocalDateTime.now().plusDays(1), product);
        order.setOrderStatus(OrderStatus.DELIVERED);
        when(orderRepository.findFirstByIdAndDeletedIsFalse(1L)).thenReturn(order);

        assertThrows(CustomException.class, () -> orderService.changeStatus(1L, OrderStatus.PACKED));
        assertEquals(OrderStatus.DELIVERED, order.getOrderStatus());
    }

}
