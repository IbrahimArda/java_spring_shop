package com.ibardo.spring_shop.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Collate;
import org.hibernate.annotations.NaturalId;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;

@Entity
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firstName;
    private String lastName;
    @NaturalId
    private String email;
    private String password;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Cart cart;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Order> orders;


    //bir kullanıcının birden fazla rolü olabilir. aynı şekilde bir rolde birden fazla kullanıcı olabilir.
    //fetchType.eager seçildiğinde, roles koleksiyonu veritabanundan hemen yüklenir.
    //PERSIST--> yeni bir user kaydedildiğinde, ilişkili Role nesnesi de kaydedilir.
    //MERGE --> User güncellendiğinde, ilişkili Role nesnesi de güncellenir.
    //DETACH --> User detached(bağlantısı koparıldığında), Role da detach olur.
    //REFRESH --> User nesnesi veritabanından  yenilendiğinde, Role nesnesi de yenilenir.
    //Collection<Role> Kullanıcının sahip olabileceği rolleri temsil eden bir koleksiyon
    //Hashset ile tekrar eden rollerin eklenmesi engellenir.
    @ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.DETACH, CascadeType.REFRESH})
    //Bu anotasyon, çoka çok ilişki için ara tabloyu (join table) belirtir.
    //name = user_roles adında bir ara tablo oluşturur.
    //ara tabloda iki sütun bulunur. user_id ve role_id.
    //
    @JoinTable(
            name = "user_roles", // Ara tablo ismi
           //Bu user entity'sine ait olan sütunu tanımlar.
            //user_id, User tablosundaki id sütununa referans verir.
            joinColumns = @JoinColumn(name = "user_id", referencedColumnName = "id"), // User tablosunun ID’si
            //Bu role entity'sine ait olan sütunu tanımlar.
            //role_id, role tablosundaki id sütununa referans verir.
            inverseJoinColumns = @JoinColumn(name = "role_id", referencedColumnName = "id") // Role tablosunun ID’si
    )
    public Collection<Role> roles = new HashSet<>();






    public User() {}

    public User(Long id, String firstName, String lastName, String email, String password, Cart cart, List<Order> orders) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.cart = cart;
        this.orders = orders;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Cart getCart() {
        return cart;
    }

    public void setCart(Cart cart) {
        this.cart = cart;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }


    public Collection<Role> getRoles() {
        return roles;
    }

    public void setRoles(Collection<Role> roles) {
        this.roles = roles;
    }
}
