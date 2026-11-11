package lab4.ru.fa.finance.service;

import lab4.ru.fa.finance.model.InsufficientFundsException;
import lab4.ru.fa.finance.model.InvalidTransactionException;
import lab4.ru.fa.finance.model.Wallet;

import java.math.BigDecimal;

public class WalletService {
    public void transfer(Wallet source, Wallet target, BigDecimal amount)
            throws InsufficientFundsException {
        if (source == null || target == null) {
            throw new InvalidTransactionException("Кошельки не должны быть null");
        }
        if (source == target) {
            throw new InvalidTransactionException("Нельзя переводить деньги в тот же кошелёк");
        }
        Wallet.validateAmount(amount);

        BigDecimal sourceBalance = source.getBalance();
        BigDecimal targetBalance = target.getBalance();

        if (sourceBalance.compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                    "Недостаточно средств в кошельке «" + source.getName() + "»");
        }

        source.withdraw(amount);
        try {
            target.deposit(amount);
        } catch (RuntimeException e) {
            source.deposit(amount);
            throw new InvalidTransactionException("Не удалось завершить перевод", e);
        }
    }
}
