package com.ibardo.spring_shop.service.cart;

import com.ibardo.spring_shop.exception.ResourceNotFoundException;
import com.ibardo.spring_shop.model.Cart;
import com.ibardo.spring_shop.model.CartItem;
import com.ibardo.spring_shop.model.User;
import com.ibardo.spring_shop.repository.CartItemRepository;
import com.ibardo.spring_shop.repository.CartRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
@Transactional
public class CartService  implements  ICartService{

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;

    private final AtomicLong cartIdGenerator = new AtomicLong(0);


    public CartService(CartRepository cartRepository, CartItemRepository cartItemRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
    }

    @Override
    public Cart getCart(Long id) {
        Cart cart  = cartRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
      BigDecimal totalAmount = cart.getTotalAmount();
      cart.setTotalAmount(totalAmount);
      return cartRepository.save(cart);
    }


    @Transactional
    @Override
    public void clearCart(Long id) {

        Cart cart = getCart(id);
        cartItemRepository.deleteAllByCartId(id);
        cart.getItems().clear();
        cartRepository.deleteById(id);

    }

    @Override
    public BigDecimal getTotalPrice(Long id) {
       //getCart metodu çağrılarak, verilen id'ye sahip olan Cart nesnesi bulunur.
        Cart cart = getCart(id);
        //cart nesnesinin getItems() metodunu çağırarak, sepetteki tüm CartItem öğelerinin
        //listesini alıyoruz.
        //stream() metodu ile Set<CartItem> türündeki bu öğeler, Stream API ile işlenebilir hale getriliyor.
        //map() metodu ile, CartItem sınıfındaki getTotalPrice() metodunu çağırarak, her bir öğenin fıyatını elde
        //ediyoruz.
        //reduce() metodu ile, tüm öğelerin fıyatlarını topluyoruz.
        return cart.getItems()
                .stream()
                .map(CartItem :: getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public Cart initializeNewCart(User user) {
        return Optional.ofNullable(getCartByUserId(user.getId())).orElseGet(()->{
            Cart cart = new Cart();
            cart.setUser(user);
            return cartRepository.save(cart);
        });




    }

    @Override
    public Cart getCartByUserId(Long userId) {

        return cartRepository.findByUserId(userId);
    }


}
