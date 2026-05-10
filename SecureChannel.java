import javax.crypto.SecretKey;

public class SecureChannel {
    private SecretKey key;

    // Constructor: use an existing key
    public SecureChannel(SecretKey key) {
        this.key = key;
    }

    // Encrypt a message before sending
    public String encryptMessage(String plainText) throws Exception {
        return AESUtil.encrypt(plainText, key);
    }

    // Decrypt a received message
    public String decryptMessage(String cipherText) throws Exception {
        return AESUtil.decrypt(cipherText, key);
    }

    // Generate a shared key (both client and server must use the same key)
    public static SecretKey generateSharedKey() throws Exception {
        return AESUtil.generateKey();
    }

    // Load a pre‑shared key from bytes
    public static SecureChannel fromKeyBytes(byte[] keyBytes) {
        SecretKey key = AESUtil.getKeyFromBytes(keyBytes);
        return new SecureChannel(key);
    }

    // Get the raw key bytes (to save or share)
    public byte[] getKeyBytes() {
        return AESUtil.getKeyBytes(key);
    }
}