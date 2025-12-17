package wallet.walletService.model;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "wallets")
public class Wallet {
	@Getter
	@Setter
    @Id
    private UUID id;
    @Getter
    @Setter
    @Column(nullable = false)
    private BigDecimal balance;



    public Wallet() {
    }

    public Wallet(UUID id, BigDecimal balance) {
        this.id = id;
        this.balance = balance;
    }

    // Getters & Setters
}