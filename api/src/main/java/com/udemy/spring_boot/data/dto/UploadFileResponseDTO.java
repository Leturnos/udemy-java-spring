package com.udemy.spring_boot.data.dto;

public record UploadFileResponseDTO(
        String fileName,
        String fileDownloadUri,
        String fileType,
        long size
) {
}
