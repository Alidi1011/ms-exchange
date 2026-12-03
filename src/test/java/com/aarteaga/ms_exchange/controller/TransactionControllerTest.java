package com.aarteaga.ms_exchange.controller;

import com.aarteaga.ms_exchange.model.Transaction;
import com.aarteaga.ms_exchange.service.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static com.aarteaga.ms_exchange.security.Constants.HEADER_AUTHORIZACION_KEY;
import static com.aarteaga.ms_exchange.security.Constants.SUPER_SECRET_KEY;
import static com.aarteaga.ms_exchange.security.Constants.TOKEN_BEARER_PREFIX;
import static com.aarteaga.ms_exchange.security.Constants.getSigningKey;

@WebMvcTest(TransactionController.class)
@AutoConfigureMockMvc(addFilters = false)
class TransactionControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private TransactionService transactionService;

    @MockBean
    private HttpServletRequest request;

    ObjectMapper objectMapper;

    @BeforeEach
    void setUp(){
        objectMapper = new ObjectMapper();
    }

    @Test
    void findAll() throws Exception {
        //given
        List<Transaction> transactionList = new ArrayList<>();
        Transaction transaction = new Transaction();
        transaction.setUserId("76279570");
        transaction.setInitialAmount(50.0);
        transaction.setExchangeRate(3.76);
        transaction.setOriginCurrency("USD");
        transaction.setDestinyCurrency("PEN");
        transactionList.add(transaction);

        when(transactionService.findAll()).thenReturn(transactionList);

        //when
        mvc.perform(get("/transaction").contentType(MediaType.APPLICATION_JSON_UTF8))
                //then
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON_UTF8))
                .andExpect(jsonPath("$[0].exchangeRate").value(3.76))
                .andExpect(jsonPath("$[0].originCurrency").value("USD"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(content().json(objectMapper.writeValueAsString(transactionList)));

        verify(transactionService).findAll();

    }

    @Test
    void deleteById() throws Exception {
        mvc.perform(delete("/transaction/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(transactionService).deleteById(1L);
    }

    @Test
    void createSetsUserFromJwtAndReturnsTransaction() throws Exception {
        Transaction transaction = new Transaction();
        transaction.setInitialAmount(50.0);
        transaction.setOriginCurrency("USD");
        transaction.setDestinyCurrency("PEN");

        when(transactionService.create(org.mockito.ArgumentMatchers.any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        String token = Jwts.builder()
                .setSubject("76279570")
                .signWith(getSigningKey(SUPER_SECRET_KEY))
                .compact();

        mvc.perform(post("/transaction")
                        .header(HEADER_AUTHORIZACION_KEY, TOKEN_BEARER_PREFIX + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(transaction)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value("76279570"))
                .andExpect(jsonPath("$.originCurrency").value("USD"));

        verify(transactionService).create(org.mockito.ArgumentMatchers.argThat(
                created -> "76279570".equals(created.getUserId())));
    }
}