package com.example.androidchallenge.ui;

import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.androidchallenge.R;
import com.example.androidchallenge.data.GreetingRepository;

import java.util.concurrent.Executor;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;

@HiltViewModel
public class GreetingViewModel extends ViewModel {

    private final GreetingRepository repository;
    private final Executor backgroundExecutor;
    private final MutableLiveData<GreetingUiState> uiState =
            new MutableLiveData<>(GreetingUiState.idle());

    @Inject
    public GreetingViewModel(GreetingRepository repository, Executor backgroundExecutor) {
        this.repository = repository;
        this.backgroundExecutor = backgroundExecutor;
    }

    public LiveData<GreetingUiState> getUiState() {
        return uiState;
    }

    public void sayHello(String name) {
        if (uiState.getValue().loading) return;

        uiState.setValue(GreetingUiState.loading());
        String trimmedName = name.trim();

        backgroundExecutor.execute(() -> {
            try {
                String greeting = repository.sayHello(trimmedName);
                uiState.postValue(GreetingUiState.success(greeting));
            } catch (StatusRuntimeException e) {
                uiState.postValue(GreetingUiState.error(errorMessageFor(e.getStatus().getCode())));
            }
        });
    }

    @StringRes
    static int errorMessageFor(Status.Code code) {
        switch (code) {
            case UNAVAILABLE:
                return R.string.error_unavailable;
            case DEADLINE_EXCEEDED:
                return R.string.error_timeout;
            default:
                return R.string.error_server;
        }
    }
}
