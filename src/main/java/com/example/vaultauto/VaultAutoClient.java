package com.example.vaultauto;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.VaultBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.VaultBlockEntity;
import net.minecraft.block.enums.VaultState;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

import java.util.HashSet;
import java.util.Set;

public class VaultAutoClient implements ClientModInitializer {
    private static final Set<BlockPos> tried = new HashSet<>();
    private static int cooldown = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null || client.interactionManager == null) return;
            if (cooldown > 0) { cooldown--; return; }
            if (!(client.crosshairTarget instanceof BlockHitResult hit)
                    || hit.getType() != HitResult.Type.BLOCK) return;

            BlockPos pos = hit.getBlockPos();
            if (tried.contains(pos)) return;

            BlockState state = client.world.getBlockState(pos);
            if (!(state.getBlock() instanceof VaultBlock)) return;
            if (state.get(VaultBlock.VAULT_STATE) != VaultState.ACTIVE) return;

            BlockEntity be = client.world.getBlockEntity(pos);
            if (!(be instanceof VaultBlockEntity vault)) return;

            ItemStack shown = vault.getSharedData().getDisplayItem();
            if (!shown.isOf(Items.HEAVY_CORE)) return;

            int slot = -1;
            for (int i = 0; i < 9; i++) {
                if (client.player.getInventory().getStack(i).isOf(Items.OMINOUS_TRIAL_KEY)) { slot = i; break; }
            }
            if (slot == -1) return;

            client.player.getInventory().setSelectedSlot(slot);
            client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hit);
            tried.add(pos.toImmutable());
            cooldown = 40;
        });
    }
                }
