import java.math.BigInteger; // Getting the BigInteger libarary
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.security.SecureRandom;

public class Main2 {

    public static void main(String[] args) {
            
    // to convert an integer b into a BigInteger
        String inputStr = null;
        int bitLength = 128; // Arbitrary bit length, also bottleneck
//  Bunch of math 
    // Generate random small primes for keys, using bitLength
        BigInteger p = BigInteger.probablePrime(bitLength , new SecureRandom());
        BigInteger q = BigInteger.probablePrime(bitLength , new SecureRandom());


        // n = p * q
        BigInteger n = p.multiply(q);
        // phi(n) = (p - 1) * (q - 1)
        BigInteger phi =
                p.subtract(BigInteger.ONE)
                 .multiply(q.subtract(BigInteger.ONE));

        // Public exponent
        //BigInteger e = BigInteger.valueOf(7); //Choosing arbitrarry small prime number for e, as in pdf
        BigInteger e;
        SecureRandom random = new SecureRandom(); // Find a random prime number e that is coprime to phi(n)
        do {
            e = new BigInteger(phi.bitLength(), random);
        } while (e.compareTo(BigInteger.ONE) <= 0
                || e.compareTo(phi) >= 0
                || !e.gcd(phi).equals(BigInteger.ONE)
        );

        // Private exponent: d ­­­≡ e mod phi, derive private key from public key
        BigInteger d = e.modInverse(phi);
        //System.out.println("p = " + p);
        //System.out.println("q = " + q);

    // 	to read a string from keyboard
        System.out.println("Enter a Message to encrypt and decrypt: ");
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        try{
            inputStr = br.readLine();

        }catch(Exception error){
            System.out.println("Error reading input");
        }

    // 	to convert a string s into a BigInteger
        BigInteger inputMessage = new BigInteger(1, inputStr.getBytes());

        
    //  Ecryption & Decryption
        BigInteger secretMessage = encrypt(inputMessage, e, n);
        BigInteger decryptedMessage = decrypt(secretMessage, d, n);
        //System.out.println("Decrypted Message: " + decryptedMessage);
    
    // to convert a BigInteger back to a string	
        String outputStr = new String(decryptedMessage.toByteArray());
        System.out.println("Original Message: " + inputStr);
        System.out.println("Encrypted Message: " + secretMessage);
        System.out.println("Decrypted Message: " + outputStr);

    }
    // Encrypt a plain text message given one key, public key
    public static BigInteger encrypt(BigInteger message,BigInteger e,BigInteger n){
        return message.modPow(e, n);
    }

    // decrypt the ciphertext message given the other key, private key
    public static BigInteger decrypt(BigInteger encrypted,BigInteger d,BigInteger n){
        return encrypted.modPow(d, n);
    }

    
}
