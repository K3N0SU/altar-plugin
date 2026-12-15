package dev.k3nosu.altarplugin.create;

import dev.k3nosu.altarplugin.altar.RecipeIngredient;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public final class CreationSession {
    public enum Stage {
        ITEM,
        NAME,
        RECIPE,
        COLOR
    }

    private volatile Stage stage = Stage.ITEM;
    private ItemStack captured;
    private String name;
    private List<RecipeIngredient> recipe;
    private volatile long lastActivity = System.currentTimeMillis();
    private AltarCreationGui gui;
    private boolean closingForPrompt;

    public CreationSession(String presetName) {
        this.name = presetName;
    }

    public Stage stage() {
        return stage;
    }

    public void stage(Stage stage) {
        this.stage = stage;
        touch();
    }

    public ItemStack captured() {
        return captured;
    }

    public void captured(ItemStack captured) {
        this.captured = captured == null ? null : captured.clone();
    }

    public String name() {
        return name;
    }

    public void name(String name) {
        this.name = name;
    }

    public List<RecipeIngredient> recipe() {
        return recipe;
    }

    public void recipe(List<RecipeIngredient> recipe) {
        this.recipe = recipe;
    }

    public long lastActivity() {
        return lastActivity;
    }

    public void touch() {
        this.lastActivity = System.currentTimeMillis();
    }

    public AltarCreationGui gui() {
        return gui;
    }

    public void gui(AltarCreationGui gui) {
        this.gui = gui;
    }

    public boolean closingForPrompt() {
        return closingForPrompt;
    }

    public void closingForPrompt(boolean closingForPrompt) {
        this.closingForPrompt = closingForPrompt;
    }
}
