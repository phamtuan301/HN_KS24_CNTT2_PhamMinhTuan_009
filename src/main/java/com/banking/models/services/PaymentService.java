package com.banking.models.services;

import com.banking.exceptions.CardInactiveException;
import com.banking.exceptions.CardNotFoundException;
import com.banking.exceptions.InvalidCategoryException;
import com.banking.models.constant.CardStatus;
import com.banking.models.constant.CardType;
import com.banking.models.constant.TransactionCategory;
import com.banking.models.dto.PaymentRequest;
import com.banking.models.dto.PaymentResponse;
import com.banking.models.entities.CreditCard;
import com.banking.models.entities.Transaction;
import com.banking.models.repositories.CreditCardRepository;
import com.banking.models.repositories.TransactionRepository;
import com.banking.models.services.cashback.CashbackStrategy;
import com.banking.models.services.cashback.CashbackStrategyFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final CreditCardRepository creditCardRepository;
    private final TransactionRepository transactionRepository;
    private final CashbackStrategyFactory cashbackStrategyFactory;

    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        // 1. Find CreditCard by cardId
        CreditCard card = creditCardRepository.findById(request.getCardId())
                .orElseThrow(() -> new CardNotFoundException("Credit card not found with ID: " + request.getCardId()));

        // 2. Validate Status = ACTIVE
        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new CardInactiveException("Credit card is inactive");
        }

        // 3. Validate Category
        TransactionCategory category;
        try {
            category = TransactionCategory.valueOf(request.getCategory().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new InvalidCategoryException("Invalid transaction category: " + request.getCategory());
        }

        // 4. Get CardType & Strategy
        CardType cardType = card.getCardType();
        CashbackStrategy strategy = cashbackStrategyFactory.getStrategy(category);

        // 5. Calculate Cashback
        BigDecimal cashbackPercent = strategy.getCashbackPercent(cardType);
        BigDecimal cashbackAmount = strategy.calculate(request.getAmount(), cardType);

        // 6. Update card reward points
        card.setRewardPoint(card.getRewardPoint().add(cashbackAmount));
        creditCardRepository.save(card);

        // 7. Save Transaction
        Transaction transaction = Transaction.builder()
                .card(card)
                .amount(request.getAmount())
                .category(category)
                .cashbackPercent(cashbackPercent)
                .cashbackAmount(cashbackAmount)
                .rewardPointReceived(cashbackAmount)
                .totalDeducted(request.getAmount())
                .paymentTime(LocalDateTime.now())
                .build();
        
        transaction = transactionRepository.save(transaction);

        // 8. Return PaymentResponse
        return PaymentResponse.builder()
                .transactionId(transaction.getId())
                .amount(transaction.getAmount())
                .cashbackPercent(transaction.getCashbackPercent())
                .cashbackAmount(transaction.getCashbackAmount())
                .rewardPointReceived(transaction.getRewardPointReceived())
                .totalDeducted(transaction.getTotalDeducted())
                .category(transaction.getCategory().name())
                .paymentTime(transaction.getPaymentTime())
                .build();
    }
}
