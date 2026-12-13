package com.spendly;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface RecurringBillDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(RecurringBill recurringBill);

    @Update
    void update(RecurringBill recurringBill);

    @Query("DELETE FROM recurring_bill WHERE id = :id")
    void deleteById(int id);

    @Query("DELETE FROM recurring_bill")
    void deleteAll();

    @Query("SELECT * FROM recurring_bill ORDER BY isPaid ASC, dueDate ASC")
    List<RecurringBill> getAllBills();

    @Query("SELECT * FROM recurring_bill WHERE isPaid = 0 ORDER BY dueDate ASC")
    List<RecurringBill> getUnpaidBills();

    @Query("SELECT * FROM recurring_bill WHERE id = :id")
    RecurringBill getBillById(int id);

    @Query("UPDATE recurring_bill SET isPaid = :isPaid WHERE id = :id")
    void markBillAsPaid(int id, boolean isPaid);

    @Query("SELECT * FROM recurring_bill WHERE frequency = :frequency ORDER BY dueDate ASC")
    List<RecurringBill> getBillsByFrequency(int frequency);

    @Query("SELECT * FROM recurring_bill WHERE dueDate >= :startDate AND dueDate <= :endDate ORDER BY dueDate ASC")
    List<RecurringBill> getBillsInDateRange(long startDate, long endDate);
}
