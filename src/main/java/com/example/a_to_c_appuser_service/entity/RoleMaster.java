package com.example.a_to_c_appuser_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class RoleMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    private String roleName;
//    @OneToMany(mappedBy = "roleMaster", cascade = CascadeType.ALL)
//    private List<RoleMapping> roleMappings = new ArrayList<>();

}
