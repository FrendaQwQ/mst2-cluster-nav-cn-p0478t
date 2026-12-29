package de.vw.mib.desktop.internal.popup;

import de.vw.mib.desktop.internal.DesktopManagerImpl;
import de.vw.mib.desktop.internal.common.ServiceManager;
import de.vw.mib.desktop.internal.viewhandler.SmartViewHandler;
import de.vw.mib.viewmanager.internal.ViewHandler;
import de.vw.mib.viewmanager.internal.popup.PopupInformationTable;
import de.vw.mib.widgets.models.PopupViewModel;
import de.vw.mib.widgets.models.ViewModel;
import java.io.File;
import java.io.FileOutputStream;

public final class PolicyTest {
    private static final String MINI = "PO_MISC_CAR_MINI_OPS";
    private static final String CARPLAY = "CARPLAY_MAIN";
    private static int checks;

    private static final class Model implements PopupViewModel {
        private final String name;
        private final boolean visible;
        private final int restriction;
        public boolean throwOnRead;
        Model(String name, boolean visible, int restriction) {
            this.name = name;
            this.visible = visible;
            this.restriction = restriction;
        }
        public String get_name() {
            if (throwOnRead) throw new RuntimeException("injected model name failure");
            return name;
        }
        public boolean is_visible() {
            if (throwOnRead) throw new RuntimeException("injected model visibility failure");
            return visible;
        }
        public int get_restrictionMode() {
            return restriction;
        }
    }

