package com.ibardo.spring_shop.service.image;

import com.ibardo.spring_shop.dto.ImageDto;
import com.ibardo.spring_shop.exception.ResourceNotFoundException;
import com.ibardo.spring_shop.model.Image;
import com.ibardo.spring_shop.model.Product;
import com.ibardo.spring_shop.repository.ImageRepository;
import com.ibardo.spring_shop.service.product.IProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.IIOException;
import javax.sql.rowset.serial.SerialBlob;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Service

public class ImageService implements IImageService {

    private final
    ImageRepository imageRepository;
    private final IProductService productService;
    @Autowired
    public ImageService(ImageRepository imageRepository,IProductService productService) {
      this.imageRepository = imageRepository;
        this.productService = productService;
    }





    @Override
    public Image getImageById(Long id) {
        return imageRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No image found with id: " + id));

    }

    @Override
    public void deleteImageById(Long id) {
        imageRepository.findById(id).ifPresentOrElse(imageRepository::delete, () -> {
            throw new ResourceNotFoundException("No image found with id: " + id);
        });
    }

    @Override
    public List<ImageDto> saveImages(Long productId, List<MultipartFile> files) {

        Product product = productService.getProductById(productId);

        List<ImageDto> savedImageDto = new ArrayList<>();

        for (MultipartFile file : files) {

            try {
                Image image = new Image();
                image.setFileName(file.getOriginalFilename());
                image.setFileType(file.getContentType());
                image.setImage(new SerialBlob(file.getBytes()));
                image.setProduct(product);

                String buildDownloadUrl = "/api/v1/images/image/download/";
                String downloadUrl = buildDownloadUrl + image.getId();
                image.setDownloadUrl(downloadUrl);
                Image savedImage = imageRepository.save(image);

                savedImage.setDownloadUrl(buildDownloadUrl + savedImage.getId());
                imageRepository.save(savedImage);

                ImageDto imageDto = new ImageDto();
                imageDto.setImageId(savedImage.getId());
                imageDto.setImageName(savedImage.getFileName());
                imageDto.setDownloadUrl(savedImage.getDownloadUrl());
                savedImageDto.add(imageDto);

            } catch (IOException | SQLException e) {
                throw new RuntimeException(e.getMessage());
            }
        }


        return savedImageDto;
    }


    @Override
    public void updateImage(MultipartFile file, Long imageId) {

        //getImageById metodu imageId ye sahip olan resmi veritabanından getirir.
        //donen sonuç Image nesnesi olarak kaydedilir.
        Image image = getImageById(imageId);

        try {
            //file.getOriginalFilename() metodu MultipartFile üzerinden dosyanın orijinal adını alır.
            //image.setFileName metodu güncellenecek resme yeni dosya adını atar.
            image.setFileName(file.getOriginalFilename());
            image.setFileName(file.getOriginalFilename());

            //file.getBytes() metodu yüklenen dosyanın tüm içeriğini byte[] olarak alır.
            //new SerialBlob(file.getBytes()) metodu Bayt dizisini bir SerialBlob nesnesine çevirir.
            //SerialBlob, veritabanında BLOB(Binary large Object) olarak saklanacak veriler için kullanılır.
            //Bu sayede resmi veritabanına doğrudan kaydedebiliriz.
            //image.setImage() metodu mevcut resmin içeriğini günceller.
            image.setImage(new SerialBlob(file.getBytes()));

            //eğer resim veritabanında zaten varsa günceller.
            //eğer resim veritabanında yoksa, yeni bir kayıt oluşturur.
            imageRepository.save(image);

        } catch (IOException | SQLException e) {
            throw new RuntimeException(e);
        }
    }

}
