package com.noshricardo.immersivefirefights.light;

import com.noshricardo.immersivefirefights.ImmersiveFirefights;
import com.noshricardo.immersivefirefights.ImmersiveFirefightsClient;
import dev.lambdaurora.lambdynlights.api.DynamicLightsContext;
import dev.lambdaurora.lambdynlights.api.DynamicLightsInitializer;
import dev.lambdaurora.lambdynlights.api.behavior.DynamicLightBehaviorManager;
import dev.lambdaurora.lambdynlights.api.item.ItemLightSourceManager;

public class DynamicLightInitializer implements DynamicLightsInitializer {

    public static DynamicLightBehaviorManager dynamicLightBehaviorManager;

    @Override
    public void onInitializeDynamicLights(DynamicLightsContext context) {
        ImmersiveFirefights.LOGGER.debug("Dynamic lights initializer");
        dynamicLightBehaviorManager = context.dynamicLightBehaviorManager();
    }

    public DynamicLightBehaviorManager getBehaviorManager(){
        return dynamicLightBehaviorManager;
    }

    public void onInitializeDynamicLights(ItemLightSourceManager itemLightSourceManager) {


    }


}
