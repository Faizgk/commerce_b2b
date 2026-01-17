package com.amber.gkamber.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.nio.file.Path;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UploadImagesResponse {
    String uploadedImagesFolderPath;
    Map<String, ?> uploadedFilesAndPath;
}
