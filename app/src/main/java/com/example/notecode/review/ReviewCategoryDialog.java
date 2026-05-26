package com.example.notecode.review;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.example.notecode.R;
import com.example.notecode.model.Tag;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class ReviewCategoryDialog extends DialogFragment {

    private List<Tag> tags;
    private OnCategorySelectedListener listener;
    private RadioGroup rgCategories;

    public interface OnCategorySelectedListener {
        void onCategorySelected(Long categoryId, String categoryName);
    }

    public void setTags(List<Tag> tags) {
        this.tags = tags;
    }

    public void setOnCategorySelectedListener(OnCategorySelectedListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_review_category, null);

        rgCategories = view.findViewById(R.id.rg_categories);
        MaterialButton btnStartReview = view.findViewById(R.id.btn_start_review);
        MaterialButton btnCancel = view.findViewById(R.id.btn_cancel);

        if (tags != null) {
            RadioButton allRadio = createRadioButton("全部", -1L);
            rgCategories.addView(allRadio);
            allRadio.setChecked(true);

            for (Tag tag : tags) {
                RadioButton radioButton = createRadioButton(tag.getName(), tag.getId());
                rgCategories.addView(radioButton);
            }
        }

        btnStartReview.setOnClickListener(v -> {
            int selectedId = rgCategories.getCheckedRadioButtonId();
            View selectedView = rgCategories.findViewById(selectedId);
            int position = rgCategories.indexOfChild(selectedView);

            Long categoryId = position == 0 ? null : (tags != null ? tags.get(position - 1).getId() : null);
            String categoryName = position == 0 ? "全部" : (tags != null ? tags.get(position - 1).getName() : "全部");

            if (listener != null) {
                listener.onCategorySelected(categoryId, categoryName);
            }
            dismiss();
        });

        btnCancel.setOnClickListener(v -> dismiss());

        dialog.setContentView(view);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.white);
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.9),
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        return dialog;
    }

    private RadioButton createRadioButton(String text, Long categoryId) {
        RadioButton radioButton = new RadioButton(requireContext());
        radioButton.setText(text);
        radioButton.setTag(categoryId);
        radioButton.setTextSize(16);
        radioButton.setPadding(16, 16, 16, 16);
        radioButton.setButtonTintList(requireContext().getColorStateList(R.color.radio_button_color));
        return radioButton;
    }
}