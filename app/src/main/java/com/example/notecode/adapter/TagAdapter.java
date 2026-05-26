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
import com.example.notecode.model.Tag;


public class TagAdapter extends ListAdapter<Tag, TagAdapter.TagViewHolder> {

    private OnTagClickListener clickListener;
    private OnTagDeleteListener deleteListener;
    private boolean showDeleteButton = false;

    public TagAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<Tag> DIFF_CALLBACK = new DiffUtil.ItemCallback<Tag>() {
        @Override
        public boolean areItemsTheSame(@NonNull Tag oldItem, @NonNull Tag newItem) {
            return oldItem.getId() != null && oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Tag oldItem, @NonNull Tag newItem) {
            return oldItem.getName().equals(newItem.getName());
        }
    };

    @NonNull
    @Override
    public TagViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tag, parent, false);
        return new TagViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TagViewHolder holder, int position) {
        Tag tag = getItem(position);
        holder.bind(tag, showDeleteButton);
    }

    public void setOnTagClickListener(OnTagClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnTagDeleteListener(OnTagDeleteListener listener) {
        this.deleteListener = listener;
    }

    public void setShowDeleteButton(boolean show) {
        this.showDeleteButton = show;
        notifyDataSetChanged();
    }

    class TagViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTagName;
        private final TextView tvTagCount;
        private final View btnDelete;

        TagViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTagName = itemView.findViewById(R.id.tv_tag_name);
            tvTagCount = itemView.findViewById(R.id.tv_tag_count);
            btnDelete = itemView.findViewById(R.id.btn_delete_tag);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && clickListener != null) {
                    clickListener.onTagClick(getItem(position), position);
                }
            });

            if (btnDelete != null) {
                btnDelete.setOnClickListener(v -> {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION && deleteListener != null) {
                        deleteListener.onTagDelete(getItem(position), position);
                    }
                });
            }
        }

        void bind(Tag tag, boolean showDelete) {
            tvTagName.setText(tag.getName());
            tvTagCount.setText(tag.getUsageCount() + "张");
            if (btnDelete != null) {
                btnDelete.setVisibility(showDelete ? View.VISIBLE : View.GONE);
            }
        }
    }

    public interface OnTagClickListener {
        void onTagClick(Tag tag, int position);
    }

    public interface OnTagDeleteListener {
        void onTagDelete(Tag tag, int position);
    }
}
