package com.ibardo.spring_shop.service.order;

import com.ibardo.spring_shop.dto.OrderDto;
import com.ibardo.spring_shop.enums.OrderStatus;
import com.ibardo.spring_shop.exception.ResourceNotFoundException;
import com.ibardo.spring_shop.model.Cart;
import com.ibardo.spring_shop.model.Order;
import com.ibardo.spring_shop.model.OrderItem;
import com.ibardo.spring_shop.model.Product;
import com.ibardo.spring_shop.repository.OrderRepository;
import com.ibardo.spring_shop.repository.ProductRepository;
import com.ibardo.spring_shop.service.cart.CartService;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;

@Service
public class OrderService implements IOrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CartService cartService;
    private final ModelMapper modelMapper;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository, CartService cartService, ModelMapper modelMapper) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.cartService = cartService;
        this.modelMapper = modelMapper;
    }

    @Transactional
    @Override
    public Order placeOrder(Long userId) {


        // Kullanıcıya ait sepeti getir
        Cart cart = cartService.getCartByUserId(userId);
        if (cart == null) {
            throw new RuntimeException("Sepet bulunamadı!");
        }

        // Cart'ın User'ı var mı kontrol et
        if (cart.getUser() == null) {
            throw new RuntimeException("Sepette kullanıcı bilgisi eksik!");
        }


        //Kullanıcının sepetini getirmekte.
         cart = cartService.getCartByUserId(userId);
        //yeni bir sipariş nesnesi oluşturulur.
        Order order = createOrder(cart);
        //sepetteki her bir ürün için OrderItem(sipariş kalemi) oluşturulur.
        List<OrderItem> orderItemList = createOrderItems(order, cart);
        //sipariş kalemleri sipariş nesnesine eklenir.
        //Hash set, aynı ürünlerin tekrar eklenmesini engelleyebilir.
        order.setOrderItems(new HashSet<>(orderItemList));
        //sipariş kalemlerinden toplam fiyatı hesaplar ve order nesnesine set eder.
        order.setTotalAmount(calculateTotalAmount(orderItemList));
        //sipariş nesnesi veritabanına kaydedilir.
        Order savedOrder = orderRepository.save(order);
//kullanıcının sepeti temizlenir.
        //çünkü sipariş tamamlandıktan sonra sepetin boş olması gerekir.
        cartService.clearCart(cart.getId());
        //Kullanıcıya, tamamlanan siprişin detaylarını döndürür.
        return savedOrder;
    }


    //Bu metot, bir kullanıcının sepetini temel alarak yeni bir
    //sipariş nesnesi oluşturur.
    private Order createOrder(Cart cart) {

        Order order = new Order();
        //set the user...
        order.setUser(cart.getUser());
        order.setOrderStatus(OrderStatus.PENDING);
        order.setOrderDate(LocalDate.now());
        return order;
    }


    //Bu metot, kullanıcının sepetindeki her bir ürün için sipariş kalemi
    //oluşturur. Ayrıca her sipariş kalemi, siparişin toplam tutarına yansıyacak şekilde
    //ürünün stok miktarının günceller.
    private List<OrderItem> createOrderItems(Order order, Cart cart) {
        //Burada Cart nesnesinin getItems() metoduyla sepetteki tüm ürünleri alınır.
        return cart.getItems()
                .stream()
                .map(cartItem -> {
                    //sepet ögesinin (cartItem) bağlı olduğu ürünü alıyoruz.
                    //bu ürün, product nesnesi olup genellikle ürünle ilgili tüm bilgileri içerir.
                    Product product = cartItem.getProduct();
                    //bu satırda ürünün stock miktarı güncellenmekte.
                    product.setInventory(product.getInventory() - cartItem.getQuantity());
                    //ürünün stock miktarı güncellendikten sonra, bu değişiklik veritabanına kaydediliyor.
                    productRepository.save(product);
                    return new OrderItem(
                            order,
                            product,
                            cartItem.getQuantity(),
                            cartItem.getUnitPrice()
                    );
                })
                .toList();
    }


    //Bu metot, siparişin toplam fiyatını hesaplar.
    private BigDecimal calculateTotalAmount(List<OrderItem> orderItemList) {
        return orderItemList
                .stream()
                .map(item -> item.getPrice()
                        .multiply(new BigDecimal(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }


    @Override
    public OrderDto getOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .map(this::convertToDto)
                .orElseThrow(() -> new ResourceNotFoundException("No Order found"));
    }


    @Override
    public List<OrderDto> getUserOrders(Long userId) {
        List<Order> orders = orderRepository.findByUserId(userId);
        return orders.stream().map(this::convertToDto).toList();
    }


    @Override
    public OrderDto convertToDto(Order order) {
        return modelMapper.map(order, OrderDto.class);
    }

}
