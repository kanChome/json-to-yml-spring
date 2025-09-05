package com.example.jsontoyaml.usecase.service;

import com.example.jsontoyaml.domain.entity.ConversionRequest;
import com.example.jsontoyaml.domain.entity.ConversionResult;
import com.example.jsontoyaml.domain.entity.ValidationResult;
import com.example.jsontoyaml.domain.exception.FileProcessingException;
import com.example.jsontoyaml.usecase.port.in.ValidateRequestUseCase;
import com.example.jsontoyaml.usecase.port.out.FileReaderPort;
import com.example.jsontoyaml.usecase.port.out.FileWriterPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * ConvertJsonToYamlServiceのユニットテスト
 * TDDアプローチに従い、要件1.1, 1.2, 1.3, 1.4, 6.1, 6.2, 6.3, 3.1, 3.2, 3.3, 3.4, 3.5をテスト
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ConvertJsonToYamlService")
class ConvertJsonToYamlServiceTest {

    @Mock
    private FileReaderPort fileReaderPort;

    @Mock
    private FileWriterPort fileWriterPort;

    @Mock
    private ValidateRequestUseCase validateRequestUseCase;

    private ConvertJsonToYamlService convertJsonToYamlService;

    @BeforeEach
    void setUp() {
        convertJsonToYamlService = new ConvertJsonToYamlService(
            fileReaderPort, fileWriterPort, validateRequestUseCase);
    }

    @Test
    @DisplayName("有効なJSONファイルが正常にYAMLに変換される")
    void givenValidJsonFile_whenConvert_thenReturnsSuccessfulConversion() throws FileProcessingException {
        // Given
        String inputPath = "test.json";
        String outputPath = "test.yaml";
        String jsonContent = "{\"name\": \"John\", \"age\": 30}";
        String expectedYaml = "name: John\nage: 30\n";
        
        ConversionRequest request = new ConversionRequest(inputPath, outputPath, false, false);
        
        when(validateRequestUseCase.validate(request)).thenReturn(ValidationResult.success());
        when(fileReaderPort.readFile(inputPath)).thenReturn(jsonContent);

        // When
        ConversionResult result = convertJsonToYamlService.convert(request);

        // Then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getYamlContent()).isEqualTo(expectedYaml);
        assertThat(result.getOutputPath()).isEqualTo(outputPath);
        assertThat(result.getErrorMessage()).isNull();
        
        verify(fileWriterPort).writeFile(outputPath, expectedYaml);
    }   
 @Test
    @DisplayName("バリデーションエラーがある場合、変換が失敗する")
    void givenValidationError_whenConvert_thenReturnsFailure() {
        // Given
        String inputPath = "invalid.json";
        ConversionRequest request = new ConversionRequest(inputPath);
        
        ValidationResult validationResult = ValidationResult.failure("入力ファイルが存在しません");
        when(validateRequestUseCase.validate(request)).thenReturn(validationResult);

        // When
        ConversionResult result = convertJsonToYamlService.convert(request);

        // Then
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getErrorMessage()).contains("入力ファイルが存在しません");
        assertThat(result.getYamlContent()).isNull();
        
