package com.tumugi.menu;

import com.tumugi.config.ServerConfig;
import com.tumugi.registry.ModRegistries;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.phys.Vec3;

public class DisenchantingTableMenu extends AbstractContainerMenu {

    public static final int BUTTON_TOGGLE_MODE = 0;
    public static final int BUTTON_PREV_ENCHANT = 1;
    public static final int BUTTON_NEXT_ENCHANT = 2;
    public static final int BUTTON_SELECT_BASE = 100;

    public static final int STATUS_EMPTY = 0;
    public static final int STATUS_READY = 1;
    public static final int STATUS_CURSE_BLOCKED = 2;

    private static final int ITEM_SLOT = 0;
    private static final int BOOK_SLOT = 1;
    private static final int RESULT_SLOT = 2;
    private static final int INV_START = 3;
    private static final int INV_END = 39;

    private final ContainerLevelAccess access;
    private final Player owner;
    private boolean extractAllMode = false;
    private int statusCode = STATUS_EMPTY;
    private int previewMinCost = 0;
    private int selectedIndex = 0;
    private boolean allowCurses = false;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> extractAllMode ? 1 : 0;
                case 1 -> statusCode;
                case 2 -> previewMinCost;
                case 3 -> selectedIndex;
                case 4 -> allowCurses ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> extractAllMode = (value != 0);
                case 1 -> statusCode = value;
                case 2 -> previewMinCost = Math.max(0, value);
                case 3 -> selectedIndex = Math.max(0, value);
                case 4 -> allowCurses = (value != 0);
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    private final SimpleContainer inputContainer = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            updateResult();
        }
    };

    private final SimpleContainer resultContainer = new SimpleContainer(1);

    public DisenchantingTableMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }

    public DisenchantingTableMenu(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(ModRegistries.disenchantingTableMenuType(), containerId);
        this.access = access;
        this.owner = playerInventory.player;
        this.allowCurses = canRemoveCurse(this.owner);

        this.addSlot(new Slot(this.inputContainer, 0, 34, 36) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        this.addSlot(new Slot(this.inputContainer, 1, 68, 36) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.BOOK);
            }
        });
        this.addSlot(new Slot(this.resultContainer, 0, 128, 36) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player player) {
                return canUseDisenchant(player) && !resultContainer.getItem(0).isEmpty();
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                super.onTake(player, stack);
                consumeForResult(player);
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 136 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 194));
        }
        this.addDataSlots(this.data);
    }

    public boolean isExtractAllMode() {
        return this.data.get(0) != 0;
    }

    public int getStatusCode() {
        return this.data.get(1);
    }

    public int getPreviewMinXp() {
        int cost = this.data.get(2);
        return cost <= 0 ? 0 : (int) Math.ceil(cost / 2.0);
    }

    public int getPreviewMaxXp() {
        int half = getPreviewMinXp();
        return half <= 0 ? 0 : Math.max(half, half * 2 - 1);
    }

    public int getSelectedIndex() {
        return this.data.get(3);
    }

    public List<Object2IntMap.Entry<Holder<Enchantment>>> getRemovableEntriesForDisplay() {
        ItemStack input = this.inputContainer.getItem(0);
        if (input.isEmpty()) {
            return List.of();
        }
        return getRemovableEntries(input, this.data.get(4) != 0);
    }

    public Component getSelectedEnchantmentLabel() {
        List<Object2IntMap.Entry<Holder<Enchantment>>> removable = getRemovableEntriesForDisplay();
        if (removable.isEmpty()) {
            return Component.empty();
        }
        int idx = Math.max(0, Math.min(getSelectedIndex(), removable.size() - 1));
        Object2IntMap.Entry<Holder<Enchantment>> entry = removable.get(idx);
        return Enchantment.getFullname(entry.getKey(), entry.getIntValue());
    }

    private boolean canUseDisenchant(Player player) {
        if (player instanceof ServerPlayer serverPlayer && serverPlayer.level().getServer() != null) {
            return ServerConfig.canUseDisenchantingTable(serverPlayer.level().getServer(), serverPlayer);
        }
        return true;
    }

    private static boolean canRemoveCurse(Player player) {
        return player.isCreative() || ServerConfig.isAllowCurseDisenchantInSurvival();
    }

    private static DataComponentType<ItemEnchantments> enchantmentComponentFor(ItemStack stack) {
        return stack.is(Items.ENCHANTED_BOOK) ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS;
    }

    private static ItemEnchantments getEnchantments(ItemStack stack) {
        return stack.getOrDefault(enchantmentComponentFor(stack), ItemEnchantments.EMPTY);
    }

    private static List<Object2IntMap.Entry<Holder<Enchantment>>> getRemovableEntries(ItemStack stack, Player player) {
        return getRemovableEntries(stack, canRemoveCurse(player));
    }

    private static List<Object2IntMap.Entry<Holder<Enchantment>>> getRemovableEntries(ItemStack stack, boolean allowCurses) {
        ItemEnchantments enchantments = getEnchantments(stack);
        if (enchantments.isEmpty()) {
            return List.of();
        }
        List<Object2IntMap.Entry<Holder<Enchantment>>> result = new ArrayList<>();
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
            if (!allowCurses && entry.getKey().is(EnchantmentTags.CURSE)) {
                continue;
            }
            result.add(entry);
        }
        result.sort(Comparator.comparing(entry -> entry.getKey().getRegisteredName()));
        return result;
    }

    private List<Object2IntMap.Entry<Holder<Enchantment>>> selectEntriesToExtract(
            ItemStack input,
            ItemEnchantments all,
            List<Object2IntMap.Entry<Holder<Enchantment>>> removable
    ) {
        if (removable.isEmpty()) {
            return List.of();
        }
        // Prevent 1-to-1 no-op copy of an entire enchanted book onto another book
        if (input.is(Items.ENCHANTED_BOOK)) {
            if (all.size() <= 1) {
                return List.of();
            }
            if (this.extractAllMode && removable.size() == all.size()) {
                return List.of();
            }
        }
        if (this.extractAllMode) {
            return removable;
        }
        int clamped = Math.max(0, Math.min(this.selectedIndex, removable.size() - 1));
        this.selectedIndex = clamped;
        return List.of(removable.get(clamped));
    }

    private static int sumMinCost(List<Object2IntMap.Entry<Holder<Enchantment>>> entries) {
        int total = 0;
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : entries) {
            total += Math.max(0, entry.getKey().value().getMinCost(entry.getIntValue()));
        }
        return Math.min(Short.MAX_VALUE, total);
    }

    private void updateResult() {
        this.allowCurses = canRemoveCurse(this.owner);
        ItemStack input = this.inputContainer.getItem(0);
        ItemStack book = this.inputContainer.getItem(1);

        if (input.isEmpty()) {
            this.statusCode = STATUS_EMPTY;
            this.previewMinCost = 0;
            this.selectedIndex = 0;
            this.resultContainer.setItem(0, ItemStack.EMPTY);
            this.broadcastChanges();
            return;
        }

        ItemEnchantments all = getEnchantments(input);
        if (all.isEmpty()) {
            this.statusCode = STATUS_EMPTY;
            this.previewMinCost = 0;
            this.selectedIndex = 0;
            this.resultContainer.setItem(0, ItemStack.EMPTY);
            this.broadcastChanges();
            return;
        }

        List<Object2IntMap.Entry<Holder<Enchantment>>> removable = getRemovableEntries(input, this.allowCurses);
        if (removable.isEmpty()) {
            this.statusCode = STATUS_CURSE_BLOCKED;
            this.previewMinCost = 0;
            this.selectedIndex = 0;
            this.resultContainer.setItem(0, ItemStack.EMPTY);
            this.broadcastChanges();
            return;
        }
        this.selectedIndex = Math.max(0, Math.min(this.selectedIndex, removable.size() - 1));

        List<Object2IntMap.Entry<Holder<Enchantment>>> toExtract = selectEntriesToExtract(input, all, removable);
        if (toExtract.isEmpty() || book.isEmpty() || !book.is(Items.BOOK)) {
            this.statusCode = STATUS_EMPTY;
            this.previewMinCost = 0;
            this.resultContainer.setItem(0, ItemStack.EMPTY);
            this.broadcastChanges();
            return;
        }

        ItemStack outBook = new ItemStack(Items.ENCHANTED_BOOK);
        ItemEnchantments.Mutable outMut = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : toExtract) {
            outMut.set(entry.getKey(), entry.getIntValue());
        }
        outBook.set(DataComponents.STORED_ENCHANTMENTS, outMut.toImmutable());

        this.statusCode = STATUS_READY;
        this.previewMinCost = sumMinCost(toExtract);
        this.resultContainer.setItem(0, outBook);
        this.broadcastChanges();
    }

    private void consumeForResult(Player player) {
        ItemStack input = this.inputContainer.getItem(0);
        ItemStack book = this.inputContainer.getItem(1);
        if (input.isEmpty() || book.isEmpty() || !book.is(Items.BOOK)) {
            updateResult();
            return;
        }

        ItemEnchantments all = getEnchantments(input);
        List<Object2IntMap.Entry<Holder<Enchantment>>> removable = getRemovableEntries(input, player);
        List<Object2IntMap.Entry<Holder<Enchantment>>> toExtract = selectEntriesToExtract(input, all, removable);
        if (toExtract.isEmpty()) {
            updateResult();
            return;
        }

        int totalMinCost = sumMinCost(toExtract);
        Set<Holder<Enchantment>> toRemove = new HashSet<>();
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : toExtract) {
            toRemove.add(entry.getKey());
        }

        DataComponentType<ItemEnchantments> compType = enchantmentComponentFor(input);
        ItemEnchantments current = input.getOrDefault(compType, ItemEnchantments.EMPTY);
        ItemEnchantments.Mutable remaining = new ItemEnchantments.Mutable(current);
        remaining.removeIf(toRemove::contains);
        ItemEnchantments updated = remaining.toImmutable();

        if (input.is(Items.ENCHANTED_BOOK)) {
            if (updated.isEmpty()) {
                this.inputContainer.setItem(0, new ItemStack(Items.BOOK));
            } else {
                input.set(DataComponents.STORED_ENCHANTMENTS, updated);
            }
        } else {
            input.set(DataComponents.ENCHANTMENTS, updated);
            if (updated.isEmpty()) {
                input.remove(DataComponents.REPAIR_COST);
            }
        }

        this.inputContainer.removeItem(1, 1);

        if (!player.level().isClientSide) {
            if (totalMinCost > 0) {
                int half = (int) Math.ceil(totalMinCost / 2.0);
                int xp = half + player.level().getRandom().nextInt(half);
                if (this.access == ContainerLevelAccess.NULL && player.level() instanceof ServerLevel sl) {
                    ExperienceOrb.award(sl, player.position(), xp);
                } else {
                    this.access.execute((lvl, pos) -> {
                        if (lvl instanceof ServerLevel sl) {
                            ExperienceOrb.award(sl, Vec3.atCenterOf(pos).add(0.0, 0.5, 0.0), xp);
                        }
                    });
                }
            }
            player.level().playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.GRINDSTONE_USE,
                    SoundSource.BLOCKS,
                    0.8F,
                    1.0F
            );
        }
        updateResult();
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (!canUseDisenchant(player)) {
            return false;
        }
        if (buttonId == BUTTON_TOGGLE_MODE) {
            this.extractAllMode = !this.extractAllMode;
            updateResult();
            return true;
        }
        if (buttonId == BUTTON_PREV_ENCHANT || buttonId == BUTTON_NEXT_ENCHANT) {
            List<Object2IntMap.Entry<Holder<Enchantment>>> removable = getRemovableEntries(this.inputContainer.getItem(0), player);
            if (removable.size() > 1) {
                int delta = buttonId == BUTTON_PREV_ENCHANT ? -1 : 1;
                this.selectedIndex = (this.selectedIndex + delta + removable.size()) % removable.size();
            } else {
                this.selectedIndex = 0;
            }
            updateResult();
            return true;
        }
        if (buttonId >= BUTTON_SELECT_BASE) {
            List<Object2IntMap.Entry<Holder<Enchantment>>> removable = getRemovableEntries(this.inputContainer.getItem(0), player);
            int targetIdx = buttonId - BUTTON_SELECT_BASE;
            if (targetIdx >= 0 && targetIdx < removable.size()) {
                this.selectedIndex = targetIdx;
                updateResult();
                return true;
            }
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        if (slotIndex < 0 || slotIndex >= this.slots.size()) {
            return ItemStack.EMPTY;
        }
        Slot slot = this.slots.get(slotIndex);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (slotIndex == RESULT_SLOT) {
            if (!canUseDisenchant(player)) {
                return ItemStack.EMPTY;
            }
            if (!this.moveItemStackTo(stack, INV_START, INV_END, true)) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, original);
            return original;
        }

        if (slotIndex == ITEM_SLOT || slotIndex == BOOK_SLOT) {
            if (!this.moveItemStackTo(stack, INV_START, INV_END, true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(Items.BOOK)) {
            if (!this.moveItemStackTo(stack, BOOK_SLOT, BOOK_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (this.inputContainer.getItem(0).isEmpty()) {
            if (!this.moveItemStackTo(stack, ITEM_SLOT, ITEM_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        updateResult();
        return original;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.resultContainer.setItem(0, ItemStack.EMPTY);
        this.clearContainer(player, this.inputContainer);
    }

    @Override
    public boolean stillValid(Player player) {
        if (!player.isAlive() || !canUseDisenchant(player)) {
            return false;
        }
        return stillValid(this.access, player, ModRegistries.disenchantingTableBlock());
    }
}
