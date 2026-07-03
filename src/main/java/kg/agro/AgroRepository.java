package kg.agro;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

final class AgroRepository {
    private final AtomicInteger farmerIds = new AtomicInteger(100);
    private final AtomicInteger fieldIds = new AtomicInteger(200);
    private final AtomicInteger listingIds = new AtomicInteger(300);
    private final List<Farmer> farmers = new ArrayList<>();
    private final List<FieldPlot> fields = new ArrayList<>();
    private final List<MarketListing> listings = new ArrayList<>();
    private final List<WeatherRecommendation> recommendations = new ArrayList<>();

    AgroRepository() {
        seed();
    }

    synchronized String summaryJson() {
        double hectares = fields.stream().mapToDouble(FieldPlot::areaHa).sum();
        long activeListings = listings.stream()
                .filter(listing -> "ACTIVE".equals(listing.status()))
                .count();
        List<String> market = listings.stream()
                .sorted(Comparator.comparing(MarketListing::priceKgs))
                .limit(4)
                .map(MarketListing::toJson)
                .toList();

        return Json.object(
                "farmers", farmers.size(),
                "fields", fields.size(),
                "hectares", round(hectares),
                "activeListings", activeListings,
                "alerts", recommendations.size(),
                "marketPreview", Json.raw(Json.array(market))
        );
    }

    synchronized String farmersJson(Map<String, String> query) {
        String region = query.getOrDefault("region", "");
        String q = query.getOrDefault("q", "");
        List<String> items = farmers.stream()
                .filter(farmer -> matches(farmer.region(), region))
                .filter(farmer -> contains(farmer.name(), q) || contains(farmer.focus(), q)
                        || contains(farmer.village(), q))
                .sorted(Comparator.comparing(Farmer::name))
                .map(Farmer::toJson)
                .toList();
        return Json.array(items);
    }

    synchronized String fieldsJson(Map<String, String> query) {
        String region = query.getOrDefault("region", "");
        List<String> items = fields.stream()
                .filter(field -> region.isBlank() || matches(farmerById(field.farmerId()).region(), region))
                .sorted(Comparator.comparing(FieldPlot::crop).thenComparing(FieldPlot::name))
                .map(field -> field.toJson(farmerById(field.farmerId())))
                .toList();
        return Json.array(items);
    }

    synchronized String fieldJson(FieldPlot field) {
        return field.toJson(farmerById(field.farmerId()));
    }

    synchronized String listingsJson(Map<String, String> query) {
        String region = query.getOrDefault("region", "");
        String product = query.getOrDefault("product", "");
        double maxPrice = parseDouble(query.get("maxPrice"), Double.MAX_VALUE);

        List<String> items = listings.stream()
                .filter(listing -> matches(listing.region(), region))
                .filter(listing -> contains(listing.product(), product))
                .filter(listing -> listing.priceKgs() <= maxPrice)
                .sorted(Comparator.comparing(MarketListing::region).thenComparing(MarketListing::product))
                .map(MarketListing::toJson)
                .toList();
        return Json.array(items);
    }

    synchronized String recommendationsJson(Map<String, String> query) {
        String region = query.getOrDefault("region", "");
        List<String> items = recommendations.stream()
                .filter(item -> matches(item.region(), region))
                .sorted(Comparator.comparing(WeatherRecommendation::severity).reversed())
                .map(WeatherRecommendation::toJson)
                .toList();
        return Json.array(items);
    }

    synchronized Farmer createFarmer(Map<String, String> body) {
        Farmer farmer = new Farmer(
                farmerIds.incrementAndGet(),
                required(body, "name"),
                required(body, "region"),
                required(body, "village"),
                body.getOrDefault("phone", ""),
                required(body, "focus"),
                Boolean.parseBoolean(body.getOrDefault("organic", "false"))
        );
        farmers.add(farmer);
        return farmer;
    }

    synchronized FieldPlot createField(Map<String, String> body) {
        int farmerId = parseInt(required(body, "farmerId"), "farmerId");
        Farmer farmer = farmerById(farmerId);
        FieldPlot field = new FieldPlot(
                fieldIds.incrementAndGet(),
                farmer.id(),
                required(body, "name"),
                parseDouble(required(body, "areaHa"), "areaHa"),
                required(body, "soilType"),
                required(body, "crop"),
                body.getOrDefault("irrigation", "Не указано"),
                body.getOrDefault("harvestHistory", "Нет истории")
        );
        fields.add(field);
        return field;
    }

    synchronized MarketListing createListing(Map<String, String> body) {
        int farmerId = parseInt(required(body, "farmerId"), "farmerId");
        Farmer farmer = farmerById(farmerId);
        MarketListing listing = new MarketListing(
                listingIds.incrementAndGet(),
                farmer.id(),
                required(body, "product"),
                farmer.region(),
                parseDouble(required(body, "quantityKg"), "quantityKg"),
                parseDouble(required(body, "priceKgs"), "priceKgs"),
                body.getOrDefault("status", "ACTIVE"),
                LocalDate.now().toString()
        );
        listings.add(listing);
        return listing;
    }

    private Farmer farmerById(int id) {
        return farmers.stream()
                .filter(farmer -> farmer.id() == id)
                .findFirst()
                .orElseThrow(() -> new ApiException(404, "Farmer not found: " + id));
    }

