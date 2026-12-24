package com.vetcare.petmeds.applicationPrimary.user.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.vetcare.petmeds.applicationPrimary.animal.entity.AnimalEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "tb_users")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class UserEntity implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "use_id")
    private Long id;

    @Column(name = "use_name")
    private String name;

    @Column(name = "use_email", unique = true)
    private String email;

    @Column(name = "use_password", nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "use_typeuser")
    private TypeUser typeUser;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL)
    @JsonManagedReference
    @ToString.Exclude
    private List<AnimalEntity> animals =  new ArrayList<>();

    @Column(name = "use_image_id")
    private Long imageId;


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (this.typeUser == null) {
            return List.of();
        }
        return switch (this.typeUser) {
            case ADM -> List.of(
                    new SimpleGrantedAuthority("ROLE_ADMIN"),
                    new SimpleGrantedAuthority("ROLE_MED"),
                    new SimpleGrantedAuthority("ROLE_CLIENT")
            );
            case MED -> List.of(
                    new SimpleGrantedAuthority("ROLE_MED"),
                    new SimpleGrantedAuthority("ROLE_CLIENT")
            );
            case CLIENT -> List.of(
                    new SimpleGrantedAuthority("ROLE_CLIENT")
            );
        };
    }

    @Override
    public String getUsername() {
        return this.email;
    }
}
