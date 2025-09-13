package com.stellarwind22.chatlink.event;

import com.google.common.reflect.AbstractInvocationHandler;
import dev.architectury.event.EventFactory;
import org.jetbrains.annotations.NotNull;

import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public interface LinkedEvent<T> {

    T invoker();

    void register(T listener);

    boolean isRegistered(T listener);

    final class Factory {

        @SafeVarargs
        @SuppressWarnings("unchecked")
        public static <T> LinkedEvent<T> create(T... typeGetter) {
            if (typeGetter.length != 0) throw new IllegalStateException("array must be empty!");
            return create((Class<T>) typeGetter.getClass().getComponentType());
        }

        public static <T> LinkedEvent<T> of(Function<List<T>, T> function) {
            return new LinkedEventImpl<>(function);
        }

        @SuppressWarnings("unchecked")
        private static <T, R> R invokeMethod(T listener, Method method, Object[] args) throws Throwable {
            return (R) MethodHandles.lookup().unreflect(method)
                    .bindTo(listener).invokeWithArguments(args);
        }

        @SuppressWarnings("unchecked")
        public static <T> LinkedEvent<T> create(Class<T> clazz) {
            return of(listeners -> (T) Proxy.newProxyInstance(EventFactory.class.getClassLoader(), new Class[]{clazz}, new AbstractInvocationHandler() {

                @Override
                protected Object handleInvocation(@NotNull Object proxy, @NotNull Method method, Object @NotNull [] args) throws Throwable {
                    for (var listener : listeners) {
                        var result = (Result) Objects.requireNonNull(invokeMethod(listener, method, args));

                        if (!result.passing()) {
                            return result;
                        }
                    }
                    return Result.pass();
                }
            }));
        }
    }

    class Result {
        private final boolean pass;

        Result(boolean pass) {
            this.pass = pass;
        }

        public boolean passing() {
            return this.pass;
        }

        public static Result pass() {
            return new Result(true);
        }
    }

    final class ValueResult<T> extends Result {

        private final T value;

        ValueResult(T value, boolean pass) {
            super(pass);
            this.value = value;
        }

        public T value() {
            return this.value;
        }
    }

    class LinkedEventImpl<T> implements LinkedEvent<T> {
        private final Function<List<T>, T> function;
        private T invoker = null;
        private final ArrayList<T> listeners;

        public LinkedEventImpl(Function<List<T>, T> function) {
            this.function = function;
            this.listeners = new ArrayList<>();
        }

        @Override
        public T invoker() {
            if (invoker == null) {
                update();
            }
            return invoker;
        }

        @Override
        public void register(T listener) {
            listeners.add(listener);
            invoker = null;
        }

        @Override
        public boolean isRegistered(T listener) {
            return listeners.contains(listener);
        }

        public void update() {
            if (listeners.size() == 1) {
                invoker = listeners.getFirst();
            } else {
                invoker = function.apply(listeners);
            }
        }
    }
}
