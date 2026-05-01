package io.github._4drian3d.signedvelocity.common.queue;

import io.github._4drian3d.signedvelocity.shared.PropertyHolder;
import org.jetbrains.annotations.Nullable;

import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;

public final class QueuedData {
    private static final int timeout = PropertyHolder.readInt("io.github._4drian3d.signedvelocity.timeout", 200);
    private final Queue<SignedResult> results = new ConcurrentLinkedQueue<>();
    private final Queue<CompletableFuture<SignedResult>> unSyncronizedQueue = new ConcurrentLinkedQueue<>();

    public void complete(final SignedResult result) {
        final var unSynchronized = unSyncronizedQueue.poll();
        if (unSynchronized != null) {
            unSynchronized.complete(result);
        } else {
            this.results.add(result);
        }
    }

    public CompletableFuture<SignedResult> nextResult() {
        return nextResult(SignedResult.allowed());
    }

    public CompletableFuture<SignedResult> nextResult(final SignedResult defaultResult) {
        final SignedResult result = results.poll();
        return futureFrom(result, defaultResult);
    }

    public CompletableFuture<SignedResult> nextResultWithoutAdvance() {
        final SignedResult result = results.peek();
        return futureFrom(result, SignedResult.allowed());
    }

    private CompletableFuture<SignedResult> futureFrom(
            final @Nullable SignedResult result,
            final SignedResult defaultResult
    ) {
        if (result == null) {
            final CompletableFuture<SignedResult> future = new CompletableFuture<>();
            future.completeOnTimeout(defaultResult, timeout, TimeUnit.MILLISECONDS);
            unSyncronizedQueue.add(future);
            return future;
        } else {
            return CompletableFuture.completedFuture(result);
        }
    }
}
