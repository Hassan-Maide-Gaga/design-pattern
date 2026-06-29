package com.badwallet.api.service.factory;

import com.badwallet.api.model.entity.Transaction;
import com.badwallet.api.model.entity.Wallet;
import com.badwallet.api.model.enums.TransactionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class TransactionFactory {

    public Transaction createDeposit(Wallet wallet, BigDecimal amount, String description) {
        return Transaction.builder()
                .type(TransactionType.DEPOSIT)
                .wallet(wallet)
                .amount(amount)
                .fee(BigDecimal.ZERO)
                .description(description != null ? description : "Dépôt effectué")
                .build();
    }

    public Transaction createWithdrawal(Wallet wallet, BigDecimal amount, BigDecimal fee, String description) {
        return Transaction.builder()
                .type(TransactionType.WITHDRAWAL)
                .wallet(wallet)
                .amount(amount)
                .fee(fee)
                .description(description != null ? description : "Retrait effectué")
                .build();
    }

    public Transaction createTransfer(Wallet sender, Wallet receiver, BigDecimal amount, String description) {
        return Transaction.builder()
                .type(TransactionType.TRANSFER)
                .wallet(sender)
                .amount(amount)
                .fee(BigDecimal.ZERO)
                .recipientPhone(receiver.getPhoneNumber())
                .description(description != null ? description : "Transfert vers " + receiver.getPhoneNumber())
                .build();
    }

    public Transaction createPayment(Wallet wallet, BigDecimal amount, String serviceName, String factureRef, String description) {
        return Transaction.builder()
                .type(TransactionType.PAYMENT)
                .wallet(wallet)
                .amount(amount)
                .fee(BigDecimal.ZERO)
                .serviceName(serviceName)
                .factureReference(factureRef)
                .description(description != null ? description : "Paiement " + serviceName)
                .build();
    }
}