package com.example.notecode.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;


import com.example.notecode.model.CardWithTags;
import com.example.notecode.model.KnowledgeCard;

import java.util.List;

@Dao
public interface KnowledgeCardDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(KnowledgeCard card);

    @Update
    void update(KnowledgeCard card);

    @Delete
    void delete(KnowledgeCard card);

    @Query("DELETE FROM knowledge_card WHERE id = :cardId")
    void deleteById(long cardId);

    @Query("SELECT * FROM knowledge_card WHERE id = :id")
    KnowledgeCard getCardById(long id);

    @Query("SELECT * FROM knowledge_card ORDER BY updateTime DESC")
    LiveData<List<KnowledgeCard>> getAllCards();

    @Query("SELECT * FROM knowledge_card WHERE isArchived = 0 ORDER BY updateTime DESC")
    LiveData<List<KnowledgeCard>> getActiveCards();

    @Query("SELECT * FROM knowledge_card WHERE isArchived = 1 ORDER BY updateTime DESC")
    LiveData<List<KnowledgeCard>> getArchivedCards();

    @Query("SELECT * FROM knowledge_card WHERE nextReviewTime <= :currentTime AND isArchived = 0 ORDER BY nextReviewTime ASC")
    LiveData<List<KnowledgeCard>> getCardsForReview(long currentTime);

    @Query("SELECT * FROM knowledge_card WHERE type = :type AND isArchived = 0 ORDER BY updateTime DESC")
    LiveData<List<KnowledgeCard>> getCardsByType(int type);

    @Query("SELECT * FROM knowledge_card WHERE (title LIKE '%' || :keyword || '%' OR content LIKE '%' || :keyword || '%') AND isArchived = 0 ORDER BY updateTime DESC")
    LiveData<List<KnowledgeCard>> searchCards(String keyword);

    @Query("SELECT * FROM knowledge_card WHERE isArchived = 0 ORDER BY createTime DESC LIMIT :limit")
    List<KnowledgeCard> getRecentCards(int limit);

    @Query("SELECT title FROM knowledge_card")
    List<String> getAllTitles();

    @Query("SELECT kc.* FROM knowledge_card kc INNER JOIN card_tag_cross_ref ct ON kc.id = ct.cardId WHERE ct.tagId = :tagId AND kc.isArchived = 0 ORDER BY kc.updateTime DESC")
    LiveData<List<KnowledgeCard>> getCardsForTag(long tagId);

    @Transaction
    @Query("SELECT * FROM knowledge_card WHERE id = :cardId")
    CardWithTags getCardWithTags(long cardId);

    @Transaction
    @Query("SELECT * FROM knowledge_card WHERE isArchived = 0 ORDER BY updateTime DESC")
    LiveData<List<CardWithTags>> getAllCardsWithTags();

    @Query("SELECT COUNT(*) FROM knowledge_card WHERE isArchived = 0")
    LiveData<Integer> getActiveCardCount();

    @Query("SELECT COUNT(*) FROM knowledge_card WHERE isArchived = 0 AND nextReviewTime <= :currentTime")
    LiveData<Integer> getReviewCount(long currentTime);

    @Query("UPDATE knowledge_card SET masteryLevel = :level, nextReviewTime = :nextReviewTime, reviewCount = reviewCount + 1, updateTime = :updateTime WHERE id = :cardId")
    void updateReviewStatus(long cardId, int level, long nextReviewTime, long updateTime);

    @Query("UPDATE knowledge_card SET isArchived = :archived, updateTime = :updateTime WHERE id = :cardId")
    void updateArchiveStatus(long cardId, boolean archived, long updateTime);
}
