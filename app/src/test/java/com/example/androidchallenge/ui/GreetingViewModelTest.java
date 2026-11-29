package com.example.androidchallenge.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.androidchallenge.R;
import com.example.androidchallenge.data.GreetingRepository;
import com.example.androidchallenge.grpc.GreeterGrpc;
import com.example.androidchallenge.grpc.HelloReply;
import com.example.androidchallenge.grpc.HelloRequest;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

import io.grpc.ManagedChannel;
import io.grpc.Server;
import io.grpc.Status;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import io.grpc.stub.StreamObserver;

public class GreetingViewModelTest {

    @Rule public InstantTaskExecutorRule instantLiveData = new InstantTaskExecutorRule();

    private final List<Runnable> backgroundWork = new ArrayList<>();
    private Server server;
    private ManagedChannel channel;

    @After
    public void tearDown() {
        if (channel != null) channel.shutdownNow();
        if (server != null) server.shutdownNow();
    }

    @Test
    public void startsIdle() throws Exception {
        GreetingViewModel viewModel = viewModelWithServer(echoServer());

        GreetingUiState state = viewModel.getUiState().getValue();
        assertFalse(state.loading);
        assertNull(state.greeting);
        assertEquals(0, state.error);
    }

    @Test
    public void showsLoadingWhileWaitingForTheServer() throws Exception {
        GreetingViewModel viewModel = viewModelWithServer(echoServer());

        viewModel.sayHello("Ada");

        assertTrue(viewModel.getUiState().getValue().loading);
    }

    @Test
    public void showsTheGreetingFromTheServer() throws Exception {
        GreetingViewModel viewModel = viewModelWithServer(echoServer());

        viewModel.sayHello("  Ada  ");
        runBackgroundWork();

        GreetingUiState state = viewModel.getUiState().getValue();
        assertFalse(state.loading);
        assertEquals("Hello Ada", state.greeting);
        assertEquals(0, state.error);
    }

    @Test
    public void serverUnreachable_showsConnectionError() throws Exception {
        GreetingViewModel viewModel = viewModelWithServer(failingServer(Status.UNAVAILABLE));

        viewModel.sayHello("Ada");
        runBackgroundWork();

        assertEquals(R.string.error_unavailable, viewModel.getUiState().getValue().error);
    }

    @Test
    public void serverTooSlow_showsTimeoutError() throws Exception {
        GreetingViewModel viewModel = viewModelWithServer(server((request, reply) -> { }));

        viewModel.sayHello("Ada");
        runBackgroundWork();

        assertEquals(R.string.error_timeout, viewModel.getUiState().getValue().error);
    }

    @Test
    public void serverCrashes_showsGenericError() throws Exception {
        GreetingViewModel viewModel = viewModelWithServer(failingServer(Status.INTERNAL));

        viewModel.sayHello("Ada");
        runBackgroundWork();

        assertEquals(R.string.error_server, viewModel.getUiState().getValue().error);
    }

    @Test
    public void ignoresTapsWhileLoading() throws Exception {
        GreetingViewModel viewModel = viewModelWithServer(echoServer());

        viewModel.sayHello("Ada");
        viewModel.sayHello("Ada");

        assertEquals("only one call was started", 1, backgroundWork.size());
    }

    @Test
    public void canTryAgainAfterAnError() throws Exception {
        GreetingViewModel viewModel = viewModelWithServer(failingServer(Status.UNAVAILABLE));
        viewModel.sayHello("Ada");
        runBackgroundWork();

        viewModel.sayHello("Ada");

        assertTrue(viewModel.getUiState().getValue().loading);
    }

    private GreetingViewModel viewModelWithServer(GreeterGrpc.GreeterImplBase fakeServer)
            throws Exception {
        String serverName = InProcessServerBuilder.generateName();
        server = InProcessServerBuilder.forName(serverName)
                .directExecutor().addService(fakeServer).build().start();
        channel = InProcessChannelBuilder.forName(serverName).directExecutor().build();

        GreetingRepository repository = new GreetingRepository(channel, 200);
        return new GreetingViewModel(repository, backgroundWork::add);
    }

    private void runBackgroundWork() {
        List<Runnable> work = new ArrayList<>(backgroundWork);
        backgroundWork.clear();
        work.forEach(Runnable::run);
    }

    private static GreeterGrpc.GreeterImplBase echoServer() {
        return server((request, reply) -> {
            reply.onNext(HelloReply.newBuilder().setMessage("Hello " + request.getName()).build());
            reply.onCompleted();
        });
    }

    private static GreeterGrpc.GreeterImplBase failingServer(Status status) {
        return server((request, reply) -> reply.onError(status.asRuntimeException()));
    }

    private static GreeterGrpc.GreeterImplBase server(
            BiConsumer<HelloRequest, StreamObserver<HelloReply>> handler) {
        return new GreeterGrpc.GreeterImplBase() {
            @Override
            public void sayHello(HelloRequest request, StreamObserver<HelloReply> reply) {
                handler.accept(request, reply);
            }
        };
    }
}
