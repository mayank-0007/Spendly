package com.spendly;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;

@Dao
public interface CategoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Category category);

    @Query("DELETE FROM category WHERE id = :id")
    void deleteById(int id);

    @Query("DELETE FROM category")
    void deleteAll();

    @Query("SELECT * FROM category ORDER BY name ASC")
    List<Category> getAllCategories();

    @Query("SELECT * FROM category WHERE type = :type ORDER BY name ASC")
    List<Category> getCategoriesByType(String type);

    @Query("SELECT * FROM category WHERE id = :id")
    Category getCategoryById(int id);

    @Query("UPDATE category SET name = :name, resId = :resId, type = :type WHERE id = :id")
    void updateCategory(int id, String name, int resId, String type);
}
