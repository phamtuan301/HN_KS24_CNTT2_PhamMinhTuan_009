package com.banking.models.services.cashback;

import com.banking.models.constant.CardType;
import java.math.BigDecimal;

public interface CashbackStrategy {
    BigDecimal getCashbackPercent(CardType cardType);
    BigDecimal calculate(BigDecimal amount, CardType cardType);
}
