package com.ibardo.spring_shop.security.user;

import com.ibardo.spring_shop.model.User;
import com.ibardo.spring_shop.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;


//UserDetailsService: Kullanıcının veritabanından nasıl yükleneceğini belirleyen bir arayüzdur.
//Amaç: UserRepository ile veritabanından kullanıcı bilgilerini alıp, Spring security' nin
//anlayabileceği bir formata çevirmek.
@Service
public class ShopUserDetailsService implements UserDetailsService {

   private final UserRepository userRepository;

    public ShopUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    //Veritabanından e-posta adresiyle kullanıcıyı getirir.
    //Eğer kullanıcı bulunamazsa "user not found" hata fırlatılır.
    //Kullanıcı bulunursa ShopUserDetails.buildUserDetails çağrılarak UserDetails nesnesine çevrilir.
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = Optional.ofNullable(userRepository.findByEmail(email))
               .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return ShopUserDetails.buildUserDetails(user);

    }

    //Çalışma Mantığı :::::
    /*
    1-Kullanıcı giriş yapmaya çalıştığında Spring security, loadUserByUsername metodunu çağırır.
    2-Bu metodun içinde, UserRepository.findByEmail(email) ile veritabanında kullanıcı aranır.
    3-Kullanıcı bulunursa, ShopUserDetails.buildUserDetails(user) metodu çağrılır.
    4-Kullanıcının rollerine göre GrantedAuthority listesi oluşturulur.
    5-ShopUserDetails nesnesi oluşturulur ve Spring Security'ye geri döndürülür.
    6-Eğer kullanıcı adı(email) veya şifre yanlışsa "Bad credentials" hatası döner.
     */


}
