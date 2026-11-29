package com.example.androidchallenge.ui;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

public final class GreetingUiState {

    public final boolean loading;
    @Nullable public final String greeting;
    @StringRes public final int error;

    private GreetingUiState(boolean loading, @Nullable String greeting, @StringRes int error) {
        this.loading = loading;
        this.greeting = greeting;
        this.error = error;
    }

    public static GreetingUiState idle() {
        return new GreetingUiState(false, null, 0);
    }

    public static GreetingUiState loading() {
        return new GreetingUiState(true, null, 0);
    }

    public static GreetingUiState success(String greeting) {
        return new GreetingUiState(false, greeting, 0);
    }

    public static GreetingUiState error(@StringRes int error) {
        return new GreetingUiState(false, null, error);
    }
}
