package cn.dreeam.surf.perm;

public class PermissionNodes {

    private static final String ROOT = "surf.";
    public static final String BYPASS = ROOT + "bypass.";
    // Parent nodes, child nodes of each item check are registered at runtime
    public static final String BYPASS_ITEM_CHECK = BYPASS + "check.item";
    public static final String BYPASS_SPECIFIC_ITEM_CHECK = BYPASS + "check.specific";
}
