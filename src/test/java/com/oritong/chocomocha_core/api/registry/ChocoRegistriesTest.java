package com.oritong.chocomocha_core.api.registry;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChocoRegistriesTest {
    @AfterEach
    void tearDown() {
        ChocoRegistries.resetForTests();
    }

    @Test
    void delegatesToFactoryAndTracksRegisteredEntries() {
        StubRegistry<Item> itemRegistry = new StubRegistry<>("demo");
        ChocoRegistries.bindFactory(new ModRegistryFactory() {
            @Override
            public ModRegistry<Item> items(String modId) {
                return itemRegistry;
            }

            @Override
            public ModRegistry<Block> blocks(String modId) {
                return new StubRegistry<>(modId);
            }

            @Override
            public ModRegistry<BlockEntityType<?>> blockEntities(String modId) {
                return new StubRegistry<>(modId);
            }

            @Override
            public ModRegistry<CreativeModeTab> creativeTabs(String modId) {
                return new StubRegistry<>(modId);
            }

            @Override
            public ModRegistry<SoundEvent> sounds(String modId) {
                return new StubRegistry<>(modId);
            }

            @Override
            public <T> ModRegistry<T> custom(ResourceKey<? extends Registry<T>> registryKey, String modId) {
                return new StubRegistry<>(modId);
            }
        });

        ModRegistry<Item> resolved = ChocoRegistries.items("demo");
        RegistryEntry<Item> entry = resolved.register("mocha_cup", () -> null);
        resolved.register();

        assertEquals("demo", resolved.modId());
        assertEquals(ResourceLocation.fromNamespaceAndPath("demo", "mocha_cup"), entry.id());
        assertEquals(1, resolved.entries().size());
        assertTrue(itemRegistry.registered);
    }

    private static final class StubRegistry<T> implements ModRegistry<T> {
        private final String modId;
        private final List<RegistryEntry<? extends T>> entries = new ArrayList<>();
        private boolean registered;

        private StubRegistry(String modId) {
            this.modId = modId;
        }

        @Override
        public String modId() {
            return modId;
        }

        @Override
        public <I extends T> RegistryEntry<I> register(String name, Supplier<? extends I> factory) {
            RegistryEntry<I> entry = new RegistryEntry<>() {
                private final ResourceLocation id = ResourceLocation.fromNamespaceAndPath(modId, name);

                @Override
                public ResourceLocation id() {
                    return id;
                }

                @Override
                public ResourceKey<? super I> key() {
                    return null;
                }

                @Override
                public I get() {
                    return factory.get();
                }
            };
            entries.add(entry);
            return entry;
        }

        @Override
        public Collection<RegistryEntry<? extends T>> entries() {
            return List.copyOf(entries);
        }

        @Override
        public void register() {
            registered = true;
        }
    }
}
