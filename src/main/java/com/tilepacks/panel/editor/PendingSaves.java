package com.tilepacks.panel.editor;

import javax.swing.Timer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

/** Holds edits that are waiting to be saved. A newer edit with the same key replaces the older one. */
class PendingSaves {
    private static final int DEBOUNCE_MS = 200;

    private final Map<String, Runnable> pending = new LinkedHashMap<>();
    private final Timer timer = new Timer(DEBOUNCE_MS, event -> flush());
    private final BooleanSupplier canSave;
    private final Runnable afterSave;

    PendingSaves(BooleanSupplier canSave, Runnable afterSave) {
        this.canSave = canSave;
        this.afterSave = afterSave;
        timer.setRepeats(false);
    }

    void saveNow(String key, Runnable save) {
        put(key, save);
        flush();
    }

    void saveLater(String key, Runnable save) {
        put(key, save);
        timer.restart();
    }

    /** Saves everything waiting right away. Edits are dropped when they can no longer be saved. */
    void flush() {
        timer.stop();
        List<Runnable> saves = drain();
        if (saves.isEmpty() || !canSave.getAsBoolean()) {
            return;
        }
        saves.forEach(Runnable::run);
        afterSave.run();
    }

    /** Discards everything waiting. */
    void cancel() {
        timer.stop();
        drain();
    }

    private synchronized void put(String key, Runnable save) {
        pending.put(key, save);
    }

    private synchronized List<Runnable> drain() {
        List<Runnable> saves = new ArrayList<>(pending.values());
        pending.clear();
        return saves;
    }
}
