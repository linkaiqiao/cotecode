package com.example.notecode.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;


import com.example.notecode.model.Tag;

import java.util.List;

@Dao
public interface TagDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Tag tag);

    @Update
    void update(Tag tag);

    @Delete
    void delete(Tag tag);

    @Query("DELETE FROM tag WHERE id = :tagId")
    void deleteById(long tagId);

    @Query("SELECT * FROM tag WHERE id = :id")
    Tag getTagById(long id);

    @Query("SELECT * FROM tag WHERE name = :name LIMIT 1")
    Tag getTagByName(String name);

    @Query("SELECT * FROM tag ORDER BY usageCount DESC")
    LiveData<List<Tag>> getAllTags();

    @Query("SELECT * FROM tag ORDER BY usageCount DESC LIMIT 10")
    LiveData<List<Tag>> getPopularTags();

    @Query("SELECT * FROM tag WHERE name LIKE '%' || :keyword || '%' ORDER BY usageCount DESC")
    LiveData<List<Tag>> searchTags(String keyword);

    @Query("SELECT * FROM tag WHERE category = :category ORDER BY usageCount DESC")
    LiveData<List<Tag>> getTagsByCategory(String category);

    @Query("UPDATE tag SET usageCount = usageCount + 1 WHERE id = :tagId")
    void incrementUsageCount(long tagId);

    @Query("UPDATE tag SET usageCount = usageCount - 1 WHERE id = :tagId AND usageCount > 0")
    void decrementUsageCount(long tagId);

    @Query("SELECT COUNT(*) FROM tag")
    LiveData<Integer> getTagCount();
}
