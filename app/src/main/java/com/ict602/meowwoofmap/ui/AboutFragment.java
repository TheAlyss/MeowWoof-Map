package com.ict602.meowwoofmap.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.ict602.meowwoofmap.R;

/**
 * Displays project information, 5-member group details, copyright, and clickable GitHub URL.
 */
public class AboutFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_about, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView githubUrlView = view.findViewById(R.id.tv_github_url);
        MaterialButton openGithubButton = view.findViewById(R.id.btn_open_github);

        View.OnClickListener openGitHubListener = v -> openWebsiteUrl();
        githubUrlView.setOnClickListener(openGitHubListener);
        openGithubButton.setOnClickListener(openGitHubListener);
    }

    private void openWebsiteUrl() {
        String url = getString(R.string.about_github_url);
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), R.string.error_no_browser, Toast.LENGTH_SHORT).show();
        }
    }
}
