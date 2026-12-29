package edu.sst.homerepairservicehub.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "customer_profiles", uniqueConstraints =
        @UniqueConstraint(name = "uk_customer_profile_email", columnNames = "email"))
public class CustomerProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(nullable = false, length = 2000)
    private String description;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "customer_profile_area_tags", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "tag", nullable = false, length = 80)
    private Set<String> areaTags = new LinkedHashSet<>();

    protected CustomerProfile() { }

    public CustomerProfile(String name, String email, String description, Set<String> areaTags) {
        this.name = name;
        this.email = email;
        this.description = description;
        this.areaTags = new LinkedHashSet<>(areaTags);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Set<String> getAreaTags() { return areaTags; }
    public void setAreaTags(Set<String> areaTags) { this.areaTags = new LinkedHashSet<>(areaTags); }
}
