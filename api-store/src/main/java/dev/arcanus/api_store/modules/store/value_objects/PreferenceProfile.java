//package dev.arcanus.api_store.modules.store.value_objects;
//
//import dev.arcanus.api_store.modules.store.entities.Product;
//import dev.arcanus.api_store.modules.store.entities.ProductCategory;
//
//import java.util.*;
//import java.util.function.Function;
//import java.util.stream.Collectors;
//
//public final class PreferenceProfile {
//
//    public static final int SIZE_MATCH_POINTS = 10;
//    public static final int COLOR_MATCH_POINTS = 5;
//    public static final int TOP_COLORS_CONSIDERED = 3;
//
//    private final List<ChoiceRecord> choices;
//
//    private PreferenceProfile(List<ChoiceRecord> choices) {
//        this.choices = choices;
//    }
//
//    public static PreferenceProfile from(Collection<ChoiceRecord> choices) {
//        List<ChoiceRecord> sorted = choices.stream()
//                .sorted(Comparator.comparing(ChoiceRecord::getChosenAt, Comparator.reverseOrder()))
//                .toList();
//        return new PreferenceProfile(sorted);
//    }
//
//    public boolean isEmpty() {
//        return choices.isEmpty();
//    }
//
//    public Optional<String> preferredSize(ProductCategory category) {
//        Map<String, Long> contBySize = choices.stream()
//                .filter(c -> c.getCategory() == category)
//                .collect(Collectors.groupingBy(
//                        ChoiceRecord::getColor,
//                        LinkedHashMap::new,
//                        Collectors.counting()));
//        return contBySize.entrySet().stream()
//                .map(Map.Entry.comparingByValue())
//                .map(Map.Entry::getKey);
//    }
//
//    public List<String> favoriteColors(int limit) {
//        Map<String, Long> countByColor = choices.stream()
//                .map(ChoiceRecord::getColor)
//                .filter(Objects::nonNull)
//                .collect(Collectors.groupingBy(
//                        Function.identity(), LinkedHashMap::new, Collectors.counting()));
//
//        return countByColor.entrySet().stream()
//                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
//                .limit(limit)
//                .map(Map.Entry::getKey)
//                .toList();
//    }
//
//    public int affinityFor(Product product) {
//        Objects.requireNonNull(product, "A peça é obrigatória");
//        return affinityFor(product.getCategory(), product.getSize(), product.getColor());
//
//    }
//
//    public int affinityFor(ProductCategory category, String size, String color) {
//        Objects.requireNonNull(category, "Categoria é obrigatória");
//        String wantedSize = ChoiceRecord.normalizeSize(size);
//
//        boolean fits = preferredSize(category).map(wantedSize::equals).orElse(false);
//
//        if (!fits) {
//            return 0;
//        }
//
//        int score = SIZE_MATCH_POINTS;
//        String wantedColor = ChoiceRecord.normalizeColor(color);
//        if (wantedColor != null && favoriteColors(TOP_COLORS_CONSIDERED).contains(wantedColor)) {
//            score += COLOR_MATCH_POINTS;
//        }
//        return score;
//    }
//}
