package com.example.notecode.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.notecode.R;
import com.example.notecode.viewmodel.KnowledgeViewModel;


public class ProfileFragment extends Fragment {

    private KnowledgeViewModel viewModel;

    private TextView tvCardCount;
    private TextView tvReviewCount;
    private TextView tvTagCount;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupViewModel();
        observeData();
    }

    private void initViews(View view) {
        tvCardCount = view.findViewById(R.id.tv_card_count);
        tvReviewCount = view.findViewById(R.id.tv_review_count);
        tvTagCount = view.findViewById(R.id.tv_tag_count);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(requireActivity()).get(KnowledgeViewModel.class);
    }

    private void observeData() {
        viewModel.getActiveCardCount().observe(getViewLifecycleOwner(), count -> {
            tvCardCount.setText(String.valueOf(count != null ? count : 0));
        });

        viewModel.getReviewCount().observe(getViewLifecycleOwner(), count -> {
            tvReviewCount.setText(String.valueOf(count != null ? count : 0));
        });

        viewModel.getAllTags().observe(getViewLifecycleOwner(), tags -> {
            tvTagCount.setText(String.valueOf(tags != null ? tags.size() : 0));
        });
    }
}
