package org.bukkit.craftbukkit.event;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import com.bergerkiller.bukkit.tc.fabric.bridge.MenuBridge;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.craftbukkit.CraftChunk;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.command.CraftCommandSender;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockRedstoneEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityPortalEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerSignOpenEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.server.RemoteServerCommandEvent;
import org.bukkit.event.server.ServerCommandEvent;
import org.bukkit.event.vehicle.VehicleDamageEvent;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.event.vehicle.VehicleEntityCollisionEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.event.world.EntitiesUnloadEvent;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

/** Fires the Bukkit events for what happens on the server. Called by the event callbacks and mixins of the mod. */
public final class CraftEventFactory {
    private static TeleportCause teleportCause = TeleportCause.UNKNOWN;

    private CraftEventFactory() {
    }

    /** Whether anything listens for an event. Avoids work for events that happen a lot. */
    private static boolean hasListeners(HandlerList handlers) {
        return Bukkit.getServer() != null && handlers.getRegisteredListeners().length != 0;
    }

    private static <T extends Event> T call(T event) {
        Bukkit.getPluginManager().callEvent(event);
        return event;
    }

    private static boolean callAllowed(Event event) {
        return !((Cancellable) call(event)).isCancelled();
    }

    private static Entity bukkit(net.minecraft.world.entity.Entity entity) {
        return CraftWorld.toBukkit(entity);
    }

    private static Player bukkit(ServerPlayer player) {
        return (Player) CraftWorld.toBukkit(player);
    }

    private static Location location(Level level, Vec3 pos, float yRot, float xRot) {
        return new Location(CraftWorld.of(level), pos.x, pos.y, pos.z, yRot, xRot);
    }

    // ================ Blocks ================

    /** @return false if the block should not respond to the change of the neighbouring block */
    public static boolean blockPhysics(Level level, BlockPos pos, BlockState state) {
        if (!(level instanceof ServerLevel) || !hasListeners(BlockPhysicsEvent.getHandlerList()) || !Bukkit.isPrimaryThread()) {
            return true;
        }
        return callAllowed(new BlockPhysicsEvent(CraftBlock.at(level, pos.immutable()), CraftBlockData.fromData(state)));
    }

    private static int getPower(BlockState state) {
        if (state.hasProperty(BlockStateProperties.POWER)) {
            return state.getValue(BlockStateProperties.POWER);
        } else if (state.hasProperty(BlockStateProperties.POWERED)) {
            return state.getValue(BlockStateProperties.POWERED) ? 15 : 0;
        } else if (state.hasProperty(BlockStateProperties.LIT)) {
            return state.getValue(BlockStateProperties.LIT) ? 15 : 0;
        }
        return -1;
    }

    /** Called when a block has changed. Fires the event if the redstone power of the block is different. */
    public static void blockChanged(Level level, BlockPos pos, BlockState oldState, BlockState newState) {
        if (oldState == null || oldState == newState || oldState.getBlock() != newState.getBlock()
                || !(level instanceof ServerLevel) || !hasListeners(BlockRedstoneEvent.getHandlerList()) || !Bukkit.isPrimaryThread()) {
            return;
        }
        int oldPower = getPower(oldState);
        int newPower = getPower(newState);
        if (oldPower != newPower) {
            call(new BlockRedstoneEvent(CraftBlock.at(level, pos.immutable()), oldPower, newPower));
        }
    }

    public static boolean blockBreak(ServerLevel level, BlockPos pos, ServerPlayer player) {
        return !hasListeners(BlockBreakEvent.getHandlerList())
                || callAllowed(new BlockBreakEvent(CraftBlock.at(level, pos), bukkit(player)));
    }

