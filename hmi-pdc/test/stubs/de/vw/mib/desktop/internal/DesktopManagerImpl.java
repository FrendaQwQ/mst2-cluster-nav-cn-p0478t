package de.vw.mib.desktop.internal;

import de.vw.mib.viewmanager.internal.ViewHandler;

public class DesktopManagerImpl {
    private final ViewHandler current;
    public DesktopManagerImpl(ViewHandler current) {
        this.current = current;
    }
    public ViewHandler getCurrentViewHandler() {
        return current;
    }
}
