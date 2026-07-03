package kg.agro.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "farmers")
public class FarmerEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String region;

    @Column(nullable = false)
    private String village;

    private String phone;

    @Column(nullable = false)
    private String focus;

    @Column(nullable = false)
    private boolean organic;

    protected FarmerEntity() {
    }

    public FarmerEntity(String name, String region, String village, String phone, String focus, boolean organic) {
        this.name = name;
        this.region = region;
        this.village = village;
        this.phone = phone;
        this.focus = focus;
        this.organic = organic;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRegion() {
        return region;
    }

    public String getVillage() {
        return village;
    }

    public String getPhone() {
        return phone;
    }

    public String getFocus() {
        return focus;
    }

    public boolean isOrganic() {
        return organic;
    }
}
