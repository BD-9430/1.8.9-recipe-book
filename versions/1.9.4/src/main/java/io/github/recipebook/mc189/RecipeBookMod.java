package io.github.recipebook.mc189;

import io.github.recipebook.core.ModrinthUpdateChecker;
import io.github.recipebook.core.RecipeBookState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiBrewingStand;
import net.minecraft.client.gui.inventory.GuiCrafting;
import net.minecraft.client.gui.inventory.GuiFurnace;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.event.ClickEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

@Mod(
        modid = RecipeBookMod.MODID,
        name = RecipeBookMod.NAME,
        version = RecipeBookMod.VERSION,
        acceptedMinecraftVersions = "[1.9,1.9.4]",
        clientSideOnly = true,
        acceptableRemoteVersions = "*"
)
public class RecipeBookMod {
    public static final String MODID = "recipebook";
    public static final String NAME = "Backported Recipe Book";
    public static final String VERSION = "1.0.0";

    public static final RecipeBookState STATE = new RecipeBookState();

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
        ModrinthUpdateChecker.startCheck(MinecraftForge.MC_VERSION, VERSION);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null) {
            return;
        }
        String latest = ModrinthUpdateChecker.pollUpdateVersion();
        if (latest != null) {
            TextComponentString msg = new TextComponentString(I18n.format("recipebook.update.available", latest, VERSION));
            Style style = new Style()
                    .setColor(TextFormatting.GREEN)
                    .setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, ModrinthUpdateChecker.MODRINTH_URL));
            msg.setStyle(style);
            mc.thePlayer.addChatMessage(msg);
        }
    }

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.getGui() == null) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null) {
            return;
        }

        Class<?> guiClass = event.getGui().getClass();
        if (guiClass == GuiInventory.class) {
            event.setGui(new GuiInventoryRecipeBook(mc.thePlayer));
        } else if (guiClass == GuiCrafting.class) {
            Container existing = ((GuiCrafting) event.getGui()).inventorySlots;
            event.setGui(new GuiCraftingRecipeBook(mc.thePlayer.inventory, mc.theWorld, BlockPos.ORIGIN, existing));
        } else if (guiClass == GuiFurnace.class) {
            GuiFurnace orig = (GuiFurnace) event.getGui();
            IInventory furnaceInv = ReflectionHelper.getPrivateValue(GuiFurnace.class, orig, "tileFurnace", "field_147086_v");
            event.setGui(new GuiFurnaceRecipeBook(mc.thePlayer.inventory, furnaceInv, orig.inventorySlots));
        } else if (guiClass == GuiBrewingStand.class) {
            GuiBrewingStand orig = (GuiBrewingStand) event.getGui();
            IInventory brewingInv = ReflectionHelper.getPrivateValue(GuiBrewingStand.class, orig, "tileBrewingStand", "field_147013_v");
            event.setGui(new GuiBrewingStandRecipeBook(mc.thePlayer.inventory, brewingInv, orig.inventorySlots));
        }
    }
}
