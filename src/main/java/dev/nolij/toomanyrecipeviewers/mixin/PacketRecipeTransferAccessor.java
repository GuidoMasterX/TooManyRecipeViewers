package dev.nolij.toomanyrecipeviewers.mixin;

//? if >=21.1 {
import mezz.jei.common.network.packets.legacy.PacketRecipeTransfer;
//?} else {
/*import mezz.jei.common.network.packets.PacketRecipeTransfer;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = PacketRecipeTransfer.class, remap = false)
public interface PacketRecipeTransferAccessor {
    
    @Accessor("maxTransfer") boolean tmrv$isMaxTransfer();
    
}
