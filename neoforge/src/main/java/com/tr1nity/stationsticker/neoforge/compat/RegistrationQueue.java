package com.tr1nity.stationsticker.neoforge.compat;
import net.minecraft.core.Registry;import net.minecraft.resources.ResourceKey;import java.util.function.Supplier;
public final class RegistrationQueue<T> {
 private final net.neoforged.neoforge.registries.DeferredRegister<T> delegate;
 private RegistrationQueue(net.neoforged.neoforge.registries.DeferredRegister<T> delegate){this.delegate=delegate;}
 public static <T> RegistrationQueue<T> create(Registry<T> registry,String namespace){return new RegistrationQueue<>(net.neoforged.neoforge.registries.DeferredRegister.create(registry,namespace));}
 public static <T> RegistrationQueue<T> create(ResourceKey<? extends Registry<T>> registry,String namespace){return new RegistrationQueue<>(net.neoforged.neoforge.registries.DeferredRegister.create(registry,namespace));}
 public <S extends T> RegisteredValue<S> register(String name,Supplier<S> factory){return new RegisteredValue<>(delegate.register(name,factory));}
 public void register(net.neoforged.bus.api.IEventBus bus){delegate.register(bus);}
}