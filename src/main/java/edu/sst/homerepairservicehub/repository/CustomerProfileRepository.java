package edu.sst.homerepairservicehub.repository;

import edu.sst.homerepairservicehub.entity.CustomerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CustomerProfileRepository extends JpaRepository<CustomerProfile, Long> {
    Optional<CustomerProfile> findByEmailIgnoreCase(String email);

    @Query(value = "select distinct profile from CustomerProfile profile join profile.areaTags tag " +
            "where lower(tag) = lower(:tag)",
            countQuery = "select count(distinct profile.id) from CustomerProfile profile join profile.areaTags tag " +
                    "where lower(tag) = lower(:tag)")
    Page<CustomerProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}
