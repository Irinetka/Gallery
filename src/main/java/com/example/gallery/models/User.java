package com.example.gallery.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.HashSet;
import java.util.Set;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "role")
@JsonSubTypes({
        @JsonSubTypes.Type(value = AdminUser.class, name = "ADMIN"),
        @JsonSubTypes.Type(value = ManagerUser.class, name = "MANAGER"),
        @JsonSubTypes.Type(value = CustomerUser.class, name = "CUSTOMER")
})
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler", "fieldHandler" })
public abstract class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, length = 100)
    private String email;

    @JsonIgnore // Оставляем как было, пароль не должен уходить в ответе
    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = false, length = 20, insertable = false, updatable = false)
    private String role;

    @Column(name = "full_name", length = 100)
    private String fullName;

    @OneToMany(mappedBy = "visitor", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private Set<Ticket> tickets = new HashSet<>();

    @OneToMany(mappedBy = "visitor", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private Set<Review> reviews = new HashSet<>();

    public User(Long id, String username, String email, String password, UserRole role) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.role = role.name();
    }

    public abstract String getDisplayName();
    public abstract String getRoleDescription();
    public abstract boolean canManageExhibits();
    public abstract boolean canManageExhibitions();
    public abstract boolean canManageUsers();
    public abstract boolean canBuyTickets();
    public abstract boolean canWriteReviews();
}