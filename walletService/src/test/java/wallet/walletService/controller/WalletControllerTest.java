package wallet.walletService.controller;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import wallet.walletService.model.Wallet;
import wallet.walletService.repository.WalletRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
class WalletControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WalletRepository walletRepository;
    @Test
    void testDepositAndWithdraw() throws Exception {
        UUID walletId = UUID.randomUUID();
        String depositJson = "{"
                + "\"walletId\": \"" + walletId + "\", "
                + "\"operationType\": \"DEPOSIT\", "
                + "\"amount\": 1000.0"
                + "}";

        mockMvc.perform(post("/api/v1/wallet")
                .contentType(MediaType.APPLICATION_JSON)
                .content(depositJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1000));

        String withdrawJson = "{"
                + "\"walletId\": \"" + walletId + "\", "
                + "\"operationType\": \"WITHDRAW\", "
                + "\"amount\": 500"
                + "}";

        mockMvc.perform(post("/api/v1/wallet")
                .contentType(MediaType.APPLICATION_JSON)
                
                .content(withdrawJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(500.0));
    }
    @Test
    void testGetWalletBalance() throws Exception {
        // Arrange: create wallet
        UUID id = UUID.randomUUID();
        BigDecimal balance = new BigDecimal("750.50");

        walletRepository.save(new Wallet(id, balance));

        // Act + Assert
        mockMvc.perform(get("/api/v1/wallets/{walletId}", id)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.balance").value(750.50));
    }
    @Test
    void testConcurrentDepositsAndWithdrawals() throws Exception {
    	 UUID walletId = UUID.randomUUID();
        int threads = 100; // Simulate 100 concurrent requests
        
     // Pre-create wallet
      
        Wallet wallet = new Wallet(walletId, BigDecimal.ZERO);
        walletRepository.save(wallet);
        ExecutorService executor = Executors.newFixedThreadPool(threads);

        // Each thread will deposit 10
        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                try {
                    String depositJson = "{"
                            + "\"walletId\": \"" + walletId + "\", "
                            + "\"operationType\": \"DEPOSIT\", "
                            + "\"amount\": 10"
                            + "}";
                    mockMvc.perform(post("/api/v1/wallet")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(depositJson))
                            .andExpect(status().isOk());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);

        // Validate final balance
        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"
                                + "\"walletId\": \"" + walletId + "\", "
                                + "\"operationType\": \"WITHDRAW\", "
                                + "\"amount\": 500"
                                + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(threads * 10 - 500));
    }
    
    
    
    @Test
    void testGetBalanceNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/wallets/" + UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Wallet not found"));
    }
}