    /**
     * Called after the block is placed, before it is initialized for the player
     *
     * @return false if the block must be removed again
     */
    public static boolean blockPlace(ServerLevel level, BlockPos pos, BlockState replaced, BlockPos against,
                                     net.minecraft.world.item.ItemStack item, ServerPlayer player, InteractionHand hand) {
        if (!hasListeners(BlockPlaceEvent.getHandlerList())) {
            return true;
        }
        org.bukkit.block.BlockState replacedState = CraftBlockStates.create(CraftBlock.at(level, pos));
        replacedState.setBlockData(CraftBlockData.fromData(replaced));
        BlockPlaceEvent event = call(new BlockPlaceEvent(CraftBlock.at(level, pos), replacedState, CraftBlock.at(level, against),
                CraftItemStack.asCraftMirror(item), bukkit(player), true, CraftEquipmentSlot.getHand(hand)));
        return !event.isCancelled() && event.canBuild();
    }

    // ================ Signs ================

    private static Side side(SignTextSlot slot) {
        return slot == SignTextSlot.FRONT ? Side.FRONT : Side.BACK;
    }

    public static boolean signOpen(ServerPlayer player, SignBlockEntity sign, SignTextSlot slot, PlayerSignOpenEvent.Cause cause) {
        if (!hasListeners(PlayerSignOpenEvent.getHandlerList())) {
            return true;
        }
        return callAllowed(new PlayerSignOpenEvent(bukkit(player), (Sign) CraftBlock.at(sign.getLevel(), sign.getBlockPos()).getState(), side(slot), cause));
    }

    /** @return the text to put on the sign */
    public static SignText signChange(ServerPlayer player, SignBlockEntity sign, SignTextSlot slot, SignText oldText, SignText newText) {
        if (!hasListeners(SignChangeEvent.getHandlerList())) {
            return newText;
        }
        String[] lines = new String[SignText.LINES];
        for (int i = 0; i < lines.length; i++) {
            lines[i] = CraftChatMessage.fromComponent(newText.getMessages(false).get(i));
        }
        SignChangeEvent event = call(new SignChangeEvent(CraftBlock.at(sign.getLevel(), sign.getBlockPos()), bukkit(player), lines.clone(), side(slot)));
        if (event.isCancelled()) {
            return oldText;
        }
        SignText.Mutable result = newText.asMutable();
        for (int i = 0; i < lines.length; i++) {
            if (!lines[i].equals(event.getLine(i))) {
                result.setLine(i, CraftChatMessage.fromStringOrEmpty(event.getLine(i)));
            }
        }
        return result.asImmutable();
    }

    // ================ Entities ================

    public static boolean itemSpawn(ItemEntity item) {
        return !hasListeners(ItemSpawnEvent.getHandlerList()) || callAllowed(new ItemSpawnEvent((Item) bukkit(item)));
    }

    private static List<Entity> bukkit(List<? extends net.minecraft.world.entity.Entity> entities) {
        List<Entity> result = new ArrayList<>(entities.size());
        for (net.minecraft.world.entity.Entity entity : entities) {
            result.add(bukkit(entity));
        }
        return result;
    }

    public static void entitiesLoad(ServerLevel level, int x, int z, List<? extends net.minecraft.world.entity.Entity> entities) {
        if (hasListeners(EntitiesLoadEvent.getHandlerList())) {
            call(new EntitiesLoadEvent(new CraftChunk(level, x, z), bukkit(entities)));
        }
    }

    public static void entitiesUnload(ServerLevel level, int x, int z, List<? extends net.minecraft.world.entity.Entity> entities) {
        if (hasListeners(EntitiesUnloadEvent.getHandlerList())) {
            call(new EntitiesUnloadEvent(new CraftChunk(level, x, z), bukkit(entities)));
        }
    }

