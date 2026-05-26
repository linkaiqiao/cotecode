package com.example.notecode.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;


import com.example.notecode.R;
import com.example.notecode.model.KnowledgeCard;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class KnowledgeCardAdapter extends ListAdapter<KnowledgeCard, KnowledgeCardAdapter.CardViewHolder> {

    private OnCardClickListener clickListener;
    private OnCardLongClickListener longClickListener;

    public KnowledgeCardAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<KnowledgeCard> DIFF_CALLBACK = new DiffUtil.ItemCallback<KnowledgeCard>() {
        @Override
        public boolean areItemsTheSame(@NonNull KnowledgeCard oldItem, @NonNull KnowledgeCard newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull KnowledgeCard oldItem, @NonNull KnowledgeCard newItem) {
            return oldItem.getTitle().equals(newItem.getTitle())
                    && oldItem.getContent().equals(newItem.getContent())
                    && oldItem.getMasteryLevel() == newItem.getMasteryLevel()
                    && oldItem.getUpdateTime() == newItem.getUpdateTime();
        }
    };

    @NonNull
    @Override
    public CardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_knowledge_card, parent, false);
        return new CardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CardViewHolder holder, int position) {
        KnowledgeCard card = getItem(position);
        holder.bind(card);
    }

    public void setOnCardClickListener(OnCardClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnCardLongClickListener(OnCardLongClickListener listener) {
        this.longClickListener = listener;
    }

    class CardViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTitle;
        private final TextView tvContent;
        private final TextView tvType;
        private final TextView tvMastery;
        private final TextView tvReviewCount;
        private final TextView tvUpdateTime;

        CardViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_card_title);
            tvContent = itemView.findViewById(R.id.tv_card_content);
            tvType = itemView.findViewById(R.id.tv_card_type);
            tvMastery = itemView.findViewById(R.id.tv_mastery_level);
            tvReviewCount = itemView.findViewById(R.id.tv_review_count);
            tvUpdateTime = itemView.findViewById(R.id.tv_update_time);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && clickListener != null) {
                    clickListener.onCardClick(getItem(position), position);
                }
            });

            itemView.setOnLongClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && longClickListener != null) {
                    longClickListener.onCardLongClick(getItem(position), position);
                    return true;
                }
                return false;
            });
        }

        void bind(KnowledgeCard card) {
            tvTitle.setText(card.getTitle());
            tvContent.setText(card.getContent());
            tvType.setText(card.getCardType().getDescription());
            tvMastery.setText("掌握程度: " + getMasteryText(card.getMasteryLevel()));
            tvReviewCount.setText("复习: " + card.getReviewCount() + "次");

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            tvUpdateTime.setText(sdf.format(new Date(card.getUpdateTime())));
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

    public interface OnCardClickListener {
        void onCardClick(KnowledgeCard card, int position);
    }

    public interface OnCardLongClickListener {
        void onCardLongClick(KnowledgeCard card, int position);
    }
}
