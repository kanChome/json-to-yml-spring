package com.example.jsontoyaml.usecase.service;

import com.example.jsontoyaml.domain.entity.ConversionRequest;
import com.example.jsontoyaml.domain.entity.ValidationResult;
import com.example.jsontoyaml.domain.exception.FileProcessingException;
import com.example.jsontoyaml.usecase.port.in.ValidateRequestUseCase;
import com.example.jsontoyaml.usecase.port.out.FileReaderPort;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

/**
 * リクエスト検証ユースケースの実装
 * 要件: 1.5, 1.6, 2.3, 6.2, 6.3
 */
@Service
public class ValidateRequestService implements ValidateRequestUseCase {

    private final FileReaderPort fileReaderPort;
    private final ObjectMapper objectMapper;

    public ValidateRequestService(FileReaderPort fileReaderPort) {
        this.fileReaderPort = fileReaderPort;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public ValidationResult validate(ConversionRequest request) {
        ValidationResult.Builder builder = new ValidationResult.Builder();

        // 1. ConversionRequestの基本バリデーション
        ValidationResult basicValidation = request.validate();
        if (!basicValidation.isValid()) {
            builder.addErrors(basicValidation.getErrors());
        }

        // 入力ファイルパスが有効な場合のみ、ファイル関連のバリデーションを実行
        String inputPath = request.getInputFilePath();
        if (inputPath != null && !inputPath.trim().isEmpty()) {
            // 2. ファイル存在確認
            if (!fileReaderPort.fileExists(inputPath)) {
                builder.addError("入力ファイルが存在しません: " + inputPath);
            } else {
                // 3. JSON形式バリデーション（ファイルが存在する場合のみ）
                try {
                    String fileContent = fileReaderPort.readFile(inputPath);
                    validateJsonContent(fileContent, builder);
                } catch (FileProcessingException e) {
                    builder.addError("ファイル読み込みエラー: " + e.getMessage());
                }
            }
        }

        return builder.build();
    }

    /**
     * JSONコンテンツの形式を検証
     * 
     * @param content JSONコンテンツ
     * @param builder バリデーション結果ビルダー
     */
    private void validateJsonContent(String content, ValidationResult.Builder builder) {
        // 空ファイルチェック
        if (content == null || content.trim().isEmpty()) {
            builder.addError("JSONファイルが空です");
            return;
        }

        // JSON形式チェック
        try {
            JsonNode jsonNode = objectMapper.readTree(content);
            
            // JSONが正常にパースできても、nullの場合は無効
            if (jsonNode == null) {
                builder.addError("無効なJSON形式です");
            }
        } catch (Exception e) {
            builder.addError("無効なJSON形式です: " + e.getMessage());
        }
    }
}
