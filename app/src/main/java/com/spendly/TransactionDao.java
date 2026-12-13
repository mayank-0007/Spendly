package com.spendly;

import java.util.List;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

public interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Transaction transaction);

    @Query("DELETE FROM transaction WHERE id = :id")
    void deleteById(int id);

    @Query("DELETE FROM transaction WHERE categoryId = :categoryId")
    void deleteByCategory(int categoryId);

    @Query("SELECT * FROM transaction ORDER BY date DESC")
    List<Transaction> getAllTransactions();

    @Query("SELECT * FROM transaction WHERE type = :type ORDER BY date DESC")
    List<Transaction> getTransactionsByType(int type);

    @Query("SELECT * FROM transaction WHERE type = :type AND date >= :startDate AND date <= :endDate ORDER BY date DESC")
    List<Transaction> getTransactionsInDateRange(int type, long startDate, long endDate);

    @Query("SELECT * FROM transaction WHERE title LIKE :keyword ORDER BY date DESC")
    List<Transaction> searchTransactions(String keyword);

    @Query("SELECT SUM(amountPaise) FROM transaction WHERE type = :type")
    Long getTotalAmountByType(int type);

    @Query("SELECT COUNT(*) FROM transaction WHERE type = :type")
    int countByType(int type);

    @Query("SELECT * FROM transaction WHERE id = :id")
    Transaction getTransactionById(int id);

    @Query("SELECT * FROM transaction WHERE date >= :startDate AND date <= :endDate ORDER BY date DESC")
    List<Transaction> getTransactionsBetween(long startDate, long endDate);
}