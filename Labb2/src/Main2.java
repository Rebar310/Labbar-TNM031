import java.math.BigInteger; // Getting the BigInteger libarary
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.security.SecureRandom;

public class Main2 {
    // Encrypt a plain text message given one key, public key
    public static BigInteger encrypt(BigInteger message,BigInteger e,BigInteger n){
        return message.modPow(e, n);
    }

    // decrypt the ciphertext message given the other key, private key
    public static BigInteger decrypt(BigInteger encrypted,BigInteger d,BigInteger n){
        return encrypted.modPow(d, n);
    }

    public static int[] textToNumbers(String text){
        // Ascii converter of message, case-sensitive.
        int asciiMessage[] = new int[text.length()];
        for (int i = 0; i < text.length(); i++){
            int asciiValue = (int) text.charAt(i);
            //System.out.println(i + " " + text.charAt(i) + " " + asciiValue); Print
            asciiMessage[i] = asciiValue;
        }

        return asciiMessage;
    }

    public static String numbersToText(byte[] asciiMessage){
        // Ascii converter of message, case-sensitive.
        StringBuilder text = new StringBuilder();
        for (byte i : asciiMessage){
            char character = (char) i;
            text.append(character);
        }

        return text.toString();
    }
    public static void main(String[] args) {
            
    // to convert an integer b into a BigInteger
        String inputStr = null;
        int bitLength = 8; // Arbitrary bit length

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

    // 	to read a string from keyboard
        System.out.println("Enter a Message to encrypt and decrypt: ");
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        try{
            inputStr = br.readLine();

        }catch(Exception error){
            System.out.println("Error reading input");
        }

        // Convert the input to ASCII values and process one character at a time.
        int[] asciiValues = textToNumbers(inputStr);
        StringBuilder encryptedOutput = new StringBuilder();
        StringBuilder decryptedOutput = new StringBuilder();

        for (int value : asciiValues) {
            BigInteger characterMessage = BigInteger.valueOf(value);
            BigInteger encryptedCharacter = encrypt(characterMessage, e, n);
            BigInteger decryptedCharacter = decrypt(encryptedCharacter, d, n);

            encryptedOutput.append(encryptedCharacter).append(' ');
            decryptedOutput.append((char) decryptedCharacter.intValue());
        }

        System.out.println("Original Message: " + inputStr);
        System.out.println("Encrypted Message: " + encryptedOutput.toString().trim());
        System.out.println("Decrypted Message: " + decryptedOutput);

    }
        
}
