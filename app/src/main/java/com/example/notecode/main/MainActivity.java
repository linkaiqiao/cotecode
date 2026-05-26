package com.example.notecode.main;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;


import com.example.notecode.R;
//import com.example.notecode.SampleDataInitializer;
import com.example.notecode.viewmodel.SampleDataInitializer;
import com.example.notecode.home.HomeFragment;
import com.example.notecode.model.Tag;
import com.example.notecode.profile.ProfileFragment;
import com.example.notecode.review.ReviewCategoryDialog;
import com.example.notecode.review.ReviewFragment;
import com.example.notecode.viewmodel.KnowledgeViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private KnowledgeViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupViewModel();
        setupBottomNavigation();
        initSampleData();

        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }
    }

    private void initViews() {
        bottomNavigationView = findViewById(R.id.bottom_navigation);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(KnowledgeViewModel.class);
    }

    private void initSampleData() {
        initPresetCategories();

        List<com.example.notecode.model.KnowledgeCard> sampleCards = com.example.notecode.viewmodel.SampleDataInitializer.getSampleCards();
        final Map<String, List<String>> categoryMappings = com.example.notecode.viewmodel.SampleDataInitializer.getCardCategoryMappings();

        viewModel.insertAll(sampleCards, count -> {
            runOnUiThread(() -> {
                if (count != null && count > 0) {
                    android.widget.Toast.makeText(this, "新增 " + count + " 道面试题", android.widget.Toast.LENGTH_SHORT).show();

                    new android.os.Handler(getMainLooper()).postDelayed(() -> {
                        viewModel.getAllCards().observe(MainActivity.this, cards -> {
                            if (cards != null && !cards.isEmpty()) {
                                viewModel.getAllTags().observe(MainActivity.this, tags -> {
                                    if (tags != null) {
                                        for (com.example.notecode.model.KnowledgeCard card : cards) {
                                            List<String> categories = categoryMappings.get(card.getTitle());
                                            if (categories != null) {
                                                for (String categoryName : categories) {
                                                    for (Tag tag : tags) {
                                                        if (tag.getName().equals(categoryName)) {
                                                            viewModel.addTagToCard(card.getId(), tag.getId());
                                                            break;
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        viewModel.getAllCards().removeObservers(MainActivity.this);
                                        viewModel.getAllTags().removeObservers(MainActivity.this);
                                    }
                                });
                            }
                        });
                    }, 500);
                }
            });
        });
    }

    private void initPresetCategories() {
        List<String> presetCategories = Arrays.asList(
                "线程知识点",
                "Jetpack知识点",
                "四大组件",
                "Service",
                "Intent",
                "GC",
                "广播知识点",
                "RecyclerView",
                "数据持久化方案",
                "JAVA基础",
                "网络编程"
        );

        viewModel.getAllTags().observe(this, tags -> {
            if (tags != null && tags.isEmpty()) {
                for (String categoryName : presetCategories) {
                    viewModel.insertTag(new Tag(categoryName), null);
                }
            }
            viewModel.getAllTags().removeObservers(this);
        });
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                loadFragment(new HomeFragment());
                return true;
            } else if (itemId == R.id.nav_review) {
                showReviewCategoryDialog();
                bottomNavigationView.setSelectedItemId(R.id.nav_home);
                return true;
            } else if (itemId == R.id.nav_profile) {
                loadFragment(new ProfileFragment());
                return true;
            }
            return false;
        });
    }

    private void showReviewCategoryDialog() {
        viewModel.getAllTags().observe(this, tags -> {
            ReviewCategoryDialog dialog = new ReviewCategoryDialog();
            dialog.setTags(tags);
            dialog.setOnCategorySelectedListener((categoryId, categoryName) -> {
                ReviewFragment fragment = ReviewFragment.newInstance(categoryId, categoryName);
                loadFragment(fragment);
            });
            dialog.show(getSupportFragmentManager(), "review_category");
            viewModel.getAllTags().removeObservers(this);
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
