package tn.esprit.projetpidev.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.projetpidev.domain.*;
import tn.esprit.projetpidev.domain.enums.*;
import tn.esprit.projetpidev.dto.deliveryitem.DeliveryItemRequest;
import tn.esprit.projetpidev.dto.deliveryitem.DeliveryItemResponse;
import tn.esprit.projetpidev.exception.ResourceNotFoundException;
import tn.esprit.projetpidev.repositories.DeliveryItemRepository;
import tn.esprit.projetpidev.repositories.DeliveryRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IDeliveryItemServiceImplTest {

    @Mock private DeliveryItemRepository deliveryItemRepository;
    @Mock private DeliveryRepository deliveryRepository;

    @InjectMocks
    private IDeliveryItemServiceImpl deliveryItemService;

    private User camper;
    private User otherUser;
    private Delivery delivery;
    private DeliveryItemRequest request;
    private DeliveryItem savedItem;

    @BeforeEach
    void setUp() {
        camper = new User();
        camper.setId(1L);
        camper.setRole(Role.COMPERS);

        otherUser = new User();
        otherUser.setId(2L);
        otherUser.setRole(Role.COMPERS);

        delivery = new Delivery();
        delivery.setId(100L);
        delivery.setCamper(camper);
        delivery.setStatus(DeliveryStatus.PENDING_ASSIGNMENT);

        request = new DeliveryItemRequest();
        request.setDeliveryId(100L);
        request.setQuantity(2);
        request.setTransactionType(TransactionType.BUY);

        savedItem = DeliveryItem.builder()
                .id(10L)
                .delivery(delivery)
                .quantity(request.getQuantity())
                .transactionType(request.getTransactionType())
                .build();
    }

    @Test
    void testAddItemToDelivery_Success() {
        when(deliveryRepository.findById(100L)).thenReturn(Optional.of(delivery));
        when(deliveryItemRepository.save(any(DeliveryItem.class))).thenReturn(savedItem);

        DeliveryItemResponse response = deliveryItemService.addItemToDelivery(request, camper);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals(2, response.getQuantity());
        assertEquals(TransactionType.BUY, response.getTransactionType());
        assertEquals(100L, response.getDeliveryId());
        verify(deliveryRepository, times(1)).findById(100L);
        verify(deliveryItemRepository, times(1)).save(any(DeliveryItem.class));
    }

    @Test
    void testAddItemToDelivery_ThrowsExceptionWhenNotOwner() {
        when(deliveryRepository.findById(100L)).thenReturn(Optional.of(delivery));

        assertThrows(IllegalArgumentException.class,
                () -> deliveryItemService.addItemToDelivery(request, otherUser));

        verify(deliveryItemRepository, never()).save(any(DeliveryItem.class));
    }

    @Test
    void testAddItemToDelivery_ThrowsExceptionWhenNotPendingStatus() {
        delivery.setStatus(DeliveryStatus.IN_TRANSIT);
        when(deliveryRepository.findById(100L)).thenReturn(Optional.of(delivery));

        assertThrows(IllegalStateException.class,
                () -> deliveryItemService.addItemToDelivery(request, camper));

        verify(deliveryItemRepository, never()).save(any(DeliveryItem.class));
    }

    @Test
    void getDeliveryItemById_shouldThrow_whenNotFound() {
        when(deliveryItemRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> deliveryItemService.getDeliveryItemById(99L));
    }

    @Test
    void getItemsByDelivery_shouldReturnList() {
        when(deliveryItemRepository.findByDeliveryId(100L)).thenReturn(List.of(savedItem));
        List<?> result = deliveryItemService.getItemsByDelivery(100L);
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void removeDeliveryItem_shouldThrow_whenNotFound() {
        when(deliveryItemRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> deliveryItemService.removeDeliveryItem(99L, camper));
    }
}