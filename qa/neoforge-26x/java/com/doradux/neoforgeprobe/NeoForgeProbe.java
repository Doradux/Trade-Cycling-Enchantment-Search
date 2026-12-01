package com.doradux.neoforgeprobe;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.lang.reflect.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffers;
import net.neoforged.neoforge.client.event.ScreenEvent;

import net.neoforged.neoforge.client.event.ClientTickEvent;

import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

/** Local QA only: create a disposable world, interact with actual villagers, validate addon state. */
@Mod("doradux_neoforge_probe")
public final class NeoForgeProbe {
    private int phase, ticks, paletteFarmer;
    private boolean done, spawned;
    private Object absent;
    private int attemptsBefore;
    private final StringBuilder evidence = new StringBuilder();
    public NeoForgeProbe() {
        NeoForge.EVENT_BUS.register(this);
        System.out.println("TC_NEOFORGE_PROBE_REGISTERED");
    }
    private static net.minecraft.client.gui.screens.Screen activeScreen(Minecraft mc) {
        try {
            var c=Class.forName("com.doradux.tradesearchcycler.PlatformScreen");
            return (net.minecraft.client.gui.screens.Screen)c.getMethod("current",Minecraft.class).invoke(null,mc);
        } catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
    }
    private static void openScreen(Minecraft mc,net.minecraft.client.gui.screens.Screen screen) {
        try {
            var c=Class.forName("com.doradux.tradesearchcycler.PlatformScreen");
            var m=c.getDeclaredMethod("open",Minecraft.class,net.minecraft.client.gui.screens.Screen.class);
            m.setAccessible(true);m.invoke(null,mc,screen);
        } catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
    }
    private void note(String s) {
        evidence.append(s).append('\n');
        System.out.println("TC_NEOFORGE_QA " + s);
    }
    private void next() { phase++; ticks=0; }
    private void check(boolean ok,String message) {
        if (!ok) throw new AssertionError(message);
        note(message);
    }
    private static Object field(Object o,String name) throws Exception {
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
    }
    private static Object call(Object o,String name,Class<?>[] types,Object... args) throws Exception {
        Method m=o.getClass().getDeclaredMethod(name,types);m.setAccessible(true);return m.invoke(o,args);
    }
    private static Object value(Object o,String name) throws Exception {return call(o,name,new Class<?>[0]);}
    private static List<?> catalog(Object screen) throws Exception {return (List<?>)field(screen,"catalog");}
    private static ItemStack icon(Object e) throws Exception {return (ItemStack)value(e,"icon");}
    private static int level(Object e) throws Exception {return (Integer)value(e,"level");}
    private static boolean locked(Object screen,Object entry) throws Exception {
        return (Boolean)call(screen,"entryLocked",new Class<?>[]{entry.getClass()},entry);
    }
    private static boolean contains(MerchantOffers offers,Object entry) throws Exception {
        Class<?> c=Class.forName("com.doradux.tradesearchcycler.TradeCatalog");
        Method m=c.getDeclaredMethod("contains",MerchantOffers.class,entry.getClass());m.setAccessible(true);
        return (Boolean)m.invoke(null,offers,entry);
    }
    private void interact(Minecraft mc,net.minecraft.resources.ResourceKey<VillagerProfession> profession) {
        var candidates=mc.level.getEntitiesOfClass(Villager.class,mc.player.getBoundingBox().inflate(8),
                v->v.getVillagerData().profession().is(profession));
        if (!candidates.isEmpty()) {
            mc.gameMode.interact(mc.player,candidates.get(0),new net.minecraft.world.phys.EntityHitResult(candidates.get(0)),InteractionHand.MAIN_HAND);
            next();
        }
    }
    private void select(Object screen,Object entry) throws Exception {
        call(screen,"select",new Class<?>[]{entry.getClass()},entry);
    }
    @SubscribeEvent
    public void screen(ScreenEvent.Init.Post event) {
        System.out.println("TC_NEOFORGE_SCREEN " + event.getScreen().getClass().getName());
        if (event.getScreen().getClass().getName().equals("net.neoforged.neoforge.client.gui.LoadingErrorScreen")) {
            for (String name : List.of("modLoadErrors","modLoadWarnings")) {
                try {System.out.println("TC_NEOFORGE_"+name+" "+field(event.getScreen(),name));}
                catch(Exception e){e.printStackTrace();}
            }
        }
    }
    @SubscribeEvent
    public void tick(ClientTickEvent.Post event) {
        if(done)return;
        Minecraft mc=Minecraft.getInstance();
        try {
            ticks++;
            if(ticks>1000)throw new IllegalStateException("Timed out in QA phase "+phase+" screen "+activeScreen(mc));
            switch(phase) {
                case 0 -> {
                    if(!(activeScreen(mc) instanceof TitleScreen)) {ticks=0;return;}
                    if(ticks<100)return;
                    for(String name:List.of("TradeCatalog","TradePalette","TradeRules","SearchMerchantScreen","TradeDataReader","MerchantContext"))
                        Class.forName("com.doradux.tradesearchcycler."+name,true,getClass().getClassLoader());
                    check(ModList.get().isLoaded("trade_cycling")&&ModList.get().isLoaded("trade_search_cycler"),"TITLE_SCREEN_100_TICKS_AND_ADDON_CLASSES_LOADED");
                    Files.writeString(Path.of("runtime-probe-startup.txt"),evidence.toString());
                    next();
                    CreateWorldScreen.openFresh(mc,()->openScreen(mc,new TitleScreen()));
                }
                case 1 -> {
                    if(!(activeScreen(mc) instanceof CreateWorldScreen world))return;
                    var state=world.getUiState();
                    state.setName("TradeCycling NeoForge QA");
                    state.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE);
                    // Commands are executed on the isolated integrated server with explicit permission.
                    state.setWorldType(state.getNormalPresetList().stream()
                        .filter(entry -> entry.preset() != null && entry.preset().is(
                            net.minecraft.world.level.levelgen.presets.WorldPresets.FLAT))
                        .findFirst().orElseThrow(() -> new IllegalStateException("Superflat preset unavailable")));
                    state.setGenerateStructures(false);
                    state.setAllowCommands(true);
                    state.setSeed("71231");
                    for(var child:world.children()) if(child instanceof AbstractButton button &&
                        button.getMessage().getContents() instanceof TranslatableContents text &&
                        (text.getKey().equals("selectWorld.create")||text.getKey().equals("selectWorld.createNew"))) {
                        next();
                        button.onPress(new net.minecraft.client.input.KeyEvent(257,0,0));
                        return;
                    }
                    throw new IllegalStateException("Create world button unavailable");
                }
                case 2 -> {
                    if(mc.player==null||mc.level==null||activeScreen(mc)!=null||mc.getSingleplayerServer()==null)return;
                    var server=mc.getSingleplayerServer();
                    check(server.overworld().getChunkSource().getGenerator() instanceof
                        net.minecraft.world.level.levelgen.FlatLevelSource,
                        "Superflat world generator verified");
                    var uuid=mc.player.getUUID();
                    server.execute(()->{
                        var player=server.getPlayerList().getPlayer(uuid);
                        if(player==null)return;
                        var source=player.createCommandSourceStack().withPermission(net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS);
                        server.getCommands().performPrefixedCommand(source,"gamerule minecraft:spawn_mobs false");
                        server.getCommands().performPrefixedCommand(source,"time set day");
                        server.getCommands().performPrefixedCommand(source,"summon villager ~2 ~ ~ {VillagerData:{profession:\"minecraft:farmer\",level:1,type:\"minecraft:plains\"},NoAI:1b,PersistenceRequired:1b}");
                        server.getCommands().performPrefixedCommand(source,"summon villager ~-2 ~ ~ {VillagerData:{profession:\"minecraft:librarian\",level:1,type:\"minecraft:plains\"},NoAI:1b,PersistenceRequired:1b}");
                    });
                    next();
                }
                case 3 -> {if(ticks>=40)interact(mc,VillagerProfession.FARMER);}
                case 4 -> {
                    if(!(activeScreen(mc) instanceof MerchantScreen merchant)||ticks<30)return;
                    check(merchant.getClass().getName().endsWith(".SearchMerchantScreen"),"Farmer opened actual addon merchant screen");
                    var entries=catalog(merchant);
                    check(!entries.isEmpty(),"Farmer catalogue populated");
                    Object carrot=null,existing=null;
                    for(Object e:entries) {
                        check(!icon(e).is(Items.ENCHANTED_BOOK),"Farmer entry is not enchanted book");
                        if(icon(e).is(Items.GOLDEN_CARROT))carrot=e;
                        if(level(e)==1&&contains(merchant.getMenu().getOffers(),e))existing=e;
                        if(level(e)==1&&!contains(merchant.getMenu().getOffers(),e))absent=e;
                    }
                    check(carrot!=null&&level(carrot)>1&&locked(merchant,carrot),"Golden carrot locked at higher tier");
                    check(existing!=null,"Known level-one offer found");
                    paletteFarmer=(Integer)field(field(merchant,"palette"),"accent");
                    check(paletteFarmer!=0x668576,"Farmer workstation palette sampled");
                    EditBox search=(EditBox)field(merchant,"search");
                    search.setValue("golden carrot");
                    check(((List<?>)field(merchant,"filtered")).size()>0,"Farmer search matches golden carrot");
                    search.setValue("");
                    select(merchant,existing);
                    check((Boolean)field(merchant,"found")&&!(Boolean)field(merchant,"running"),"Existing exact offer stops cycling");
                    if(absent==null)throw new IllegalStateException("No absent novice offer for packet test");
                    select(merchant,absent);
                    next();
                }
                case 5 -> {
                    if(!(activeScreen(mc) instanceof MerchantScreen merchant))throw new IllegalStateException("Merchant closed unexpectedly");
                    if(ticks<40)return;
                    int attempts=(Integer)value(field(merchant,"gate"),"attempts");
                    check(attempts>0,"Cycle request sent through real upstream connection");
                    call(merchant,"togglePanel",new Class<?>[0]);
                    check(!(Boolean)field(merchant,"running")&&!(Boolean)field(merchant,"panelOpen"),"Collapse stops automatic cycling");
                    attemptsBefore=attempts;
                    next();
                }
                case 6 -> {
                    if(!(activeScreen(mc) instanceof MerchantScreen merchant)||ticks<20)return;
                    check((Integer)value(field(merchant,"gate"),"attempts")==attemptsBefore,"No new requests while collapsed");
                    call(merchant,"togglePanel",new Class<?>[0]);
                    check((Boolean)field(merchant,"panelOpen"),"Expand restores catalogue");
                    merchant.onClose();
                    next();
                }
                case 7 -> {if(ticks>=20&&activeScreen(mc)==null)interact(mc,VillagerProfession.LIBRARIAN);}
                case 8 -> {
                    if(!(activeScreen(mc) instanceof MerchantScreen merchant)||ticks<40)return;
                    check(merchant.getClass().getName().endsWith(".SearchMerchantScreen"),"Librarian opened actual addon screen");
                    int books=0;boolean noviceBook=false;
                    for(Object e:catalog(merchant)) {
                        if(icon(e).is(Items.ENCHANTED_BOOK)){books++;if(level(e)==1&&!locked(merchant,e))noviceBook=true;}
                    }
                    check(books>1&&noviceBook,"Librarian has distinct novice enchanted books");
                    check((Integer)field(field(merchant,"palette"),"accent")!=paletteFarmer,"Profession workstation palette differs");
                    merchant.onClose();
                    check(mc.getSingleplayerServer()!=null,"Isolated singleplayer world only");
                    Files.writeString(Path.of("runtime-probe-pass.txt"),evidence.toString());
                    done=true;
                }
            }
        } catch(Throwable t) {
            done=true;t.printStackTrace();
            try{Files.writeString(Path.of("runtime-probe-fail.txt"),"phase "+phase+": "+t+"\n"+evidence);}catch(Exception ignored){}
        }
    }
}
