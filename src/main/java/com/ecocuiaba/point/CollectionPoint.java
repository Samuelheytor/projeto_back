package com.ecocuiaba.point;

import com.ecocuiaba.company.entity.Company;
import com.ecocuiaba.category.entity.Category;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name="collection_point")
@Getter @Setter
public class CollectionPoint {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="company_id",nullable=false) private Company company;
    @Column(nullable=false,length=150) private String name;
    @Column(nullable=false,columnDefinition="TEXT") private String address;
    @Column(nullable=false,length=120) private String neighborhood;
    @Column(nullable=false,length=100) private String city;
    @Column(length=30) private String phone;
    @Column(nullable=false,length=255) private String openingHours;
    @Column(nullable=false,length=30) private String serviceMode;
    @Column(nullable=false) private boolean active=true;
    @ManyToMany
    @JoinTable(name="point_category",joinColumns=@JoinColumn(name="point_id"),inverseJoinColumns=@JoinColumn(name="category_id"))
    private Set<Category> categories=new LinkedHashSet<>();
}
