package com.travelmate.ai.engine;

import com.travelmate.ai.dto.PreferenceRequest;
import com.travelmate.ai.dto.RecommendationResponse;
import com.travelmate.ai.entity.Destination;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class RecommendationEngine {

    // Weights (sum ~100)
    private static final int W_CATEGORY = 25;
    private static final int W_BUDGET = 20;
    private static final int W_WEATHER = 15;
    private static final int W_DURATION = 10;
    private static final int W_COMPANION = 10;
    private static final int W_EXPERIENCE = 10;
    private static final int W_DISTANCE = 10;

    public List<RecommendationResponse> recommend(List<Destination> destinations, PreferenceRequest pref) {
        List<Scored> scored = new ArrayList<>();
        for (Destination d : destinations) {
            int score = 0;
            List<String> reasons = new ArrayList<>();

            // Category match
            if (equalsIgnoreCase(d.getCategory(), pref.getDestinationType())) {
                score += W_CATEGORY;
                reasons.add("matches your " + d.getCategory() + " preference");
            } else if (isRelatedCategory(d.getCategory(), pref.getDestinationType())) {
                score += W_CATEGORY / 2;
                reasons.add("is related to your " + pref.getDestinationType() + " interest");
            }

            // Budget compatibility
            int budgetScore = budgetScore(d, pref.getBudget());
            score += budgetScore;
            if (budgetScore >= W_BUDGET) {
                reasons.add("fits your estimated budget");
            } else if (budgetScore >= W_BUDGET / 2) {
                reasons.add("is close to your budget range");
            }

            // Weather
            if (equalsIgnoreCase(d.getWeather(), pref.getWeather())) {
                score += W_WEATHER;
                reasons.add("offers " + d.getWeather().toLowerCase() + " weather you prefer");
            }

            // Duration
            int durScore = durationScore(d, pref.getTravelDays());
            score += durScore;
            if (durScore >= W_DURATION) {
                reasons.add("suits a " + pref.getTravelDays() + "-day trip");
            }

            // Companion
            int compScore = companionScore(d, pref.getTravelCompanion());
            score += compScore;
            if (compScore >= W_COMPANION) {
                reasons.add("is great for " + pref.getTravelCompanion().toLowerCase() + " travel");
            }

            // Experience
            int expScore = experienceScore(d, pref.getExperience());
            score += expScore;
            if (expScore >= W_EXPERIENCE) {
                reasons.add("supports " + pref.getExperience().toLowerCase() + " experiences");
            }

            // Distance (origin-based heuristic)
            int distScore = distanceScore(d, pref.getOrigin(), pref.getDistance());
            score += distScore;
            if (distScore >= W_DISTANCE) {
                reasons.add("is at a convenient travel distance");
            }

            // Clamp
            score = Math.min(100, Math.max(0, score));

            String explanation = buildExplanation(d, reasons, score);
            scored.add(new Scored(d, score, explanation));
        }

        // Sort descending by score, then by name for stability
        scored.sort((a, b) -> {
            int c = Integer.compare(b.score, a.score);
            if (c != 0) return c;
            return a.d.getName().compareToIgnoreCase(b.d.getName());
        });

        // Return top 5 (or all if fewer)
        int limit = Math.min(5, scored.size());
        List<RecommendationResponse> result = new ArrayList<>();
        for (int i = 0; i < limit; i++) {
            Scored s = scored.get(i);
            Destination d = s.d;
            result.add(RecommendationResponse.builder()
                    .destinationId(d.getId())
                    .name(d.getName())
                    .country(d.getCountry())
                    .state(d.getState())
                    .category(d.getCategory())
                    .description(d.getDescription())
                    .imageUrl(d.getImageUrl())
                    .weather(d.getWeather())
                    .bestTime(d.getBestTime())
                    .recommendedDays(d.getRecommendedDays())
                    .budgetMin(d.getBudgetMin())
                    .budgetMax(d.getBudgetMax())
                    .accommodationCost(d.getAccommodationCost())
                    .foodCost(d.getFoodCost())
                    .transportCost(d.getTransportCost())
                    .latitude(d.getLatitude())
                    .longitude(d.getLongitude())
                    .score(s.score)
                    .explanation(s.explanation)
                    .build());
        }
        return result;
    }

    private int budgetScore(Destination d, Integer budget) {
        if (budget == null) return W_BUDGET / 2;
        int total = (d.getBudgetMin() != null ? d.getBudgetMin() : 0) +
                    (d.getAccommodationCost() != null ? d.getAccommodationCost() : 0) * 3 +
                    (d.getFoodCost() != null ? d.getFoodCost() : 0) * 3 +
                    (d.getTransportCost() != null ? d.getTransportCost() : 0);
        // estimated trip cost
        int est = (d.getBudgetMin() != null ? d.getBudgetMin() : 5000);
        // compare against user budget
        if (est <= budget) {
            // how much headroom
            double ratio = (double) est / Math.max(1, budget);
            if (ratio <= 0.5) return W_BUDGET;
            if (ratio <= 0.8) return (int) (W_BUDGET * 0.9);
            return (int) (W_BUDGET * 0.75);
        } else {
            double over = (double) (est - budget) / budget;
            if (over <= 0.15) return (int) (W_BUDGET * 0.6);
            if (over <= 0.35) return (int) (W_BUDGET * 0.3);
            return 0;
        }
    }

    private int durationScore(Destination d, Integer days) {
        if (days == null || d.getRecommendedDays() == null) return W_DURATION / 2;
        int rec = d.getRecommendedDays();
        int diff = Math.abs(rec - days);
        if (diff == 0) return W_DURATION;
        if (diff == 1) return (int) (W_DURATION * 0.8);
        if (diff <= 2) return (int) (W_DURATION * 0.5);
        return (int) (W_DURATION * 0.2);
    }

    private int companionScore(Destination d, String companion) {
        if (companion == null) return W_COMPANION / 2;
        String cat = d.getCategory() == null ? "" : d.getCategory().toLowerCase();
        String comp = companion.toLowerCase();
        // Heuristic mapping
        boolean familyFriendly = cat.contains("nature") || cat.contains("spiritual") || cat.contains("historical") || cat.contains("beach");
        boolean adventure = cat.contains("adventure") || cat.contains("mountain");
        boolean city = cat.contains("city");
        switch (comp) {
            case "family":
                return familyFriendly ? W_COMPANION : W_COMPANION / 2;
            case "couple":
                return (cat.contains("beach") || cat.contains("mountain") || cat.contains("nature")) ? W_COMPANION : W_COMPANION / 2;
            case "friends":
                return (adventure || city) ? W_COMPANION : W_COMPANION / 2;
            case "solo":
                return W_COMPANION; // solo works everywhere
            default:
                return W_COMPANION / 2;
        }
    }

    private int experienceScore(Destination d, String experience) {
        if (experience == null) return W_EXPERIENCE / 2;
        String cat = d.getCategory() == null ? "" : d.getCategory().toLowerCase();
        String exp = experience.toLowerCase();
        String desc = (d.getDescription() == null ? "" : d.getDescription()) + " " +
                      (d.getThingsToDo() == null ? "" : d.getThingsToDo()) + " " +
                      (d.getLocalFood() == null ? "" : d.getLocalFood());
        desc = desc.toLowerCase();
        boolean match = false;
        switch (exp) {
            case "relaxation":
                match = cat.contains("beach") || cat.contains("nature") || cat.contains("spiritual") || desc.contains("relax");
                break;
            case "adventure":
                match = cat.contains("adventure") || cat.contains("mountain") || desc.contains("trek") || desc.contains("adventure");
                break;
            case "culture":
                match = cat.contains("historical") || cat.contains("city") || desc.contains("culture") || desc.contains("heritage");
                break;
            case "food":
                match = desc.contains("food") || desc.contains("cuisine") || desc.contains("street food");
                break;
            case "shopping":
                match = cat.contains("city") || desc.contains("market") || desc.contains("shopping");
                break;
            default:
                match = false;
        }
        return match ? W_EXPERIENCE : W_EXPERIENCE / 3;
    }

    private int distanceScore(Destination d, String origin, String distance) {
        // Heuristic: if distance preference is short, prefer destinations in same region/state as origin
        if (distance == null) return W_DISTANCE / 2;
        String dist = distance.toLowerCase();
        // We don't have real geo-distance; use simple heuristic based on origin state matching
        boolean sameRegion = origin != null && d.getState() != null &&
                origin.toLowerCase().contains(d.getState().toLowerCase());
        if (dist.contains("short")) {
            return sameRegion ? W_DISTANCE : W_DISTANCE / 3;
        } else if (dist.contains("medium")) {
            return W_DISTANCE / 2 + (sameRegion ? W_DISTANCE / 4 : 0);
        } else {
            return W_DISTANCE; // long distance: any destination ok
        }
    }

    private boolean isRelatedCategory(String cat, String pref) {
        if (cat == null || pref == null) return false;
        String c = cat.toLowerCase();
        String p = pref.toLowerCase();
        // related groupings
        if (p.contains("beach") && (c.contains("nature") || c.contains("city"))) return true;
        if (p.contains("mountain") && (c.contains("adventure") || c.contains("nature"))) return true;
        if (p.contains("historical") && (c.contains("spiritual") || c.contains("city"))) return true;
        if (p.contains("adventure") && (c.contains("mountain") || c.contains("nature"))) return true;
        if (p.contains("nature") && (c.contains("mountain") || c.contains("beach"))) return true;
        if (p.contains("spiritual") && (c.contains("historical") || c.contains("nature"))) return true;
        if (p.contains("city") && (c.contains("historical") || c.contains("adventure"))) return true;
        return false;
    }

    private boolean equalsIgnoreCase(String a, String b) {
        if (a == null || b == null) return false;
        return a.trim().equalsIgnoreCase(b.trim());
    }

    private String buildExplanation(Destination d, List<String> reasons, int score) {
        StringBuilder sb = new StringBuilder();
        sb.append(d.getName()).append(" scored ").append(score).append("/100. ");
        if (reasons.isEmpty()) {
            sb.append("This destination is a general match for your travel interests.");
        } else {
            sb.append("It ");
            sb.append(String.join(", ", reasons));
            sb.append(".");
        }
        // Add budget fit detail
        if (d.getBudgetMin() != null && d.getBudgetMax() != null) {
            sb.append(" Estimated budget range: Rs. ").append(d.getBudgetMin())
              .append(" - ").append(d.getBudgetMax()).append(".");
        }
        return sb.toString();
    }

    private static class Scored {
        final Destination d;
        final int score;
        final String explanation;
        Scored(Destination d, int score, String explanation) {
            this.d = d;
            this.score = score;
            this.explanation = explanation;
        }
    }
}