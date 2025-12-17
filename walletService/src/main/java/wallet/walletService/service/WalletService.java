package wallet.walletService.service;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import wallet.walletService.model.WalletResponse;
import wallet.walletService.exception.InsufficientFundsException;
import wallet.walletService.exception.WalletNotFoundException;
import wallet.walletService.model.OperationType;
import wallet.walletService.model.Wallet;
import wallet.walletService.model.WalletRequest;

import wallet.walletService.repository.WalletRepository;

@Service
public class WalletService {

    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Transactional
    public WalletResponse processWalletOperation(WalletRequest request) {
    	Wallet wallet = walletRepository.findByIdForUpdate(request.getWalletId())
                .orElseGet(() -> {
                    // Create new wallet with zero balance
                    Wallet newWallet = new Wallet();
                    newWallet.setId(request.getWalletId());
                    newWallet.setBalance(BigDecimal.ZERO);
                    return walletRepository.save(newWallet);
                });

        BigDecimal amount = request.getAmount();

        if (OperationType.DEPOSIT== request.getOperationType()) {
            wallet.setBalance(wallet.getBalance().add(amount));
        } else if (OperationType.WITHDRAW==request.getOperationType()) {
            if (wallet.getBalance().compareTo(amount) < 0) {
                throw new InsufficientFundsException("Insufficient funds");
            }
            wallet.setBalance(wallet.getBalance().subtract(amount));
        } else {
            throw new IllegalArgumentException("Invalid operation type");
        }

        walletRepository.save(wallet);

        return new WalletResponse(wallet.getId(), wallet.getBalance());
    }

    @Transactional(readOnly = true)
    public WalletResponse getWallet(UUID walletId) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException("Wallet not found"));
        return new WalletResponse(wallet.getId(), wallet.getBalance());
    }
}