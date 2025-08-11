package com.ibardo.spring_shop.controller;

import com.ibardo.spring_shop.exception.ResourceNotFoundException;
import com.ibardo.spring_shop.model.Image;
import com.ibardo.spring_shop.response.ApiResponse;
import com.ibardo.spring_shop.service.image.IImageService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.ibardo.spring_shop.dto.ImageDto;
import org.springframework.core.io.Resource;

import java.sql.SQLException;
import java.util.List;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

@RestController
@RequestMapping("${api.prefix}/images")
public class ImageController {

    private final IImageService imageService;



    public ImageController(IImageService imageService) {
        this.imageService = imageService;
    }

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse> saveImages(@RequestParam Long productId, @RequestParam List<MultipartFile> files) {
        try {
            List<ImageDto> imageDtos = imageService.saveImages(productId, files);
            return ResponseEntity.ok(new ApiResponse("Upload success!", imageDtos));
        } catch (Exception e) {
            return ResponseEntity.status(INTERNAL_SERVER_ERROR).body(new ApiResponse("Upload failed!", e.getMessage()));
        }
    }

    @GetMapping("/image/download/{imageId}")
    //Resource: Spring framework'ünde, genellikle dosya veya başka türde veri içeren
    //içerikleri temsil eden bir arayüzdür. Bu durumda, bir resim dosyasının byte verilerini temsil eder.
    public ResponseEntity<Resource> downloadImage(@PathVariable Long imageId) throws SQLException {
        Image image = imageService.getImageById(imageId);
        //ByteArrayResource: Spring framework'unde, byte dizilerini temsil eden bir Spring Resource türüdür.
        //Burada resmin byte verileri ByteArrayResource nesnesine atılır.
        //Burada image.getImage() veritabanından alınan resmin binary(byte) verisini döndürür.
        //getBytes(1, (int) image.getImage().length()) metodu binary verilerin byte dizisi haline getirilmesi için kullanılır.
        //1: bu parametre, veritabanındaki blob verisinin başlangıç noktasını belirler.
        //image.getImage().length(): bu parametre, veritabanındaki resmin verisinin byte uzunlugunu belirler.
        ByteArrayResource resource = new ByteArrayResource(image.getImage().getBytes(1, (int) image.getImage().length()));
        //contentType : Bu, HTTP cevabının içeriğinin tipini belirtir. Resmin dosya tipi,
        //image.getFileType() metoduyla alınır.
        //MediaType.parseMediaType(image.getFileType()): Bu, resmin dosya tipini MediaType nesnesine çevirir.
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(image.getFileType()))
                //header() metodu, HTTP cevabının header bilgilerini ayarlar.
                //Content-Disposition, resmin dosya adını ve dosya tipini belirler.
                //attachment; filename="...": burada indirilmek istenen resmin dosya adını belirler.
                //image.getFileName() ile veritabanındaki resmin dosya adı alınır ve kullanıcıya bu isimle dosya indirilecektir.
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + image.getFileName() + "\"")
                //Http cevabının body bilgilerini ayarlar.
                .body(resource);

        //Kısaca bu yukarıdaki metot, belirli bir imageId ye sahip resmi veritabnından alır ve kullanıcının indirmesi için uygun bir HTTP cevabı döndürür.
        //Cevap, resmin dosya tipi ve adıyla birlikte, içeriğinde resmin byte verilierini barındırır.
        //Yanıtın CONTENT_DISPOTION başlığı sayesinde, dosya indirilen bir dosya olarak sunulur.

    }

    @PutMapping("/image/{imageId}/update")
    public ResponseEntity<ApiResponse> updateImage(@PathVariable Long imageId, @RequestBody MultipartFile file) {
        Image image = imageService.getImageById(imageId);

        try {
            if (image != null) {
                imageService.updateImage(file, imageId);
                return ResponseEntity.ok(new ApiResponse("Update success!", null));
            }
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(INTERNAL_SERVER_ERROR).body(new ApiResponse("Update failed!", e.getMessage()));
        }
        return ResponseEntity.status(INTERNAL_SERVER_ERROR).body(new ApiResponse("Update failed!", INTERNAL_SERVER_ERROR));
    }

    @DeleteMapping("/image/{imageId}/delete")
    public ResponseEntity<ApiResponse> deleteImage(@PathVariable Long imageId) {
        Image image = imageService.getImageById(imageId);
        try {
            if(image!= null ){
                imageService.deleteImageById(imageId);
                return ResponseEntity.ok(new ApiResponse("Delete success!", null));
            }
        } catch (ResourceNotFoundException e) {
   return ResponseEntity.status(INTERNAL_SERVER_ERROR).body(new ApiResponse("Delete failed!", e.getMessage()));
        }
        return ResponseEntity.status(INTERNAL_SERVER_ERROR).body(new ApiResponse("Delete failed!", INTERNAL_SERVER_ERROR));

    }





}


