package com.example.payment;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class PaymentProcessorTest {
    @Mock
    PaymentGateway paymentGateway;

    @Mock
    PaymentRepository paymentRepository;

    @Mock
    EmailSender emailSender;

    @Mock
    PaymentResponse paymentResponse;

    @InjectMocks
    PaymentProcessor paymentProcessor;

    @Test
    void shouldProcessPaymentSuccessfully() {
        // Arrange
        when(paymentGateway.charge(100.0)).thenReturn(paymentResponse);
        when(paymentResponse.isSuccess()).thenReturn(true);

        // Act
        boolean result = paymentProcessor.processPayment(100.0);

        // Assert
        assertThat(result).isTrue();
        verify(paymentRepository).savePayment(100.0, "SUCCESS");
        verify(emailSender).sendPaymentConfirmation("adam@domain.com", 100.0);
    }

    @Test
    void shouldReturnFalseAndNotTriggerSideEffectsWhenPaymentFails() {
        // Arrange
        when(paymentGateway.charge(100.0)).thenReturn(paymentResponse);
        when(paymentResponse.isSuccess()).thenReturn(false);

        // Act
        boolean result = paymentProcessor.processPayment(100.0);

        // Assert
        assertThat(result).isFalse();
        verifyNoInteractions(paymentRepository);
        verifyNoInteractions(emailSender);
    }
}