    private static final Map<ResourceKey<DamageType>, DamageCause> DAMAGE_CAUSES = Map.ofEntries(
            Map.entry(DamageTypes.IN_FIRE, DamageCause.FIRE),
            Map.entry(DamageTypes.CAMPFIRE, DamageCause.CAMPFIRE),
            Map.entry(DamageTypes.LIGHTNING_BOLT, DamageCause.LIGHTNING),
            Map.entry(DamageTypes.ON_FIRE, DamageCause.FIRE_TICK),
            Map.entry(DamageTypes.LAVA, DamageCause.LAVA),
            Map.entry(DamageTypes.HOT_FLOOR, DamageCause.HOT_FLOOR),
            Map.entry(DamageTypes.IN_WALL, DamageCause.SUFFOCATION),
            Map.entry(DamageTypes.CRAMMING, DamageCause.CRAMMING),
            Map.entry(DamageTypes.DROWN, DamageCause.DROWNING),
            Map.entry(DamageTypes.STARVE, DamageCause.STARVATION),
            Map.entry(DamageTypes.CACTUS, DamageCause.CONTACT),
            Map.entry(DamageTypes.SWEET_BERRY_BUSH, DamageCause.CONTACT),
            Map.entry(DamageTypes.STALAGMITE, DamageCause.CONTACT),
            Map.entry(DamageTypes.FALL, DamageCause.FALL),
            Map.entry(DamageTypes.ENDER_PEARL, DamageCause.FALL),
            Map.entry(DamageTypes.FLY_INTO_WALL, DamageCause.FLY_INTO_WALL),
            Map.entry(DamageTypes.FELL_OUT_OF_WORLD, DamageCause.VOID),
            Map.entry(DamageTypes.MAGIC, DamageCause.MAGIC),
            Map.entry(DamageTypes.INDIRECT_MAGIC, DamageCause.MAGIC),
            Map.entry(DamageTypes.WITHER, DamageCause.WITHER),
            Map.entry(DamageTypes.DRAGON_BREATH, DamageCause.DRAGON_BREATH),
            Map.entry(DamageTypes.DRY_OUT, DamageCause.DRYOUT),
            Map.entry(DamageTypes.FREEZE, DamageCause.FREEZE),
            Map.entry(DamageTypes.FALLING_BLOCK, DamageCause.FALLING_BLOCK),
            Map.entry(DamageTypes.FALLING_ANVIL, DamageCause.FALLING_BLOCK),
            Map.entry(DamageTypes.FALLING_STALACTITE, DamageCause.FALLING_BLOCK),
            Map.entry(DamageTypes.THORNS, DamageCause.THORNS),
            Map.entry(DamageTypes.SONIC_BOOM, DamageCause.SONIC_BOOM),
            Map.entry(DamageTypes.OUTSIDE_BORDER, DamageCause.WORLD_BORDER),
            Map.entry(DamageTypes.GENERIC_KILL, DamageCause.KILL));

    private static DamageCause getDamageCause(DamageSource source) {
        DamageCause cause = source.typeHolder().unwrapKey().map(DAMAGE_CAUSES::get).orElse(null);
        if (cause != null) {
            return cause;
        } else if (source.is(DamageTypeTags.IS_EXPLOSION)) {
            return source.getEntity() == null ? DamageCause.BLOCK_EXPLOSION : DamageCause.ENTITY_EXPLOSION;
        } else if (source.is(DamageTypeTags.IS_PROJECTILE)) {
            return DamageCause.PROJECTILE;
        }
        return source.getEntity() == null ? DamageCause.CUSTOM : DamageCause.ENTITY_ATTACK;
    }

    /** @return false if the entity should not be damaged */
    public static boolean entityDamage(net.minecraft.world.entity.Entity entity, DamageSource source, float amount) {
        if (!hasListeners(EntityDamageEvent.getHandlerList())) {
            return true;
        }
        net.minecraft.world.entity.Entity damager = source.getDirectEntity() == null ? source.getEntity() : source.getDirectEntity();
        EntityDamageEvent event = damager == null ? new EntityDamageEvent(bukkit(entity), getDamageCause(source), amount)
                : new EntityDamageByEntityEvent(bukkit(damager), bukkit(entity), getDamageCause(source), amount);
        call(event);
        if (event.isCancelled()) {
            return false;
        }
        bukkit(entity).setLastDamageCause(event);
        return true;
    }

    /** @return where to teleport the entity to, null to not teleport it */
    public static TeleportTransition entityPortal(net.minecraft.world.entity.Entity entity, TeleportTransition transition) {
        if (transition == null || entity instanceof ServerPlayer || !hasListeners(EntityPortalEvent.getHandlerList())) {
            return transition;
        }
        Location to = location(transition.newLevel(), transition.position(), transition.yRot(), transition.xRot());
        EntityPortalEvent event = call(new EntityPortalEvent(bukkit(entity), bukkit(entity).getLocation(), to.clone()));
        if (event.isCancelled() || event.getTo() == null) {
            return null;
        }
        return to.equals(event.getTo()) ? transition : withLocation(transition, event.getTo());
    }

