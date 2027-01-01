package ir.aut.todolist.service;

import java.io.IOException;
import java.lang.reflect.Proxy;

public final class BrokenRepository {
    private BrokenRepository() {
    }

    public static <T> T of(Class<T> repositoryType) {
        Object repository = Proxy.newProxyInstance(
                repositoryType.getClassLoader(), new Class<?>[] {repositoryType},
                (proxy, method, arguments) -> {
                    throw new DataAccessException(
                            method.getName() + " failed", new IOException("storage is broken"));
                });
        return repositoryType.cast(repository);
    }
}
