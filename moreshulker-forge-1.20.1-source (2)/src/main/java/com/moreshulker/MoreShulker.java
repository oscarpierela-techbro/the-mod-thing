package com.moreshulker;

import java.util.EnumMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

@Mod(MoreShulker.ID)
public class MoreShulker {
    public static final String ID = "moreshulker";
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ID);
    private static final DeferredRegister<RecipeSerializer<?>> RECIPES = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final EnumMap<Tier, RegistryObject<Block>> SHULKERS = new EnumMap<>(Tier.class);
    public static final EnumMap<Tier, RegistryObject<Item>> SHULKER_ITEMS = new EnumMap<>(Tier.class);

    static {
        for (Tier tier : Tier.values()) {
            RegistryObject<Block> block = BLOCKS.register(tier.id(), () -> new TieredShulkerBlock(tier,
                    BlockBehaviour.Properties.of().strength(2.0F, 6.0F).sound(SoundType.STONE).noOcclusion()));
            SHULKERS.put(tier, block);
            SHULKER_ITEMS.put(tier, ITEMS.register(tier.id(), () -> {
                Item.Properties p = new Item.Properties().stacksTo(1);
                if (tier == Tier.NETHERITE) p.fireResistant();
                return new ShulkerItem(block.get(), p);
            }));
        }
    }

    public static final RegistryObject<BlockEntityType<ShulkerEntity>> BLOCK_ENTITY = BLOCK_ENTITIES.register("shulker",
            () -> BlockEntityType.Builder.of(ShulkerEntity::new,
                    SHULKERS.values().stream().map(RegistryObject::get).toArray(Block[]::new)).build(null));
    public static final RegistryObject<MenuType<ShulkerMenu>> MENU = MENUS.register("shulker",
            () -> IForgeMenuType.create((id, inv, buf) -> {
                Tier tier = buf.readEnum(Tier.class);
                return new ShulkerMenu(id, inv, new net.minecraft.world.SimpleContainer(tier.slots), tier);
            }));
    public static final RegistryObject<RecipeSerializer<UpgradeRecipe>> UPGRADE = RECIPES.register("upgrade", UpgradeRecipe.Serializer::new);

    static {
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.moreshulker"))
                .icon(() -> new ItemStack(SHULKER_ITEMS.get(Tier.NETHERITE).get()))
                .displayItems((params, out) -> SHULKER_ITEMS.values().forEach(i -> out.accept(i.get())))
                .build());
    }

    public static ResourceLocation rl(String path) { return new ResourceLocation(ID, path); }

    public MoreShulker() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        for (DeferredRegister<?> r : new DeferredRegister<?>[]{BLOCKS, ITEMS, BLOCK_ENTITIES, MENUS, RECIPES, TABS}) r.register(bus);
    }
}
