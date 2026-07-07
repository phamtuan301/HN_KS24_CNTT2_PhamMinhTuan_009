package com.banking;

import com.banking.exceptions.CardInactiveException;
import com.banking.exceptions.CardNotFoundException;
import com.banking.exceptions.InvalidCategoryException;
import com.banking.models.constant.CardStatus;
import com.banking.models.constant.CardType;
import com.banking.models.dto.PaymentRequest;
import com.banking.models.dto.PaymentResponse;
import com.banking.models.entities.CreditCard;
import com.banking.models.repositories.CreditCardRepository;
import com.banking.models.repositories.TransactionRepository;
import com.banking.models.services.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class PaymentServiceTests {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private CreditCardRepository creditCardRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    private CreditCard activeStandardCard;
    private CreditCard activePlatinumCard;
    private CreditCard inactiveCard;

    @BeforeEach
    void setUp() {
        transactionRepository.deleteAll();
        transactionRepository.flush();
        creditCardRepository.deleteAll();
        creditCardRepository.flush();

        activeStandardCard = creditCardRepository.save(CreditCard.builder()
                .cardNumber("1111-2222-3333-4444")
                .cardType(CardType.STANDARD)
                .status(CardStatus.ACTIVE)
                .rewardPoint(BigDecimal.ZERO)
                .build());

        activePlatinumCard = creditCardRepository.save(CreditCard.builder()
                .cardNumber("5555-6666-7777-8888")
                .cardType(CardType.PLATINUM)
                .status(CardStatus.ACTIVE)
                .rewardPoint(BigDecimal.ZERO)
                .build());

        inactiveCard = creditCardRepository.save(CreditCard.builder()
                .cardNumber("9999-0000-1111-2222")
                .cardType(CardType.STANDARD)
                .status(CardStatus.INACTIVE)
                .rewardPoint(BigDecimal.ZERO)
                .build());
    }

    // 1. Grocery + Standard (1% Cashback)
    @Test
    void testGroceryStandard() {
        PaymentRequest request = PaymentRequest.builder()
                .cardId(activeStandardCard.getId())
                .amount(new BigDecimal("1000000"))
                .category("GROCERY")
                .build();

        PaymentResponse response = paymentService.processPayment(request);

        assertNotNull(response.getTransactionId());
        assertEquals(new BigDecimal("1000000"), response.getAmount());
        assertEquals(new BigDecimal("1"), response.getCashbackPercent());
        assertEquals(new BigDecimal("10000.0000"), response.getCashbackAmount().setScale(4, RoundingMode.HALF_UP));
        assertEquals(new BigDecimal("10000.0000"), response.getRewardPointReceived().setScale(4, RoundingMode.HALF_UP));
        assertEquals(new BigDecimal("1000000"), response.getTotalDeducted());
        assertEquals("GROCERY", response.getCategory());
        assertNotNull(response.getPaymentTime());

        // Verify card reward point updated in DB
        CreditCard updatedCard = creditCardRepository.findById(activeStandardCard.getId()).orElseThrow();
        assertEquals(new BigDecimal("10000.0000"), updatedCard.getRewardPoint().setScale(4, RoundingMode.HALF_UP));
    }

    // 2. Grocery + Platinum (3% Cashback)
    @Test
    void testGroceryPlatinum() {
        PaymentRequest request = PaymentRequest.builder()
                .cardId(activePlatinumCard.getId())
                .amount(new BigDecimal("2000000"))
                .category("GROCERY")
                .build();

        PaymentResponse response = paymentService.processPayment(request);

        assertNotNull(response.getTransactionId());
        assertEquals(new BigDecimal("2000000"), response.getAmount());
        assertEquals(new BigDecimal("3"), response.getCashbackPercent());
        assertEquals(new BigDecimal("60000.0000"), response.getCashbackAmount().setScale(4, RoundingMode.HALF_UP));
        assertEquals(new BigDecimal("60000.0000"), response.getRewardPointReceived().setScale(4, RoundingMode.HALF_UP));
        assertEquals("GROCERY", response.getCategory());

        CreditCard updatedCard = creditCardRepository.findById(activePlatinumCard.getId()).orElseThrow();
        assertEquals(new BigDecimal("60000.0000"), updatedCard.getRewardPoint().setScale(4, RoundingMode.HALF_UP));
    }

    // 3. Travel + Standard (0.5% Cashback)
    @Test
    void testTravelStandard() {
        PaymentRequest request = PaymentRequest.builder()
                .cardId(activeStandardCard.getId())
                .amount(new BigDecimal("2000000"))
                .category("TRAVEL")
                .build();

        PaymentResponse response = paymentService.processPayment(request);

        assertNotNull(response.getTransactionId());
        assertEquals(new BigDecimal("2000000"), response.getAmount());
        assertEquals(new BigDecimal("0.5"), response.getCashbackPercent());
        assertEquals(new BigDecimal("10000.0000"), response.getCashbackAmount().setScale(4, RoundingMode.HALF_UP));
        assertEquals("TRAVEL", response.getCategory());

        CreditCard updatedCard = creditCardRepository.findById(activeStandardCard.getId()).orElseThrow();
        assertEquals(new BigDecimal("10000.0000"), updatedCard.getRewardPoint().setScale(4, RoundingMode.HALF_UP));
    }

    // 4. Travel + Platinum (5% Cashback)
    @Test
    void testTravelPlatinum() {
        PaymentRequest request = PaymentRequest.builder()
                .cardId(activePlatinumCard.getId())
                .amount(new BigDecimal("1000000"))
                .category("TRAVEL")
                .build();

        PaymentResponse response = paymentService.processPayment(request);

        assertNotNull(response.getTransactionId());
        assertEquals(new BigDecimal("1000000"), response.getAmount());
        assertEquals(new BigDecimal("5"), response.getCashbackPercent());
        assertEquals(new BigDecimal("50000.0000"), response.getCashbackAmount().setScale(4, RoundingMode.HALF_UP));
        assertEquals("TRAVEL", response.getCategory());

        CreditCard updatedCard = creditCardRepository.findById(activePlatinumCard.getId()).orElseThrow();
        assertEquals(new BigDecimal("50000.0000"), updatedCard.getRewardPoint().setScale(4, RoundingMode.HALF_UP));
    }

    // 5. Other Category (0% Cashback)
    @Test
    void testOtherCategory() {
        PaymentRequest request = PaymentRequest.builder()
                .cardId(activeStandardCard.getId())
                .amount(new BigDecimal("500000"))
                .category("OTHER")
                .build();

        PaymentResponse response = paymentService.processPayment(request);

        assertNotNull(response.getTransactionId());
        assertEquals(new BigDecimal("500000"), response.getAmount());
        assertEquals(BigDecimal.ZERO, response.getCashbackPercent());
        assertEquals(BigDecimal.ZERO, response.getCashbackAmount());
        assertEquals("OTHER", response.getCategory());

        CreditCard updatedCard = creditCardRepository.findById(activeStandardCard.getId()).orElseThrow();
        assertEquals(BigDecimal.ZERO, updatedCard.getRewardPoint().setScale(0));
    }

    // 6. Card Inactive (throws CardInactiveException)
    @Test
    void testCardInactive() {
        PaymentRequest request = PaymentRequest.builder()
                .cardId(inactiveCard.getId())
                .amount(new BigDecimal("1000000"))
                .category("GROCERY")
                .build();

        assertThrows(CardInactiveException.class, () -> paymentService.processPayment(request));
    }

    // 7. Invalid Category (throws InvalidCategoryException)
    @Test
    void testInvalidCategory() {
        PaymentRequest request = PaymentRequest.builder()
                .cardId(activeStandardCard.getId())
                .amount(new BigDecimal("1000000"))
                .category("ENTERTAINMENT")
                .build();

        assertThrows(InvalidCategoryException.class, () -> paymentService.processPayment(request));
    }

    // 8. Card Not Found (throws CardNotFoundException)
    @Test
    void testCardNotFound() {
        PaymentRequest request = PaymentRequest.builder()
                .cardId(99999L)
                .amount(new BigDecimal("1000000"))
                .category("GROCERY")
                .build();

        assertThrows(CardNotFoundException.class, () -> paymentService.processPayment(request));
    }
}