    private static TeleportTransition withLocation(TeleportTransition transition, Location to) {
        return new TeleportTransition(((CraftWorld) to.getWorld()).getHandle(), new Vec3(to.getX(), to.getY(), to.getZ()),
                transition.deltaMovement(), to.getYaw(), to.getPitch(), Set.of(), transition.postTeleportTransition());
    }

    // ================ Vehicles ================

    /** @return damage to deal to the vehicle, negative if it should not be damaged */
    public static float vehicleDamage(net.minecraft.world.entity.Entity vehicle, DamageSource source, float damage) {
        if (!hasListeners(VehicleDamageEvent.getHandlerList()) || !(bukkit(vehicle) instanceof Vehicle bukkitVehicle)) {
            return damage;
        }
        VehicleDamageEvent event = call(new VehicleDamageEvent(bukkitVehicle, bukkit(source.getEntity()), damage));
        return event.isCancelled() ? -1.0F : (float) event.getDamage();
    }

    public static boolean vehicleEnter(net.minecraft.world.entity.Entity vehicle, net.minecraft.world.entity.Entity passenger) {
        if (!hasListeners(VehicleEnterEvent.getHandlerList()) || passenger.level().isClientSide()) {
            return true;
        }
        return !(bukkit(vehicle) instanceof Vehicle bukkitVehicle) || !(bukkit(passenger) instanceof LivingEntity living)
                || callAllowed(new VehicleEnterEvent(bukkitVehicle, living));
    }

    public static boolean vehicleExit(net.minecraft.world.entity.Entity vehicle, net.minecraft.world.entity.Entity passenger) {
        if (!hasListeners(VehicleExitEvent.getHandlerList()) || passenger.level().isClientSide()) {
            return true;
        }
        boolean allowed = !(bukkit(vehicle) instanceof Vehicle bukkitVehicle) || !(bukkit(passenger) instanceof LivingEntity living)
                || callAllowed(new VehicleExitEvent(bukkitVehicle, living));
        // An entity that is being removed from the server can't stay in the vehicle
        return allowed || passenger.isRemoved() || vehicle.isRemoved()
                || passenger instanceof ServerPlayer player && player.hasDisconnected();
    }

    public static boolean vehicleCollision(net.minecraft.world.entity.Entity vehicle, net.minecraft.world.entity.Entity entity) {
        return !hasListeners(VehicleEntityCollisionEvent.getHandlerList())
                || callAllowed(new VehicleEntityCollisionEvent((Vehicle) bukkit(vehicle), bukkit(entity)));
    }

    // ================ Players ================

    /** Teleports of players that are done by the action have this cause */
    public static <T> T withTeleportCause(TeleportCause cause, Supplier<T> action) {
        TeleportCause previous = teleportCause;
        teleportCause = cause;
        try {
            return action.get();
        } finally {
            teleportCause = previous;
        }
    }

    /** @return where to teleport the player to, null to not teleport the player */
    public static TeleportTransition playerTeleport(ServerPlayer player, TeleportTransition transition) {
        if (!hasListeners(PlayerTeleportEvent.getHandlerList()) || player.connection == null) {
            return transition;
        }
        net.minecraft.world.entity.PositionMoveRotation absolute = net.minecraft.world.entity.PositionMoveRotation.calculateAbsolute(
                net.minecraft.world.entity.PositionMoveRotation.of(player), net.minecraft.world.entity.PositionMoveRotation.of(transition), transition.relatives());
        Location to = location(transition.newLevel(), absolute.position(), absolute.yRot(), absolute.xRot());
        PlayerTeleportEvent event = call(new PlayerTeleportEvent(bukkit(player), bukkit(player).getLocation(), to.clone(), teleportCause));
        if (event.isCancelled() || event.getTo() == null) {
            return null;
        }
        return to.equals(event.getTo()) ? transition : withLocation(transition, event.getTo());
    }

