package com.example.notecode.editor;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;


import com.example.notecode.R;
import com.example.notecode.model.CardType;
import com.example.notecode.model.KnowledgeCard;
import com.example.notecode.model.Tag;
import com.example.notecode.viewmodel.KnowledgeViewModel;

import java.util.ArrayList;
import java.util.List;

public class CardEditorActivity extends AppCompatActivity {

    public static final String EXTRA_CARD_ID = "extra_card_id";

    private KnowledgeViewModel viewModel;

    private TextView tvTitle;
    private ImageView btnBack;
    private EditText etTitle;
    private EditText etContent;
    private EditText etAnswer;
    private Spinner spinnerType;
    private Spinner spinnerCategory;
    private Button btnSave;
    private Button btnDelete;
    private View deletePanel;

    private long cardId = -1;
    private KnowledgeCard currentCard;
    private List<Tag> categoryList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_card_editor);

        cardId = getIntent().getLongExtra(EXTRA_CARD_ID, -1);

        initViews();
        setupViewModel();
        setupSpinner();
        setupButtons();

        if (cardId > 0) {
            loadCardData();
            deletePanel.setVisibility(View.VISIBLE);
        } else {
            deletePanel.setVisibility(View.GONE);
        }
    }

    private void initViews() {
        tvTitle = findViewById(R.id.tv_editor_title);
        btnBack = findViewById(R.id.btn_back);
        etTitle = findViewById(R.id.et_title);
        etContent = findViewById(R.id.et_content);
        etAnswer = findViewById(R.id.et_answer);
        spinnerType = findViewById(R.id.spinner_type);
        spinnerCategory = findViewById(R.id.spinner_category);
        btnSave = findViewById(R.id.btn_save);
        btnDelete = findViewById(R.id.btn_delete);
        deletePanel = findViewById(R.id.delete_panel);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(KnowledgeViewModel.class);
    }

    private void setupSpinner() {
        List<String> typeNames = new ArrayList<>();
        for (CardType type : CardType.values()) {
            typeNames.add(type.getDescription());
        }

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                typeNames
        );
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(typeAdapter);

        setupCategorySpinner();
    }

    private void setupCategorySpinner() {
        List<String> categoryNames = new ArrayList<>();
        categoryNames.add("无分类");
        categoryNames.add("+ 新建分类");

        viewModel.getAllTags().observe(this, tags -> {
            if (tags != null) {
                categoryList.clear();
                categoryList.add(null);
                categoryNames.clear();
                categoryNames.add("无分类");
                for (Tag tag : tags) {
                    categoryList.add(tag);
                    categoryNames.add(tag.getName());
                }
                categoryNames.add("+ 新建分类");

                ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        categoryNames
                );
                categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerCategory.setAdapter(categoryAdapter);

                spinnerCategory.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                    }

                    @Override
                    public void onNothingSelected(android.widget.AdapterView<?> parent) {}
                });
            }
        });
    }

    private void setupButtons() {
        btnBack.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> saveCard());

        btnDelete.setOnClickListener(v -> {
            if (currentCard != null) {
                viewModel.delete(currentCard);
                Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void loadCardData() {
        viewModel.getCardById(cardId, result -> {
            runOnUiThread(() -> {
                if (result != null) {
                    currentCard = result;
                    etTitle.setText(result.getTitle());
                    etContent.setText(result.getContent());
                    etAnswer.setText(result.getAnswer());
                    spinnerType.setSelection(result.getType());
                    tvTitle.setText("编辑卡片");
                }
            });
        });
    }

    private void saveCard() {
        String title = etTitle.getText().toString().trim();
        String content = etContent.getText().toString().trim();
        String answer = etAnswer.getText().toString().trim();
        int type = spinnerType.getSelectedItemPosition();
        int categoryPosition = spinnerCategory.getSelectedItemPosition();

        if (title.isEmpty()) {
            Toast.makeText(this, "请输入标题", Toast.LENGTH_SHORT).show();
            return;
        }

        if (content.isEmpty()) {
            Toast.makeText(this, "请输入内容", Toast.LENGTH_SHORT).show();
            return;
        }

        if (categoryPosition == categoryList.size()) {
            showNewCategoryDialog(title, content, answer, type);
            return;
        }

        Tag selectedTag = categoryPosition > 0 ? categoryList.get(categoryPosition) : null;

        if (cardId > 0 && currentCard != null) {
            currentCard.setTitle(title);
            currentCard.setContent(content);
            currentCard.setAnswer(answer);
            currentCard.setType(type);
            viewModel.update(currentCard);

            if (selectedTag != null) {
                viewModel.addTagToCard(currentCard.getId(), selectedTag.getId());
            }
            Toast.makeText(this, "已更新", Toast.LENGTH_SHORT).show();
        } else {
            KnowledgeCard newCard = new KnowledgeCard();
            newCard.setTitle(title);
            newCard.setContent(content);
            newCard.setAnswer(answer);
            newCard.setType(type);
            newCard.setMasteryLevel(1);
            newCard.setNextReviewTime(System.currentTimeMillis());

            viewModel.insert(newCard, id -> {
                if (selectedTag != null) {
                    viewModel.addTagToCard(id, selectedTag.getId());
                }
                runOnUiThread(() -> {
                    Toast.makeText(this, "已保存", Toast.LENGTH_SHORT).show();
                    finish();
                });
            });
            return;
        }

        finish();
    }

    private void showNewCategoryDialog(String title, String content, String answer, int type) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("新建分类");

        final android.widget.EditText editText = new android.widget.EditText(this);
        editText.setHint("请输入分类名称");
        builder.setView(editText);

        builder.setPositiveButton("创建", (dialog, which) -> {
            String newCategoryName = editText.getText().toString().trim();
            if (newCategoryName.isEmpty()) {
                Toast.makeText(this, "请输入分类名称", Toast.LENGTH_SHORT).show();
                return;
            }

            Tag newTag = new Tag(newCategoryName);
            viewModel.insertTag(newTag, (Long tagId) -> {
                if (cardId > 0 && currentCard != null) {
                    currentCard.setTitle(title);
                    currentCard.setContent(content);
                    currentCard.setAnswer(answer);
                    currentCard.setType(type);
                    viewModel.update(currentCard);
                    viewModel.addTagToCard(currentCard.getId(), tagId);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "已更新", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                } else {
                    KnowledgeCard newCard = new KnowledgeCard();
                    newCard.setTitle(title);
                    newCard.setContent(content);
                    newCard.setAnswer(answer);
                    newCard.setType(type);
                    newCard.setMasteryLevel(1);
                    newCard.setNextReviewTime(System.currentTimeMillis());

                    viewModel.insert(newCard, id -> {
                        viewModel.addTagToCard(id, tagId);
                        runOnUiThread(() -> {
                            Toast.makeText(this, "已保存", Toast.LENGTH_SHORT).show();
                            finish();
                        });
                    });
                }
            });
        });

        builder.setNegativeButton("取消", null);
        builder.show();
    }
}
