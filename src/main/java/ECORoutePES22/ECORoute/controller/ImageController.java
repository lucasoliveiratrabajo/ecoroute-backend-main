package ECORoutePES22.ECORoute.controller;

import ECORoutePES22.ECORoute.service.ImageService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/images")
public class ImageController {

    private final ImageService imageService;

    public ImageController(ImageService imageService) { this.imageService = imageService; }

    @Transactional(rollbackFor = Exception.class)
    @PostMapping(value = "/upload", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public ResponseEntity<?> uploadImage(HttpServletRequest request, @RequestParam MultipartFile multipartImage) {
        try {
            return imageService.uploadImage(request, multipartImage);
        } catch (NullPointerException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("No file selected");
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while uploading the image");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    @GetMapping("/download")
    public ResponseEntity<?> downloadImage(HttpServletRequest request, @RequestParam Long imageId) {
        return imageService.downloadImage(request, imageId);
    }

    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteImage(HttpServletRequest request) {
        return imageService.deleteImage(request);
    }

}
