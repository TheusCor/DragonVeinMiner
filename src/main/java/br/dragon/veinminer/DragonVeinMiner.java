package br.dragon.veinminer;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;
import org.lwjgl.input.Keyboard;
import java.util.*;

@Mod(modid="dragonveinminer", name="Dragon VeinMiner", version="0.1.0",
     acceptedMinecraftVersions="[1.7.10]", acceptableRemoteVersions="*")
public final class DragonVeinMiner {
    private static final int LIMIT = 32, TIMEOUT = 20 * 30;
    private static final int[][] DIRECTIONS = {{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
    private final KeyBinding toggle = new KeyBinding("key.dragonveinminer.toggle", Keyboard.KEY_F10, "key.categories.dragonveinminer");
    private final Set<Pos> vein = new LinkedHashSet<Pos>();
    private final Minecraft mc = Minecraft.getMinecraft();
    private World world;
    private Block ore;
    private int meta, slot, age, count;
    private ItemStack tool;
    private Pos target;
    private boolean active, syntheticAttack;
    private int attackCode;

    @Mod.EventHandler public void init(FMLInitializationEvent event) {
        if (!event.getSide().isClient()) return;
        ClientRegistry.registerKeyBinding(toggle);
        FMLCommonHandler.instance().bus().register(this);
    }

    @SubscribeEvent public void tick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            // Release the synthetic held input between ticks; never queue a click on an entity.
            releaseAttack();
            return;
        }
        boolean pressed = toggle.isPressed();
        if (!ready()) { stop(false, ""); return; }
        if (pressed) {
            if (active) { stop(true, "Cancelado"); return; }
            start();
        }
        if (!active) return;
        if (world != mc.theWorld || slot != mc.thePlayer.inventory.currentItem || !sameTool(mc.thePlayer.getHeldItem()) ||
            GameSettings.isKeyDown(mc.gameSettings.keyBindAttack) || GameSettings.isKeyDown(mc.gameSettings.keyBindUseItem) ||
            mc.gameSettings.thirdPersonView != 0 || ++age > TIMEOUT) {
            stop(true, "Interrompido"); return;
        }
        if (target != null && !matches(target)) {
            vein.remove(target); target = null; count++;
        }
        if (count >= LIMIT || vein.isEmpty()) { stop(true, "Concluido"); return; }
        if (target == null || !aim(target)) {
            target = null;
            for (Pos p : vein) {
                if (matches(p) && aim(p)) { target = p; break; }
            }
        }
        if (target == null) { stop(true, "Sem minerios visiveis ao alcance"); return; }
        // Use the normal Minecraft hit test and held-attack path. The server still decides whether a block breaks.
        mc.entityRenderer.getMouseOver(1.0F);
        if (!hitMatches(mc.objectMouseOver, target)) { stop(true, "Mira bloqueada"); return; }
        attackCode = mc.gameSettings.keyBindAttack.getKeyCode();
        KeyBinding.setKeyBindState(attackCode, true);
        syntheticAttack = true;
    }

    private boolean ready() {
        return mc.theWorld != null && mc.thePlayer != null && mc.playerController != null && mc.entityRenderer != null &&
               mc.currentScreen == null && mc.inGameHasFocus && !mc.thePlayer.isDead && !mc.thePlayer.capabilities.isCreativeMode;
    }

