package com.nyfaria.perfectplushieapi.entity;

import com.nyfaria.perfectplushieapi.api.PlushieStore;
import com.nyfaria.perfectplushieapi.init.PlushieBlockInit;
import com.nyfaria.perfectplushieapi.init.PlushieTags;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.*;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

public class WanderingPlushieTrader extends WanderingTrader implements GeoEntity {
    // NOTE: These trades used to be built in a static initializer. The API's entity
    // class can be loaded while a consumer mod's BlockInit has not run yet, which
    // left PlushieStore empty and made the trader offer no plushies at all
    // (issue #17). Build the map lazily, on first use, when PlushieStore is populated.
    public static final Int2ObjectMap<VillagerTrades.ItemListing[]> TRADES = new Int2ObjectOpenHashMap<>();
    private static volatile boolean tradesBuilt;

    private static void ensureTrades() {
        if (tradesBuilt) {
            return;
        }
        synchronized (TRADES) {
            if (tradesBuilt) {
                return;
            }
            TRADES.put(1, PlushieStore.plushieBlocks.stream()
                    .map(blockRegistryObject -> new VillagerTrades.ItemsForEmeralds(blockRegistryObject.get(), 5, 1, 1, 1))
                    .toArray(VillagerTrades.ItemListing[]::new));
            TRADES.put(2, PlushieStore.playerBlocksCommon.stream()
                    .filter(registryObject -> registryObject.get().defaultBlockState().is(PlushieTags.ACTIVE_PLAYER_PLUSHIES))
                    .map(blockRegistryObject -> new VillagerTrades.ItemsForEmeralds(blockRegistryObject.get(), 10, 1, 1, 1))
                    .toArray(VillagerTrades.ItemListing[]::new));
            TRADES.put(3, PlushieStore.playerBlocksRare.stream()
                    .filter(registryObject -> registryObject.get().defaultBlockState().is(PlushieTags.ACTIVE_PLAYER_PLUSHIES))
                    .map(blockRegistryObject -> new VillagerTrades.ItemsForEmeralds(blockRegistryObject.get(), 15, 1, 1, 1))
                    .toArray(VillagerTrades.ItemListing[]::new));
            TRADES.put(4, PlushieStore.playerBlocksEpic.stream()
                    .filter(registryObject -> registryObject.get().defaultBlockState().is(PlushieTags.ACTIVE_PLAYER_PLUSHIES))
                    .map(blockRegistryObject -> new VillagerTrades.ItemsForEmeralds(blockRegistryObject.get(), 20, 1, 1, 1))
                    .toArray(VillagerTrades.ItemListing[]::new));
            tradesBuilt = true;
        }
    }

    /** Ensures the lazily built trade map is populated and returns it. */
    public static Int2ObjectMap<VillagerTrades.ItemListing[]> getTrades() {
        ensureTrades();
        return TRADES;
    }

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public WanderingPlushieTrader(EntityType<? extends WanderingTrader> $$0, Level $$1) {
        super($$0, $$1);
    }

    @Override
    protected void updateTrades() {
        ensureTrades();
        VillagerTrades.ItemListing[] commonTrades = TRADES.get(1);
        VillagerTrades.ItemListing[] playerPlushieTrades = TRADES.get(2);
        VillagerTrades.ItemListing[] playerPlushieTradesRare = TRADES.get(3);
        VillagerTrades.ItemListing[] playerPlushieTradesEpic = TRADES.get(4);
        if (commonTrades != null && playerPlushieTrades != null && playerPlushieTradesRare != null && playerPlushieTradesEpic != null) {
            MerchantOffers offers = this.getOffers();
            this.addOffersFromItemListings(offers, commonTrades, 5);
            this.addOffersFromItemListings(offers, playerPlushieTrades, 1);
            this.addOffersFromItemListings(offers, playerPlushieTradesRare, random.nextInt(2));
            if (random.nextFloat() <= 0.1f && playerPlushieTradesEpic.length > 0) {
                int nextInt = this.random.nextInt(playerPlushieTradesEpic.length);
                VillagerTrades.ItemListing itemListing = playerPlushieTradesEpic[nextInt];
                MerchantOffer offer = itemListing.getOffer(this, this.random);
                if (offer != null) {
                    offers.add(offer);
                }
            }
        }
    }


    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {

    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
