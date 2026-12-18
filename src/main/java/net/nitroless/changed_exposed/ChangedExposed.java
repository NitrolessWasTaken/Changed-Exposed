package net.nitroless.changed_exposed;

import com.mojang.logging.LogUtils;
import net.ltxprogrammer.changed.Changed;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.nitroless.changed_exposed.network.DebugNetworkChannel;
import net.nitroless.changed_exposed.player.IPlayerData;
import net.nitroless.changed_exposed.player.PlayerDataProvider;
import net.nitroless.changed_exposed.player.PlayerDataUtil;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(ChangedExposed.MODID)
public class ChangedExposed {
    public static final String MODID = "changed_exposed";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // this stuff stays for now
    public static final RegistryObject<Block> EXAMPLE_BLOCK = BLOCKS.register("example_block", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE)));
    public static final RegistryObject<Item> EXAMPLE_BLOCK_ITEM = ITEMS.register("example_block", () -> new BlockItem(EXAMPLE_BLOCK.get(), new Item.Properties()));

    public static final RegistryObject<Item> EXAMPLE_ITEM = ITEMS.register("example_item", () -> new Item(new Item.Properties().food(new FoodProperties.Builder().alwaysEat().nutrition(1).saturationMod(2f).build())));

    public static final RegistryObject<CreativeModeTab> EXPOSED = CREATIVE_MODE_TABS.register("changed_exposed", () -> CreativeModeTab.builder().icon(() -> EXAMPLE_ITEM.get().getDefaultInstance()).displayItems((parameters, output) -> {
        output.accept(EXAMPLE_ITEM.get()); // Add the example item to the tab. For your own tabs, this method is preferred over the event
        output.accept(EXAMPLE_BLOCK_ITEM.get());
    }).build());


    public ChangedExposed() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerCapabilities);

        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);

        MinecraftForge.EVENT_BUS.register(this);

        modEventBus.addListener(this::addCreative);

        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, ChangedExposedServerConfig.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ChangedExposedClientConfig.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        // Some common setup code
        LOGGER.info("wee are loading");
        Changed.LOGGER.info("(changed_exposed) hello changed mod");
        event.enqueueWork(DebugNetworkChannel::register);
    }
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == ChangedExposed.EXPOSED.getKey()) event.accept(EXAMPLE_BLOCK_ITEM);
    }
    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(IPlayerData.class);
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        LOGGER.info("hello minecraft world");
        if (ChangedExposedServerConfig.DEBUG.get()) {
            // don't @ me
            // ...so toString() did NOT mean what i thought it did
            ChangedExposed.LOGGER.info("PALE_INFECTED_THRESHOLD = " + ChangedExposedServerConfig.PALE_INFECTED_THRESHOLD.get());
            ChangedExposed.LOGGER.info("PALE_STAGE1_THRESHOLD = " + ChangedExposedServerConfig.PALE_STAGE1_THRESHOLD.get());
            ChangedExposed.LOGGER.info("PALE_STAGE2_THRESHOLD = " + ChangedExposedServerConfig.PALE_STAGE2_THRESHOLD.get());
            ChangedExposed.LOGGER.info("PALE_STAGE3_THRESHOLD = " + ChangedExposedServerConfig.PALE_STAGE3_THRESHOLD.get());
            ChangedExposed.LOGGER.info("PALE_TERMINAL_THRESHOLD = " + ChangedExposedServerConfig.PALE_TERMINAL_THRESHOLD.get());

            ChangedExposed.LOGGER.info("PALE_STAGE1_DMG_TIMER = " + ChangedExposedServerConfig.PALE_STAGE1_DMG_TIMER.get());
            ChangedExposed.LOGGER.info("PALE_STAGE2_DMG_TIMER = " + ChangedExposedServerConfig.PALE_STAGE2_DMG_TIMER.get());
            ChangedExposed.LOGGER.info("PALE_STAGE3_DMG_TIMER = " + ChangedExposedServerConfig.PALE_STAGE3_DMG_TIMER.get());
            ChangedExposed.LOGGER.info("PALE_TERMINAL_DMG_TIMER = " + ChangedExposedServerConfig.PALE_TERMINAL_DMG_TIMER.get());

            ChangedExposed.LOGGER.debug("PALE_STAGE1_DMG = " + ChangedExposedServerConfig.PALE_STAGE1_DMG.get());
            ChangedExposed.LOGGER.debug("PALE_STAGE2_DMG = " + ChangedExposedServerConfig.PALE_STAGE2_DMG.get());
            ChangedExposed.LOGGER.debug("PALE_STAGE3_DMG = " + ChangedExposedServerConfig.PALE_STAGE3_DMG.get());
            ChangedExposed.LOGGER.debug("PALE_TERMINAL_DMG = " + ChangedExposedServerConfig.PALE_TERMINAL_DMG.get());

            ChangedExposed.LOGGER.debug("PALE_EFFECTIVITY_RANGE = " + ChangedExposedServerConfig.PALE_EFFECTIVITY_RANGE.get());
            ChangedExposed.LOGGER.debug("PALE_CURE_CHANCE = " + ChangedExposedServerConfig.PALE_CURE_CHANCE.get());

            ChangedExposed.LOGGER.debug("NERF_LATEX = " + ChangedExposedServerConfig.NERF_LATEX.get());
        }
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ForgeEvents {
        @SubscribeEvent
        public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
            if (event.getObject() instanceof Player) {
                if (!event.getObject().getCapability(PlayerDataProvider.PLAYER_DATA).isPresent())
                    event.addCapability(new ResourceLocation(ChangedExposed.MODID, "player_data"), new PlayerDataProvider());
            }
        }
        @SubscribeEvent
        public static void onPlayerCloned(PlayerEvent.Clone event) {
            if (event.isWasDeath()) {
                event.getOriginal().getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(oldData -> {
                    event.getEntity().getCapability(PlayerDataProvider.PLAYER_DATA).ifPresent(newData -> {
                        newData.setCuredState(oldData.getCuredState());
                        if (!ChangedExposedServerConfig.PALE_CLEAR_ON_DEATH.get()) {
                            // coulda put it in one line but ew
                            final int amount = (int)(ChangedExposedServerConfig.PALE_REGRESS_ON_DEATH_AMOUNT.get()*20);
                            newData.setExposure(oldData.getExposure() - amount);
                        }
                    });
                });
            }
        }

        @SubscribeEvent
        public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof ServerPlayer serverPlayer) {
                PlayerDataUtil.syncIntegers(serverPlayer);
                PlayerDataUtil.syncBooleans(serverPlayer);
            }
        }
    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            // Some client setup code
            // LOGGER.info("");
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
    }
}