        verifyNoInteractions(fileReaderPort);
        verifyNoInteractions(fileWriterPort);
    }

    @Test
    @DisplayName("標準出力オプションが指定された場合、ファイルに書き込まない")
    void givenStdoutOption_whenConvert_thenDoesNotWriteFile() throws FileProcessingException {
        // Given
        String inputPath = "test.json";
        String jsonContent = "{\"message\": \"hello\"}";
        String expectedYaml = "message: hello\n";
        
        ConversionRequest request = new ConversionRequest(inputPath, null, true, false);
        
        when(validateRequestUseCase.validate(request)).thenReturn(ValidationResult.success());
        when(fileReaderPort.readFile(inputPath)).thenReturn(jsonContent);

        // When
        ConversionResult result = convertJsonToYamlService.convert(request);

        // Then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getYamlContent()).isEqualTo(expectedYaml);
        assertThat(result.getOutputPath()).isNull();
        
        verifyNoMoreInteractions(fileWriterPort);
    }

    @Test
    @DisplayName("dry-runモードの場合、ファイルに書き込まない")
    void givenDryRunMode_whenConvert_thenDoesNotWriteFile() throws FileProcessingException {
        // Given
        String inputPath = "test.json";
        String outputPath = "test.yaml";
        String jsonContent = "{\"data\": [1, 2, 3]}";
        String expectedYaml = "data:\n- 1\n- 2\n- 3\n";
        
        ConversionRequest request = new ConversionRequest(inputPath, outputPath, false, true);
        
        when(validateRequestUseCase.validate(request)).thenReturn(ValidationResult.success());
        when(fileReaderPort.readFile(inputPath)).thenReturn(jsonContent);

        // When
        ConversionResult result = convertJsonToYamlService.convert(request);

        // Then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getYamlContent()).isEqualTo(expectedYaml);
        assertThat(result.getOutputPath()).isEqualTo(outputPath);
        
        verify(fileWriterPort, never()).writeFile(eq(outputPath), eq(expectedYaml));
    }

    @Test
    @DisplayName("出力パスが指定されていない場合、自動生成されたパスを使用する")
    void givenNoOutputPath_whenConvert_thenUsesGeneratedPath() throws FileProcessingException {
        // Given
        String inputPath = "data.json";
        String generatedOutputPath = "data.yaml";
        String jsonContent = "{\"key\": \"value\"}";
        String expectedYaml = "key: value\n";
        
        ConversionRequest request = new ConversionRequest(inputPath);
        
        when(validateRequestUseCase.validate(request)).thenReturn(ValidationResult.success());
        when(fileReaderPort.readFile(inputPath)).thenReturn(jsonContent);
        when(fileWriterPort.generateOutputPath(inputPath)).thenReturn(generatedOutputPath);

        // When
        ConversionResult result = convertJsonToYamlService.convert(request);

        // Then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getOutputPath()).isEqualTo(generatedOutputPath);
        
        verify(fileWriterPort).writeFile(generatedOutputPath, expectedYaml);
    }

    @Test
    @DisplayName("ファイル読み込みエラーの場合、変換が失敗する")
    void givenFileReadError_whenConvert_thenReturnsFailure() throws FileProcessingException {
        // Given
        String inputPath = "test.json";
        ConversionRequest request = new ConversionRequest(inputPath);
        
        when(validateRequestUseCase.validate(request)).thenReturn(ValidationResult.success());
        when(fileReaderPort.readFile(inputPath)).thenThrow(new FileProcessingException("ファイル読み込みエラー"));

        // When
        ConversionResult result = convertJsonToYamlService.convert(request);

        // Then
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getErrorMessage()).contains("ファイル読み込みエラー");
        
        verifyNoMoreInteractions(fileWriterPort);
    }

    @Test
    @DisplayName("ファイル書き込みエラーの場合、変換が失敗する")
    void givenFileWriteError_whenConvert_thenReturnsFailure() throws FileProcessingException {
        // Given
        String inputPath = "test.json";
        String outputPath = "test.yaml";
        String jsonContent = "{\"test\": true}";
        String expectedYaml = "test: true\n";
        
        ConversionRequest request = new ConversionRequest(inputPath, outputPath, false, false);
        
        when(validateRequestUseCase.validate(request)).thenReturn(ValidationResult.success());
        when(fileReaderPort.readFile(inputPath)).thenReturn(jsonContent);
        doThrow(new FileProcessingException("ファイル書き込みエラー"))
            .when(fileWriterPort).writeFile(outputPath, expectedYaml);

        // When
        ConversionResult result = convertJsonToYamlService.convert(request);

        // Then
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getErrorMessage()).contains("ファイル書き込みエラー");
    }

    @Test
    @DisplayName("無効なJSON形式の場合、変換が失敗する")
    void givenInvalidJson_whenConvert_thenReturnsFailure() throws FileProcessingException {
        // Given
        String inputPath = "invalid.json";
        String invalidJsonContent = "{invalid json}";
        
        ConversionRequest request = new ConversionRequest(inputPath);
        
        when(validateRequestUseCase.validate(request)).thenReturn(ValidationResult.success());
        when(fileReaderPort.readFile(inputPath)).thenReturn(invalidJsonContent);

        // When
        ConversionResult result = convertJsonToYamlService.convert(request);

        // Then
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getErrorMessage()).contains("JSON解析エラー");
        
        verifyNoMoreInteractions(fileWriterPort);
    }

    @Test
    @DisplayName("複雑なネストされたJSONが正しくYAMLに変換される")
    void givenComplexNestedJson_whenConvert_thenReturnsCorrectYaml() throws FileProcessingException {
        // Given
        String inputPath = "complex.json";
        String outputPath = "complex.yaml";
        String complexJson = "{\"user\":{\"name\":\"John\",\"details\":{\"age\":30,\"active\":true}},\"items\":[\"a\",\"b\",\"c\"]}";
        String expectedYaml = "user:\n  name: John\n  details:\n    age: 30\n    active: true\nitems:\n- a\n- b\n- c\n";
        
        ConversionRequest request = new ConversionRequest(inputPath, outputPath, false, false);
        
        when(validateRequestUseCase.validate(request)).thenReturn(ValidationResult.success());
        when(fileReaderPort.readFile(inputPath)).thenReturn(complexJson);

        // When
        ConversionResult result = convertJsonToYamlService.convert(request);

        // Then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getYamlContent()).isEqualTo(expectedYaml);
        
        verify(fileWriterPort).writeFile(outputPath, expectedYaml);
    }

    @Test
    @DisplayName("null値を含むJSONが正しくYAMLに変換される")
    void givenJsonWithNullValues_whenConvert_thenReturnsCorrectYaml() throws FileProcessingException {
        // Given
        String inputPath = "null.json";
        String jsonContent = "{\"name\":\"John\",\"age\":null,\"active\":false}";
        String expectedYaml = "name: John\nage: null\nactive: false\n";
        
        ConversionRequest request = new ConversionRequest(inputPath);
        
        when(validateRequestUseCase.validate(request)).thenReturn(ValidationResult.success());
        when(fileReaderPort.readFile(inputPath)).thenReturn(jsonContent);
        when(fileWriterPort.generateOutputPath(inputPath)).thenReturn("null.yaml");

        // When
        ConversionResult result = convertJsonToYamlService.convert(request);

        // Then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getYamlContent()).isEqualTo(expectedYaml);
    }
}