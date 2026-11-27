package com.ruoyi.common.utils.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;
import javax.crypto.Cipher;

/**
 * RSA加密工具类
 *
 * 前端使用 PUBLIC_KEY 加密密码；
 * 后端使用当前进程生成的对应私钥解密密码。
 */
public class RsaUtils
{
    private static final KeyPair KEY_PAIR = generateKeyPair();
    public static final String PUBLIC_KEY = Base64.getEncoder().encodeToString(KEY_PAIR.getPublic().getEncoded());

    private static KeyPair generateKeyPair()
    {
        try
        {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        }
        catch (GeneralSecurityException e)
        {
            throw new IllegalStateException("Could not generate the demo RSA key", e);
        }
    }

    /**
     * 解密密码。
     *
     * 兼容模式：
     * 如果 password 是 RSA 密文，就解密后返回原密码；
     * 如果 password 不是 RSA 密文，解密失败时直接返回原 password。
     */
    public static String decryptPassword(String password)
    {
        if (password == null || "".equals(password))
        {
            return password;
        }

        try
        {
            return decryptByPrivateKey(password);
        }
        catch (Exception e)
        {
            return password;
        }
    }

    /**
     * 使用RSA私钥解密
     */
    private static String decryptByPrivateKey(String encryptedText) throws Exception
    {
        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.DECRYPT_MODE, KEY_PAIR.getPrivate());

        byte[] encryptedBytes = Base64.getDecoder().decode(encryptedText);
        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }
}