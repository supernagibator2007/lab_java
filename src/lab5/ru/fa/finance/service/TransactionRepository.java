package lab5.ru.fa.finance.service;

import lab5.ru.fa.finance.model.Transaction;
import lab5.ru.fa.finance.repository.InMemoryRepository;

import java.util.UUID;

public class TransactionRepository extends InMemoryRepository<Transaction, UUID> {
}
