package com.ibardo.spring_shop.service.cart;

import com.ibardo.spring_shop.exception.ResourceNotFoundException;
import com.ibardo.spring_shop.model.Cart;
import com.ibardo.spring_shop.model.Product;
import com.ibardo.spring_shop.model.CartItem;
import com.ibardo.spring_shop.repository.CartItemRepository;
import com.ibardo.spring_shop.repository.CartRepository;
import com.ibardo.spring_shop.service.product.IProductService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Transactional
public class CartItemService implements ICartItemService {

    private final CartItemRepository cartItemRepository;
    private final IProductService productService;
    private final ICartService cartService;
    private final CartRepository cartRepository;

    public CartItemService(CartItemRepository cartItemRepository, IProductService productService, ICartService cartService, CartRepository cartRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productService = productService;
        this.cartService = cartService;
        this.cartRepository = cartRepository;
    }

    @Override
    public void addItemToCart(Long cartId, Long productId, int quantity) {
//1. Get the cart
        //2. Get the product
        //3. Check if the product already in the cart
        //4. If yes, then increase the quantity with the requested quantity
        //5 If No, the initiate a new CartItem entry.

        Cart cart = cartService.getCart(cartId);
        Product product = productService.getProductById(productId);

       //cart.getItems() sepetteki tüm ürünleri alır.
        //filter ile sepetteki her bir CartItem öğesinin,içindeki ürünün id değerini kontrol eder.
        //eğer bu productId ile eşleşen bir öğe varsa, onu döndürür.
        //findFirst() eşleşen ilk CartItem nesnesini alır.
        //.orElse() eğer sepette bu üründen yoksa yeni bir CartItem nesnei oluşturur.
         CartItem cartItem = cart.getItems()
                .stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElse(new CartItem());

         //eğer null ise ürün sepette yoktur.
        //CartItem nesnesine cartı ilişkilendirir. ürünü ekle, miktarı ayarlar, ürünün birim fiyatını ekler.

        if(cartItem.getId() == null){
            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(quantity);
            cartItem.setUnitPrice(product.getPrice());
        }
        //eğer cartItem.getId() null değil ise ürün sepette zaten vardır.
        //miktarı arttırılır.

        else{
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
        }
        //ürünün toplam fiyatını güncelleme
        cartItem.setTotalPrice();

        //Cart nesnesine CartItem ekler.
        //CartItem nesnesini database'e kaydeder.
        //cartı güncelleyip veritabanına kaydeder.
        cart.addItem(cartItem);
        cartItemRepository.save(cartItem);
        cartRepository.save(cart);
    }

    /*
    Yukarıdaki metotun örnek senaryosu :
    Senaryo: Kullanıcı cartId = 1 olan sepete, productId = 10 olan üründen 3 adet eklemek istiyor.

    1-Sepet veritabanından çekilir. (Cart nesnesi)
    2-Ürün veritabanından çekilir. (Product nesnesi)
    3-Sepette ürün olup olmadığı kontrol edilir.
       * Eğer ürün zaten sepette varsa miktarı artırılır.
       * Eğer ürün sepette yoksa yeni bir CartItem oluşturulur.
    4-Toplam fiyat hesaplanır.
    5-Sepet ve ürün veritabanına kaydedilir.
     */

    @Override
    public void removeItemFromCart(Long cartId, Long productId) {
     Cart cart = cartService.getCart(cartId);
     CartItem itemToRemove = getCartItem(cartId, productId);
     cart.removeItem(itemToRemove);
     cartRepository.save(cart);
    }

    @Override
    public void updateItemQuantity(Long cartId, Long productId, int quantity) {
Cart cart = cartService.getCart(cartId);
cart.getItems()
        .stream()
        .filter(item -> item.getProduct().getId().equals(productId))
               //eğer o ürün sepette varsa, ilk bulunan CartItem nesnesini döndürür.
        //eğer ürün yoksa, boş bir Optional<CartItem> döndürür.
                .findFirst()
                .ifPresent(item -> {
                    item.setQuantity(quantity);
                    item.setUnitPrice(item.getProduct().getPrice());
                    item.setTotalPrice();
                });

        BigDecimal totalAmount = cart.getItems()
                .stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        cart.setTotalAmount(totalAmount);
        cartRepository.save(cart);
    }

    @Override
    public CartItem getCartItem(Long cartId, Long productId) {
        Cart cart  = cartService.getCart(cartId);
        return cart.getItems()
                .stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                        .orElseThrow(() -> new ResourceNotFoundException("Item not found!"));

    }
}
