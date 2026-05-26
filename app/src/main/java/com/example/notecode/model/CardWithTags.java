package com.example.notecode.model;

import androidx.room.Embedded;
import androidx.room.Junction;
import androidx.room.Relation;
import java.util.List;

public class CardWithTags {
    @Embedded
    private com.example.notecode.model.KnowledgeCard card;

    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = @Junction(
            value = CardTagCrossRef.class,
            parentColumn = "cardId",
            entityColumn = "tagId"
        )
    )
    private List<com.example.notecode.model.Tag> tags;

    public com.example.notecode.model.KnowledgeCard getCard() {
        return card;
    }

    public void setCard(com.example.notecode.model.KnowledgeCard card) {
        this.card = card;
    }

    public List<com.example.notecode.model.Tag> getTags() {
        return tags;
    }

    public void setTags(List<com.example.notecode.model.Tag> tags) {
        this.tags = tags;
    }
}
