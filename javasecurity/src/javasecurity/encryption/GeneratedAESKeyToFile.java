package javasecurity.encryption;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

// 建立 AES 金鑰實體檔案
// 檔名 aes_key.key
public class GeneratedAESKeyToFile {
	
	// 建立一個 AES Key (256 bits, 32bytes)
	public static final String KEY = "012345678901234567890123456789AB"; // 自建 32 個字元 
	public static final String KEY_FILE_NAME = "aes_key.key";
			
	public static void main(String[] args) throws IOException {
		// 建立金鑰規範
		SecretKey keySpec = new SecretKeySpec(KEY.getBytes(), "AES"); // 金鑰
		// 編碼
		String keyBase64 = Base64.getEncoder().encodeToString(keySpec.getEncoded());
		// 保存金鑰
		Files.writeString(Path.of(KEY_FILE_NAME), keyBase64, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
		
		System.out.println("金鑰保存成功");
		
	}

}
