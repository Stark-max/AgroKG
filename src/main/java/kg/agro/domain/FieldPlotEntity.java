package kg.agro.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "field_plots")
public class FieldPlotEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "farmer_id", nullable = false)
    private FarmerEntity farmer;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private double areaHa;

    @Column(nullable = false)
    private String soilType;

    @Column(nullable = false)
    private String crop;

    private String irrigation;

    @Column(length = 1000)
    private String harvestHistory;

    protected FieldPlotEntity() {
    }

    public FieldPlotEntity(FarmerEntity farmer, String name, double areaHa, String soilType, String crop,
                           String irrigation, String harvestHistory) {
        this.farmer = farmer;
        this.name = name;
        this.areaHa = areaHa;
        this.soilType = soilType;
        this.crop = crop;
        this.irrigation = irrigation;
        this.harvestHistory = harvestHistory;
    }

    public Long getId() {
        return id;
    }

    public FarmerEntity getFarmer() {
        return farmer;
    }

    public String getName() {
        return name;
    }

    public double getAreaHa() {
        return areaHa;
    }

    public String getSoilType() {
        return soilType;
    }

    public String getCrop() {
        return crop;
    }

    public String getIrrigation() {
        return irrigation;
    }

    public String getHarvestHistory() {
        return harvestHistory;
    }
}
