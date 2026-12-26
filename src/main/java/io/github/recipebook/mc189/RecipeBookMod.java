package io.github.recipebook.mc189;

import io.github.recipebook.core.ModrinthUpdateChecker;
import io.github.recipebook.core.RecipeBookState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiBrewingStand;
import net.minecraft.client.gui.inventory.GuiCrafting;
import net.minecraft.client.gui.inventory.GuiFurnace;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.resources.I18n;
import net.minecraft.event.ClickEvent;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

@Mod(
        modid = RecipeBookMod.MODID,
        name = RecipeBookMod.NAME,
        version = RecipeBookMod.VERSION,
        acceptedMinecraftVersions = "[1.8,1.8.9]",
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
        FMLCommonHandler.instance().bus().register(this);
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
            ChatComponentText msg = new ChatComponentText(I18n.format("recipebook.update.available", latest, VERSION));
            ChatStyle style = new ChatStyle()
                    .setColor(EnumChatFormatting.GREEN)
                    .setChatClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, ModrinthUpdateChecker.MODRINTH_URL));
            msg.setChatStyle(style);
            mc.thePlayer.addChatMessage(msg);
        }
    }

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.gui == null) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null) {
            return;
        }

        Class<?> guiClass = event.gui.getClass();
        if (guiClass == GuiInventory.class) {
            event.gui = new GuiInventoryRecipeBook(mc.thePlayer);
        } else if (guiClass == GuiCrafting.class) {
            Container existing = ((GuiCrafting) event.gui).inventorySlots;
            event.gui = new GuiCraftingRecipeBook(mc.thePlayer.inventory, mc.theWorld, BlockPos.ORIGIN, existing);
        } else if (guiClass == GuiFurnace.class) {
            GuiFurnace orig = (GuiFurnace) event.gui;
            IInventory furnaceInv = ReflectionHelper.getPrivateValue(GuiFurnace.class, orig, "tileFurnace", "field_147086_v");
            event.gui = new GuiFurnaceRecipeBook(mc.thePlayer.inventory, furnaceInv, orig.inventorySlots);
        } else if (guiClass == GuiBrewingStand.class) {
            GuiBrewingStand orig = (GuiBrewingStand) event.gui;
            IInventory brewingInv = ReflectionHelper.getPrivateValue(GuiBrewingStand.class, orig, "tileBrewingStand", "field_147013_v");
            event.gui = new GuiBrewingStandRecipeBook(mc.thePlayer.inventory, brewingInv, orig.inventorySlots);
        }
    }
}
