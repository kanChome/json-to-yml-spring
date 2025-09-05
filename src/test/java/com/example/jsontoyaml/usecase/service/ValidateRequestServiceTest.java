package com.example.jsontoyaml.usecase.service;

import com.example.jsontoyaml.domain.entity.ConversionRequest;
import com.example.jsontoyaml.domain.entity.ValidationResult;
import com.example.jsontoyaml.domain.exception.FileProcessingException;
import com.example.jsontoyaml.usecase.port.out.FileReaderPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;

/**
 * ValidateRequestServiceのユニットテスト
 * TDDアプローチに従い、要件1.5, 1.6, 2.3, 6.2, 6.3をテスト
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ValidateRequestService")
class ValidateRequestServiceTest {

    @Mock
    private FileReaderPort fileReaderPort;

    private ValidateRequestService validateRequestService;

    @BeforeEach
    void setUp() {
        validateRequestService = new ValidateRequestService(fileReaderPort);
    }

    @Test
    @DisplayName("有効なJSONファイルが存在する場合、バリデーションが成功する")
    void givenValidJsonFileExists_whenValidate_thenReturnsSuccess() throws FileProcessingException {
        // Given
        String inputPath = "test.json";
        String validJson = "{\"key\": \"value\"}";
        ConversionRequest request = new ConversionRequest(inputPath);
        
        when(fileReaderPort.fileExists(inputPath)).thenReturn(true);
        when(fileReaderPort.readFile(inputPath)).thenReturn(validJson);

        // When
        ValidationResult result = validateRequestService.validate(request);

        // Then
        assertThat(result.isValid()).isTrue();
        assertThat(result.getErrors()).isEmpty();
    }

    @Test
    @DisplayName("入力ファイルが存在しない場合、バリデーションが失敗する")
    void givenInputFileDoesNotExist_whenValidate_thenReturnsFailure() {
        // Given
        String inputPath = "nonexistent.json";
        ConversionRequest request = new ConversionRequest(inputPath);
        
        when(fileReaderPort.fileExists(inputPath)).thenReturn(false);

        // When
        ValidationResult result = validateRequestService.validate(request);

        // Then
        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).contains("入力ファイルが存在しません: " + inputPath);
    }

    @Test
    @DisplayName("無効なJSONファイルの場合、バリデーションが失敗する")
    void givenInvalidJsonFile_whenValidate_thenReturnsFailure() throws FileProcessingException {
        // Given
        String inputPath = "invalid.json";
        String invalidJson = "{invalid json}";
        ConversionRequest request = new ConversionRequest(inputPath);
        
        when(fileReaderPort.fileExists(inputPath)).thenReturn(true);
        when(fileReaderPort.readFile(inputPath)).thenReturn(invalidJson);

        // When
        ValidationResult result = validateRequestService.validate(request);

        // Then
        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).anyMatch(error -> error.contains("無効なJSON形式です"));
    }

    @Test
    @DisplayName("空のJSONファイルの場合、バリデーションが失敗する")
    void givenEmptyJsonFile_whenValidate_thenReturnsFailure() throws FileProcessingException {
        // Given
        String inputPath = "empty.json";
        String emptyJson = "";
        ConversionRequest request = new ConversionRequest(inputPath);
        
        when(fileReaderPort.fileExists(inputPath)).thenReturn(true);
        when(fileReaderPort.readFile(inputPath)).thenReturn(emptyJson);

        // When
        ValidationResult result = validateRequestService.validate(request);

        // Then
        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).contains("JSONファイルが空です");
    }

    @Test
    @DisplayName("ファイル読み込みエラーの場合、バリデーションが失敗する")
    void givenFileReadError_whenValidate_thenReturnsFailure() throws FileProcessingException {
        // Given
        String inputPath = "test.json";
        ConversionRequest request = new ConversionRequest(inputPath);
        
        when(fileReaderPort.fileExists(inputPath)).thenReturn(true);
        when(fileReaderPort.readFile(inputPath)).thenThrow(new FileProcessingException("ファイル読み込みエラー"));

        // When
        ValidationResult result = validateRequestService.validate(request);

        // Then
        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).contains("ファイル読み込みエラー: ファイル読み込みエラー");
    }

    @Test
    @DisplayName("ConversionRequestの基本バリデーションエラーがある場合、バリデーションが失敗する")
    void givenInvalidConversionRequest_whenValidate_thenReturnsFailure() {
        // Given
        ConversionRequest request = new ConversionRequest(null); // 無効なリクエスト

        // When
        ValidationResult result = validateRequestService.validate(request);

        // Then
        assertThat(result.isValid()).isFalse();
        assertThat(result.getErrors()).contains("入力ファイルパスが指定されていません");
    }

    @Test
    @DisplayName("有効なネストされたJSONの場合、バリデーションが成功する")
    void givenValidNestedJson_whenValidate_thenReturnsSuccess() throws FileProcessingException {
        // Given
        String inputPath = "nested.json";
        String nestedJson = "{\"user\": {\"name\": \"John\", \"age\": 30}, \"items\": [1, 2, 3]}";
        ConversionRequest request = new ConversionRequest(inputPath);
        
        when(fileReaderPort.fileExists(inputPath)).thenReturn(true);
        when(fileReaderPort.readFile(inputPath)).thenReturn(nestedJson);

        // When
        ValidationResult result = validateRequestService.validate(request);

        // Then
        assertThat(result.isValid()).isTrue();
        assertThat(result.getErrors()).isEmpty();
    }

    @Test
    @DisplayName("特殊文字を含む有効なJSONの場合、バリデーションが成功する")
    void givenValidJsonWithSpecialCharacters_whenValidate_thenReturnsSuccess() throws FileProcessingException {
        // Given
        String inputPath = "special.json";
        String specialJson = "{\"message\": \"Hello\\nWorld\", \"unicode\": \"こんにちは\", \"null_value\": null}";
        ConversionRequest request = new ConversionRequest(inputPath);
        
        when(fileReaderPort.fileExists(inputPath)).thenReturn(true);
        when(fileReaderPort.readFile(inputPath)).thenReturn(specialJson);

        // When
        ValidationResult result = validateRequestService.validate(request);

        // Then
        assertThat(result.isValid()).isTrue();
        assertThat(result.getErrors()).isEmpty();
    }
}