package javasecurity.encryption;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import javasecurity.util.KeyUtil;

// AES 對稱式加密
public class AES_Sample2 {
	
	public static void main(String[] args) throws Exception {
		System.out.println("AES(ECB)範例");
		System.out.println("===============================");
		String originalText = "2026 年終發 6 個月";
		System.out.printf("明文 : %s%n", originalText);
		System.out.println("-------------------------------");
		
		/**
		 * 利用 AES 進行加密
		 * 加密流程:明文 -> 加密(encryptionECB) -> 編碼(Base64)
		 * */
		// 1. 建立 AES 密鑰規範
		//SecretKey keySpec = new SecretKeySpec(KEY.getBytes(), "AES"); // 金鑰
		SecretKey keySpec = loadKeyFromFile("aes_key.key"); // 金鑰
		
		// 2. 進行加密 - 選擇 ECB 模式並透過金鑰進行對明文的加密
		byte[] encryptionECB = KeyUtil.encryptWithAESKey(keySpec, originalText);
		System.out.printf("加密 : %s%n", Arrays.toString(encryptionECB));
		
		// 3. 編碼 - 透過 Base64 編碼以利傳輸
		String encoderECBBase64 = Base64.getEncoder().encodeToString(encryptionECB);
		System.out.printf("編碼 : %s%n", encoderECBBase64);
		System.out.printf("傳送 : %s%n", encoderECBBase64);
		System.out.println("-------------------------------");
		
		/**
		 * 利用 AES 進行解密
		 * 解密流程: 解碼(Base64) -> 解密(decryptionECB) -> 明文 
		 * */
		System.out.printf("收到 : %s%n", encoderECBBase64);
		// 4. 解碼
		byte[] decoderECBBase64 = Base64.getDecoder().decode(encoderECBBase64);
		System.out.printf("解碼 : %s%n", Arrays.toString(decoderECBBase64));
		
		// 5. 解密(必須要與當時加密時使用同一個金鑰)
		String decryptedECB = KeyUtil.decryptWithAESKey(keySpec, decoderECBBase64);
		System.out.printf("解密 : %s%n", decryptedECB);
	}
	
	// 讀取金鑰檔案
	private static SecretKeySpec loadKeyFromFile(String filePath) throws Exception {
		String keyBase64 = Files.readString(Path.of(filePath));
		byte[] keyBytes = Base64.getDecoder().decode(keyBase64);
		return new SecretKeySpec(keyBytes, "AES");
	}

}
