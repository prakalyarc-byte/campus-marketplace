package com.campusmarketplace.controller;

import com.campusmarketplace.exception.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/images")
public class ImageController {
  private final Path directory;

  public ImageController(@Value("${app.upload-dir}") String directory) {
    this.directory = Path.of(directory).toAbsolutePath().normalize();
  }

  @PostMapping
  public java.util.Map<String, String> upload(@RequestParam MultipartFile file) throws IOException {
    if (file.isEmpty() || file.getSize() > 5 * 1024 * 1024)
      throw new BadRequestException("Choose an image up to 5 MB");
    try (var input = ImageIO.createImageInputStream(file.getInputStream())) {
      var readers = ImageIO.getImageReaders(input);
      if (!readers.hasNext()) throw new BadRequestException("Choose a valid JPEG or PNG image");
      var reader = readers.next();
      try {
        if (!java.util.Set.of("JPEG", "PNG").contains(reader.getFormatName().toUpperCase()))
          throw new BadRequestException("Only JPEG and PNG are supported");
        reader.setInput(input);
        if ((long) reader.getWidth(0) * reader.getHeight(0) > 20000000)
          throw new BadRequestException("Image exceeds 20 megapixels");
        var image = reader.read(0);
        var rgb =
            new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
        var graphics = rgb.createGraphics();
        graphics.setColor(java.awt.Color.WHITE);
        graphics.fillRect(0, 0, rgb.getWidth(), rgb.getHeight());
        graphics.drawImage(image, 0, 0, null);
        graphics.dispose();
        Files.createDirectories(directory);
        String name = java.util.UUID.randomUUID() + ".jpg";
        ImageIO.write(rgb, "jpg", directory.resolve(name).toFile());
        return java.util.Map.of("url", "/api/images/" + name);
      } finally {
        reader.dispose();
      }
    }
  }

  @GetMapping("/{name:[a-f0-9\\-]+\\.jpg}")
  public ResponseEntity<byte[]> image(@PathVariable String name) throws IOException {
    Path path = directory.resolve(name).normalize();
    if (!path.startsWith(directory) || !Files.isRegularFile(path))
      throw new ResourceNotFoundException("Image not found");
    return ResponseEntity.ok()
        .contentType(MediaType.IMAGE_JPEG)
        .header("X-Content-Type-Options", "nosniff")
        .body(Files.readAllBytes(path));
  }
}
