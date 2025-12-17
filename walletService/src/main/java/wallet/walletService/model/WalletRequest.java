package wallet.walletService.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
public class WalletRequest {
	
	@NotNull
	@Getter
    @Setter
    private UUID walletId;

    @NotNull
    @Getter
    @Setter
    private OperationType operationType;
    
    @Getter
    @Setter
    @Positive
    private BigDecimal amount;

    
   
}