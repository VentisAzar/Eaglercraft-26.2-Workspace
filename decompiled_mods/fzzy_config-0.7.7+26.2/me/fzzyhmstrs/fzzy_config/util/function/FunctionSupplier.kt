package me.fzzyhmstrs.fzzy_config.util.function

import java.util.function.Function
import java.util.function.Supplier

public interface FunctionSupplier<T, R> : Function<T, R>, Supplier<R>
