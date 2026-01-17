package com.amber.gkamber.models;

import com.amber.gkamber.enums.RoleEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "roles")
public class RoleModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "r_id")
    Integer id;

    @Column(name = "r_name", nullable = false, unique = true)
    @Enumerated(EnumType.STRING)
    RoleEnum roleName;

    @Column(name = "r_del_flg", nullable = false)
    boolean deleteFlag;

}
