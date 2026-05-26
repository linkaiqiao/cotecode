package com.example.notecode.review;

import android.os.Bundle;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.view.GestureDetectorCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.example.notecode.R;
import com.example.notecode.adapter.KnowledgeCardAdapter;
import com.example.notecode.model.KnowledgeCard;
import com.example.notecode.model.Tag;
import com.example.notecode.viewmodel.KnowledgeViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ReviewFragment extends Fragment {

    private static final String ARG_CATEGORY_ID = "category_id";
    private static final String ARG_CATEGORY_NAME = "category_name";

    private KnowledgeViewModel viewModel;
    private KnowledgeCardAdapter adapter;
    private GestureDetectorCompat gestureDetector;

    private RecyclerView rvReviewList;
    private View emptyView;
    private View reviewPanel;
    private TextView tvReviewTitle;
    private TextView tvReviewContent;
    private TextView tvReviewAnswer;
    private TextView tvCardCount;
    private TextView tvSwipeHint;
    private Button btnShowAnswer;
    private MaterialButton btnHideAnswer;
    private LinearLayout masteryButtonsContainer;
    private MaterialButton[] btnMasteryButtons;
    private Spinner spinnerCategory;

    private Long selectedCategoryId;
    private String selectedCategoryName;
    private List<KnowledgeCard> allCards;
    private List<KnowledgeCard> reviewCards;
    private List<Tag> tags;
    private int currentIndex = 0;
    private boolean isAnswerShown = false;

    public static ReviewFragment newInstance(Long categoryId, String categoryName) {
        ReviewFragment fragment = new ReviewFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_CATEGORY_ID, categoryId != null ? categoryId : -1);
        args.putString(ARG_CATEGORY_NAME, categoryName);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_review, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            long categoryId = getArguments().getLong(ARG_CATEGORY_ID, -1);
            selectedCategoryId = categoryId == -1 ? null : categoryId;
            selectedCategoryName = getArguments().getString(ARG_CATEGORY_NAME);
        }

        initViews(view);
        setupGestureDetector();
        setupViewModel();
        setupRecyclerView();
        setupReviewPanel();
        observeData();
    }

    private void initViews(View view) {
        rvReviewList = view.findViewById(R.id.rv_review_list);
        emptyView = view.findViewById(R.id.empty_view);
        reviewPanel = view.findViewById(R.id.review_panel);
        tvReviewTitle = view.findViewById(R.id.tv_review_title);
        tvReviewContent = view.findViewById(R.id.tv_review_content);
        tvReviewAnswer = view.findViewById(R.id.tv_review_answer);
        tvCardCount = view.findViewById(R.id.tv_card_count);
        tvSwipeHint = view.findViewById(R.id.tv_swipe_hint);
        btnShowAnswer = view.findViewById(R.id.btn_show_answer);
        btnHideAnswer = view.findViewById(R.id.btn_hide_answer);
        masteryButtonsContainer = view.findViewById(R.id.mastery_buttons_container);
        spinnerCategory = view.findViewById(R.id.spinner_category);

        btnMasteryButtons = new MaterialButton[5];
        btnMasteryButtons[0] = view.findViewById(R.id.btn_level_1);
        btnMasteryButtons[1] = view.findViewById(R.id.btn_level_2);
        btnMasteryButtons[2] = view.findViewById(R.id.btn_level_3);
        btnMasteryButtons[3] = view.findViewById(R.id.btn_level_4);
        btnMasteryButtons[4] = view.findViewById(R.id.btn_level_5);
    }

    private void setupGestureDetector() {
        gestureDetector = new GestureDetectorCompat(requireContext(), new GestureDetector.SimpleOnGestureListener() {
            private static final int SWIPE_THRESHOLD = 100;
            private static final int SWIPE_VELOCITY_THRESHOLD = 100;

            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (reviewPanel == null || reviewPanel.getVisibility() != View.VISIBLE) {
                    return false;
                }

                if (reviewCards == null || reviewCards.isEmpty()) {
                    return false;
                }

                float diffX = e2.getX() - e1.getX();
                float diffY = e2.getY() - e1.getY();

                if (Math.abs(diffX) > Math.abs(diffY) && Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                    if (diffX > 0) {
                        goToPreviousCard();
                    } else {
                        moveToNextCard();
                    }
                    return true;
                }
                return false;
            }
        });
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(requireActivity()).get(KnowledgeViewModel.class);
    }

    private void setupRecyclerView() {
        adapter = new KnowledgeCardAdapter();
        rvReviewList.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvReviewList.setAdapter(adapter);

        adapter.setOnCardClickListener((card, position) -> {
            showReviewDialog(card);
        });
    }

    private void setupReviewPanel() {
        reviewPanel.setClickable(true);
        reviewPanel.setFocusable(true);

        View.OnTouchListener swipeTouchListener = (v, event) -> {
            if (gestureDetector != null) {
                return gestureDetector.onTouchEvent(event);
            }
            return false;
        };

        reviewPanel.setOnTouchListener(swipeTouchListener);

        btnShowAnswer.setOnClickListener(v -> {
            showAnswer();
        });

        btnHideAnswer.setOnClickListener(v -> {
            hideAnswer();
        });

        for (int i = 0; i < btnMasteryButtons.length; i++) {
            final int level = i + 1;
            btnMasteryButtons[i].setOnClickListener(v -> {
                if (reviewCards != null && currentIndex < reviewCards.size()) {
                    viewModel.reviewCard(reviewCards.get(currentIndex).getId(), level);
                    moveToNextCard();
                }
            });
        }
    }

    private void showAnswer() {
        isAnswerShown = true;
        tvReviewAnswer.setVisibility(View.VISIBLE);
        btnShowAnswer.setVisibility(View.GONE);
        btnHideAnswer.setVisibility(View.VISIBLE);
        masteryButtonsContainer.setVisibility(View.VISIBLE);
    }

    private void hideAnswer() {
        isAnswerShown = false;
        tvReviewAnswer.setVisibility(View.GONE);
        btnShowAnswer.setVisibility(View.VISIBLE);
        btnHideAnswer.setVisibility(View.GONE);
        masteryButtonsContainer.setVisibility(View.GONE);
    }

    private void observeData() {
        if (selectedCategoryId != null) {
            viewModel.getCardsForTag(selectedCategoryId).observe(getViewLifecycleOwner(), cards -> {
                if (cards == null || cards.isEmpty()) {
                    emptyView.setVisibility(View.VISIBLE);
                    rvReviewList.setVisibility(View.GONE);
                    reviewPanel.setVisibility(View.GONE);
                    reviewCards = new ArrayList<>();
                } else {
                    emptyView.setVisibility(View.GONE);
                    rvReviewList.setVisibility(View.VISIBLE);
                    reviewCards = cards;
                    Collections.shuffle(reviewCards);
                    currentIndex = 0;
                    showCurrentCard();
                }
            });
        } else {
            viewModel.getAllCards().observe(getViewLifecycleOwner(), cards -> {
                if (cards == null || cards.isEmpty()) {
                    emptyView.setVisibility(View.VISIBLE);
                    rvReviewList.setVisibility(View.GONE);
                    reviewPanel.setVisibility(View.GONE);
                    allCards = new ArrayList<>();
                } else {
                    emptyView.setVisibility(View.GONE);
                    rvReviewList.setVisibility(View.VISIBLE);
                    allCards = cards;
                    filterCardsByCategory();
                }
            });
        }

        viewModel.getAllTags().observe(getViewLifecycleOwner(), tagList -> {
            tags = tagList;
            if (selectedCategoryId == null) {
                setupCategorySpinner();
            }
        });
    }

    private void setupCategorySpinner() {
        if (tags == null || spinnerCategory == null) {
            return;
        }

        List<String> categoryNames = new ArrayList<>();
        categoryNames.add("全部");

        for (Tag tag : tags) {
            categoryNames.add(tag.getName());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                categoryNames
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterCardsByCategory();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void filterCardsByCategory() {
        if (allCards == null || allCards.isEmpty()) {
            return;
        }

        int selectedPosition = spinnerCategory.getSelectedItemPosition();
        if (selectedPosition <= 0) {
            reviewCards = new ArrayList<>(allCards);
        } else {
            reviewCards = new ArrayList<>();
        }

        if (reviewCards.isEmpty()) {
            Toast.makeText(requireContext(), "请通过顶部导航栏的复习按钮选择分类", Toast.LENGTH_SHORT).show();
        }

        Collections.shuffle(reviewCards);
        currentIndex = 0;
        showCurrentCard();
    }

    private void showCurrentCard() {
        if (reviewCards == null || reviewCards.isEmpty()) {
            return;
        }

        if (currentIndex >= reviewCards.size()) {
            currentIndex = 0;
        }

        KnowledgeCard card = reviewCards.get(currentIndex);
        tvReviewTitle.setText(card.getTitle());
        tvReviewContent.setText(card.getContent());
        tvReviewAnswer.setText(card.getAnswer() != null ? card.getAnswer() : "暂无答案");

        String countText = (currentIndex + 1) + " / " + reviewCards.size();
        tvCardCount.setText(countText);

        isAnswerShown = false;
        tvReviewAnswer.setVisibility(View.GONE);
        btnShowAnswer.setVisibility(View.VISIBLE);
        btnHideAnswer.setVisibility(View.GONE);
        masteryButtonsContainer.setVisibility(View.GONE);

        reviewPanel.setVisibility(View.VISIBLE);
    }

    private void moveToNextCard() {
        if (reviewCards == null || reviewCards.isEmpty()) {
            return;
        }

        currentIndex++;
        if (currentIndex >= reviewCards.size()) {
            Toast.makeText(requireContext(), "已经是最后一题了！", Toast.LENGTH_SHORT).show();
            currentIndex = reviewCards.size() - 1;
        } else {
            showCurrentCard();
        }
    }

    private void goToPreviousCard() {
        if (reviewCards == null || reviewCards.isEmpty()) {
            return;
        }

        currentIndex--;
        if (currentIndex < 0) {
            Toast.makeText(requireContext(), "已经是第一题了！", Toast.LENGTH_SHORT).show();
            currentIndex = 0;
        } else {
            showCurrentCard();
        }
    }

    private void showReviewDialog(KnowledgeCard card) {
        String[] options = {"复习此题", "查看答案", "删除"};

        new AlertDialog.Builder(requireContext())
                .setTitle(card.getTitle())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            int index = reviewCards.indexOf(card);
                            if (index >= 0) {
                                currentIndex = index;
                                showCurrentCard();
                            }
                            break;
                        case 1:
                            showAnswerOnly(card);
                            break;
                        case 2:
                            viewModel.delete(card);
                            Toast.makeText(requireContext(), "已删除", Toast.LENGTH_SHORT).show();
                            break;
                    }
                })
                .show();
    }

    private void showAnswerOnly(KnowledgeCard card) {
        new AlertDialog.Builder(requireContext())
                .setTitle(card.getTitle())
                .setMessage(card.getAnswer() != null ? card.getAnswer() : "暂无答案")
                .setPositiveButton("确定", null)
                .show();
    }
}
