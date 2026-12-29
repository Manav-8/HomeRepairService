package edu.sst.homerepairservicehub.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "repair_requests")
public class RepairRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 3000)
    private String description;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "repair_request_category_tags", joinColumns = @JoinColumn(name = "request_id"))
    @Column(name = "tag", nullable = false, length = 80)
    private Set<String> repairCategoryTags = new LinkedHashSet<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_repair_request_owner"))
    private CustomerProfile owner;

    protected RepairRequest() { }

    public RepairRequest(String title, String description, Set<String> repairCategoryTags, CustomerProfile owner) {
        this.title = title;
        this.description = description;
        this.repairCategoryTags = new LinkedHashSet<>(repairCategoryTags);
        this.owner = owner;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Set<String> getRepairCategoryTags() { return repairCategoryTags; }
    public void setRepairCategoryTags(Set<String> tags) { this.repairCategoryTags = new LinkedHashSet<>(tags); }
    public CustomerProfile getOwner() { return owner; }
    public void setOwner(CustomerProfile owner) { this.owner = owner; }
}
