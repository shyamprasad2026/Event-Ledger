package com.example.account;

import com.example.account.dto.TransactionRequest;
import com.example.account.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AccountControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Test
    void shouldApplyAndQueryTransaction() throws Exception {
        String body = """
            {
              "eventId": "evt-100",
              "type": "CREDIT",
              "amount": 15.50,
              "currency": "USD",
              "eventTimestamp": "2026-05-15T14:02:11Z"
            }
            """;

        mockMvc.perform(post("/accounts/acct-1/transactions").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/accounts/acct-1/balance"))
            .andExpect(status().isOk());
    }
}
