package com.example.notecode.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;


import com.example.notecode.model.CardTagCrossRef;
import com.example.notecode.model.KnowledgeCard;
import com.example.notecode.model.Tag;

import java.util.List;

@Dao
public interface CardTagDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(CardTagCrossRef crossRef);

    @Delete
    void delete(CardTagCrossRef crossRef);

    @Query("DELETE FROM card_tag_cross_ref WHERE cardId = :cardId")
    void deleteAllTagsForCard(long cardId);

    @Query("DELETE FROM card_tag_cross_ref WHERE tagId = :tagId")
    void deleteAllCardsForTag(long tagId);

    @Query("SELECT t.* FROM tag t INNER JOIN card_tag_cross_ref ct ON t.id = ct.tagId WHERE ct.cardId = :cardId")
    List<Tag> getTagsForCard(long cardId);

    @Query("SELECT ct.cardId FROM card_tag_cross_ref ct WHERE ct.tagId = :tagId")
    List<Long> getCardIdsForTag(long tagId);

    @Query("SELECT COUNT(*) FROM card_tag_cross_ref WHERE cardId = :cardId")
    int getTagCountForCard(long cardId);

    @Query("SELECT EXISTS(SELECT 1 FROM card_tag_cross_ref WHERE cardId = :cardId AND tagId = :tagId)")
    boolean isTagAttachedToCard(long cardId, long tagId);
}
