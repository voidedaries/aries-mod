package dev.voidedaries.aries.client.feature;

import dev.voidedaries.aries.Aries;
import dev.voidedaries.aries.client.feature.entry.FeatureEntry;
import dev.voidedaries.aries.client.feature.features.*;
import dev.voidedaries.aries.client.feature.types.AriesConfigType;

import java.util.ArrayList;
import java.util.List;

public class AriesFeatures {

    private static final List<AriesFeature> FEATURES = new ArrayList<>();

    // dev
    public static final HypixelEnvironmentOverrideFeature HYPIXEL_ENVIRONMENT_OVERRIDE =
        register(new HypixelEnvironmentOverrideFeature());

    public static final MinecraftWarningLogSuppressionFeature MINECRAFT_WARNING_LOG_SUPPRESSION =
        register(new MinecraftWarningLogSuppressionFeature());

    public static final PropertyValidationErrorSuppressionFeature PROPERTY_VALIDATION_ERROR_SUPPRESSION =
        register(new PropertyValidationErrorSuppressionFeature());

    // dungeons
    public static final OldMasterStarColoursFeature OLD_MASTER_STAR_COLOURS =
        register(new OldMasterStarColoursFeature());

    // chat
    public static final CompactChatFeature COMPACT_CHAT = register(new CompactChatFeature());
    public static final CompactChatTimeFeature COMPACT_CHAT_TIME = register(new CompactChatTimeFeature());

    public static final PeekChatFeature PEEK_CHAT = register(new PeekChatFeature());
    public static final ScrollPeekChatFeature SCROLL_PEEK_CHAT = register(new ScrollPeekChatFeature());

    // command
    public static final SkipCommandConfirmFeature SKIP_COMMAND_CONFIRM = register(new SkipCommandConfirmFeature());

    // crimson isle
    public static final AshfangDeathModeFeature ASHFANG_DEATH_MODE = register(new AshfangDeathModeFeature());
    public static final AshfangMobsColorFeature ASHFANG_MOBS_COLOR = register(new AshfangMobsColorFeature());
    public static final BlazingSoulTrajectoryFeature BLAZING_SOUL_TRAJECTORY =
        register(new BlazingSoulTrajectoryFeature());

    // critter safari
    public static final UniqueCritterFeature UNIQUE_CRITTER = register(new UniqueCritterFeature());

    // settings
    public static final GUILocationButtonFeature GUI_LOCATION_BUTTON = register(new GUILocationButtonFeature());
    public static final GUILocationKeyFeature GUI_LOCATION_KEY = register(new GUILocationKeyFeature());
    public static final AriesPauseMenuButtonFeature ARIES_PAUSE_MENU_BUTTON = register(new AriesPauseMenuButtonFeature());

    // torrhus canyon
    public static final HoneyhiveDisplayFeature HONEYHVE_DISPLAY = register(new HoneyhiveDisplayFeature());

    // visuals
    public static final EtherwarpOutlineFeature ETHERWARP_OUTLINE =
        register(new EtherwarpOutlineFeature());

    public static final HeldItemCustomisationFeature HELD_ITEM_CUSTOMISATION =
        register(new HeldItemCustomisationFeature());

    public static final HideArmorFeature HIDE_ARMOR = register(new HideArmorFeature());

    public static final ItemRarityScalingFeature ITEM_RARITY_SCALING = register(new ItemRarityScalingFeature());

    public static final LowFireFeature LOW_FIRE = register(new LowFireFeature());

    public static final PlayerCustomisationFeature PLAYER_CUSTOMISATION =
        register(new PlayerCustomisationFeature());

    public static final RemoveSecondLayerArmorFeature REMOVE_SECOND_LAYER_ARMOR =
        register(new RemoveSecondLayerArmorFeature());

    public static final ThirdPersonNameTagFeature THIRD_PERSON_NAME_TAG = register(new ThirdPersonNameTagFeature());

    // misc
    public static final FPSDisplayFeature FPS_DISPLAY = register(new FPSDisplayFeature());
    public static final HypixelPauseMenuButtonFeature HYPIXEL_PAUSE_MENU_BUTTON =
        register(new HypixelPauseMenuButtonFeature());
    public static final PersistentServerResourcePackFeature PERSISTENT_SERVER_RESOURCE_PACK =
        register(new PersistentServerResourcePackFeature());
    public static final TooltipScrollFeature TOOLTIP_SCROLL = register(new TooltipScrollFeature());

    private static <T extends AriesFeature> T register(T feature) {
        FEATURES.add(feature);
        return feature;
    }

    public static List<AriesFeature> getFeatures() {
        return FEATURES;
    }

    public static List<AriesConfigType<?>> getAllConfigs() {
        List<AriesConfigType<?>> list = new ArrayList<>();

        for (AriesFeature feature : FEATURES) {
            list.addAll(feature.getConfigs());

            for (FeatureEntry entry : feature.getEntries()) {
                list.addAll(entry.configs());
            }
        }

        return list;
    }

    public static void init() {
        Aries.log("AriesFeatures loaded");
    }

}
