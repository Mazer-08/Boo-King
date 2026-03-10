package com.bookmyshow.bookingservice.service.payment;

/**
 * PaymentStrategy Interface — the Strategy Pattern for payments.
 *
 * WHY Strategy here?
 *   BookingService needs to process payments.
 *   Without Strategy:
 *     if (method == UPI) { ... UPI logic ... }
 *     else if (method == CREDIT_CARD) { ... card logic ... }
 *   → Violates OCP. Every new payment provider = modify BookingService.
 *
 *   With Strategy:
 *     PaymentStrategy strategy = strategyMap.get(paymentMethod);
 *     strategy.processPayment(amount);
 *   → BookingService never changes. Adding WalletPayment = new class only.
 *
 * Interview talking point:
 *   "We use Strategy Pattern for payments so that BookingService is CLOSED for modification
 *    but OPEN for extension. This is the OCP from SOLID."
 */
public interface PaymentStrategy {
    boolean processPayment(double amount, String transactionDetails);
    String getPaymentMethod();
}
