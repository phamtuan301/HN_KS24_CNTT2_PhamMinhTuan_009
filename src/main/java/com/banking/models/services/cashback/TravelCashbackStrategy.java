package com.banking.models.services.cashback;

import com.banking.models.constant.CardType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class TravelCashbackStrategy implements CashbackStrategy {

    @Override
    public BigDecimal getCashbackPercent(CardType cardType) {
        if (cardType == CardType.PLATINUM) {
            return new BigDecimal("5");
        }
        return new BigDecimal("0.5");
    }

    @Override
    public BigDecimal calculate(BigDecimal amount, CardType cardType) {
        BigDecimal percent = getCashbackPercent(cardType);
        return amount.multiply(percent).divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
    }
}
