package com.example.notecode.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;

@Entity(
        tableName = "card_tag_cross_ref",
        primaryKeys = {"cardId", "tagId"},
        foreignKeys = {
                @ForeignKey(
                        entity = com.example.notecode.model.KnowledgeCard.class,
                        parentColumns = "id",
                        childColumns = "cardId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = com.example.notecode.model.Tag.class,
                        parentColumns = "id",
                        childColumns = "tagId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index("cardId"),
                @Index("tagId")
        }
)
public class CardTagCrossRef {
    private long cardId;
    private long tagId;

    public CardTagCrossRef() {}

    @Ignore
    public CardTagCrossRef(long cardId, long tagId) {
        this.cardId = cardId;
        this.tagId = tagId;
    }

    public long getCardId() {
        return cardId;
    }

    public void setCardId(long cardId) {
        this.cardId = cardId;
    }

    public long getTagId() {
        return tagId;
    }

    public void setTagId(long tagId) {
        this.tagId = tagId;
    }
}
