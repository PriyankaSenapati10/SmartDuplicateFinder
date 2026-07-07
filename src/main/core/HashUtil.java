package core;

import java.io.FileInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * HashUtil computes a SHA-256 hash of a file's CONTENT.
 *
 * Two files with identical content will always produce the exact same hash,
 * even if their filenames are different. This is what lets us detect
 * true duplicates, instead of just guessing based on file name or size.
 *
 * This class only uses Java's built-in MessageDigest - no algorithm
 * is being implemented here ourselves, since writing a cryptographic
 * hash function from scratch is outside the scope of this project.
 */
public class HashUtil {

    /**
     * Computes the SHA-256 hash of the file at the given path.
     * Returns the hash as a readable hex string (e.g., "a1b2c3...").
     *
     * Returns null if the file can't be read (e.g., permission denied,
     * file was deleted between scanning and hashing, etc.)
     */
    public static String computeFileHash(String filePath) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            try (FileInputStream fis = new FileInputStream(filePath)) {
                byte[] buffer = new byte[8192]; // read in 8KB chunks
                int bytesRead;

                // Read the file chunk by chunk and feed it into the digest.
                // This is important for LARGE files - we never load the
                // entire file into memory at once.
                while ((bytesRead = fis.read(buffer)) != -1) {
                    digest.update(buffer, 0, bytesRead);
                }
            }

            byte[] hashBytes = digest.digest();
            return bytesToHex(hashBytes);

        } catch (IOException e) {
            System.out.println("Error reading file for hashing: " + filePath + " - " + e.getMessage());
            return null;
        } catch (NoSuchAlgorithmException e) {
            // This should never actually happen - SHA-256 is always available in Java
            System.out.println("SHA-256 algorithm not available: " + e.getMessage());
            return null;
        }
    }

    /**
     * Helper method - converts the raw hash bytes into a readable
     * hexadecimal string, like "a3f5c9...".
     */
    private static String bytesToHex(byte[] hashBytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : hashBytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0'); // pad single digits with a leading zero
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
