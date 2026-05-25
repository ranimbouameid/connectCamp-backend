package tn.esprit.projetpidev.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.projetpidev.domain.*;
import tn.esprit.projetpidev.domain.enums.*;
import tn.esprit.projetpidev.dto.delivery.DeliveryRequest;
import tn.esprit.projetpidev.dto.delivery.DeliveryResponse;
import tn.esprit.projetpidev.exception.ResourceNotFoundException;
import tn.esprit.projetpidev.repositories.DeliveryRepository;
import tn.esprit.projetpidev.repositories.OrderRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IDeliveryServiceImplTest {

    @Mock private DeliveryRepository deliveryRepository;
    @Mock private OrderRepository orderRepository;

    @InjectMocks
    private IDeliveryServiceImpl deliveryService;

    private User camper;
    private User otherUser;
    private Order paidOrder;
    private DeliveryRequest request;

    @BeforeEach
    void setUp() {
        camper = new User();
        camper.setId(1L);
        camper.setRole(Role.COMPERS);

        otherUser = new User();
        otherUser.setId(2L);
        otherUser.setRole(Role.COMPERS);

        paidOrder = Order.builder()
                .id(100L)
                .camper(camper)
                .status(OrderStatus.PAID)
                .build();

        request = new DeliveryRequest();
        request.setOrderId(100L);
        request.setPickupAddress("Warehouse A");
        request.setDeliveryAddress("Home B");
        request.setScheduledPickupTime(LocalDateTime.now().plusDays(1));
        request.setScheduledDeliveryTime(LocalDateTime.now().plusDays(2));
    }

    @Test
    void testCreateDelivery_Success() {
        when(orderRepository.findById(100L)).thenReturn(Optional.of(paidOrder));
        when(deliveryRepository.save(any(Delivery.class))).thenAnswer(i -> {
            Delivery d = i.getArgument(0);
            d.setId(10L);
            return d;
        });

        DeliveryResponse response = deliveryService.createDelivery(request, camper);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals(DeliveryStatus.PENDING_ASSIGNMENT, response.getStatus());
        verify(deliveryRepository, times(1)).save(any(Delivery.class));
    }

    @Test
    void testCreateDelivery_ThrowsWhenOrderNotFound() {
        when(orderRepository.findById(100L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> deliveryService.createDelivery(request, camper));
    }

    @Test
    void getDeliveryById_shouldThrow_whenNotFound() {
        when(deliveryRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> deliveryService.getDeliveryById(99L, camper));
    }

    @Test
    void getDeliveryById_shouldThrow_whenNotAuthorized() {
        Delivery delivery = new Delivery();
        delivery.setId(10L);
        delivery.setCamper(camper);
        when(deliveryRepository.findById(10L)).thenReturn(Optional.of(delivery));

        assertThrows(IllegalArgumentException.class,
                () -> deliveryService.getDeliveryById(10L, otherUser));
    }

    @Test
    void getAllDeliveries_shouldReturnList() {
        when(deliveryRepository.findAll()).thenReturn(List.of());
        List<?> result = deliveryService.getAllDeliveries();
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}