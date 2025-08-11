
package com.ibardo.spring_shop.service.product;

import com.ibardo.spring_shop.dto.ImageDto;
import com.ibardo.spring_shop.dto.ProductDto;
import com.ibardo.spring_shop.exception.AlreadyExistsException;
import com.ibardo.spring_shop.exception.ProductNotFoundException;
import com.ibardo.spring_shop.model.Category;
import com.ibardo.spring_shop.model.Image;
import com.ibardo.spring_shop.model.Product;
import com.ibardo.spring_shop.repository.CategoryRepository;
import com.ibardo.spring_shop.repository.ImageRepository;
import com.ibardo.spring_shop.repository.ProductRepository;
import com.ibardo.spring_shop.request.AddProductRequest;
import com.ibardo.spring_shop.request.ProductUpdateRequest;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
@Service
public class ProductService implements IProductService {



    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ImageRepository imageRepository;

    private final ModelMapper modelMapper;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository, ImageRepository imageRepository, ModelMapper modelMapper) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.imageRepository = imageRepository;
        this.modelMapper = modelMapper;
    }


    @Override
    public Product addProduct(AddProductRequest request) {
        // check if the category is found in the DB
        // If Yes, set it as the new product category
        // If No, the save it as a new category
        // The set as the new product category.
        if (productExists(request.getName(), request.getBrand())){
            throw new AlreadyExistsException(request.getName() + " " +request.getBrand()+" already exists");
        }

        Category category = Optional.ofNullable(categoryRepository.findByName(request.getCategory().getName()))
                .orElseGet(() -> {
                    Category newCategory = new Category(request.getCategory().getName());
                    return categoryRepository.save(newCategory);
                });
        request.setCategory(category);
        return productRepository.save(createProduct(request, category));
    }

    private boolean productExists(String name, String brand){
        return productRepository.existsByNameAndBrand(name, brand);
    }



    private Product createProduct(AddProductRequest request, Category category) {
        return new Product(
                request.getName(),
                request.getBrand(),
                request.getPrice(),
                request.getInventory(),
                request.getDescription(),
                category
        );
    }


    @Override
    public Product getProductById(Long id) {
        //Verilen Id ye sahip ürünü bulmaya çalışır.
        //findById(id), Optional<Product> döndürür.
        return productRepository.findById(id)
                //Eğer ürün bulunursa, Optional içinde döndürülür.
                //Eğer ürün bulunamazsa, orElseThrow() çağrılır ve özel bir istisna fırlatılır.
                .orElseThrow(()-> new ProductNotFoundException("Product not found!"));
    }

    @Override
    public void deleteProductById(Long id) {
        productRepository.findById(id)
                //Eğer ürün varsa, productRepository.delete(product) metodu çağrılarak silinir.
                //Eğer ürün yoksa, hata fırlatılır.
                .ifPresentOrElse(productRepository::delete,
                        () -> {throw new ProductNotFoundException("Product not found!");});
    }

    @Override
    public Product updateProduct(ProductUpdateRequest request, Long productId) {
        return productRepository.findById(productId)
                //existingProduct objesi, updateExistingProduct() metoduna parametre olarak gönderilir.
                //güncellenmiş Product döndürülür.
                //map(), Optional nesnesindeki değeri ürünü güncelleme ve işlem yapma amacıyla kullanılır.
                .map(existingProduct -> updateExistingProduct(existingProduct,request))
               //güncellenmiş Product nesnesini save() metoduna yollar.
                .map(productRepository :: save)
                //ürün bulunamazsa özel hata fırlatılır.
                .orElseThrow(()-> new ProductNotFoundException("Product not found!"));
    }

    private Product updateExistingProduct(Product existingProduct, ProductUpdateRequest request) {
        existingProduct.setName(request.getName());
        existingProduct.setBrand(request.getBrand());
        existingProduct.setPrice(request.getPrice());
        existingProduct.setInventory(request.getInventory());
        existingProduct.setDescription(request.getDescription());

        //ürüne yeni bir kategori atanır.
        Category category = categoryRepository.findByName(request.getCategory().getName());
        existingProduct.setCategory(category);
        //güncellenmiş ürünü döndürür.
        return  existingProduct;

    }

    @Override
    public List<Product> getAllProducts() {

        return productRepository.findAll();
    }

    @Override
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategoryName(category);
    }

    @Override
    public List<Product> getProductsByBrand(String brand) {
        return productRepository.findByBrand(brand);
    }

    @Override
    public List<Product> getProductsByCategoryAndBrand(String category, String brand) {
        return productRepository.findByCategoryNameAndBrand(category, brand);
    }

    @Override
    public List<Product> getProductsByName(String name) {
        return productRepository.findByName(name);
    }

    @Override
    public List<Product> getProductsByBrandAndName(String brand, String name) {
        return productRepository.findByBrandAndName(brand, name);
    }

    @Override
    public Long countProductsByBrandAndName(String brand, String name) {
        return productRepository.countByBrandAndName(brand, name);
    }

    @Override
    public List<ProductDto> getConvertedProducts(List<Product> products) {
        //Bu satırda product.stream() akışındaki her bir Product nesnesini converToDto metoduna geçirerek dönüştürüyoruz.
        //this burada sınıfın kendisini ifade eder.(yani, metodu çağıran nesne). converToDto ise bu sınıfta tanımlı bir metot olup,
        //her bir Product nesnesini ProductDto'ya dönüştüren bir metot.
        //this::convertToDto === product -> converToDto(product) demek aslında.
        return products.stream().map(this::convertToDto).toList();
    }


    //bu kod parçası, bir Product nesnesini, bir ProductDto nesnesine dönüştüren bir metodu tanımlar.
@Override
    public ProductDto convertToDto(Product product) {
        //Bu satırda, product nesnesini ProductDto nesnesine dönüştürüyoruz. Bu dönüşüm için modelMapper kullanılıyor.
    //Burada, product nesnei, ProductDto.class türüne dönüştürülüyor ve dönüşüm sonucu productDto nesnesine atanıyor.
        ProductDto productDto = modelMapper.map(product, ProductDto.class);
        //Bu satırda, imageRepository kullanılarak, product nesnesinin ID' sine göre resimler(Image nesneleri) sorgulanıyor.
        List<Image> images = imageRepository.findByProductId(product.getId());
        //Bu satırda, elde edilen images listesindeki her bir Images nesnesi, ImageDto nesnesine dönüştürülür.
    //images listesi üzerinde bir stream başlatılır. Bu akış, her bir öge üzerinde işlem yapmamıza olanak sağlar.
        List<ImageDto> imageDtos = images.stream()
    //bu satır ise stream içindeki her bir image nesnesini modelMapper kullanarak ImageDto nesnesine dönüştürürüz.
                .map(image -> modelMapper.map(image, ImageDto.class))
                //stream işlemi tamamlandıktan sonra, dönüşen ImageDto nesneleri yeni bir listeye (imageDtos) toplanır.
                .toList();
       //Bu satırda, daha önce dönüştürdüğümüz imageDtos listesini productDto nesnesine ekliyoruz.
    //ProductDto sınıfındaki setImages metodu ile, dönüştürdüğümüz ImageDto nesnelerinin listesini productDto nesnesine set ediyoruz.
        productDto.setImages(imageDtos);
        return productDto;
    }

}
