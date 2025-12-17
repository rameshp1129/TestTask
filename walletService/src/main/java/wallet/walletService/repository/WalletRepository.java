package wallet.walletService.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;
import wallet.walletService.model.Wallet;
import wallet.walletService.model.WalletResponse;


//Concurrency handling: Using pessimistic locking ensures multiple concurrent requests to the same wallet serialize safely, preventing lost updates.
//We use PESSIMISTIC_WRITE to handle high concurrency, so multiple threads cannot update the same wallet at the same time.

public interface WalletRepository extends JpaRepository<Wallet, UUID> {
	  // Pessimistic lock for concurrent writes
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM Wallet w WHERE w.id = :id")
    Optional<Wallet> findByIdForUpdate(UUID id);
    Optional<Wallet> findById(UUID id);
}