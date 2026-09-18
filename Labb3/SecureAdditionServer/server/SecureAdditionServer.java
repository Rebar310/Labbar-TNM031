
// An example class that uses the secure server socket class

import java.io.*;
import java.security.*;
import javax.net.ssl.*;


public class SecureAdditionServer {
	private int port;
	// This is not a reserved port number
	static final int DEFAULT_PORT = 8189;
	static final String KEYSTORE = "LIUkeystore.ks";
	static final String TRUSTSTORE = "LIUtruststore.ks";
	static final String KEYSTOREPASS = "123456";
	static final String TRUSTSTOREPASS = "abcdef";
	
	/** Constructor
	 * @param port The port where the server
	 *    will listen for requests
	 */
	SecureAdditionServer( int port ) {
		this.port = port;
	}

	private void fileUpload(DataInputStream socketIn) throws IOException {
		// Read the input value and file name from the client
		String fileName = socketIn.readUTF();
		//File newFile = new File("SecureAdditionServer/server/" + fileName + ".txt");
		File newFile = new File(fileName + ".txt");

		FileOutputStream fileOutputStream = new FileOutputStream(newFile);

		// Read the length of the file data from the client
		int fileLength = socketIn.readInt();

		// Read the file data from the client
		byte[] fileData = new byte[fileLength];
		socketIn.readFully(fileData);

		// Write the file data to the output stream
		fileOutputStream.write(fileData);
		fileOutputStream.close();

		System.out.println("File was uploaded successfully: " + fileName);
	}

	private void downloadFile(DataInputStream socketIn, DataOutputStream socketOut) throws IOException {
		// Read the file name from the client
		String fileName = socketIn.readUTF();

		// Read the file data from the specified file
		//FileInputStream fileInputStream = new FileInputStream("SecureAdditionServer/server/" + fileName + ".txt");
		FileInputStream fileInputStream = new FileInputStream(fileName + ".txt");

		byte[] fileData = fileInputStream.readAllBytes();
		
		// Send the length of the file data to the client
		socketOut.writeInt(fileData.length);
		
		// Send the file data to the client
		socketOut.write(fileData);
		socketOut.flush();

		fileInputStream.close();

		System.out.println("File was downloaded successfully: " + fileName);
	}
	
	private void deleteFile(DataInputStream socketIn, DataOutputStream socketOut) throws IOException {
		// Read the file name from the client
		String fileName = socketIn.readUTF();
		File fileToDelete = new File(fileName + ".txt");
		
		if (fileToDelete.exists()) {
			fileToDelete.delete();
			socketOut.writeBoolean(true); // Send success response to client
			System.out.println("File was deleted successfully: " + fileName);
		} else {
			socketOut.writeBoolean(false); // Send failure response to client
			System.out.println("File not found: " + fileName);
		}
	}

	/** The method that does the work for the class */
	public void run() {
		try {
			KeyStore ks = KeyStore.getInstance( "JCEKS" );
			ks.load( new FileInputStream( KEYSTORE ), KEYSTOREPASS.toCharArray() );
			
			KeyStore ts = KeyStore.getInstance( "JCEKS" );
			ts.load( new FileInputStream( TRUSTSTORE ), TRUSTSTOREPASS.toCharArray() );
			
			KeyManagerFactory kmf = KeyManagerFactory.getInstance( "SunX509" );
			kmf.init( ks, KEYSTOREPASS.toCharArray() );
			
			TrustManagerFactory tmf = TrustManagerFactory.getInstance( "SunX509" );
			tmf.init( ts );
			
			SSLContext sslContext = SSLContext.getInstance( "TLS" );
			sslContext.init( kmf.getKeyManagers(), tmf.getTrustManagers(), null );
			SSLServerSocketFactory sslServerFactory = sslContext.getServerSocketFactory();
			SSLServerSocket sss = (SSLServerSocket) sslServerFactory.createServerSocket( port );
			//sss.setEnabledCipherSuites( sss.getSupportedCipherSuites() );
			sss.setEnabledProtocols(new String[]{"TLSv1.3"});

			sss.setNeedClientAuth(true); //fixar autensiering

			
			System.out.println("\n>>>> SecureAdditionServer: active ");
			SSLSocket incoming = (SSLSocket)sss.accept(); // Secured socket for the incoming connection

			DataInputStream in = new DataInputStream(incoming.getInputStream());
			DataOutputStream out = new DataOutputStream(incoming.getOutputStream()); // Secured input and output streams for the incoming connection
			int choice = in.readInt();
			switch (choice) {
				case 1:
					// Upload file
					fileUpload(in);
					break;
				case 2:
					// Download file
					downloadFile(in, out);
					break;
				case 3:
					// Delete file
					deleteFile(in, out);
					break;
				default:
					System.out.println("Unsupported service: " + choice);
			}
			incoming.close();
		}
		catch( Exception x ) {
			System.out.println( x );
			x.printStackTrace();
		}
	}
	
	
	/** The test method for the class
	 * @param args[0] Optional port number in place of
	 *        the default
	 */
	public static void main( String[] args ) {
		int port = DEFAULT_PORT;
		if (args.length > 0 ) {
			port = Integer.parseInt( args[0] );
		}
		SecureAdditionServer addServe = new SecureAdditionServer( port );
		addServe.run();
	}
}

