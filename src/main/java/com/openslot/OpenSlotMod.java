package com.openslot;

import java.util.UUID;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

@Mod(OpenSlotMod.MODID)
public class OpenSlotMod {

  public static final String MODID = "curios_open_slot";
  private static final UUID MODIFIER_ID = UUID.fromString("5c1f5a54-8d3e-4c55-9a1a-0f7e2b6a9d11");

  public OpenSlotMod() {
    MinecraftForge.EVENT_BUS.register(this);
  }

  @SubscribeEvent
  public void onPlayerTick(TickEvent.PlayerTickEvent event) {
    if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER) {
      return;
    }
    Player player = event.player;

    if (player.tickCount % 5 != 0) {
      return;
    }
    CuriosApi.getCuriosInventory(player).ifPresent(inventory -> {
      for (ICurioStacksHandler handler : inventory.getCurios().values()) {
        adjust(handler);
      }
    });
  }

  private static void adjust(ICurioStacksHandler handler) {
    int slots = handler.getSlots();

    if (slots <= 0) {
      return;
    }
    IDynamicStackHandler stacks = handler.getStacks();
    int empty = 0;

    for (int i = 0; i < slots; i++) {
      if (stacks.getStackInSlot(i).isEmpty()) {
        empty++;
      }
    }
    AttributeModifier current = handler.getModifiers().get(MODIFIER_ID);
    int extra = current == null ? 0 : (int) current.getAmount();
    int newExtra = extra;

    if (empty == 0) {
      newExtra = extra + 1;
    } else if (extra > 0 && empty >= 2 && stacks.getStackInSlot(slots - 1).isEmpty()) {
      newExtra = extra - 1;
    }

    if (newExtra == extra) {
      return;
    }
    handler.removeModifier(MODIFIER_ID);

    if (newExtra > 0) {
      handler.addPermanentModifier(new AttributeModifier(MODIFIER_ID, "curios_open_slot",
          newExtra, AttributeModifier.Operation.ADDITION));
    }
    handler.update();
  }
}
