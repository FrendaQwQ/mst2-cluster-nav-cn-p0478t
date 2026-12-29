package de.vw.mib.desktop.internal.popup;

import de.vw.mib.desktop.internal.viewhandler.SmartViewHandler;

public class PopupEntry {
    private final SmartViewHandler handler;
    private final String name;
    private final boolean availableVisible;
    private final boolean leaveAnimation;
    public boolean throwOnRead;

    public PopupEntry(SmartViewHandler handler, String name, boolean availableVisible, boolean leaveAnimation) {
        this.handler = handler;
        this.name = name;
        this.availableVisible = availableVisible;
        this.leaveAnimation = leaveAnimation;
    }

    public SmartViewHandler getViewHandler() {
        if (throwOnRead) throw new RuntimeException("injected entry read failure");
        return handler;
    }

    public String getViewHandlerName() {
        if (throwOnRead) throw new RuntimeException("injected entry name failure");
        return name;
    }

    public boolean isAvailableAndVisible() {
        if (throwOnRead) throw new RuntimeException("injected entry visibility failure");
        return availableVisible;
    }

    public boolean isLeaveAnimationRunning() {
        if (throwOnRead) throw new RuntimeException("injected entry animation failure");
        return leaveAnimation;
    }
}
