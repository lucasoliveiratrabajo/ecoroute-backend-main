package ECORoutePES22.ECORoute.service;

import ECORoutePES22.ECORoute.Utils.JwtUtil;
import ECORoutePES22.ECORoute.model.Image;
import ECORoutePES22.ECORoute.model.User;
import ECORoutePES22.ECORoute.repository.ImageRepository;
import ECORoutePES22.ECORoute.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Objects;
import java.util.Optional;

import static org.springframework.http.MediaType.parseMediaType;

@Service
public class ImageService {

    private final ImageRepository imageRepository;

    private final UserRepository userRepository;

    private final JwtUtil jwtUtil;

    @Transactional(rollbackFor = Exception.class)
    @PostConstruct
    private void loadDefaultImage() throws IOException {
        if (!imageRepository.existsByAppDefaultTrue()) {
            String filePath = "src/main/resources/images/AppLogo.png";
            File f = new File(filePath);
            byte[] content = new byte[(int)f.length()];

            FileInputStream is = null;
            try {
                is = new FileInputStream(f);
                is.read(content);
            } catch (IOException e) {
                throw new IOException(e.getMessage());
            } finally {
                try { if (is != null) is.close(); } catch (IOException e) { System.out.println("Could not close FileInputStream connection for " + filePath); }
            }

            imageRepository.save(new Image(content, "AppLogo", "image/png", true));
        }
    }

    @Autowired
    public ImageService(ImageRepository imageRepository, UserRepository userRepository, JwtUtil jwtUtil) {
        this.imageRepository = imageRepository;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    public ResponseEntity<?> uploadImage(HttpServletRequest request, MultipartFile multipartImage) throws IOException {
        String token = jwtUtil.extractToken(request);
        if (token.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User token required");
        }
        Optional<User> u = userRepository.findById(jwtUtil.extractEmail(token));
        if (u.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Invalid token");
        }
        String type = Objects.requireNonNull(multipartImage.getContentType());
        MediaType mediaType = parseMediaType(type);
        if (!mediaType.equals(MediaType.IMAGE_JPEG) && !mediaType.equals(MediaType.IMAGE_PNG)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid file type");
        }
        String fileName = Objects.requireNonNull(multipartImage.getOriginalFilename());
        int startIndex = fileName.replaceAll("\\\\", "/").lastIndexOf("/");
        Image dbImage = new Image(multipartImage.getBytes(), fileName.substring(startIndex + 1), type, false);
        Long id = imageRepository.save(dbImage).getId();
        Image uImage = u.get().getImage();
        if (uImage != null) {
            u.get().setImage(null);
            imageRepository.delete(uImage);
        }
        u.get().setImage(dbImage);
        return ResponseEntity.ok(id);
    }

    public ResponseEntity<?> downloadImage(HttpServletRequest request, Long imageId) {
        String token = jwtUtil.extractToken(request);
        if (token.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User token required");
        }
        Optional<User> u = userRepository.findById(jwtUtil.extractEmail(token));
        if (u.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Invalid token");
        }
        Optional<Image> i = imageRepository.findById(imageId);
        if (i.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Image not found");
        }
        byte[] image = i.get().getContent();
        final HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(parseMediaType(i.get().getType()));
        return new ResponseEntity<>(new ByteArrayResource(image), httpHeaders, HttpStatus.OK);
    }

    public ResponseEntity<String> deleteImage(HttpServletRequest request) {
        String token = jwtUtil.extractToken(request);
        if (token.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User token required");
        }
        Optional<User> u = userRepository.findById(jwtUtil.extractEmail(token));
        if (u.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Invalid token");
        }
        Image i = u.get().getImage();
        u.get().setImage(null);
        imageRepository.delete(i);
        return ResponseEntity.noContent().build();
    }

}
