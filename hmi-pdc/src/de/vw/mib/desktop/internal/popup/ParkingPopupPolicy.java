/*
 * Front PDC / CarPlay popup policy for the CN P0478T 1.1.2-Addon variant.
 * Derived from xPaiiN/mst2-carplay-vc v3.0 (MIT), with a self-contained
 * cluster-nav switch and no xPaiiN runtime, configuration or log dependency.
 */
package de.vw.mib.desktop.internal.popup;

import de.vw.mib.desktop.internal.common.ServiceManager;
import de.vw.mib.viewmanager.internal.ViewHandler;
import de.vw.mib.viewmanager.internal.popup.PopupInformationTable;
import de.vw.mib.widgets.models.PopupViewModel;
import de.vw.mib.widgets.models.ViewModel;
import java.io.File;

public final class ParkingPopupPolicy {
    private static final String MINI_OPS = "PO_MISC_CAR_MINI_OPS";
    private static final String MINI_OPS_SHORT = "Pmcmo";
    private static final String CARPLAY_MAIN = "CARPLAY_MAIN";
    private static final String MCN = "/tsd/var/mst2-cluster-nav";
    private static final String SHMEM = "/dev/shmem";

    private ParkingPopupPolicy() {
    }

    /* Package-visible for the host-side exhaustive switch matrix. */
    static boolean isEnabled(File persistent, File mainOn, File pdcOn, File off) {
        try {
            return persistent.isFile() && mainOn.isFile() && pdcOn.isFile() && !off.isFile();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isEnabled() {
        return isEnabled(
            new File(MCN, "pdc-enabled"),
            new File(SHMEM, "mst2-cluster-nav-on"),
            new File(SHMEM, "mst2-cluster-nav-pdc-on"),
            new File(SHMEM, "mst2-cluster-nav-off"));
    }

    private static boolean carPlayVisible() {
        return carPlayVisible(isEnabled());
    }

    /* Package-visible for deterministic host tests; production uses the switch above. */
    static boolean carPlayVisible(boolean enabled) {
        if (!enabled) return false;
        try {
            if (ServiceManager.desktopManager == null) return false;
            ViewHandler main = ServiceManager.desktopManager.getCurrentViewHandler();
            if (main == null || !CARPLAY_MAIN.equals(main.getName())) return false;
            ViewModel view = main.getView();
            return view != null && view.is_visible();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /* Package-visible for the host-side policy matrix. */
    static boolean hasInvisibleInactiveArea(boolean stock, PopupEntry entry, boolean enabled) {
        boolean keep = false;
        try {
            boolean mini = entry != null && entry.getViewHandler() != null
                && MINI_OPS_SHORT.equals(entry.getViewHandler().getShortViewHandlerName());
            keep = mini
                && entry.isAvailableAndVisible()
                && !entry.isLeaveAnimationRunning()
                && MINI_OPS.equals(entry.getViewHandlerName())
                && entry.getViewHandler().getView() != null
                && MINI_OPS.equals(entry.getViewHandler().getView().get_name())
                && carPlayVisible(enabled);
        } catch (Throwable ignored) {
            keep = false;
        }
        return stock || keep;
    }

    /* Exact descriptor consumed by PatchPopupStack. */
    public static boolean hasInvisibleInactiveArea(
        PopupInformationTable table, int popupId, PopupEntry entry
    ) {
        boolean stock = table.hasInvisibleInactiveArea(popupId);
        return hasInvisibleInactiveArea(stock, entry, isEnabled());
    }

    /* Package-visible for the host-side policy matrix. */
    static int getRestrictionMode(int stock, PopupViewModel popup, boolean enabled) {
        boolean keep = false;
        try {
            keep = stock == 1
                && MINI_OPS.equals(popup.get_name())
                && popup.is_visible()
                && carPlayVisible(enabled);
        } catch (Throwable ignored) {
            keep = false;
        }
        return keep ? 0 : stock;
    }

    /* Exact descriptor consumed by PatchPopupStack. */
    public static int getRestrictionMode(PopupViewModel popup) {
        int stock = popup.get_restrictionMode();
        return getRestrictionMode(stock, popup, isEnabled());
    }
}
