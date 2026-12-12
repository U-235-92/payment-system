package aq.project.mappers;

import aq.project.dto.ConfirmTransactionRequestDto;
import aq.project.dto.TransactionInfoResponseDto;
import aq.project.entities.Transaction;
import aq.project.kafka.events.DepositRequestEvent;
import aq.project.kafka.events.WithdrawalRequestEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

@Mapper
public interface TransactionMapper {

    TransactionMapper INSTANCE = Mappers.getMapper(TransactionMapper.class);

    @Mapping(target = "transactionId", source = "id")
    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "walletId", source = "walletId")
    @Mapping(target = "amount", source = "walletAmount")
    @Mapping(target = "currency", source = "currencyCode")
    @Mapping(target = "timestamp", expression = "java(toTimestamp())")
    DepositRequestEvent toDepositTransactionRequestEvent(Transaction transaction);

    @Mapping(target = "transactionId", source = "id")
    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "walletId", source = "walletId")
    @Mapping(target = "targetWalletId", source = "targetWalletId")
    @Mapping(target = "amount", source = "walletAmount")
    @Mapping(target = "currency", source = "currencyCode")
    @Mapping(target = "timestamp", expression = "java(toTimestamp())")
    WithdrawalRequestEvent toWithdrawalTransactionRequestEvent(Transaction transaction);

    default LocalDateTime toTimestamp() {
        return LocalDateTime.now();
    }

    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "walletId", source = "walletId")
    @Mapping(target = "targetWalletId", source = "targetWalletId")
    @Mapping(target = "operationId", source = "operationId")
    @Mapping(target = "walletAmount", ignore = true)
    @Mapping(target = "targetWalletAmount", ignore = true)
    @Mapping(target = "currencyCode", source = "currencyCode")
    @Mapping(target = "paymentType", source = "paymentType")
    @Mapping(target = "transactionStatus", ignore = true)
    @Mapping(target = "description", ignore = true)
    @Mapping(target = "fee", ignore = true)
    Transaction toTransaction(ConfirmTransactionRequestDto dto);

    @Mapping(target = "transactionId", source = "id")
    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "walletId", source = "walletId")
    @Mapping(target = "targetWalletId", source = "targetWalletId")
    @Mapping(target = "walletAmount", source = "walletAmount")
    @Mapping(target = "targetWalletAmount", source = "targetWalletAmount")
    @Mapping(target = "paymentType", source = "paymentType")
    @Mapping(target = "currencyCode", source = "currencyCode")
    TransactionInfoResponseDto toTransactionInfoResponseDto(Transaction transaction);
}
