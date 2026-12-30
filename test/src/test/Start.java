package test;
public final class Start implements net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint {
    @Override public void onPreLaunch() {
        try {
            net.minecraft.SharedConstants.tryDetectVersion();
            net.minecraft.server.Bootstrap.bootStrap();
            net.fabricmc.loader.impl.game.minecraft.Hooks.startServer(new java.io.File("."), null);
            net.minecraft.gametest.Main.main(new String[]{});
            Thread.sleep(90000);
            System.exit(9);
        } catch (Throwable t) {
            t.printStackTrace(); System.exit(7);
        }
    }
}
