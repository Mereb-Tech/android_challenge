package com.example.androidchallenge.data;

import com.example.androidchallenge.grpc.GreeterGrpc;
import com.example.androidchallenge.grpc.HelloRequest;

import java.util.concurrent.TimeUnit;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.grpc.ManagedChannel;

@Singleton
public class GreetingRepository {

    private final GreeterGrpc.GreeterBlockingStub stub;
    private final long timeoutMillis;

    @Inject
    public GreetingRepository(ManagedChannel channel) {
        this(channel, 10_000);
    }

    public GreetingRepository(ManagedChannel channel, long timeoutMillis) {
        this.stub = GreeterGrpc.newBlockingStub(channel);
        this.timeoutMillis = timeoutMillis;
    }

    public String sayHello(String name) {
        HelloRequest request = HelloRequest.newBuilder().setName(name).build();
        return stub.withDeadlineAfter(timeoutMillis, TimeUnit.MILLISECONDS)
                .sayHello(request)
                .getMessage();
    }
}
