
import java.math.BigInteger; // Getting the BigInteger libarary


public class Main {

    public static void main(String[] args) throws Exception {
        //System.out.println("Hello, World!");

        BigInteger[] keys = generateKeys();

        BigInteger n = keys[0];
        BigInteger e = keys[1];
        BigInteger d = keys[2];

        System.out.println("n = " + n);
        System.out.println("e = " + e);
        System.out.println("d = " + d);
        
        // Testmeddelande
        BigInteger message = BigInteger.valueOf(42);
        //String message = "Hello Bob";
        // Kvar att fixa är så att man kan skicka in ett textmeddelande

        BigInteger encrypted = encrypt(message, e, n);
        BigInteger decrypted = decrypt(encrypted, d, n);

        System.out.println("Original message: " + message);
        System.out.println("Encrypted: " + encrypted);
        System.out.println("Decrypted: " + decrypted);

    }

    // Generate public and private keys 
    public static BigInteger[] generateKeys(){


        BigInteger p = BigInteger.valueOf(53); //Theese values we got from the pdf
        BigInteger q = BigInteger.valueOf(41);

        // n = p * q
        BigInteger n = p.multiply(q);

        // phi(n) = (p - 1) * (q - 1)
        BigInteger phi =
                p.subtract(BigInteger.ONE)
                 .multiply(q.subtract(BigInteger.ONE));

        // Public exponent
        BigInteger e = BigInteger.valueOf(7);

        // Private exponent: d = e^-1 mod phi
        BigInteger d = e.modInverse(phi);

        return new BigInteger[]{n, e, d};
    }


    // Encrypt a plain text message given one key 
    public static BigInteger encrypt(BigInteger message,BigInteger e,BigInteger n){
        return message.modPow(e, n);
    }

    // decrypt the ciphertext message given the other key
    public static BigInteger decrypt(BigInteger encrypted,BigInteger d,BigInteger n){
        return encrypted.modPow(d, n);
    }


}
