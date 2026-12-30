package test.mixin;
import net.minecraft.gametest.framework.GameTestServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(GameTestServer.class)
abstract class Tick {
    @Inject(method="tickServer", at=@At("HEAD"))
    private void runChecks(java.util.function.BooleanSupplier time, CallbackInfo ci) {
        try {
            test.Check.run(((GameTestServer)(Object)this).overworld());
            System.out.println("WAXED EGG CHECKS PASSED");
            System.exit(0);
        } catch (Throwable t) { t.printStackTrace(); System.exit(8); }
    }
}
