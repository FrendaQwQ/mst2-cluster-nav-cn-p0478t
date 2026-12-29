package de.vw.mib.desktop.internal.viewhandler;

import de.vw.mib.widgets.models.ViewModel;

public class SmartViewHandler {
    private final String shortName;
    private final ViewModel view;

    public SmartViewHandler(String shortName, ViewModel view) {
        this.shortName = shortName;
        this.view = view;
    }

    public String getShortViewHandlerName() {
        return shortName;
    }

    public ViewModel getView() {
        return view;
    }
}
