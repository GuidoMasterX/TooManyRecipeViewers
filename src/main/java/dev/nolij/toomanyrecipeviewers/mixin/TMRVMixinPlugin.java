package dev.nolij.toomanyrecipeviewers.mixin;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Gates optional mixins on the presence of their target class, so a missing Mekanism (or a JEI version
 * without ExtendableRecipeCategoryHelper) does not log a "target was not found" warning at startup.
 */
public class TMRVMixinPlugin implements IMixinConfigPlugin {
	
	private static final String MEKANISM_MIXIN = "dev.nolij.toomanyrecipeviewers.mixin.MekanismJEIMixin";
	private static final String EXTENDABLE_HELPER_MIXIN = "dev.nolij.toomanyrecipeviewers.mixin.ExtendableRecipeCategoryHelperMixin";
	
	@Override
	public void onLoad(String mixinPackage) {
	}
	
	@Override
	public String getRefMapperConfig() {
		return null;
	}
	
	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		if (MEKANISM_MIXIN.equals(mixinClassName))
			return classExists("mekanism.client.recipe_viewer.jei.MekanismJEI");
		if (EXTENDABLE_HELPER_MIXIN.equals(mixinClassName))
			return classExists(targetClassName);
		
		return true;
	}
	
	private static boolean classExists(String className) {
		return TMRVMixinPlugin.class.getClassLoader().getResource(className.replace('.', '/').replace('\\', '/') + ".class") != null;
	}
	
	@Override
	public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
	}
	
	@Override
	public List<String> getMixins() {
		return null;
	}
	
	@Override
	public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
	}
	
	@Override
	public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
	}
	
}
