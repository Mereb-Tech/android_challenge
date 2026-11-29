package com.example.androidchallenge;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.androidchallenge.databinding.ActivityMainBinding;
import com.example.androidchallenge.ui.GreetingUiState;
import com.example.androidchallenge.ui.GreetingViewModel;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private GreetingViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(GreetingViewModel.class);

        binding.sayHelloButton.setOnClickListener(v -> submit());
        binding.nameInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                submit();
                return true;
            }
            return false;
        });

        viewModel.getUiState().observe(this, this::render);
    }

    private void submit() {
        hideKeyboard();
        viewModel.sayHello(String.valueOf(binding.nameInput.getText()));
    }
    private void hideKeyboard() {
        InputMethodManager imm = getSystemService(InputMethodManager.class);
        if (imm != null) imm.hideSoftInputFromWindow(binding.nameInput.getWindowToken(), 0);
    }

    private void render(@NonNull GreetingUiState state) {
        binding.progress.setVisibility(state.loading ? View.VISIBLE : View.GONE);
        binding.sayHelloButton.setEnabled(!state.loading);

        binding.greetingText.setVisibility(state.greeting != null ? View.VISIBLE : View.GONE);
        binding.greetingText.setText(state.greeting);

        if (state.error != 0) {
            binding.errorText.setText(state.error);
            binding.errorText.setVisibility(View.VISIBLE);
            binding.sayHelloButton.setText(R.string.action_retry);
        } else {
            binding.errorText.setVisibility(View.GONE);
            binding.sayHelloButton.setText(R.string.action_say_hello);
        }
    }
}
