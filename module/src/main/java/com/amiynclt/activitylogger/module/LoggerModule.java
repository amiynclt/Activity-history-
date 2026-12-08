package com.amiynclt.activitylogger.module;

import io.github.libxposed.api.XposedModule;

/**
 * Initial libxposed entry point.
 *
 * This scaffold deliberately installs no Instagram hooks. Hook targets will
 * only be added after their signatures are verified for the installed app
 * version; no obfuscated class or method names are guessed here.
 */
public final class LoggerModule extends XposedModule {
    public LoggerModule() {
        super();
    }
}
