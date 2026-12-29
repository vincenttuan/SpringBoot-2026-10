package javasecurity.encryption;

import java.security.KeyPair;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Arrays;
import java.util.Base64;

import javasecurity.util.KeyUtil;

// RSA 非對稱式加密
public class RSA_Sample {
	
	public static void main(String[] args) throws Exception {
		System.out.println("RSA");
		System.out.println("===============================");
		String originalText = "2026 年終發 6 個月";
		System.out.printf("明文 : %s%n", originalText);
		System.out.println("-------------------------------");
		
		// 1. 生成 RSA 密鑰對(公私鑰)
		KeyPair keyPair = KeyUtil.generateRSAKeyPair(); // RSA-2048
		PublicKey publicKey = keyPair.getPublic(); // 公鑰
		PrivateKey privateKey = keyPair.getPrivate(); // 私鑰
		
		// 2. 加密 - 用公鑰進行加密
		byte[] encryptedBytes = KeyUtil.encryptWithPublicKey(publicKey, originalText.getBytes());
		System.out.printf("加密: %s%n", Arrays.toString(encryptedBytes));
		
		// 3. 編碼 - 以利傳輸
		String encodedBase64 = Base64.getEncoder().encodeToString(encryptedBytes);
		System.out.printf("編碼: %s%n", encodedBase64);
		
		System.out.println("-------------------------------");
		
		// 4. 解碼
		byte[] decodedBase64 = Base64.getDecoder().decode(encodedBase64);
		System.out.printf("解碼: %s%n", Arrays.toString(decodedBase64));
		
		// 5. 解密
		byte[] decryptedBytes = KeyUtil.decryptWithPrivateKey(privateKey, decodedBase64);
		String text = new String(decryptedBytes);
		System.out.printf("解密: %s%n", text);
	}
	
}
