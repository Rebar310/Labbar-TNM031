
import java.math.BigInteger; // Getting the BigInteger libarary


public class Main {

    public static void main(String[] args) throws Exception {
        //System.out.println("Hello, World!");

        BigInteger[] keys = generateKeys(); //generates array with keys

        BigInteger n = keys[0];
        BigInteger e = keys[1];
        BigInteger d = keys[2];

        System.out.println("n = " + n);
        System.out.println("e = " + e);
        System.out.println("d = " + d);
        
        // Testmeddelande
        //BigInteger message = BigInteger.valueOf(42);
        String message = "Hello Bob";

        // Convert text to numbers
        String numberMessage = textToNumbers(message);

        System.out.println("Original message: " + message);
        System.out.println("As numbers: " + numberMessage);


        // Divide the number into blocks of 3 digits
        int numberOfBlocks = (numberMessage.length() + 2) / 3;

        BigInteger[] blocks = new BigInteger[numberOfBlocks]; // array to store all blocks

        // We save the original length of each block
        // because BigInteger removes leading zeroes
        int[] blockLengths = new int[numberOfBlocks];

        for (int i = 0; i < numberOfBlocks; i++) {

            int start = i * 3;
            int end = Math.min(start + 3, numberMessage.length());

            String block = numberMessage.substring(start, end);

            blockLengths[i] = block.length();
            blocks[i] = new BigInteger(block);
        }


        // Encrypt every block
        BigInteger[] encrypted = new BigInteger[numberOfBlocks];

        for (int i = 0; i < blocks.length; i++) {
            encrypted[i] = encrypt(blocks[i], e, n);

            System.out.println(
                    "Block " + blocks[i] +
                    " -> encrypted: " + encrypted[i]
            );
        }


        // Decrypt every block
        BigInteger[] decrypted = new BigInteger[numberOfBlocks];

        for (int i = 0; i < encrypted.length; i++) {
            decrypted[i] = decrypt(encrypted[i], d, n);
        }


        // Put the decrypted number blocks together again
        StringBuilder decryptedNumbers = new StringBuilder();

        for (int i = 0; i < decrypted.length; i++) {

            String block = decrypted[i].toString();

            // Restore leading zeroes
            while (block.length() < blockLengths[i]) {
                block = "0" + block;
            }

            decryptedNumbers.append(block);
        }


        // Convert numbers back to text
        String decryptedMessage =
                numbersToText(decryptedNumbers.toString());

        System.out.println("Decrypted numbers: " + decryptedNumbers);
        System.out.println("Decrypted message: " + decryptedMessage);

    }

    // Generate public and private keys 
    public static BigInteger[] generateKeys(){

        BigInteger p = BigInteger.valueOf(53); //Theese values we got from the pdf
        BigInteger q = BigInteger.valueOf(41); // but maybe it should generete diffrent primes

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


    // maybe we should have used BigInteger c = new BigInteger(s.getBytes());

    // Convert text to numbers: A = 01, B = 02 , Space = 00
    public static String textToNumbers(String message) {

        StringBuilder numbers = new StringBuilder();
        message = message.toUpperCase();

        for (char letter : message.toCharArray()) {

            if (letter == ' ') {
                numbers.append("00");
            } else {

                int value = letter - 'A' + 1;
                if (value < 10) {
                    numbers.append("0");
                }
                numbers.append(value);
            }
        }
        return numbers.toString();
    }


    // Convert numbers back to text
    public static String numbersToText(String numbers) {

        StringBuilder text = new StringBuilder();

        for (int i = 0; i < numbers.length(); i += 2) {

            String pair = numbers.substring(i, i + 2);
            int value = Integer.parseInt(pair);

            if (value == 0) {
                text.append(" ");
            } else {
                char letter = (char) ('A' + value - 1);
                text.append(letter);
            }
        }
        return text.toString();
    }

}
