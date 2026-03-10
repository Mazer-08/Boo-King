package com.bookmyshow.bookingservice.service.payment;

import lombok.extern.slf4j.Slf4j;

/**
 * BasePaymentProcessor — Template Method Pattern.
 *
 * TEMPLATE METHOD PATTERN:
 *   Intent: Define the SKELETON of an algorithm in an abstract method.
 *   Subclasses override SPECIFIC STEPS without changing the overall structure.
 *
 *   processPayment() is declared FINAL — subclasses CANNOT override the skeleton.
 *   Only executePayment() is abstract — subclasses define HOW to execute their payment.
 *
 *   WHY Template Method over pure Strategy?
 *   - validate() and postProcess() are COMMON to all payment types → put in parent.
 *   - executePayment() varies by type → abstract, subclass defines.
 *   - Avoids duplicating validation logic across UPI, Card, NetBanking, Wallet.
 *
 *   Template Method + Strategy work together here:
 *   - PaymentStrategy (interface) defines WHAT the payment does.
 *   - BasePaymentProcessor (abstract class) defines HOW it flows (validate → execute → post).
 *   Each concrete class (UPIPayment etc.) is both a PaymentStrategy AND a BasePaymentProcessor.
 */
@Slf4j
public abstract class BasePaymentProcessor implements PaymentStrategy {

    // FINAL: the skeleton cannot be changed by subclasses
    @Override
    public final boolean processPayment(double amount, String transactionDetails) {
        log.info("[{}] Starting payment for amount: {}", getPaymentMethod(), amount);

        if (!validate(amount)) {
            log.warn("[{}] Validation failed for amount: {}", getPaymentMethod(), amount);
            return false;
        }

        boolean result = executePayment(amount, transactionDetails);

        postProcess(amount, result);
        return result;
    }

    // Common validation — same for all payment methods
    protected boolean validate(double amount) {
        if (amount <= 0) {
            log.warn("Invalid amount: {}", amount);
            return false;
        }
        return true;
    }

    // ABSTRACT: each payment method implements this differently (mocked here)
    protected abstract boolean executePayment(double amount, String details);

    // Common post-processing — runs after every payment attempt
    protected void postProcess(double amount, boolean success) {
        if (success) {
            log.info("[{}] Payment of {} processed successfully", getPaymentMethod(), amount);
        } else {
            log.error("[{}] Payment of {} FAILED", getPaymentMethod(), amount);
        }
    }
}
