package bg.sofia.uni.fmi.mjt.vibe.analysis;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
import bg.sofia.uni.fmi.mjt.vibe.entity.CapabilityGap;
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;

public final class CapabilityGapAnalyzer {
    private CapabilityGapAnalyzer() {
    }

    public static List<CapabilityGap> analyze(Collection<Model> models,
        List<Prompt> prompts, int limit) {
        Set<Capability> missingCapabilities = findMissingCapabilities(models);

        List<CapabilityGap> result = new ArrayList<>();

        for (Capability missing : missingCapabilities) {
            int unlockedPromptCount = 0;

            for (Prompt prompt : prompts) {
                if (canBeUnlocked(prompt, missing, models)) {
                    unlockedPromptCount++;
                }
            }

            if (unlockedPromptCount > 0) {
                result.add(new CapabilityGap(missing, unlockedPromptCount));
            }
        }

        rankGaps(result);

        int endIndex = Math.min(limit, result.size());
        return List.copyOf(result.subList(0, endIndex));
    }

    private static void rankGaps(List<CapabilityGap> gaps) {
        gaps.sort(new Comparator<CapabilityGap>() {
            @Override
            public int compare(CapabilityGap first, CapabilityGap second) {
                int comparison = Integer.compare(second.unlockedPromptCount(),
                    first.unlockedPromptCount());
                
                if (comparison != 0) {
                    return comparison;
                }
                return first.capability().compareTo(second.capability());
            }
        });
    }

    private static Set<Capability> findMissingCapabilities(Collection<Model> models) {
        Set<Capability> missingCapabilities = EnumSet.allOf(Capability.class);
        for (Model model : models) {
            missingCapabilities.removeAll(model.capabilities());
        }

        return missingCapabilities;
    }

    private static boolean canBeUnlocked(Prompt prompt, Capability capability,
        Collection<Model> models) {
        if (!prompt.requiredCapabilities().contains(capability)) {
            return false;
        }

        Set<Capability> remainingCapabilities = new HashSet<>(prompt.requiredCapabilities());
        remainingCapabilities.remove(capability);

        for (Model model : models) {
            if (model.meetsResourceConstraints(prompt)
                    && model.capabilities().containsAll(remainingCapabilities)) {
                return true;
            }
        }
        return false;
    }
    
}
