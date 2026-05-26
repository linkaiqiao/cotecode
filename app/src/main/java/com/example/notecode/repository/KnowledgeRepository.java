package com.example.notecode.repository;

import android.app.Application;
import com.example.notecode.model.Tag;

import androidx.lifecycle.LiveData;

import com.example.notecode.dao.CardTagDao;
import com.example.notecode.dao.KnowledgeCardDao;
import com.example.notecode.dao.TagDao;
import com.example.notecode.database.AppDatabase;
import com.example.notecode.model.CardTagCrossRef;
import com.example.notecode.model.CardWithTags;
import com.example.notecode.model.KnowledgeCard;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class KnowledgeRepository {

    private final KnowledgeCardDao cardDao;
    private final TagDao tagDao;
    private final CardTagDao cardTagDao;
    private final LiveData<List<KnowledgeCard>> allCards;
    private final LiveData<List<KnowledgeCard>> cardsForReview;
    private final LiveData<List<KnowledgeCard>> archivedCards;
    private final LiveData<List<Tag>> allTags;
    private final ExecutorService executorService;

    private static final long ONE_DAY = 24 * 60 * 60 * 1000L;//定义一天的毫秒数常量

    public KnowledgeRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        cardDao = database.knowledgeCardDao();
        tagDao = database.tagDao();
        cardTagDao = database.cardTagDao();
        allCards = cardDao.getActiveCards();
        archivedCards = cardDao.getArchivedCards();
        cardsForReview = cardDao.getCardsForReview(System.currentTimeMillis());
        allTags = tagDao.getAllTags();
        executorService = Executors.newFixedThreadPool(4);
    }

    public LiveData<List<KnowledgeCard>> getAllCards() {
        return allCards;
    }

    public LiveData<List<KnowledgeCard>> getArchivedCards() {
        return archivedCards;
    }

    public LiveData<List<KnowledgeCard>> getCardsForTag(long tagId) {
        return cardDao.getCardsForTag(tagId);
    }

    public LiveData<List<KnowledgeCard>> getCardsForReview() {
        return cardsForReview;
    }

    public LiveData<List<Tag>> getAllTags() {
        return allTags;
    }

    public LiveData<List<KnowledgeCard>> searchCards(String keyword) {
        return cardDao.searchCards(keyword);
    }

    public LiveData<List<KnowledgeCard>> getCardsByType(int type) {
        return cardDao.getCardsByType(type);
    }

    public LiveData<List<CardWithTags>> getAllCardsWithTags() {
        return cardDao.getAllCardsWithTags();
    }

    public LiveData<Integer> getActiveCardCount() {
        return cardDao.getActiveCardCount();
    }

    public LiveData<Integer> getReviewCount() {
        return cardDao.getReviewCount(System.currentTimeMillis());
    }

    public LiveData<List<Tag>> getPopularTags() {
        return tagDao.getPopularTags();
    }

    public LiveData<List<Tag>> searchTags(String keyword) {
        return tagDao.searchTags(keyword);
    }

    public void insert(KnowledgeCard card, OnCompleteListener<Long> listener) {
        executorService.execute(() -> {
            long id = cardDao.insert(card);
            if (listener != null) {
                listener.onComplete(id);
            }
        });
    }

    public void insertAll(List<KnowledgeCard> cards, OnCompleteListener<Integer> listener) {
        executorService.execute(() -> {
            List<String> existingTitles = cardDao.getAllTitles();
            int addedCount = 0;
            for (KnowledgeCard card : cards) {
                if (existingTitles == null || !existingTitles.contains(card.getTitle())) {
                    cardDao.insert(card);
                    addedCount++;
                }
            }
            final int finalCount = addedCount;
            if (listener != null) {
                listener.onComplete(finalCount);
            }
        });
    }

    public void update(KnowledgeCard card, OnCompleteListener<Void> listener) {
        executorService.execute(() -> {
            card.setUpdateTime(System.currentTimeMillis());
            cardDao.update(card);
            if (listener != null) {
                listener.onComplete(null);
            }
        });
    }

    public void delete(KnowledgeCard card, OnCompleteListener<Void> listener) {
        executorService.execute(() -> {
            cardDao.delete(card);
            if (listener != null) {
                listener.onComplete(null);
            }
        });
    }

    public void deleteById(long cardId, OnCompleteListener<Void> listener) {
        executorService.execute(() -> {
            cardDao.deleteById(cardId);
            if (listener != null) {
                listener.onComplete(null);
            }
        });
    }

    public void archiveCard(long cardId, boolean archived, OnCompleteListener<Void> listener) {
        executorService.execute(() -> {
            cardDao.updateArchiveStatus(cardId, archived, System.currentTimeMillis());
            if (listener != null) {
                listener.onComplete(null);
            }
        });
    }

    public void reviewCard(long cardId, int masteryLevel, OnCompleteListener<Void> listener) {
        executorService.execute(() -> {
            long nextReviewTime = calculateNextReviewTime(masteryLevel);
            cardDao.updateReviewStatus(cardId, masteryLevel, nextReviewTime, System.currentTimeMillis());
            if (listener != null) {
                listener.onComplete(null);
            }
        });
    }

    private long calculateNextReviewTime(int masteryLevel) {
        long currentTime = System.currentTimeMillis();
        switch (masteryLevel) {
            case 1: return currentTime + ONE_DAY;
            case 2: return currentTime + 3 * ONE_DAY;
            case 3: return currentTime + 7 * ONE_DAY;
            case 4: return currentTime + 30 * ONE_DAY;
            case 5: return currentTime + 90 * ONE_DAY;
            default: return currentTime + ONE_DAY;
        }
    }

    public void insertTag(Tag tag, OnCompleteListener<Long> listener) {
        executorService.execute(() -> {
            long id = tagDao.insert(tag);
            if (listener != null) {
                listener.onComplete(id);
            }
        });
    }

    public void deleteTag(Tag tag, OnCompleteListener<Void> listener) {
        executorService.execute(() -> {
            tagDao.delete(tag);
            if (listener != null) {
                listener.onComplete(null);
            }
        });
    }

    public void addTagToCard(Long cardId, Long tagId, OnCompleteListener<Void> listener) {
        executorService.execute(() -> {
            cardTagDao.insert(new CardTagCrossRef(cardId, tagId));
            tagDao.incrementUsageCount(tagId);
            if (listener != null) {
                listener.onComplete(null);
            }
        });
    }

    public void removeTagFromCard(long cardId, long tagId, OnCompleteListener<Void> listener) {
        executorService.execute(() -> {
            cardTagDao.delete(new CardTagCrossRef(cardId, tagId));
            tagDao.decrementUsageCount(tagId);
            if (listener != null) {
                listener.onComplete(null);
            }
        });
    }

    public void getCardById(long cardId, OnCompleteListener<KnowledgeCard> listener) {
        executorService.execute(() -> {
            KnowledgeCard card = cardDao.getCardById(cardId);
            if (listener != null) {
                listener.onComplete(card);
            }
        });
    }

    public void getTagsForCard(long cardId, OnCompleteListener<List<Tag>> listener) {
        executorService.execute(() -> {
            List<Tag> tags = cardTagDao.getTagsForCard(cardId);
            if (listener != null) {
                listener.onComplete(tags);
            }
        });
    }

    public List<Tag> getTagsForCardSync(long cardId) {
        return cardTagDao.getTagsForCard(cardId);
    }

    public interface OnCompleteListener<T> {
        void onComplete(T result);
    }
}
