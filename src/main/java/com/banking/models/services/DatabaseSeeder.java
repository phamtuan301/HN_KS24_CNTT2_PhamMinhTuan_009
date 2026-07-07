package com.banking.models.services;

import com.banking.models.constant.CardStatus;
import com.banking.models.constant.CardType;
import com.banking.models.entities.CreditCard;
import com.banking.models.repositories.CreditCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DatabaseSeeder implements CommandLineRunner {

    private final CreditCardRepository creditCardRepository;

    @Override
    public void run(String... args) throws Exception {
        if (creditCardRepository.count() == 0) {
            // Seed Active Standard Card (ID 1)
            creditCardRepository.save(CreditCard.builder()
                    .cardNumber("1111-2222-3333-4444")
                    .cardType(CardType.STANDARD)
                    .status(CardStatus.ACTIVE)
                    .rewardPoint(BigDecimal.ZERO)
                    .build());

            // Seed Active Platinum Card (ID 2)
            creditCardRepository.save(CreditCard.builder()
                    .cardNumber("5555-6666-7777-8888")
                    .cardType(CardType.PLATINUM)
                    .status(CardStatus.ACTIVE)
                    .rewardPoint(BigDecimal.ZERO)
                    .build());

            // Seed Inactive Standard Card (ID 3)
            creditCardRepository.save(CreditCard.builder()
                    .cardNumber("9999-0000-1111-2222")
                    .cardType(CardType.STANDARD)
                    .status(CardStatus.INACTIVE)
                    .rewardPoint(BigDecimal.ZERO)
                    .build());

            // Seed Inactive Platinum Card (ID 4)
            creditCardRepository.save(CreditCard.builder()
                    .cardNumber("4444-3333-2222-1111")
                    .cardType(CardType.PLATINUM)
                    .status(CardStatus.INACTIVE)
                    .rewardPoint(BigDecimal.ZERO)
                    .build());

            System.out.println("--- CoreBanking: Database seeded with Credit Cards successfully! ---");
        }
    }
}
