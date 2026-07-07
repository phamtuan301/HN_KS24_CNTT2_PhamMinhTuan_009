package com.banking.models.services.cashback;

import com.banking.models.constant.CardType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DefaultCashbackStrategy implements CashbackStrategy {

    @Override
    public BigDecimal getCashbackPercent(CardType cardType) {
        return BigDecimal.ZERO;
    }

    @Override
    public BigDecimal calculate(BigDecimal amount, CardType cardType) {
        return BigDecimal.ZERO;
    }
}
