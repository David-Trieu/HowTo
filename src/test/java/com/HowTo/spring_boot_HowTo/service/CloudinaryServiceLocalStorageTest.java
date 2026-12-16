package com.HowTo.spring_boot_HowTo.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import com.HowTo.spring_boot_HowTo.model.Tutorial;
import com.HowTo.spring_boot_HowTo.repository.TutorialRepositoryI;
import com.HowTo.spring_boot_HowTo.service.impl.CloudinaryService;

/** Ohne Cloudinary-Konto werden Videos lokal im Ordner uploads/ gespeichert. */
@ExtendWith(MockitoExtension.class)
class CloudinaryServiceLocalStorageTest {

	@Mock
	TutorialRepositoryI tutorialRepository;

	@InjectMocks
	CloudinaryService service;

	@Test
	void uploadAndDeleteWithoutCloudinaryAccount() throws Exception {
		ReflectionTestUtils.setField(service, "cloudName", "not-configured");
		Tutorial tutorial = new Tutorial();
		when(tutorialRepository.findById(1L)).thenReturn(Optional.of(tutorial));

		MockMultipartFile file = new MockMultipartFile("video", "clip.MP4", "video/mp4", new byte[] {1, 2, 3});
		String url = service.uploadFile(file, 1L);

		assertThat(url).startsWith("/uploads/").endsWith(".mp4");
		assertThat(tutorial.getVideoUrl()).isEqualTo(url);
		String fileName = url.substring(url.lastIndexOf('/') + 1);
		Path stored = Paths.get(CloudinaryService.LOCAL_UPLOAD_DIR, fileName);
		assertThat(Files.readAllBytes(stored)).containsExactly(1, 2, 3);

		// Wie im TutorialController: publicId = Dateiname ohne Endung
		service.deleteFile(fileName.split("\\.")[0]);
		assertThat(stored).doesNotExist();
	}
}