    private void start() {
        MovingObjectPosition hit = mc.objectMouseOver;
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK || mc.gameSettings.thirdPersonView != 0) return;
        ItemStack held = mc.thePlayer.getHeldItem();
        if (held == null || !held.getItem().getToolClasses(held).contains("pickaxe")) { message("Equipe uma picareta"); return; }
        World w = mc.theWorld;
        Pos first = new Pos(hit.blockX,hit.blockY,hit.blockZ);
        Block block = w.getBlock(first.x,first.y,first.z);
        int damage = w.getBlockMetadata(first.x,first.y,first.z);
        if (!isOre(block, damage)) { message("Mire em um minerio"); return; }
        world = w; ore = block; meta = damage; tool = held.copy(); slot = mc.thePlayer.inventory.currentItem;
        age = 0; count = 0; target = first; vein.clear();
        ArrayDeque<Pos> queue = new ArrayDeque<Pos>();
        vein.add(first); queue.add(first);
        while (!queue.isEmpty() && vein.size() < LIMIT) {
            Pos p = queue.remove();
            for (int[] d : DIRECTIONS) {
                Pos next = new Pos(p.x+d[0],p.y+d[1],p.z+d[2]);
                if (matches(next) && vein.add(next)) queue.add(next);
                if (vein.size() >= LIMIT) break;
            }
        }
        active = true; message("Ativo: ate " + vein.size() + " blocos. F10 cancela (ou tecla configurada).");
    }

    private boolean isOre(Block block, int metadata) {
        try {
            String registry = String.valueOf(Block.blockRegistry.getNameForObject(block)).toLowerCase(Locale.ROOT);
            String name = block.getUnlocalizedName().toLowerCase(Locale.ROOT);
            if (registry.contains("ore") || name.contains("ore") || registry.contains("warenai") || name.contains("warenai")) return true;
            for (int id : OreDictionary.getOreIDs(new ItemStack(block,1,metadata))) {
                if (OreDictionary.getOreName(id).startsWith("ore")) return true;
            }
        } catch (RuntimeException ignored) { }
        return false;
    }

    private boolean matches(Pos p) {
        return world != null && p.y >= 0 && p.y < 256 && world.blockExists(p.x,p.y,p.z) &&
               world.getBlock(p.x,p.y,p.z) == ore && world.getBlockMetadata(p.x,p.y,p.z) == meta;
    }
    private boolean sameTool(ItemStack held) {
        // Ignore durability changes, but stop when the held item type or stack tags change.
        return held != null && tool != null && held.getItem() == tool.getItem() &&
               ItemStack.areItemStackTagsEqual(held, tool);
    }
    private boolean aim(Pos p) {
        if (!matches(p)) return false;
        Vec3 eye = mc.thePlayer.getPosition(1.0F);
        double reach = mc.playerController.getBlockReachDistance();
        // Try center and six face centers, just inside the block.
        double[][] samples = {{.5,.5,.5},{.01,.5,.5},{.99,.5,.5},{.5,.01,.5},{.5,.99,.5},{.5,.5,.01},{.5,.5,.99}};
        for (double[] s : samples) {
            Vec3 point = Vec3.createVectorHelper(p.x+s[0],p.y+s[1],p.z+s[2]);
            if (eye.squareDistanceTo(point) > reach*reach) continue;
            if (!hitMatches(world.rayTraceBlocks(eye,point),p)) continue;
            double dx=point.xCoord-eye.xCoord, dy=point.yCoord-eye.yCoord, dz=point.zCoord-eye.zCoord;
            mc.thePlayer.rotationYaw = (float)(Math.toDegrees(Math.atan2(dz,dx))-90.0);
            mc.thePlayer.rotationPitch = (float)(-Math.toDegrees(Math.atan2(dy,Math.sqrt(dx*dx+dz*dz))));
            return true;
        }
        return false;
    }
    private static boolean hitMatches(MovingObjectPosition hit, Pos p) {
        return hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK && hit.blockX == p.x && hit.blockY == p.y && hit.blockZ == p.z;
    }
    private void releaseAttack() {
        if (syntheticAttack) {
            KeyBinding.setKeyBindState(attackCode, GameSettings.isKeyDown(mc.gameSettings.keyBindAttack));
            syntheticAttack = false;
        }
    }
    private void stop(boolean notify, String reason) {
        releaseAttack();
        if (active && notify) message(reason + " (" + count + " blocos observados).");
        active=false; target=null; vein.clear(); world=null; ore=null; tool=null;
    }
    private void message(String s) { if (mc.thePlayer != null) mc.thePlayer.addChatMessage(new ChatComponentText("[Dragon VeinMiner] " + s)); }
    private static final class Pos {
        final int x,y,z;
        Pos(int x,int y,int z){this.x=x;this.y=y;this.z=z;}
        @Override public boolean equals(Object o){if(!(o instanceof Pos))return false; Pos p=(Pos)o;return x==p.x&&y==p.y&&z==p.z;}
        @Override public int hashCode(){return (x*31+y)*31+z;}
    }
}
