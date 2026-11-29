package com.example.androidchallenge.di;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

@Module
@InstallIn(SingletonComponent.class)
public final class AppModule {

    private AppModule() {}

    @Provides
    @Singleton
    static ManagedChannel provideChannel() {
        return ManagedChannelBuilder
                .forAddress("10.0.2.2", 50051)
                .usePlaintext()
                .build();
    }

    @Provides
    @Singleton
    static Executor provideBackgroundExecutor() {
        return Executors.newCachedThreadPool();
    }
}
