package bg.sofia.uni.fmi.mjt.vibe.analysis;

import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.FleetStatistics;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

public final class FleetStatisticsCalculator {

    private FleetStatisticsCalculator() {
    }

    public static FleetStatistics calculate(Collection<Model> models, 
        List<Prompt> observedPrompts) {
        return new FleetStatistics(models.size(),
        findMostCommonCapability(models),
        findMostDemandedCapability(observedPrompts),
        findCheapestModelId(models),
        calculateAverageContextWindow(models));
    }   

    private static String findCheapestModelId(Collection<Model> models) {
        if (models.isEmpty()) {
            return null;
        }

        Model cheapestModel = models.iterator().next();
    
        for (Model model : models) {
            int comparison = model.costPerKToken().compareTo(cheapestModel.costPerKToken());
            if (comparison < 0) {
                cheapestModel = model;
            } else if (comparison == 0 && model.id().compareTo(cheapestModel.id()) < 0) {
                cheapestModel = model;
            }
        }
        
        return cheapestModel.id();
    }

    private static double calculateAverageContextWindow(Collection<Model> models) {
        double totalContextWindow = 0.0;
        if (models.isEmpty()) {
            return totalContextWindow;
        }

        for (Model model : models) {
            totalContextWindow += model.contextWindowTokens();
        }

        return totalContextWindow / models.size();
    }

    private static Capability findMostFrequentCapability(Map<Capability, Integer> capabilitiesCounts) {
        Capability mostFrequent = null;
        int maxCount = 0;

        for (Capability capability : Capability.values()) {
            int count = capabilitiesCounts.getOrDefault(capability, 0);

            if (count > maxCount) {
                maxCount = count;
                mostFrequent = capability;
            }
        }

        return mostFrequent;
    }

    private static Capability findMostCommonCapability(Collection<Model> models) {
        Map<Capability, Integer> capabilitiesCounts = new EnumMap<>(Capability.class);

        for (Model model : models) {
            for (Capability capability : model.capabilities()) {
                capabilitiesCounts.put(capability, 
                    capabilitiesCounts.getOrDefault(capability, 0) + 1);
            }
        }

        return findMostFrequentCapability(capabilitiesCounts);
    } 

    private static Capability findMostDemandedCapability(List<Prompt> observedPrompts) {
        Map<Capability, Integer> capabilitiesCounts = new EnumMap<>(Capability.class);

        for (Prompt prompt : observedPrompts) {
            for (Capability required : prompt.requiredCapabilities()) {
                capabilitiesCounts.put(required,
                    capabilitiesCounts.getOrDefault(required, 0) + 1);
            }
        }

        return findMostFrequentCapability(capabilitiesCounts);
    }
}
