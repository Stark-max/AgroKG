package kg.agro.config;

import java.time.LocalDate;

import kg.agro.domain.FarmerEntity;
import kg.agro.domain.FieldPlotEntity;
import kg.agro.domain.MarketListingDocument;
import kg.agro.domain.WeatherRecommendationEntity;
import kg.agro.repository.FarmerJpaRepository;
import kg.agro.repository.FieldPlotJpaRepository;
import kg.agro.repository.MarketListingMongoRepository;
import kg.agro.repository.WeatherRecommendationJpaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {
    private final FarmerJpaRepository farmerRepository;
    private final FieldPlotJpaRepository fieldPlotRepository;
    private final MarketListingMongoRepository marketListingRepository;
    private final WeatherRecommendationJpaRepository weatherRecommendationRepository;

    public DataSeeder(FarmerJpaRepository farmerRepository, FieldPlotJpaRepository fieldPlotRepository,
                      MarketListingMongoRepository marketListingRepository,
                      WeatherRecommendationJpaRepository weatherRecommendationRepository) {
        this.farmerRepository = farmerRepository;
        this.fieldPlotRepository = fieldPlotRepository;
        this.marketListingRepository = marketListingRepository;
        this.weatherRecommendationRepository = weatherRecommendationRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        FarmerEntity chui;
        FarmerEntity issykKul;
        FarmerEntity osh;

        if (farmerRepository.count() == 0) {
            chui = farmerRepository.save(new FarmerEntity("Айбек Жумаев", "Чуй", "Сокулук",
                    "+996 555 010 101", "Овощи, зерновые", true));
            issykKul = farmerRepository.save(new FarmerEntity("Назгуль Осмонова", "Иссык-Куль",
                    "Тюп", "+996 700 020 202", "Яблоки, картофель", false));
            osh = farmerRepository.save(new FarmerEntity("Бакыт Абдылдаев", "Ош", "Кара-Суу",
                    "+996 777 030 303", "Тепличные культуры", true));

            fieldPlotRepository.save(new FieldPlotEntity(chui, "Северный участок", 12.4, "Суглинок",
                    "Пшеница", "Канальный полив", "2025: пшеница 41 ц/га"));
            fieldPlotRepository.save(new FieldPlotEntity(chui, "Овощная линия", 4.8, "Чернозем",
                    "Томаты", "Капельный полив", "2025: томаты 29 т"));
            fieldPlotRepository.save(new FieldPlotEntity(issykKul, "Прибрежный сад", 6.1, "Супесь",
                    "Яблоки", "Дождевание", "2025: яблоки 18 т"));
            fieldPlotRepository.save(new FieldPlotEntity(osh, "Южная теплица", 2.3, "Грунт тепличный",
                    "Огурцы", "Капельный полив", "2025: огурцы 16 т"));
        } else {
            chui = farmerRepository.findAll().stream()
                    .filter(farmer -> "Чуй".equals(farmer.getRegion()))
                    .findFirst()
                    .orElseThrow();
            issykKul = farmerRepository.findAll().stream()
                    .filter(farmer -> "Иссык-Куль".equals(farmer.getRegion()))
                    .findFirst()
                    .orElse(chui);
            osh = farmerRepository.findAll().stream()
                    .filter(farmer -> "Ош".equals(farmer.getRegion()))
                    .findFirst()
                    .orElse(chui);
        }

        if (marketListingRepository.count() == 0) {
            marketListingRepository.save(new MarketListingDocument(chui.getId(), "Пшеница", "Чуй", 8000, 28,
                    "ACTIVE", LocalDate.of(2026, 7, 1)));
            marketListingRepository.save(new MarketListingDocument(chui.getId(), "Томаты", "Чуй", 1200, 54,
                    "ACTIVE", LocalDate.of(2026, 7, 1)));
            marketListingRepository.save(new MarketListingDocument(issykKul.getId(), "Яблоки", "Иссык-Куль", 2500, 47,
                    "ACTIVE", LocalDate.of(2026, 7, 2)));
            marketListingRepository.save(new MarketListingDocument(osh.getId(), "Огурцы", "Ош", 900, 39,
                    "RESERVED", LocalDate.of(2026, 7, 2)));
        }

        if (weatherRecommendationRepository.count() == 0) {
            weatherRecommendationRepository.save(new WeatherRecommendationEntity("Чуй", "MEDIUM",
                    "Проверить влажность",
                    "Демо-сигнал: для участков с суглинком проверь уровень влаги перед вечерним поливом.",
                    "Запланировать осмотр участка"));
            weatherRecommendationRepository.save(new WeatherRecommendationEntity("Иссык-Куль", "LOW",
                    "Садовый мониторинг",
                    "Демо-сигнал: для садов полезна проверка листьев после перепада температуры.",
                    "Добавить заметку к участку"));
            weatherRecommendationRepository.save(new WeatherRecommendationEntity("Ош", "HIGH",
                    "Тепличный режим",
                    "Демо-сигнал: для теплиц проверь вентиляцию и график капельного полива.",
                    "Поставить задачу ответственному"));
        }
    }
}
