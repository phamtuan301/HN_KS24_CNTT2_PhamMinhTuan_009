package com.banking.models.services.cashback;

import com.banking.models.constant.TransactionCategory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CashbackStrategyFactory {

    private final GroceryCashbackStrategy groceryCashbackStrategy;
    private final TravelCashbackStrategy travelCashbackStrategy;
    private final DefaultCashbackStrategy defaultCashbackStrategy;

    public CashbackStrategy getStrategy(TransactionCategory category) {
        if (category == null) {
            return defaultCashbackStrategy;
        }
        switch (category) {
            case GROCERY:
                return groceryCashbackStrategy;
            case TRAVEL:
                return travelCashbackStrategy;
            case OTHER:
            default:
                return defaultCashbackStrategy;
        }
    }
}