    public static Component playerDeath(ServerPlayer player, Component deathMessage) {
        if (!hasListeners(PlayerDeathEvent.getHandlerList())) {
            return deathMessage;
        }
        String text = CraftChatMessage.fromComponent(deathMessage);
        PlayerDeathEvent event = call(new PlayerDeathEvent(bukkit(player), text));
        return text.equals(event.getDeathMessage()) ? deathMessage : CraftChatMessage.fromStringOrEmpty(event.getDeathMessage());
    }

    /** @return false if the player should keep the item */
    public static boolean playerDropItem(ServerPlayer player, ItemEntity item) {
        return !hasListeners(PlayerDropItemEvent.getHandlerList())
                || callAllowed(new PlayerDropItemEvent(bukkit(player), (Item) bukkit(item)));
    }

    /** @return null if nothing listens for the event */
    public static PlayerInteractEvent playerInteract(ServerPlayer player, Action action, BlockPos pos, Direction face, InteractionHand hand) {
        if (!hasListeners(PlayerInteractEvent.getHandlerList())) {
            return null;
        }
        net.minecraft.world.item.ItemStack item = player.getItemInHand(hand);
        Block block = pos == null ? null : CraftBlock.at(player.level(), pos);
        return call(new PlayerInteractEvent(bukkit(player), action, item.isEmpty() ? null : CraftItemStack.asCraftMirror(item),
                block, CraftBlock.notchToBlockFace(face), CraftEquipmentSlot.getHand(hand)));
    }

    /** @param position clicked position relative to the entity */
    public static boolean playerInteractEntity(ServerPlayer player, net.minecraft.world.entity.Entity entity, InteractionHand hand, Vec3 position) {
        if (hasListeners(PlayerInteractAtEntityEvent.getHandlerList()) && !callAllowed(new PlayerInteractAtEntityEvent(bukkit(player), bukkit(entity),
                new Vector(position.x, position.y, position.z), CraftEquipmentSlot.getHand(hand)))) {
            return false;
        }
        return !hasListeners(PlayerInteractEntityEvent.getHandlerList())
                || callAllowed(new PlayerInteractEntityEvent(bukkit(player), bukkit(entity), CraftEquipmentSlot.getHand(hand)));
    }

    public static boolean playerToggleFlight(ServerPlayer player, boolean flying) {
        return !hasListeners(PlayerToggleFlightEvent.getHandlerList()) || callAllowed(new PlayerToggleFlightEvent(bukkit(player), flying));
    }

    /** @return whether the player is allowed to start or stop sneaking */
    public static boolean playerToggleSneak(ServerPlayer player, boolean sneaking) {
        return !hasListeners(PlayerToggleSneakEvent.getHandlerList()) || callAllowed(new PlayerToggleSneakEvent(bukkit(player), sneaking));
    }

    // ================ Inventories ================

    private static InventoryView view(ServerPlayer player) {
        return ((MenuBridge) player.containerMenu).getBukkitView();
    }

    public static void inventoryClose(ServerPlayer player) {
        if (hasListeners(InventoryCloseEvent.getHandlerList()) && view(player) != null) {
            call(new InventoryCloseEvent(view(player)));
        }
    }

    private static ClickType getClickType(ContainerInput input, int slot, int button) {
        return switch (input) {
            case PICKUP -> slot == Slot_OUTSIDE_BORDER ? (button == 0 ? ClickType.WINDOW_BORDER_LEFT : ClickType.WINDOW_BORDER_RIGHT)
                    : button == 0 ? ClickType.LEFT : button == 1 ? ClickType.RIGHT : ClickType.UNKNOWN;
            case QUICK_MOVE -> button == 0 ? ClickType.SHIFT_LEFT : button == 1 ? ClickType.SHIFT_RIGHT : ClickType.UNKNOWN;
            case SWAP -> button == 40 ? ClickType.SWAP_OFFHAND : ClickType.NUMBER_KEY;
            case CLONE -> ClickType.MIDDLE;
            case THROW -> button == 1 ? ClickType.CONTROL_DROP : ClickType.DROP;
            case PICKUP_ALL -> ClickType.DOUBLE_CLICK;
            default -> ClickType.UNKNOWN;
        };
    }

