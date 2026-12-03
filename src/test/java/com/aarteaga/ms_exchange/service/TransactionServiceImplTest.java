package com.aarteaga.ms_exchange.service;

import com.aarteaga.ms_exchange.client.ExchangeRateClient;
import com.aarteaga.ms_exchange.exception.ExchangeRateServiceException;
import com.aarteaga.ms_exchange.exception.TransactionNotFoundException;
import com.aarteaga.ms_exchange.model.Exchange;
import com.aarteaga.ms_exchange.model.Transaction;
import com.aarteaga.ms_exchange.repository.TransactionRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private ExchangeRateClient exchangeRateClient;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    @Test
    void findAllReturnsRepositoryTransactions() {
        Transaction transaction = new Transaction();
        when(transactionRepository.findAll()).thenReturn(List.of(transaction));

        List<Transaction> result = transactionService.findAll();

        assertEquals(1, result.size());
        assertSame(transaction, result.get(0));
    }

    @Test
    void findByIdReturnsRepositoryTransaction() {
        Transaction transaction = new Transaction();
        when(transactionRepository.findById(7L)).thenReturn(Optional.of(transaction));

        Transaction result = transactionService.findById(7L);

        assertSame(transaction, result);
        verify(transactionRepository).findById(7L);
    }

    @Test
    void findByIdThrowsWhenTransactionDoesNotExist() {
        when(transactionRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(TransactionNotFoundException.class, () -> transactionService.findById(999L));
    }

    @Test
    void deleteByIdDelegatesToRepository() {
        when(transactionRepository.existsById(7L)).thenReturn(true);

        transactionService.deleteById(7L);

        verify(transactionRepository).deleteById(7L);
    }

    @Test
    void deleteByIdThrowsWhenTransactionDoesNotExist() {
        when(transactionRepository.existsById(999L)).thenReturn(false);

        assertThrows(TransactionNotFoundException.class, () -> transactionService.deleteById(999L));
    }

    @Test
    void createCalculatesAndSavesTransaction() throws JsonProcessingException {
        Transaction transaction = new Transaction();
        transaction.setOriginCurrency("USD");
        transaction.setDestinyCurrency("PEN");
        transaction.setInitialAmount(100.0);

        Exchange exchange = new Exchange();
        exchange.setRates(Map.of("PEN", 3.75));
        when(exchangeRateClient.getExchangeByCurrency("USD")).thenReturn(exchange);
        when(transactionRepository.save(transaction)).thenReturn(transaction);

        Transaction result = transactionService.create(transaction);

        assertSame(transaction, result);
        assertEquals(375.0, result.getFinalAmount());
        assertEquals(3.75, result.getExchangeRate());
        assertEquals(java.time.LocalDateTime.class, result.getTransactionDate().getClass());
        verify(transactionRepository).save(transaction);
    }

    @Test
    void createTranslatesFeignFailure() {
        Transaction transaction = new Transaction();
        transaction.setOriginCurrency("USD");

        when(exchangeRateClient.getExchangeByCurrency("USD"))
                .thenThrow(org.mockito.Mockito.mock(FeignException.class));

        ExchangeRateServiceException exception = assertThrows(
                ExchangeRateServiceException.class,
                () -> transactionService.create(transaction));

        assertEquals("The exchange rate service is unavailable", exception.getMessage());
    }
}
