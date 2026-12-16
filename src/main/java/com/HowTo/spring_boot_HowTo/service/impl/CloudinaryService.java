package com.HowTo.spring_boot_HowTo.service.impl;

import com.HowTo.spring_boot_HowTo.model.Advertisement;
import com.HowTo.spring_boot_HowTo.model.Tutorial;
import com.HowTo.spring_boot_HowTo.repository.AdvertisementRepositoryI;
import com.HowTo.spring_boot_HowTo.repository.TutorialRepositoryI;
import com.HowTo.spring_boot_HowTo.service.CloudinaryServiceI;
import com.cloudinary.Cloudinary;
import com.cloudinary.EagerTransformation;
import com.cloudinary.utils.ObjectUtils;

import jakarta.annotation.Resource;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CloudinaryService implements CloudinaryServiceI {

	private static final Logger logger = LoggerFactory.getLogger(CloudinaryService.class);

	/** Ordner fuer Uploads, wenn kein Cloudinary-Konto konfiguriert ist. */
	public static final String LOCAL_UPLOAD_DIR = "uploads";

	@Value("${cloudinary.cloud_name:not-configured}")
	private String cloudName;

	private boolean useLocalStorage() {
		return cloudName == null || cloudName.isBlank() || "not-configured".equals(cloudName);
	}

	// Speichert die Datei lokal unter uploads/<uuid>.<endung> und liefert die URL dazu.
	private String storeLocally(MultipartFile file) throws IOException {
		String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
		String ext = "";
		int dot = original.lastIndexOf('.');
		if (dot >= 0 && dot < original.length() - 1) {
			ext = original.substring(dot).toLowerCase().replaceAll("[^a-z0-9.]", "");
		}
		Path dir = Paths.get(LOCAL_UPLOAD_DIR);
		Files.createDirectories(dir);
		String name = UUID.randomUUID() + ext;
		file.transferTo(dir.resolve(name).toAbsolutePath());
		logger.info("Kein Cloudinary-Konto konfiguriert: Datei lokal gespeichert als {}", name);
		return "/" + LOCAL_UPLOAD_DIR + "/" + name;
	}

	private void deleteLocally(String publicId) {
		if (publicId == null || !publicId.matches("[A-Za-z0-9-]+")) {
			return;
		}
		Path dir = Paths.get(LOCAL_UPLOAD_DIR);
		if (!Files.isDirectory(dir)) {
			return;
		}
		try (DirectoryStream<Path> files = Files.newDirectoryStream(dir, publicId + "*")) {
			for (Path f : files) {
				Files.deleteIfExists(f);
			}
		} catch (IOException e) {
			logger.warn("Lokale Datei {} konnte nicht geloescht werden: {}", publicId, e.getMessage());
		}
	}

	private String upload(MultipartFile file) throws IOException {
		if (useLocalStorage()) {
			return storeLocally(file);
		}
		Map uploadResult = cloudinary.uploader().upload(file.getBytes() ,
			    ObjectUtils.asMap("resource_type", "video",
			    	    "eager", Arrays.asList(
			    	        new EagerTransformation().width(300).height(300).crop("pad").audioCodec("none"),
			    	        new EagerTransformation().width(160).height(100).crop("crop").gravity("south").audioCodec("none")),
			    	    "eager_async", true));
		return uploadResult.get("secure_url").toString();
	}

	private void destroy(String publicId) {
		if (useLocalStorage()) {
			deleteLocally(publicId);
			return;
		}
		try {
			cloudinary.uploader().destroy(publicId, ObjectUtils.asMap("resource_type","video"));
		} catch (IOException e) {
			logger.warn("Cloudinary-Datei {} konnte nicht geloescht werden: {}", publicId, e.getMessage());
		}
	}

	@Resource
	private Cloudinary cloudinary;

	@Autowired
	TutorialRepositoryI tutorialRepository;
	
	@Autowired
	AdvertisementRepositoryI advertisementRepository;
	
	
	//takes the multipart file and uploads it on cloudinary. the returned string will be saved in tutorial
	@Override
	public String uploadFile(MultipartFile file, Long tutorialId) {
		Tutorial tutorial = tutorialRepository.findById(tutorialId).get();
		if (tutorial != null) {
			try {
				String url = upload(file);
				tutorial.setVideoUrl(url);
				tutorialRepository.save(tutorial);
				return url;
			} catch (IOException e) {
				logger.error("Upload fehlgeschlagen: {}", e.getMessage());
				return null;
			}
		} else {
			return null;
		}
	}
	
	
	//deletes the file on cloudinary via public id
	@Override
	public void deleteFile(String publicId) {
		destroy(publicId);
	}
	
	@Override
	public void deleteVideoUrl(Long tutorialId) {
		Tutorial tutorial = tutorialRepository.findById(tutorialId).get();
		tutorial.setVideoUrl(null);
		tutorialRepository.save(tutorial);
	}
	
	//upload a file for advertisements on cloudinary
	@Override
	public String uploadFileAdvertisement(MultipartFile file, Long advertisementId) {
		Advertisement advertisement = advertisementRepository.findById(advertisementId).get();
		if (advertisement != null) {
			try {
				String url = upload(file);
				advertisement.setVideoUrl(url);
				advertisementRepository.save(advertisement);
				return url;
			} catch (IOException e) {
				logger.error("Upload fehlgeschlagen: {}", e.getMessage());
				return null;
			}
		} else {
			return null;
		}
	}
	
	
	//deletes the file on cloudinary via public id
	@Override
	public void deleteFileAdvertisement(String publicId) {
		destroy(publicId);
	}
	
	@Override
	public void deleteVideoUrlAdvertisement(Long advertisementId) {
		Advertisement advertisement = advertisementRepository.findById(advertisementId).get();
		advertisement.setVideoUrl(null);
		advertisementRepository.save(advertisement);
	}
}