    private static final int Slot_OUTSIDE_BORDER = -1;

    private static InventoryAction getAction(AbstractContainerMenu menu, ClickType click, int slotIndex) {
        net.minecraft.world.item.ItemStack cursor = menu.getCarried();
        Slot slot = slotIndex >= 0 && slotIndex < menu.slots.size() ? menu.getSlot(slotIndex) : null;
        if (slot == null) {
            return slotIndex != InventoryView.OUTSIDE || cursor.isEmpty() ? InventoryAction.NOTHING
                    : click == ClickType.LEFT ? InventoryAction.DROP_ALL_CURSOR
                    : click == ClickType.RIGHT ? InventoryAction.DROP_ONE_CURSOR : InventoryAction.NOTHING;
        }
        net.minecraft.world.item.ItemStack clicked = slot.getItem();
        return switch (click) {
            case LEFT, RIGHT -> {
                boolean left = click == ClickType.LEFT;
                if (clicked.isEmpty()) {
                    yield cursor.isEmpty() || !slot.mayPlace(cursor) ? InventoryAction.NOTHING
                            : left ? (cursor.getCount() <= slot.getMaxStackSize(cursor) ? InventoryAction.PLACE_ALL : InventoryAction.PLACE_SOME)
                            : InventoryAction.PLACE_ONE;
                } else if (cursor.isEmpty()) {
                    yield left ? InventoryAction.PICKUP_ALL : InventoryAction.PICKUP_HALF;
                } else if (net.minecraft.world.item.ItemStack.isSameItemSameComponents(clicked, cursor)) {
                    if (!slot.mayPlace(cursor)) {
                        yield InventoryAction.PICKUP_ALL;
                    }
                    int space = slot.getMaxStackSize(clicked) - clicked.getCount();
                    yield space <= 0 ? InventoryAction.NOTHING : !left || cursor.getCount() == 1 && space >= 1 && !left ? InventoryAction.PLACE_ONE
                            : cursor.getCount() <= space ? InventoryAction.PLACE_ALL : InventoryAction.PLACE_SOME;
                }
                yield slot.mayPlace(cursor) && cursor.getCount() <= slot.getMaxStackSize(cursor) ? InventoryAction.SWAP_WITH_CURSOR : InventoryAction.NOTHING;
            }
            case SHIFT_LEFT, SHIFT_RIGHT -> clicked.isEmpty() ? InventoryAction.NOTHING : InventoryAction.MOVE_TO_OTHER_INVENTORY;
            case NUMBER_KEY, SWAP_OFFHAND -> InventoryAction.HOTBAR_SWAP;
            case MIDDLE -> clicked.isEmpty() || !cursor.isEmpty() ? InventoryAction.NOTHING : InventoryAction.CLONE_STACK;
            case DROP -> clicked.isEmpty() ? InventoryAction.NOTHING : InventoryAction.DROP_ONE_SLOT;
            case CONTROL_DROP -> clicked.isEmpty() ? InventoryAction.NOTHING : InventoryAction.DROP_ALL_SLOT;
            case DOUBLE_CLICK -> cursor.isEmpty() ? InventoryAction.NOTHING : InventoryAction.COLLECT_TO_CURSOR;
            default -> InventoryAction.UNKNOWN;
        };
    }

