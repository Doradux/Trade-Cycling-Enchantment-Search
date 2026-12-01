from pathlib import Path
p=Path(__file__).parent
src=p/'forge-1.20.1/java/com/doradux/forgeprobe/ForgeProbe.java'
dst=p/'forge-modern/java/com/doradux/forgeprobe/ForgeProbe.java'
t=src.read_text()
t=t.replace('import net.minecraftforge.common.MinecraftForge;','').replace('import net.minecraftforge.eventbus.api.SubscribeEvent;','').replace('    @SubscribeEvent\n','')
t=t.replace('MinecraftForge.EVENT_BUS.register(this);','TickEvent.ClientTickEvent.Post.BUS.addListener(this::tick);\n        ScreenEvent.Init.Post.BUS.addListener(this::screen);')
t=t.replace('TickEvent.ClientTickEvent event','TickEvent.ClientTickEvent.Post event').replace('done || event.phase!=TickEvent.Phase.END','done')
t=t.replace('net.minecraft.world.entity.npc.Villager','net.minecraft.world.entity.npc.villager.Villager')
t=t.replace('VillagerProfession profession','net.minecraft.resources.ResourceKey<VillagerProfession> profession').replace('v.getVillagerData().getProfession()==profession','v.getVillagerData().profession().is(profession)')
t=t.replace('CreateWorldScreen.openFresh(mc,mc.screen);','CreateWorldScreen.openFresh(mc,()->mc.setScreen(new TitleScreen()));')
t=t.replace('button.onPress();','button.onPress(new net.minecraft.client.input.KeyEvent(257,0,0));')
t=t.replace('.withPermission(4)','.withPermission(net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS)')
t=t.replace('gamerule doMobSpawning false','gamerule minecraft:spawn_mobs false')
# VillagerData remains the correct key in the 1.21.11 codec.
t=t.replace('state.setGenerateStructures(false);','state.setGenerateStructures(false);\n                    state.setAllowCommands(true);')
dst.parent.mkdir(parents=True,exist_ok=True)
dst.write_text(t,encoding='utf-8')
