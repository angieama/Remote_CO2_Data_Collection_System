/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Scanner;

/**
 *
 * @author Lenovo
 */
public class Client {
    // variables to store IP and port number
	String					ipaddress;
	int						portnumber;
	
	// Handle IO streams to and from socket
	DataInputStream 		dis;
	DataOutputStream 		dos;
	int Clients_con=0;
	public Client(String ipaddress, int port) {
		this.ipaddress = ipaddress;
		this.portnumber = port;
		
		Scanner scn = new Scanner(System.in); 

		// establish the connection with server 
		try {
			Socket s = new Socket(this.ipaddress, this.portnumber);
			
			dis = new DataInputStream(s.getInputStream()); 
			dos = new DataOutputStream(s.getOutputStream()); 
			
			// the following loop performs the exchange of 
			// information between client and client handler in the server
                        System.out.println(dis.readUTF());
                        String tosend = scn.nextLine();
                        dos.writeUTF(tosend);
                        
			while (true) 
                            
			{ 
                                 
                                
				// If client sends exit,close this connection 
				// and then break from the while loop 
				if(tosend.equals("Exit")||tosend.equals("yes") ) 
				{ 
					System.out.println("Closing this connection : " + s); 
					s.close(); 
					System.out.println("Connection closed"); 
					break; 
				} // End if
                                
                                System.out.println(dis.readUTF()); 
				tosend = scn.nextLine(); 
				dos.writeUTF(tosend);
                                
				
				// printing date or time as requested by client 
//				String received = dis.readUTF(); 
//				System.out.println(received); 
			} // End while
			
			// closing resources 
			scn.close(); 
			dis.close(); 
			dos.close(); 
			
		} catch (UnknownHostException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}	
	}
	
	/**
	 * Main program..
	 * @param args
	 * @throws IOException
	 */
	public static void main(String[] args) throws IOException 
	{ 
		boolean ipError=true;
                boolean portError=true;
		// Get IP and port from command line arguments
		//String ip = args[0];
		//int port = Integer.parseInt(args[1]);
		String portnum=null;
                String ipAddress= null;
		// Use localhost on port 5056
                Scanner myObj = new Scanner(System.in);  // Create a Scanner object
		String ip = "127.0.0.1";
		int port = 5056;
                
                while(ipError==true){
                
                    System.out.println("Enter IP Address");
                    ipAddress = myObj.nextLine();  // Reads user input
                    if(ipAddress.isBlank()){//checks if userid is empty
                        System.out.println("Field is empty.Try again"); 
                    }
                    else{
                        ipError=false;
                    
                }
                while(portError==true){
                
                    System.out.println("Enter Port number");
                    portnum = myObj.nextLine();  // Reads user input
                    if(portnum.isBlank()){//checks if userid is empty
                        System.out.println("Field is empty.Try again"); 
                    }
                    else{
                        
                        try 
                        { 
                            Integer.parseInt(portnum);  //checks if input is an double
                            portError=false;
                            

                        }  
                        catch (NumberFormatException e)  
                        { 
                            System.out.println(portnum + " is not a valid integer"); //if not a message appears
                            

                        }
                            }
                    }
                }
                port=Integer.parseInt(portnum);
                ip=ipAddress;
		
		Client client = new Client(ip, port);
		
	} // End main
} // End Client Class
    
