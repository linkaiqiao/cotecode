package com.example.notecode.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;


//import com.example.codenote.model.KnowledgeCard;
//import com.example.codenote.model.Tag;
//import com.example.codenote.repository.KnowledgeRepository;

import com.example.notecode.model.KnowledgeCard;
import com.example.notecode.model.Tag;
import com.example.notecode.repository.KnowledgeRepository;

import java.util.List;

public class KnowledgeViewModel extends AndroidViewModel {

    private final KnowledgeRepository repository;  // 数据仓库
    private final LiveData<List<KnowledgeCard>> allCards;  // 所有卡片
    private final LiveData<List<KnowledgeCard>> cardsForReview;  // 待复习卡片
    private final LiveData<List<Tag>> allTags;  // 所有标签
    private final LiveData<List<Tag>> popularTags;  // 热门标签
    private final MediatorLiveData<List<KnowledgeCard>> searchResults;  // 搜索结果
    private final MutableLiveData<String> searchKeyword;  // 搜索关键词
    private final MutableLiveData<Tag> selectedTag;  // 选中标签
    private final MutableLiveData<Integer> selectedType;  // 选中类型

    public KnowledgeViewModel(@NonNull Application application) {
        super(application);
        repository = new KnowledgeRepository(application);
        allCards = repository.getAllCards();
        cardsForReview = repository.getCardsForReview();
        allTags = repository.getAllTags();
        popularTags = repository.getPopularTags();
        searchResults = new MediatorLiveData<>();
        searchKeyword = new MutableLiveData<>("");
        selectedTag = new MutableLiveData<>(null);
        selectedType = new MutableLiveData<>(-1);
    }

    public LiveData<List<KnowledgeCard>> getAllCards() {
        return allCards;
    }

    public LiveData<List<KnowledgeCard>> getArchivedCards() {
        return repository.getArchivedCards();
    }

    public LiveData<List<KnowledgeCard>> getCardsForTag(long tagId) {
        return repository.getCardsForTag(tagId);
    }

    public LiveData<List<KnowledgeCard>> getCardsForReview() {
        return cardsForReview;
    }

    public LiveData<List<Tag>> getAllTags() {
        return allTags;
    }

    public LiveData<List<Tag>> getPopularTags() {
        return popularTags;
    }

    public LiveData<List<KnowledgeCard>> getCardsByType(int type) {
        return repository.getCardsByType(type);
    }

    public LiveData<Integer> getActiveCardCount() {
        return repository.getActiveCardCount();
    }

    public LiveData<Integer> getReviewCount() {
        return repository.getReviewCount();
    }

    public LiveData<List<KnowledgeCard>> getSearchResults() {
        return searchResults;
    }

    public MutableLiveData<String> getSearchKeyword() {
        return searchKeyword;
    }

    public MutableLiveData<Tag> getSelectedTag() {
        return selectedTag;
    }

    public MutableLiveData<Integer> getSelectedType() {
        return selectedType;
    }

    public void search(String keyword) {
        searchKeyword.setValue(keyword);
        if (keyword == null || keyword.trim().isEmpty()) {
            searchResults.setValue(null);
        } else {
            LiveData<List<KnowledgeCard>> results = repository.searchCards(keyword.trim());
            searchResults.addSource(results, searchResults::setValue);
        }
    }

    public void clearSearch() {
        searchKeyword.setValue("");
        searchResults.setValue(null);
    }

    public void selectTag(Tag tag) {
        selectedTag.setValue(tag);
    }

    public void clearTagFilter() {
        selectedTag.setValue(null);
    }

    public void selectType(int type) {
        selectedType.setValue(type);
    }

    public void clearTypeFilter() {
        selectedType.setValue(-1);
    }

    public void insert(KnowledgeCard card) {
        repository.insert(card, null);
    }

    public void insert(KnowledgeCard card, KnowledgeRepository.OnCompleteListener<Long> listener) {
        repository.insert(card, listener);
    }

    public void insertAll(List<KnowledgeCard> cards, KnowledgeRepository.OnCompleteListener<Integer> listener) {
        repository.insertAll(cards, listener);
    }

    public void update(KnowledgeCard card) {
        repository.update(card, null);
    }

    public void delete(KnowledgeCard card) {
        repository.delete(card, null);
    }

    public void deleteById(long cardId) {
        repository.deleteById(cardId, null);
    }

    public void archiveCard(long cardId) {
        repository.archiveCard(cardId, true, null);
    }

    public void unarchiveCard(long cardId) {
        repository.archiveCard(cardId, false, null);
    }

    public void reviewCard(long cardId, int masteryLevel) {
        repository.reviewCard(cardId, masteryLevel, null);
    }

    public void insertTag(Tag tag) {
        repository.insertTag(tag, null);
    }

    public void insertTag(Tag tag, KnowledgeRepository.OnCompleteListener<Long> listener) {
        repository.insertTag(tag, listener);
    }

    public void deleteTag(Tag tag) {
        repository.deleteTag(tag, null);
    }

    public void addTagToCard(Long cardId, Long tagId) {
        if (cardId != null && tagId != null) {
            repository.addTagToCard(cardId, tagId, null);
        }
    }

    public void removeTagFromCard(long cardId, long tagId) {
        repository.removeTagFromCard(cardId, tagId, null);
    }

    public void getCardById(long cardId, KnowledgeRepository.OnCompleteListener<KnowledgeCard> listener) {
        repository.getCardById(cardId, listener);
    }

    public void getTagsForCard(long cardId, KnowledgeRepository.OnCompleteListener<List<Tag>> listener) {
        repository.getTagsForCard(cardId, listener);
    }

    public List<Tag> getTagsForCardSync(long cardId) {
        return repository.getTagsForCardSync(cardId);
    }
}
