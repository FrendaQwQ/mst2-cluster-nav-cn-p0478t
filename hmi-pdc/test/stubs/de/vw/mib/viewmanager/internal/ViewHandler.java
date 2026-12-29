package de.vw.mib.viewmanager.internal;

import de.vw.mib.widgets.models.ViewModel;

public interface ViewHandler {
    String getName();
    ViewModel getView();
}
