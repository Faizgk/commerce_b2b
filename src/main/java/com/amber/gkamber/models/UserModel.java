package com.amber.gkamber.models;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.ArrayList;
import java.util.List;

@Entity
@EntityListeners(AuditingEntityListener.class)
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "users")
public class UserModel {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY )
    @Column( name = "u_id" )
    Long id;

    @Column (name = "u_name")
    private String userName;

    @Column (name = "u_email")
    private String email;

    @Column (name = "u_phone")
    private String phone;

    @Column (name = "u_pass")
    private String password;

    @Column( name = "u_address")
    private String address;

    @ToString.Exclude
    @ManyToOne
    @JoinColumn(name = "u_role")
    private RoleModel roleModel;

    @Column( name = "u_del_flg", nullable = false)
    private boolean deleteFlag;

    @Column( name = "u_crtd_at", nullable = false, updatable = false )
    @CreatedDate
    private Long createdAt;

    @Column( name = "u_updt_at", nullable = false)
    @LastModifiedDate
    private Long updatedAt;

    @ToString.Exclude
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonManagedReference
    private List<AuthTokenModel> authTokenModels = new ArrayList<>();

    @OneToMany(mappedBy = "orderedBy", fetch = FetchType.LAZY)
    @JsonManagedReference
    @ToString.Exclude
    private List<OrderModel> ordersPlaced;


}
