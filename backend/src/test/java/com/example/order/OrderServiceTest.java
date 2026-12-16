package com.example.order;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    PaymentGateway gateway;

    @InjectMocks
    OrderService service;

    // 1. checkout ناجح → PAID + total صحيح
    @Test
    void checkoutShouldReturnPaidAndCorrectTotal() {
        when(gateway.charge("C-1", 60.0)).thenReturn(true);

        Order order = service.checkout("C-1", 2, 30.0);

        assertEquals("PAID", order.getStatus());
        assertEquals(60.0, order.getTotal(), 0.001);
        verify(gateway).charge("C-1", 60.0);
    }

    // 2. دفع مرفوض → FAILED
    @Test
    void checkoutShouldReturnFailedWhenPaymentDeclined() {
        when(gateway.charge("C-1", 60.0)).thenReturn(false);

        Order order = service.checkout("C-1", 2, 30.0);

        assertEquals("FAILED", order.getStatus());
        verify(gateway).charge("C-1", 60.0);
    }

    // 3. customerId فارغ → يُرفض
    @Test
    void checkoutShouldRejectMissingCustomerId() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("", 2, 30.0));
        verifyNoInteractions(gateway);
    }

    // 3b. customerId = null → يُرفض
    @Test
    void checkoutShouldRejectNullCustomerId() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout(null, 2, 30.0));
        verifyNoInteractions(gateway);
    }

    // 4. quantity = 0 → يُرفض (يكشف العيب الأول)
    @Test
    void checkoutShouldRejectZeroQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("C-1", 0, 30.0));
        verifyNoInteractions(gateway);
    }

    // 5. quantity سالب → يُرفض
    @Test
    void checkoutShouldRejectNegativeQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("C-1", -1, 30.0));
        verifyNoInteractions(gateway);
    }

    // 6. unitPrice = 0 → يُرفض
    @Test
    void checkoutShouldRejectZeroUnitPrice() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("C-1", 2, 0.0));
        verifyNoInteractions(gateway);
    }

    // 6b. unitPrice سالب → يُرفض
    @Test
    void checkoutShouldRejectNegativeUnitPrice() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("C-1", 2, -5.0));
        verifyNoInteractions(gateway);
    }

 // 7a. حد الخصم: subtotal = 100 بالضبط → لا خصم (يكشف العيب الثاني)
    @Test
    void checkoutShouldNotApplyDiscountAtExactly100() {
        // لا نضع stub محدد — نترك الكود يستدعي ما يشاء
        // ونحاول نتحقق من النتيجة
        when(gateway.charge(eq("C-1"), anyDouble())).thenReturn(true);

        Order order = service.checkout("C-1", 2, 50.0);

        // المتوقع: 100.0 (لا خصم). الفعلي: 90.0 (خصم خاطئ)
        assertEquals(100.0, order.getTotal(), 0.001);
    }
    // 7b. حد الخصم: subtotal = 100.01 → خصم 10%
    @Test
    void checkoutShouldApplyDiscountAbove100() {
        when(gateway.charge("C-1", 90.009)).thenReturn(true);

        Order order = service.checkout("C-1", 1, 100.01);

        assertEquals(90.009, order.getTotal(), 0.001);
        verify(gateway).charge("C-1", 90.009);
    }
}