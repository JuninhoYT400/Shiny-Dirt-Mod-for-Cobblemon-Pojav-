package com.exemplo.shinydirt;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

public class ShinyDirtMod implements ModInitializer {
    public static final String MOD_ID = "shinydirt";

    public static final Block SHINY_DIRT_BLOCK = Registry.register(
            Registries.BLOCK,
            Identifier.of(MOD_ID, "shiny_dirt"),
            new Block(AbstractBlock.Settings.create()
                    .mapColor(MapColor.DIRT_BROWN)
                    .strength(0.5f)
                    .sounds(BlockSoundGroup.GRAVEL))
    );

    public static final Item SHINY_DIRT_ITEM = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "shiny_dirt"),
            new BlockItem(SHINY_DIRT_BLOCK, new Item.Settings())
    );

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS)
                .register(entries -> entries.add(SHINY_DIRT_ITEM));

        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient()) {
                return ActionResult.PASS;
            }

            ItemStack heldStack = player.getStackInHand(hand);
            if (!heldStack.isOf(SHINY_DIRT_ITEM)) {
                return ActionResult.PASS;
            }

            if (entity instanceof PokemonEntity pokemonEntity) {
                Pokemon pokemon = pokemonEntity.getPokemon();

                if (pokemon.getShiny()) {
                    player.sendMessage(
                            Text.literal("Este Pokémon já é Shiny!").formatted(Formatting.YELLOW),
                            true
                    );
                    return ActionResult.CONSUME;
                }

                pokemon.setShiny(true);

                if (!player.isCreative()) {
                    heldStack.decrement(1);
                }

                world.playSound(
                        null,
                        pokemonEntity.getBlockPos(),
                        SoundEvents.ENTITY_PLAYER_LEVELUP,
                        SoundCategory.PLAYERS,
                        1.0f,
                        1.5f
                );

                player.sendMessage(
                        Text.literal("O Pokémon agora é Shiny!").formatted(Formatting.GOLD, Formatting.BOLD),
                        true
                );

                return ActionResult.SUCCESS;
            }

            return ActionResult.PASS;
        });
    }
}
