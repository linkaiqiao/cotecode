package com.example.notecode.detail;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.notecode.R;
import com.example.notecode.model.KnowledgeCard;
import com.example.notecode.viewmodel.KnowledgeViewModel;

public class CardDetailActivity extends AppCompatActivity {

    public static final String EXTRA_CARD_ID = "extra_card_id";

    private KnowledgeViewModel viewModel;
    private TextView tvTitle;
    private TextView tvContent;
    private TextView tvAnswer;
    private TextView tvType;
    private TextView tvMastery;
    private TextView tvReviewCount;
    private TextView tvUpdateTime;
    private TextView tvCreateTime;
    private ImageButton btnBack;
    private Button btnEdit;

    private long cardId = -1;
    private KnowledgeCard currentCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_card_detail);

        cardId = getIntent().getLongExtra(EXTRA_CARD_ID, -1);

        initViews();
        setupViewModel();

        if (cardId > 0) {
            loadCardData();
        } else {
            Toast.makeText(this, "卡片ID错误", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        tvTitle = findViewById(R.id.tv_detail_title);
        tvContent = findViewById(R.id.tv_detail_content);
        tvAnswer = findViewById(R.id.tv_detail_answer);
        tvType = findViewById(R.id.tv_detail_type);
        tvMastery = findViewById(R.id.tv_detail_mastery_level);
        tvReviewCount = findViewById(R.id.tv_detail_review_count);
        tvUpdateTime = findViewById(R.id.tv_detail_update_time);
        tvCreateTime = findViewById(R.id.tv_detail_create_time);
        btnBack = findViewById(R.id.btn_detail_back);
        btnEdit = findViewById(R.id.btn_edit);

        btnBack.setOnClickListener(v -> finish());

        btnEdit.setOnClickListener(v -> {
            // 启动编辑活动
            android.content.Intent intent = new android.content.Intent(CardDetailActivity.this, com.example.notecode.editor.CardEditorActivity.class);
            intent.putExtra(com.example.notecode.editor.CardEditorActivity.EXTRA_CARD_ID, cardId);
            startActivity(intent);
            finish();
        });
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(KnowledgeViewModel.class);
    }

    private void loadCardData() {
        viewModel.getCardById(cardId, result -> {
            runOnUiThread(() -> {
                if (result != null) {
                    currentCard = result;
                    tvTitle.setText(result.getTitle());
                    tvContent.setText(result.getContent());
                    tvAnswer.setText(result.getAnswer());

                    // 设置卡片类型
                    tvType.setText("类型: " + result.getCardType().getDescription());

                    // 设置掌握程度
                    String masteryText = getMasteryText(result.getMasteryLevel());
                    tvMastery.setText("掌握程度: " + masteryText);

                    // 设置复习次数
                    tvReviewCount.setText("复习次数: " + result.getReviewCount());

                    // 设置更新时间
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault());
                    tvUpdateTime.setText("更新时间: " + sdf.format(new java.util.Date(result.getUpdateTime())));
                    tvCreateTime.setText("创建时间: " + sdf.format(new java.util.Date(result.getCreateTime())));
                } else {
                    Toast.makeText(CardDetailActivity.this, "找不到卡片", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        });
    }

    private String getMasteryText(int level) {
        switch (level) {
            case 1: return "不熟悉";
            case 2: return "有点熟";
            case 3: return "一般";
            case 4: return "熟悉";
            case 5: return "很熟悉";
            default: return "未评定";
        }
    }
}