    private static final class MainHandler implements ViewHandler {
        private final String name;
        private final ViewModel view;
        public boolean throwOnRead;
        MainHandler(String name, ViewModel view) {
            this.name = name;
            this.view = view;
        }
        public String getName() {
            if (throwOnRead) throw new RuntimeException("injected main name failure");
            return name;
        }
        public ViewModel getView() {
            if (throwOnRead) throw new RuntimeException("injected main view failure");
            return view;
        }
    }

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new RuntimeException("FAIL: " + message);
    }

    private static void eq(boolean expected, boolean actual, String message) {
        check(expected == actual, message + " expected=" + expected + " actual=" + actual);
    }

    private static void eq(int expected, int actual, String message) {
        check(expected == actual, message + " expected=" + expected + " actual=" + actual);
    }

    private static void mainScreen(String name, ViewModel view) {
        ServiceManager.desktopManager = new DesktopManagerImpl(new MainHandler(name, view));
    }

    private static Model miniModel() {
        return new Model(MINI, true, 1);
    }

    private static PopupEntry miniEntry() {
        return new PopupEntry(new SmartViewHandler("Pmcmo", miniModel()), MINI, true, false);
    }

    private static boolean background(boolean stock, PopupEntry entry, boolean enabled) {
        return ParkingPopupPolicy.hasInvisibleInactiveArea(stock, entry, enabled);
    }

    private static int restriction(int stock, PopupViewModel model, boolean enabled) {
        return ParkingPopupPolicy.getRestrictionMode(stock, model, enabled);
    }

    private static void setFile(File file, boolean present) throws Exception {
        if (present) {
            file.getParentFile().mkdirs();
            new FileOutputStream(file).close();
        } else if (file.exists() && !file.delete()) {
            throw new RuntimeException("cannot delete " + file);
        }
    }

    private static void switchMatrix(String rootPath) throws Exception {
        File root = new File(rootPath);
        File persistent = new File(root, "pdc-enabled");
        File mainOn = new File(root, "main-on");
        File pdcOn = new File(root, "pdc-on");
        File off = new File(root, "off");
        for (int mask = 0; mask < 16; mask++) {
            setFile(persistent, (mask & 1) != 0);
            setFile(mainOn, (mask & 2) != 0);
            setFile(pdcOn, (mask & 4) != 0);
            setFile(off, (mask & 8) != 0);
            boolean expected = (mask & 7) == 7 && (mask & 8) == 0;
            eq(expected, ParkingPopupPolicy.isEnabled(persistent, mainOn, pdcOn, off),
                "switch matrix mask=" + mask);
        }
        setFile(persistent, false);
        setFile(mainOn, false);
        setFile(pdcOn, false);
        setFile(off, false);
        if (root.exists() && !root.delete()) throw new RuntimeException("cannot clean switch matrix");
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new RuntimeException("usage: PolicyTest <temporary-directory>");
        mainScreen(CARPLAY, new Model(CARPLAY, true, 0));
        PopupEntry valid = miniEntry();
        Model validModel = miniModel();

        eq(true, background(false, valid, true), "valid mini keeps background invisible");
        eq(false, background(false, valid, false), "disabled background is stock false");
        eq(true, background(true, valid, false), "stock background true is retained");
        eq(0, restriction(1, validModel, true), "valid mini restriction unlocks");
        eq(1, restriction(1, validModel, false), "disabled restriction is stock");
        eq(0, restriction(0, validModel, true), "stock restriction zero unchanged");
        eq(2, restriction(2, validModel, true), "other stock restriction unchanged");

        eq(false, background(false, null, true), "null entry");
        eq(false, background(false, new PopupEntry(null, MINI, true, false), true), "null popup handler");
        eq(false, background(false,
            new PopupEntry(new SmartViewHandler("Other", miniModel()), MINI, true, false), true),
            "wrong short name");
        eq(false, background(false,
            new PopupEntry(new SmartViewHandler("Pmcmo", miniModel()), "OTHER", true, false), true),
            "wrong entry view name");
        eq(false, background(false,
            new PopupEntry(new SmartViewHandler("Pmcmo", null), MINI, true, false), true),
            "null popup view model");
        eq(false, background(false,
            new PopupEntry(new SmartViewHandler("Pmcmo", new Model("OTHER", true, 1)), MINI, true, false), true),
            "wrong popup model name");
        eq(false, background(false,
            new PopupEntry(new SmartViewHandler("Pmcmo", miniModel()), MINI, false, false), true),
            "popup not available and visible");
        eq(false, background(false,
            new PopupEntry(new SmartViewHandler("Pmcmo", miniModel()), MINI, true, true), true),
            "popup leave animation");

        mainScreen("OTHER", new Model("OTHER", true, 0));
        eq(false, background(false, valid, true), "wrong main view");
        eq(1, restriction(1, validModel, true), "wrong main view restriction");
        mainScreen(CARPLAY, new Model(CARPLAY, false, 0));
        eq(false, background(false, valid, true), "invisible main view");
        eq(1, restriction(1, validModel, true), "invisible main restriction");
        mainScreen(CARPLAY, null);
        eq(false, background(false, valid, true), "null main model");
        ServiceManager.desktopManager = new DesktopManagerImpl(null);
        eq(false, background(false, valid, true), "null current view handler");
        ServiceManager.desktopManager = null;
        eq(false, background(false, valid, true), "null desktop manager");

        mainScreen(CARPLAY, new Model(CARPLAY, true, 0));
        PopupEntry badEntry = miniEntry();
        badEntry.throwOnRead = true;
        eq(false, background(false, badEntry, true), "entry exception fails to stock");
        eq(true, background(true, badEntry, true), "entry exception retains stock true");
        Model badModel = miniModel();
        badModel.throwOnRead = true;
        eq(1, restriction(1, badModel, true), "model exception fails to stock");
        MainHandler badMain = new MainHandler(CARPLAY, new Model(CARPLAY, true, 0));
        badMain.throwOnRead = true;
        ServiceManager.desktopManager = new DesktopManagerImpl(badMain);
        eq(false, background(false, valid, true), "main exception fails to stock");
        eq(1, restriction(1, validModel, true), "main exception restriction stock");

        mainScreen(CARPLAY, new Model(CARPLAY, true, 0));
        eq(1, restriction(1, new Model("OTHER", true, 1), true), "non mini model restriction");
        eq(1, restriction(1, new Model(MINI, false, 1), true), "invisible mini restriction");

        switchMatrix(args[0]);

        check(ParkingPopupPolicy.class.getMethod("hasInvisibleInactiveArea",
            new Class[] { PopupInformationTable.class, Integer.TYPE, PopupEntry.class }) != null,
            "background public descriptor");
        check(ParkingPopupPolicy.class.getMethod("getRestrictionMode",
            new Class[] { PopupViewModel.class }) != null, "restriction public descriptor");

        System.out.println("PDC POLICY TESTS PASS: " + checks + " checks");
    }
}
