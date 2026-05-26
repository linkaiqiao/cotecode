package com.example.notecode.home;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
//import android.widget.CardView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.example.notecode.R;
import com.example.notecode.adapter.KnowledgeCardAdapter;
import com.example.notecode.adapter.TagAdapter;
import com.example.notecode.editor.CardEditorActivity;
import com.example.notecode.model.KnowledgeCard;
import com.example.notecode.model.Tag;
import com.example.notecode.viewmodel.KnowledgeViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private KnowledgeViewModel viewModel;
    private KnowledgeCardAdapter cardAdapter;
    private TagAdapter tagAdapter;

    private RecyclerView rvCards;
    private LinearLayout categoryContainer;
    private RecyclerView rvTags;
    private EditText etSearch;
    private Spinner spinnerCategory;
    private View emptyView;
    private FloatingActionButton fabAdd;
    private android.widget.AdapterView.OnItemSelectedListener spinnerListener;

    private List<Tag> categoryList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupViewModel();
        setupRecyclerView();
        setupSearch();
        setupFab();

        // 先设置初始状态为分类展示
        categoryContainer.setVisibility(View.VISIBLE);
        rvCards.setVisibility(View.GONE);
        emptyView.setVisibility(View.GONE);

        setupCategorySpinner();
    }

    private void initViews(View view) {
        rvCards = view.findViewById(R.id.rv_cards);
        categoryContainer = view.findViewById(R.id.category_container);
        rvTags = view.findViewById(R.id.rv_tags);
        etSearch = view.findViewById(R.id.et_search);
        spinnerCategory = view.findViewById(R.id.spinner_category);
        emptyView = view.findViewById(R.id.empty_view);
        fabAdd = view.findViewById(R.id.fab_add);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(requireActivity()).get(KnowledgeViewModel.class);
    }

    private void setupRecyclerView() {
        cardAdapter = new KnowledgeCardAdapter();
        rvCards.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvCards.setAdapter(cardAdapter);

        cardAdapter.setOnCardClickListener((card, position) -> {
            Intent intent = new Intent(requireContext(), com.example.notecode.detail.CardDetailActivity.class);
            intent.putExtra(com.example.notecode.detail.CardDetailActivity.EXTRA_CARD_ID, card.getId());
            startActivity(intent);
        });

        cardAdapter.setOnCardLongClickListener((card, position) -> {
            showCardOptionsDialog(card);
        });

        tagAdapter = new TagAdapter();
        rvTags.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rvTags.setAdapter(tagAdapter);

        tagAdapter.setOnTagClickListener((tag, position) -> {
            Toast.makeText(requireContext(), "筛选标签: " + tag.getName(), Toast.LENGTH_SHORT).show();
        });
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String keyword = s.toString().trim();
                if (keyword.isEmpty()) {
                    viewModel.clearSearch();
                } else {
                    viewModel.search(keyword);
                }
            }
        });
    }

    private void setupCategorySpinner() {
        List<String> categoryNames = new ArrayList<>();
        categoryNames.add("全部");
        categoryNames.add("分类展示");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                categoryNames
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
        spinnerCategory.setSelection(1);

        android.widget.AdapterView.OnItemSelectedListener spinnerListener = new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                observeData();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        };
        spinnerCategory.setOnItemSelectedListener(spinnerListener);

        viewModel.getAllTags().observe(getViewLifecycleOwner(), tags -> {
            if (tags != null) {
                categoryList.clear();
                categoryList.addAll(tags);
            }
        });
    }

    private void setupFab() {
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), CardEditorActivity.class);
            startActivity(intent);
        });
    }

    private void observeData() {
        int selectedPosition = spinnerCategory.getSelectedItemPosition();

        if (selectedPosition == 1) {
            categoryContainer.setVisibility(View.VISIBLE);
            rvCards.setVisibility(View.GONE);
            emptyView.setVisibility(View.GONE);
            viewModel.getAllTags().observe(getViewLifecycleOwner(), tags -> {
                if (tags != null && !tags.isEmpty()) {
                    showCategoryFolders(tags);
                } else {
                    emptyView.setVisibility(View.VISIBLE);
                }
            });
        } else {
            categoryContainer.setVisibility(View.GONE);
            rvCards.setVisibility(View.VISIBLE);
            viewModel.getAllCards().observe(getViewLifecycleOwner(), cards -> {
                cardAdapter.submitList(cards);
                emptyView.setVisibility(cards == null || cards.isEmpty() ? View.VISIBLE : View.GONE);
            });
        }

        viewModel.getSearchResults().observe(getViewLifecycleOwner(), results -> {
            if (results != null) {
                categoryContainer.setVisibility(View.GONE);
                rvCards.setVisibility(View.VISIBLE);
                cardAdapter.submitList(results);
                emptyView.setVisibility(results.isEmpty() ? View.VISIBLE : View.GONE);
            }
        });
    }

    private void showCategoryFolders(List<Tag> tags) {
        categoryContainer.removeAllViews();

        ScrollView scrollView = new ScrollView(requireContext());
        scrollView.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT
        ));
        scrollView.setFillViewport(false);

        LinearLayout mainLayout = new LinearLayout(requireContext());
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(48, 32, 48, 100);

        TextView title = new TextView(requireContext());
        title.setText("📂 选择分类");
        title.setTextSize(24);
        title.setTextColor(android.graphics.Color.parseColor("#1A1A1A"));
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);

        TextView subtitle = new TextView(requireContext());
        subtitle.setText("点击下方分类查看该分类下的知识卡片");
        subtitle.setTextSize(14);
        subtitle.setTextColor(android.graphics.Color.parseColor("#888888"));
        subtitle.setPadding(0, 8, 0, 32);

        mainLayout.addView(title);
        mainLayout.addView(subtitle);

        String[] colors = {
                "#E3F2FD", "#E8F5E9", "#FFF3E0", "#F3E5F5",
                "#FCE4EC", "#E0F7FA", "#F1F8E9", "#EFEBE9"
        };

        for (int i = 0; i < tags.size(); i++) {
            Tag tag = tags.get(i);

            int bgColor = android.graphics.Color.parseColor(colors[i % colors.length]);

            CardView cardView = new CardView(requireContext());
            cardView.setCardElevation(2);
            cardView.setRadius(12);
            cardView.setPadding(0, 0, 0, 0);
            cardView.setCardBackgroundColor(bgColor);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    90
            );
            params.setMargins(0, 0, 0, 16);
            cardView.setLayoutParams(params);

            LinearLayout innerLayout = new LinearLayout(requireContext());
            innerLayout.setOrientation(LinearLayout.HORIZONTAL);
            innerLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);
            innerLayout.setPadding(24, 0, 16, 0);

            View colorView = new View(requireContext());
            colorView.setBackgroundColor(android.graphics.Color.WHITE);
            LinearLayout.LayoutParams colorParams = new LinearLayout.LayoutParams(6, 50);
            colorParams.setMargins(0, 0, 20, 0);
            colorView.setLayoutParams(colorParams);

            TextView tvCategory = new TextView(requireContext());
            tvCategory.setText(tag.getName());
            tvCategory.setTextSize(17);
            tvCategory.setTextColor(android.graphics.Color.parseColor("#424242"));
            tvCategory.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);

            TextView arrow = new TextView(requireContext());
            arrow.setText("›");
            arrow.setTextSize(24);
            arrow.setTextColor(android.graphics.Color.parseColor("#9E9E9E"));
            LinearLayout.LayoutParams arrowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            arrowParams.weight = 1f;
            arrow.setGravity(android.view.Gravity.END);
            arrow.setLayoutParams(arrowParams);

            innerLayout.addView(colorView);
            innerLayout.addView(tvCategory);
            innerLayout.addView(arrow);

            cardView.addView(innerLayout);

            final Tag finalTag = tag;
            cardView.setOnClickListener(v -> {
                categoryContainer.setVisibility(View.GONE);
                rvCards.setVisibility(View.VISIBLE);
                // 临时移除监听器，避免触发重新加载
                spinnerCategory.setOnItemSelectedListener(null);
                spinnerCategory.setSelection(0);
                viewModel.getCardsForTag(finalTag.getId()).observe(getViewLifecycleOwner(), cards -> {
                    cardAdapter.submitList(cards);
                    emptyView.setVisibility(cards == null || cards.isEmpty() ? View.VISIBLE : View.GONE);
                });
                // 重新设置监听器
                spinnerCategory.setOnItemSelectedListener(spinnerListener);
            });

            mainLayout.addView(cardView);
        }

        scrollView.addView(mainLayout);
        categoryContainer.addView(scrollView);
    }

    private void showCardOptionsDialog(KnowledgeCard card) {
        String[] options = {"编辑", "删除", "归档"};

        new AlertDialog.Builder(requireContext())
                .setTitle(card.getTitle())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            Intent intent = new Intent(requireContext(), CardEditorActivity.class);
                            intent.putExtra(CardEditorActivity.EXTRA_CARD_ID, card.getId());
                            startActivity(intent);
                            break;
                        case 1:
                            showDeleteConfirmDialog(card);
                            break;
                        case 2:
                            viewModel.archiveCard(card.getId());
                            Toast.makeText(requireContext(), "已归档", Toast.LENGTH_SHORT).show();
                            break;
                    }
                })
                .show();
    }

    private void showDeleteConfirmDialog(KnowledgeCard card) {
        new AlertDialog.Builder(requireContext())
                .setTitle("确认删除")
                .setMessage("确定要删除这张卡片吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    viewModel.delete(card);
                    Toast.makeText(requireContext(), "已删除", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }
}