    /** @return false if the click should have no effect */
    public static boolean inventoryClick(ServerPlayer player, int slot, int button, ContainerInput input) {
        AbstractContainerMenu menu = player.containerMenu;
        InventoryView view = view(player);
        if (view == null) {
            return true;
        }
        if (input == ContainerInput.QUICK_CRAFT) {
            // Dragging items across slots. Header 2 is the last packet that performs the change.
            if (AbstractContainerMenu.getQuickcraftHeader(button) != 2 || menu.quickcraftSlots.size() <= 1
                    || !hasListeners(InventoryDragEvent.getHandlerList())) {
                return true;
            }
            net.minecraft.world.item.ItemStack cursor = menu.getCarried();
            int type = AbstractContainerMenu.getQuickcraftType(button);
            int remaining = cursor.getCount();
            Map<Integer, ItemStack> items = new LinkedHashMap<>();
            for (Slot dragged : menu.quickcraftSlots) {
                int current = dragged.getItem().getCount();
                int max = Math.min(cursor.getMaxStackSize(), dragged.getMaxStackSize(cursor));
                int count = Math.min(AbstractContainerMenu.getQuickCraftPlaceCount(menu.quickcraftSlots.size(), type, cursor) + current, max);
                remaining -= count - current;
                items.put(dragged.index, CraftItemStack.asBukkitCopy(cursor.copyWithCount(count)));
            }
            InventoryDragEvent event = new InventoryDragEvent(view, CraftItemStack.asBukkitCopy(cursor.copyWithCount(Math.max(0, remaining))),
                    CraftItemStack.asBukkitCopy(cursor), type == 1, items);
            if (callAllowed(event)) {
                return true;
            }
            menu.resetQuickCraft();
            return false;
        }
        if (!hasListeners(InventoryClickEvent.getHandlerList())) {
            return true;
        }
        ClickType click = getClickType(input, slot, button);
        return callAllowed(new InventoryClickEvent(view, view.getSlotType(slot), slot, click, getAction(menu, click, slot),
                input == ContainerInput.SWAP ? button : -1));
    }

    /** @return false if the slot should not be changed */
    public static boolean inventoryCreative(ServerPlayer player, int slot, net.minecraft.world.item.ItemStack item) {
        InventoryView view = ((MenuBridge) player.inventoryMenu).getBukkitView();
        if (view == null || !hasListeners(InventoryCreativeEvent.getHandlerList())) {
            return true;
        }
        int rawSlot = slot < 0 ? InventoryView.OUTSIDE : slot;
        return callAllowed(new InventoryCreativeEvent(view, slot < 0 ? InventoryType.SlotType.OUTSIDE : view.getSlotType(rawSlot),
                rawSlot, CraftItemStack.asBukkitCopy(item)));
    }

    public static net.minecraft.world.item.ItemStack prepareAnvil(AnvilMenu menu, net.minecraft.world.item.ItemStack result) {
        InventoryView view = ((MenuBridge) menu).getBukkitView();
        if (view == null || !hasListeners(PrepareAnvilEvent.getHandlerList())) {
            return result;
        }
        PrepareAnvilEvent event = call(new PrepareAnvilEvent(view, CraftItemStack.asCraftCopy(CraftItemStack.asCraftMirror(result))));
        return CraftItemStack.asNMSCopy(event.getResult());
    }

    // ================ Commands ================

    /**
     * @param command Command without the /
     * @return command to run instead, null to not run a command
     */
    public static String playerCommand(ServerPlayer player, String command) {
        if (!hasListeners(PlayerCommandPreprocessEvent.getHandlerList())) {
            return command;
        }
        PlayerCommandPreprocessEvent event = call(new PlayerCommandPreprocessEvent(bukkit(player), "/" + command));
        return event.isCancelled() ? null : event.getMessage().startsWith("/") ? event.getMessage().substring(1) : event.getMessage();
    }

    /** @return command to run instead, null to not run a command */
    public static String serverCommand(CommandSourceStack source, String command) {
        if (!hasListeners(ServerCommandEvent.getHandlerList())) {
            return command;
        }
        String prefix = command.startsWith("/") ? "/" : "";
        ServerCommandEvent event = call(new ServerCommandEvent(CraftCommandSender.getSender(source), command.substring(prefix.length())));
        return event.isCancelled() || event.getCommand().isEmpty() ? null : prefix + event.getCommand();
    }

    /** @return command to run instead, null to not run a command */
    public static String remoteCommand(CommandSourceStack source, String command) {
        if (!hasListeners(RemoteServerCommandEvent.getHandlerList())) {
            return command;
        }
        RemoteServerCommandEvent event = call(new RemoteServerCommandEvent(CraftCommandSender.getSender(source), command));
        return event.isCancelled() || event.getCommand().isEmpty() ? null : event.getCommand();
    }
}