    private String required(Map<String, String> body, String key) {
        String value = body.get(key);
        if (value == null || value.isBlank()) {
            throw new ApiException(400, "Field is required: " + key);
        }
        return value.trim();
    }

    private int parseInt(String value, String field) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw new ApiException(400, "Invalid integer field: " + field);
        }
    }

    private double parseDouble(String value, String field) {
        try {
            double parsed = Double.parseDouble(value);
            if (parsed < 0) {
                throw new NumberFormatException("negative");
            }
            return round(parsed);
        } catch (NumberFormatException ex) {
            throw new ApiException(400, "Invalid number field: " + field);
        }
    }

    private double parseDouble(String value, double fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private boolean matches(String value, String filter) {
        return filter == null || filter.isBlank() || value.equalsIgnoreCase(filter);
    }

    private boolean contains(String value, String filter) {
        return filter == null || filter.isBlank()
                || value.toLowerCase(Locale.ROOT).contains(filter.toLowerCase(Locale.ROOT));
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private void seed() {
        farmers.add(new Farmer(1, "Айбек Жумаев", "Чуй", "Сокулук", "+996 555 010 101",
                "Овощи, зерновые", true));
        farmers.add(new Farmer(2, "Назгуль Осмонова", "Иссык-Куль", "Тюп", "+996 700 020 202",
                "Яблоки, картофель", false));
        farmers.add(new Farmer(3, "Бакыт Абдылдаев", "Ош", "Кара-Суу", "+996 777 030 303",
                "Тепличные культуры", true));

        fields.add(new FieldPlot(11, 1, "Северный участок", 12.4, "Суглинок", "Пшеница",
                "Канальный полив", "2025: пшеница 41 ц/га"));
        fields.add(new FieldPlot(12, 1, "Овощная линия", 4.8, "Чернозем", "Томаты",
                "Капельный полив", "2025: томаты 29 т"));
        fields.add(new FieldPlot(13, 2, "Прибрежный сад", 6.1, "Супесь", "Яблоки",
                "Дождевание", "2025: яблоки 18 т"));
        fields.add(new FieldPlot(14, 3, "Южная теплица", 2.3, "Грунт тепличный", "Огурцы",
                "Капельный полив", "2025: огурцы 16 т"));

        listings.add(new MarketListing(21, 1, "Пшеница", "Чуй", 8000, 28, "ACTIVE", "2026-07-01"));
        listings.add(new MarketListing(22, 1, "Томаты", "Чуй", 1200, 54, "ACTIVE", "2026-07-01"));
        listings.add(new MarketListing(23, 2, "Яблоки", "Иссык-Куль", 2500, 47, "ACTIVE", "2026-07-02"));
        listings.add(new MarketListing(24, 3, "Огурцы", "Ош", 900, 39, "RESERVED", "2026-07-02"));

        recommendations.add(new WeatherRecommendation(31, "Чуй", "MEDIUM", "Проверить влажность",
                "Демо-сигнал: для участков с суглинком проверь уровень влаги перед вечерним поливом.",
                "Запланировать осмотр участка"));
        recommendations.add(new WeatherRecommendation(32, "Иссык-Куль", "LOW", "Садовый мониторинг",
                "Демо-сигнал: для садов полезна проверка листьев после перепада температуры.",
                "Добавить заметку к участку"));
        recommendations.add(new WeatherRecommendation(33, "Ош", "HIGH", "Тепличный режим",
                "Демо-сигнал: для теплиц проверь вентиляцию и график капельного полива.",
                "Поставить задачу ответственному"));
    }

    record Farmer(int id, String name, String region, String village, String phone, String focus, boolean organic) {
        String toJson() {
            return Json.object(
                    "id", id,
                    "name", name,
                    "region", region,
                    "village", village,
                    "phone", phone,
                    "focus", focus,
                    "organic", organic
            );
        }
    }

    record FieldPlot(int id, int farmerId, String name, double areaHa, String soilType, String crop,
                     String irrigation, String harvestHistory) {
        String toJson(Farmer farmer) {
            return Json.object(
                    "id", id,
                    "farmerId", farmerId,
                    "farmer", farmer.name(),
                    "region", farmer.region(),
                    "name", name,
                    "areaHa", areaHa,
                    "soilType", soilType,
                    "crop", crop,
                    "irrigation", irrigation,
                    "harvestHistory", harvestHistory
            );
        }
    }

    record MarketListing(int id, int farmerId, String product, String region, double quantityKg, double priceKgs,
                         String status, String createdAt) {
        String toJson() {
            return Json.object(
                    "id", id,
                    "farmerId", farmerId,
                    "product", product,
                    "region", region,
                    "quantityKg", quantityKg,
                    "priceKgs", priceKgs,
                    "status", status,
                    "createdAt", createdAt
            );
        }
    }

    record WeatherRecommendation(int id, String region, String severity, String title, String details, String action) {
        String toJson() {
            return Json.object(
                    "id", id,
                    "region", region,
                    "severity", severity,
                    "title", title,
                    "details", details,
                    "action", action
            );
        }
    }

    static final class ApiException extends RuntimeException {
        private final int status;

        ApiException(int status, String message) {
            super(message);
            this.status = status;
        }

        int status() {
            return status;
        }
    }
}
