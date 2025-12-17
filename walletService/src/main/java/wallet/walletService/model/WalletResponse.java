package wallet.walletService.model;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@NoArgsConstructor//public default (no-argument) constructor vs @RequiredArgsConstructor for mandatory fields final and @NonNull
@AllArgsConstructor
public class WalletResponse {
    @Id
    @Getter
    @Setter //not for final variables
    private UUID id;

    @Getter
    @Setter
    private BigDecimal balance;
	/*
	 * @Getter
	 * 
	 * @Setter
	 * 
	 * @Version private Long version;
	 */

}