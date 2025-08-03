/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Lenovo
 */
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;

public class Server {
    private int portnumber;
    private ServerSocket server_socket;
    private static final int MAX_CLIENTS = 4; // max number of clients
    int connectedClients = 0; // counter for connected clients

    public Server(int port) {
        this.portnumber = port;

        try {
            this.server_socket = new ServerSocket(port);

            System.out.println("## server is listening to port: " + port + " waiting for client connections..");

            while (true) {
                Socket s = null;

                try {
                    s = this.server_socket.accept();

                    synchronized (this) {
                        if (connectedClients < MAX_CLIENTS) {
                            connectedClients++;
                            System.out.println("A new client is connected : " + s);
                            DataInputStream dis = new DataInputStream(s.getInputStream());
                            DataOutputStream dos = new DataOutputStream(s.getOutputStream());

                            System.out.println("Assigning new thread for this client");
                            Thread t = new SampleClientHandler(this, s, dis, dos);
                            t.start();
                        } else {
                            System.out.println("Client limit reached. Connection rejected.");
                            s.close(); // closes server when the server is full
                        }
                    }
                } catch (Exception e) {
                    if (s != null) {
                        s.close();
                    }
                    e.printStackTrace();
                }
            }
            

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    

    public static void main(String[] args) throws IOException {
        int port = 5056;
        Server server = new Server(port);
    }
}

class SampleClientHandler extends Thread {
    final DataInputStream dis;
    final DataOutputStream dos;
    final Socket s;
    final Server server;

    public SampleClientHandler(Server server, Socket s, DataInputStream dis, DataOutputStream dos) {
        this.server = server;
        this.s = s;
        this.dis = dis;
        this.dos = dos;
    }

    @Override
    public void run() {
        //Infinite loop setup
		while (true) 
		{ 
                    
			try { 
                                String received;
                                String userid = null;
                                String postcode = null;
                                String co2 = null;

                                boolean useridNoError=false;
                                boolean pcodeNoError=false;
                                boolean co2NoError=false;
                                
				// Ask user what they wants 
				dos.writeUTF("Welcome to the server connection.If you want to exit the server, type 'Exit' in the terminal\n"
                                        + "Press enter if you want to continue"); 
                                // receive the answer from client
                                
				received = dis.readUTF();
				if(received.equals("Exit")) 
				{ 
					System.out.println("Client " + this.s + " sends exit..."); 
					System.out.println("Closing this connection."); 
					this.s.close(); 
					System.out.println("Connection closed"); 
                                        synchronized (server) {// decreases number of clients connected when client disconnects
                                        server.connectedClients--;
                                    }
                                        
					break; 
				}
                                dos.writeUTF("Enter your User ID");
                                while(useridNoError==false  ){
            
                                    
                                    userid = dis.readUTF();
                                    if(userid.isEmpty()){//checks if userid is empty
                                        dos.writeUTF("Field is empty. \nEnter your User ID");
                                    }
                                    else{
                                        
                                        int len1=userid.length();
                                        if(len1<4){// if postcode has less than 8 charaters an error message appear
                                            dos.writeUTF("The User ID entered is too short. The length of a User ID is 4 characters long.\nEnter your User ID"); 
                                        }
                                        else if(len1>4){// if postcode has more than 8 charaters an error message appear
                                            dos.writeUTF("The User ID entered is too long. The length of a User ID is 4 characters long.\nEnter your User ID" );
                                        }

                                        else{// if User ID has excatlly 4 characters the loop ends
                                            useridNoError=true;
                                        }
                                    }
                                    
                                    }
                                dos.writeUTF("Enter the postcode");
                                while(pcodeNoError==false){
                                    
                                    postcode = dis.readUTF();
                                    if(postcode.isEmpty()){//checks if post code is empty
                                        dos.writeUTF("Field is empty.\nEnter the postcode"); 
                                    }
                                    else{
                                        int len=postcode.length();
                                        if(len<8){// if postcode has less than 8 charaters an error message appear
                                            dos.writeUTF("The postcode entered is too short. The length of a postcode is 8 characters long.\nEnter the postcode"); 
                                        }
                                        else if(len>8){// if postcode has more than 8 charaters an error message appear
                                            dos.writeUTF("The postcode entered is too long. The length of a postcode is 8 characters long.\nEnter the postcode" );
                                        }

                                        else{// if poscode has excatlly 8 characters the loop ends
                                            pcodeNoError=true;
                                        }


                                    }

                                }
                                dos.writeUTF("Enter C02 ppm concentration");
                                while(co2NoError==false  ){
            
                                    
                                    co2 = dis.readUTF();
                                    if(co2.isBlank()){//checks if userid is empty
                                        dos.writeUTF("Field is empty.\nEnter C02 ppm concentration"); 
                                    }
                                    else{
                                    try 
                                        { 
                                            Float.parseFloat(co2);  //checks if input is an float
                                            co2NoError=true;
                                            

                                        }  
                                        catch (NumberFormatException e)  
                                        { 
                                            dos.writeUTF(co2 + " is not a float.\nEnter C02 ppm concentration"); //if its not a message appears

                                        }} 
                                    }
                                String decision="";
                                dos.writeUTF("This is User ID: "+userid+"\nPostcode: "+postcode+"\nC02 ppm concentration: "+co2+ "\n Are you sure you want to save?");
				// server response is simply the upper case of client request.
                                while( !("yes".equals(decision) || "no".equals(decision))){
                                
                                decision = dis.readUTF();
                                if (decision.contains("yes")){
                                    LocalDateTime localDateTime = LocalDateTime.now();
                                    String dataforfile=","+userid+","+postcode+","+co2+ ",";
                                    File file = new File("records.cvs");
                                    if(!file.exists()){//if the file does not exist. It is created
                                            file.createNewFile();}

                                    try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true), 1024)) {

                                        writer.write(localDateTime+dataforfile);
                                        writer.newLine();
                                    }
                                    dos.writeUTF("Input saved to csv file sucessfully\n Server Closing"); 
                                    this.s.close();
                                    
                                    synchronized (server) {// decreases number of clients connected when client disconnects
                                        server.connectedClients--;
                                    }
                                    
                                    break;
                                    
					
                                        
                                
                                }
                                else if(decision.contains("no")){                                     
                                    break;
                                        
                                }
                                else{
                                    dos.writeUTF("Invalid entry.\n Are you sure you want to save ('yes' or 'no')?");
                                }
                                }
                                
                                if (" no ".equals(decision)){
                                    
                                    break;
                                }
				
			} catch (IOException e) { 
				e.printStackTrace(); 
			} 
		} 
		
		try
		{ 
			// closing resources 
			this.dis.close(); 
			this.dos.close(); 
			
		}catch(IOException e){ 
			e.printStackTrace(); 
		} 
	} 
}