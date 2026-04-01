package org.example.ZZ.tFollow;

import org.mineacademy.fo.settings.SimpleSettings;

public final class Settings extends SimpleSettings {

    public static String SERVER_NAME = "survival";
    public static int DEFAULT_FOLLOW_LIMIT = 2;

    @Override
    protected int getConfigVersion() {
        return 1;
    }
}
