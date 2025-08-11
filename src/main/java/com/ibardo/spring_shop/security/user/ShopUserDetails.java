package com.ibardo.spring_shop.security.user;

import com.ibardo.spring_shop.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;



//UserDetails: Spring security nin, bir kullanıcının kimlik bilgilerini ve yetkilerini(rollerini)
//anlamasını sağlayan bir arayüzdür.
public class ShopUserDetails implements UserDetails {

  private Long id;
  private String email;
  private String password;

  //Kullanıcının sahip olduğu rolleri ve yetkileri içerir.(Spring security de GrantedAuthority nesneleri olarak tutulur. arayüzü kullanılır.)
  private Collection<GrantedAuthority> authorities;

  public ShopUserDetails(Long id, String email, String password, List<GrantedAuthority> authorities) {
    this.id = id;
    this.email = email;
    this.password = password;
    this.authorities = authorities;
  }

//Bu metottaki amaç, User nesnesini, ShopUserDetails nesnesine çevirmek.
  //user.getRoles() ile kullanıcının rollerini alıyor.
  //SimpleGrantedAuthority(role.getName()) ile her bir rolü Spring Security'nin anlayacağı
  //GrantedAuthority formatına çeviriyor.
  //Listeyi authorities adlı değişkene atıyor.
  //ShopUserDetails nesnesi oluşturuluyor.
  //Örneğin, kullanıcı Admin ve User rollerine sahipse:  ---> user.getRoles() -> ["ADMIN", "USER"]
  //Bu işlemden sonra: authorities -> ["ROLE_ADMIN", "ROLE_USER"] haline gelir.
    public static ShopUserDetails buildUserDetails(User user){

      List<GrantedAuthority> authorities = user.getRoles()
              .stream()
              .map(role -> new SimpleGrantedAuthority(role.getName()))
              .collect(Collectors.toList());

      return new ShopUserDetails(
              user.getId(),
              user.getEmail(),
              user.getPassword(),
              authorities
      );


  }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setAuthorities(Collection<GrantedAuthority> authorities) {
        this.authorities = authorities;
    }

    //Bu metot kullanıcının yetkilerini (rollerini) döndürür.
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    //Kullanıcının şifresini döndürür.
    @Override
    public String getPassword() {
        return password;
    }

//Kullanıcının giriş yaptığı bilgiyi döndürür.(Burada e-posta kullanılmış)
    @Override
    public String getUsername() {
        return email;
    }

//Kullanıcının hesabının süresinin dolup dolmadığını belirtir.
    @Override
    public boolean isAccountNonExpired() {
        return UserDetails.super.isAccountNonExpired();
    }


    //Kullanıcının hesabının kilitli olup olmadığını belirtir.
    @Override
    public boolean isAccountNonLocked() {
        return UserDetails.super.isAccountNonLocked();
    }

    //Kullanıcının şifresinin süresinin dolup dolmadığını belirtir.
    @Override
    public boolean isCredentialsNonExpired() {
        return UserDetails.super.isCredentialsNonExpired();
    }


    //Kullanıcının hesabının aktif olup olmadığını belirtir.
    @Override
    public boolean isEnabled() {
        return UserDetails.super.isEnabled();
    }
}
