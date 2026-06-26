package com.BankingApplication.mapper;

import com.BankingApplication.dto.transactionDtos.TransactionResponse;
import com.BankingApplication.entity.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TransactionMapper {
    @Mapping(
            source = "fromAccount.accountNumber",
            target = "fromAccount"
    )
    @Mapping(
            source = "toAccount.accountNumber",
            target = "toAccount"
    )
    TransactionResponse toResponse(Transaction transaction);
}
