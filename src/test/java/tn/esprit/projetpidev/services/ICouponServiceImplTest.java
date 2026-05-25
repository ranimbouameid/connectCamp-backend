package tn.esprit.projetpidev.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.projetpidev.domain.Coupon;
import tn.esprit.projetpidev.domain.enums.DiscountType;
import tn.esprit.projetpidev.dto.coupon.CouponRequest;
import tn.esprit.projetpidev.dto.coupon.CouponResponse;
import tn.esprit.projetpidev.exception.ResourceNotFoundException;
import tn.esprit.projetpidev.repositories.CouponRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ICouponServiceImpl – Unit Tests")
class ICouponServiceImplTest {

    @Mock
    private CouponRepository couponRepository;

    @InjectMocks
    private ICouponServiceImpl couponService;

    private CouponRequest request;
    private Coupon coupon;

    private static final LocalDateTime NOW = LocalDateTime.now();
    private static final LocalDateTime FUTURE = NOW.plusDays(30);

    @BeforeEach
    void setUp() {
        request = new CouponRequest();
        request.setCode("SUMMER20");
        request.setDiscountType(DiscountType.PERCENTAGE);
        request.setDiscountValue(20f);
        request.setMinOrderAmount(50f);
        request.setMaxUsageCount(100);
        request.setValidFrom(NOW);
        request.setValidUntil(FUTURE);
        request.setIsActive(true);

        coupon = Coupon.builder()
                .id(1L)
                .code("SUMMER20")
                .discountType(DiscountType.PERCENTAGE)
                .discountValue(20f)
                .minOrderAmount(50f)
                .maxUsageCount(100)
                .currentUsageCount(0)
                .validFrom(NOW)
                .validUntil(FUTURE)
                .isActive(true)
                .build();
    }

    // ── createCoupon ──────────────────────────────────────────

    @Test
    @DisplayName("createCoupon – success when code is unique")
    void createCoupon_success() {
        when(couponRepository.existsByCode("SUMMER20")).thenReturn(false);
        when(couponRepository.save(any(Coupon.class))).thenReturn(coupon);

        CouponResponse response = couponService.createCoupon(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("SUMMER20", response.getCode());
        assertEquals(DiscountType.PERCENTAGE, response.getDiscountType());
        assertEquals(20f, response.getDiscountValue());
        assertTrue(response.getIsActive());
        verify(couponRepository).save(any(Coupon.class));
    }

    @Test
    @DisplayName("createCoupon – code is uppercased before save")
    void createCoupon_uppercasesCode() {
        request.setCode("summer20");
        when(couponRepository.existsByCode("summer20")).thenReturn(false);
        when(couponRepository.save(any(Coupon.class))).thenAnswer(inv -> {
            Coupon c = inv.getArgument(0);
            assertEquals("SUMMER20", c.getCode());
            return coupon;
        });

        couponService.createCoupon(request);

        verify(couponRepository).save(any(Coupon.class));
    }

    @Test
    @DisplayName("createCoupon – throws when code already exists")
    void createCoupon_duplicateCode() {
        when(couponRepository.existsByCode("SUMMER20")).thenReturn(true);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> couponService.createCoupon(request));

        assertTrue(ex.getMessage().contains("already exists"));
        verify(couponRepository, never()).save(any());
    }

    @Test
    @DisplayName("createCoupon – isActive defaults to true when null")
    void createCoupon_isActiveDefaultsTrue() {
        request.setIsActive(null);
        when(couponRepository.existsByCode("SUMMER20")).thenReturn(false);
        when(couponRepository.save(any(Coupon.class))).thenAnswer(inv -> {
            Coupon c = inv.getArgument(0);
            assertTrue(c.getIsActive());
            return coupon;
        });

        couponService.createCoupon(request);
    }

    // ── getCouponById ─────────────────────────────────────────

    @Test
    @DisplayName("getCouponById – returns response for existing coupon")
    void getCouponById_found() {
        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));

        CouponResponse response = couponService.getCouponById(1L);

        assertNotNull(response);
        assertEquals("SUMMER20", response.getCode());
    }

    @Test
    @DisplayName("getCouponById – throws ResourceNotFoundException when not found")
    void getCouponById_notFound() {
        when(couponRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> couponService.getCouponById(99L));
    }

    // ── getAllCoupons ─────────────────────────────────────────

    @Test
    @DisplayName("getAllCoupons – returns list of all coupons")
    void getAllCoupons_returnsList() {
        Coupon coupon2 = Coupon.builder()
                .id(2L).code("WINTER10").discountType(DiscountType.FIXED_AMOUNT)
                .discountValue(10f).validFrom(NOW).validUntil(FUTURE).isActive(true).build();

        when(couponRepository.findAll()).thenReturn(List.of(coupon, coupon2));

        List<CouponResponse> responses = couponService.getAllCoupons();

        assertEquals(2, responses.size());
        assertEquals("SUMMER20", responses.get(0).getCode());
        assertEquals("WINTER10", responses.get(1).getCode());
    }

    @Test
    @DisplayName("getAllCoupons – returns empty list when no coupons")
    void getAllCoupons_empty() {
        when(couponRepository.findAll()).thenReturn(List.of());

        assertTrue(couponService.getAllCoupons().isEmpty());
    }

    // ── updateCoupon ──────────────────────────────────────────

    @Test
    @DisplayName("updateCoupon – updates all fields successfully")
    void updateCoupon_success() {
        CouponRequest updateReq = new CouponRequest();
        updateReq.setCode("NEWYEAR30");
        updateReq.setDiscountType(DiscountType.FIXED_AMOUNT);
        updateReq.setDiscountValue(30f);
        updateReq.setMinOrderAmount(100f);
        updateReq.setMaxUsageCount(50);
        updateReq.setValidFrom(NOW);
        updateReq.setValidUntil(FUTURE);
        updateReq.setIsActive(false);

        Coupon updated = Coupon.builder()
                .id(1L).code("NEWYEAR30").discountType(DiscountType.FIXED_AMOUNT)
                .discountValue(30f).isActive(false).validFrom(NOW).validUntil(FUTURE).build();

        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));
        when(couponRepository.save(any(Coupon.class))).thenReturn(updated);

        CouponResponse response = couponService.updateCoupon(1L, updateReq);

        assertEquals("NEWYEAR30", response.getCode());
        assertFalse(response.getIsActive());
        verify(couponRepository).save(any(Coupon.class));
    }

    @Test
    @DisplayName("updateCoupon – isActive defaults to true when null in update")
    void updateCoupon_isActiveDefaultsTrue() {
        request.setIsActive(null);
        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));
        when(couponRepository.save(any(Coupon.class))).thenAnswer(inv -> {
            Coupon c = inv.getArgument(0);
            assertTrue(c.getIsActive());
            return coupon;
        });

        couponService.updateCoupon(1L, request);
    }

    @Test
    @DisplayName("updateCoupon – throws when coupon not found")
    void updateCoupon_notFound() {
        when(couponRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> couponService.updateCoupon(99L, request));

        verify(couponRepository, never()).save(any());
    }

    // ── deleteCoupon ──────────────────────────────────────────

    @Test
    @DisplayName("deleteCoupon – calls deleteById for existing coupon")
    void deleteCoupon_success() {
        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));
        doNothing().when(couponRepository).deleteById(1L);

        couponService.deleteCoupon(1L);

        verify(couponRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("deleteCoupon – throws when coupon not found")
    void deleteCoupon_notFound() {
        when(couponRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> couponService.deleteCoupon(99L));

        verify(couponRepository, never()).deleteById(any());
    }
}