package com.spendly;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Transaction transaction);

    @Update
    void update(Transaction transaction);

    @Query("DELETE FROM transactions WHERE id = :id")
    void deleteById(int id);

    @Query("DELETE FROM transactions WHERE categoryId = :categoryId")
    void deleteByCategory(int categoryId);

    @Query("DELETE FROM transactions")
    void deleteAll();

    @Query("SELECT * FROM transactions ORDER BY date DESC, id DESC")
    List<Transaction> getAllTransactions();

    @Query("SELECT * FROM transactions WHERE type = :type ORDER BY date DESC, id DESC")
    List<Transaction> getTransactionsByType(int type);

    @Query("SELECT * FROM transactions WHERE type = :type AND date >= :startDate AND date <= :endDate ORDER BY date DESC, id DESC")
    List<Transaction> getTransactionsInDateRange(int type, long startDate, long endDate);

    @Query("SELECT * FROM transactions WHERE title LIKE '%' || :keyword || '%' OR notes LIKE '%' || :keyword || '%' ORDER BY date DESC, id DESC")
    List<Transaction> searchTransactions(String keyword);

    @Query("SELECT COALESCE(SUM(amountPaise), 0) FROM transactions WHERE type = :type")
    long getTotalAmountByType(int type);

    @Query("SELECT COALESCE(SUM(amountPaise), 0) FROM transactions WHERE type = :type AND date >= :startDate AND date <= :endDate")
    long getTotalAmountByTypeInRange(int type, long startDate, long endDate);

    @Query("SELECT COALESCE(SUM(amountPaise), 0) FROM transactions WHERE type = :type AND categoryId = :categoryId AND date >= :startDate AND date <= :endDate")
    long getTotalAmountByCategoryInRange(int type, int categoryId, long startDate, long endDate);

    @Query("SELECT COUNT(*) FROM transactions WHERE type = :type")
    int countByType(int type);

    @Query("SELECT * FROM transactions WHERE id = :id")
    Transaction getTransactionById(int id);

    @Query("SELECT * FROM transactions WHERE date >= :startDate AND date <= :endDate ORDER BY date DESC, id DESC")
    List<Transaction> getTransactionsBetween(long startDate, long endDate);
}
