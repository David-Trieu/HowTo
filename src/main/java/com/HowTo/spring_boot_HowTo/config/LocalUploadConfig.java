package com.HowTo.spring_boot_HowTo.config;

import java.nio.file.Paths;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.HowTo.spring_boot_HowTo.service.impl.CloudinaryService;

/** Liefert lokal gespeicherte Uploads (ohne Cloudinary-Konto) unter /uploads/** aus. */
@Configuration
public class LocalUploadConfig implements WebMvcConfigurer {

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		String location = Paths.get(CloudinaryService.LOCAL_UPLOAD_DIR).toAbsolutePath().toUri().toString();
		if (!location.endsWith("/")) {
			// ohne abschliessenden Slash wuerde Spring den Ordner nicht als Verzeichnis behandeln
			location = location + "/";
		}
		registry.addResourceHandler("/" + CloudinaryService.LOCAL_UPLOAD_DIR + "/**")
				.addResourceLocations(location);
	}
}
