package me.superckl.dpu.compat.jei;

public enum DpuJeiRecipeKind {
    EXCLUDIFIER_NORMAL("excludifier_normal"),
    EXCLUDIFIER_EASY("excludifier_easy"),
    EXCLUDIFIER_COPY("excludifier_copy"),
    EXCLUDIFIER_CLEAR("excludifier_clear");

    private final String id;

    DpuJeiRecipeKind(final String id) {
        this.id = id;
    }

    public String id() {
        return this.id;
    }

    public boolean isBase() {
        return this == EXCLUDIFIER_NORMAL || this == EXCLUDIFIER_EASY;
    }

    public boolean isEasy() {
        return this == EXCLUDIFIER_EASY;
    }

    public boolean isManualTransferOnly() {
        return this == EXCLUDIFIER_COPY || this == EXCLUDIFIER_CLEAR;
    }

    public String translationKey(final String suffix) {
        return "dpu.jei.recipe." + this.id + "." + suffix;
    }
}
