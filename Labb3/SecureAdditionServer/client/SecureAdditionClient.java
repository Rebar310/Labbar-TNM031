// A client-side class that uses a secure TCP/IP socket
import java.io.*;
import java.net.*;
import java.security.KeyStore;
import java.util.Scanner;
import javax.net.ssl.*;

public class SecureAdditionClient {
	private InetAddress host;
	private int port;
	// This is not a reserved port number 
	static final int DEFAULT_PORT = 8189;

	//static final String KEYSTORE = "LIUkeystore.ks";
	static final String KEYSTORE = "RebeccaAlexkeystore.ks"; // lagt till en egen keystore
	static final String TRUSTSTORE = "RebeccaAlextruststore.ks";
	//static final String TRUSTSTORE = "LIUtruststore.ks";

	//static final String KEYSTOREPASS = "123456";
	static final String KEYSTOREPASS = "lab3keystore"; //lösen till vår egna keystore
	static final String TRUSTSTOREPASS = "lab3truststore";
	//static final String TRUSTSTOREPASS = "abcdef";
  
	
	// Constructor @param host Internet address of the host where the server is located
	// @param port Port number on the host where the server is listening
	public SecureAdditionClient( InetAddress host, int port ) {
		this.host = host;
		this.port = port;
	}
	
	//Upload file method
	private void uploadFile(String fileName, DataOutputStream socketOut) throws IOException {
		socketOut.writeUTF(fileName);

		// Read data from the file and send it to the server
		//FileInputStream fileInputStream = new FileInputStream("SecureAdditionServer/client/" + fileName + ".txt");
		FileInputStream fileInputStream = new FileInputStream( fileName + ".txt");

		byte[] fileData = fileInputStream.readAllBytes();
		
		socketOut.writeInt(fileData.length); // Send the length of the file data
		socketOut.write(fileData); // Send the file data
		socketOut.flush();

		fileInputStream.close();

		System.out.println("File uploaded successfully.");
	}

	//Download file method #######################################
	private void downloadFile(String fileName, DataOutputStream socketOut, DataInputStream socketIn) throws IOException {
		// Send the file name to download from the server
		socketOut.writeUTF(fileName);

		// Receive the file data from the server
		int fileLength = socketIn.readInt(); // Read the length of the file data
		byte[] fileData = new byte[fileLength]; // Create a byte array to hold the file data
		socketIn.readFully(fileData); // Read the file data

		// Write the file data to a new file
		FileOutputStream fileOutputStream = new FileOutputStream(fileName + "_downloaded.txt");
		fileOutputStream.write(fileData);
		fileOutputStream.close();

		System.out.println("File downloaded successfully.");
	}

	//Delete file method #############################################
	private void deleteFile(String fileName, DataOutputStream socketOut, DataInputStream socketIn) throws IOException {
		// Send the file name to delete from the server
		socketOut.writeUTF(fileName);

		// Receive the response from the server
		if(socketIn.readBoolean()) {
			System.out.println("File deleted successfully: " + fileName);
		} else {
			System.out.println("File not found: " + fileName);
		}
	}

  // The method used to start a client object ##############################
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
			SSLSocketFactory sslFact = sslContext.getSocketFactory();      	

			SSLSocket client =  (SSLSocket)sslFact.createSocket(host, port);

			// Set encryption protocol
			//client.setEnabledCipherSuites( client.getSupportedCipherSuites() ); //vilken kryptering som helst
			client.setEnabledProtocols(new String[]{"TLSv1.3"}); // Sätter en stark kryptografinivå

			client.startHandshake(); // Starta handshake kontroll innan vi skickar data

			System.out.println("\n>>>> SSL/TLS handshake completed");

			// Client server 'sockets'
			DataInputStream socketIn = new DataInputStream(client.getInputStream());
			DataOutputStream socketOut = new DataOutputStream(client.getOutputStream());
			
			System.out.println(">>> What service would you like to access?"+System.lineSeparator()+"-1(Uppload file)" + System.lineSeparator() + "-2(Download file)" + System.lineSeparator() + "-3(Delete file)");
			Scanner myScanner = new Scanner(System.in);
			int choice = myScanner.nextInt();
			// Send choice to server
			socketOut.writeInt(choice);
			switch(choice){
				case 1:
					// Uppload file
					System.out.println("Enter the file name to upload: ");
					String fileName = myScanner.next();
					uploadFile(fileName, socketOut);
					break;
				case 2:
					// Download file
					System.out.println("Enter the file name to download: ");
					String downloadFileName = myScanner.next();
					downloadFile(downloadFileName, socketOut, socketIn);
					break;
				case 3:
					// Delete file
					System.out.println("Enter the file name to delete: ");
					String deleteFileName = myScanner.next();
					deleteFile(deleteFileName, socketOut, socketIn);
					break;
				default:
					throw new Exception("Input a number between 1-3");
			}
			myScanner.close();

			/*
			String numbers = "1.2 3.4 5.6";
			System.out.println( ">>>> Sending the numbers " + numbers+ " to SecureAdditionServer" );
			socketOut.println( numbers );
			System.out.println( socketIn.readLine() );
			
			socketOut.println ( "" );
			*/
		}
		catch( Exception x ) {
			System.out.println( x );
			x.printStackTrace();
		}
	}
	
	
	// The test method for the class @param args Optional port number and host name
	public static void main( String[] args ) {
		try {
			InetAddress host = InetAddress.getLocalHost();
			int port = DEFAULT_PORT;
			if ( args.length > 0 ) {
				port = Integer.parseInt( args[0] );
			}
			if ( args.length > 1 ) {
				host = InetAddress.getByName( args[1] );
			}
			SecureAdditionClient addClient = new SecureAdditionClient( host, port );
			addClient.run();
		}
		catch ( UnknownHostException uhx ) {
			System.out.println( uhx );
			uhx.printStackTrace();
		}
	}
}
