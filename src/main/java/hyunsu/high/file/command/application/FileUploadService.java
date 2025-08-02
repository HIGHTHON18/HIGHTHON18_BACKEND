package hyunsu.high.file.command.application;

import hyunsu.high.file.command.presentation.response.FileUploadResponse;
import hyunsu.high.file.domain.FileDocument;
import hyunsu.high.file.domain.FileType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class FileUploadService {
  private final FileUploader fileUploader;
  private final PresignedUrlProperties presignedUrlProperties;

  public FileUploadResponse uploadPortfolio(MultipartFile multipartFile) {
    FileDocument uploadedPortfolio =
        fileUploader.upload(
            multipartFile, multipartFile.getOriginalFilename(), FileType.PORTFOLIO_PDF);
    return FileUploadResponse.of(
        presignedUrlProperties.endpoint(), presignedUrlProperties.bucket(), uploadedPortfolio);
  }
}
