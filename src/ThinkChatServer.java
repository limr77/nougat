import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class ThinkChatServer {
    private static Properties props=new Properties();
    private static int ServerPort=0;
    private static final Set<ClientHandler> CHandlers=Collections.newSetFromMap(new ConcurrentHashMap<ClientHandler,Boolean>());
    private static final List<String> UList=Collections.synchronizedList(new ArrayList<String>());
    private static String ChatName="ThinkChat Chat Room";
	private static Calendar calendar=Calendar.getInstance();
	private static InetAddress ServerIp=null;
	private static int QueueLength=255;

    public static void main(String[] args) {
        System.out.println("ThinkChat Server 1.0");
        System.out.println("Loading Configuration file \"tcs.properties\"...");
        try {
            FileInputStream fis = new FileInputStream("tcs.properties");
            props.load(fis);
            fis.close();
            ServerPort=Integer.parseInt(props.getProperty("Port","0"));
            ChatName=props.getProperty("ChatName","ThinkChat Chat Room");
			ServerIp=InetAddress.getByName(props.getProperty("IP","0.0.0.0"));
			QueueLength=Integer.parseInt(props.getProperty("QueueLength","255"));
        } 
		catch (IOException e) {
            System.out.println("Could not load tcs.properties, using defaults.");
        }

        System.out.println("ThinkChat Server starting...");
		System.out.println("IP: "+ServerIp.toString());
		System.out.println("Port: "+ServerPort);
		System.out.println("Name: \""+ChatName+"\"");
		System.out.println("Queue Length: "+QueueLength);
        ServerSocket TCSSock=null;
		
        try {
			TCSSock=new ServerSocket(ServerPort,QueueLength,ServerIp);
            while (true) {
               Socket CSock=TCSSock.accept();
               ClientHandler CHandler=new ClientHandler(CSock);
               CHandlers.add(CHandler);
                new Thread(CHandler).start();
            }
        } 
		catch (IOException e) {
			System.out.println("ThinkChat Server ran into an error. Here is the stack trace:");
            e.printStackTrace();
        } 
		finally {
            if (TCSSock != null) {
                try {
                    TCSSock.close();
                } 
				catch (IOException e) {
					System.out.println("ThinkChat Server ran into an error. Here is the stack trace:");
                    e.printStackTrace();
                }
            }
        }
    }

    private static void broadcast(String message) {
        synchronized (CHandlers) {
            for (ClientHandler client : CHandlers) {
                client.sendMessage(message);
            }
        }
    }

    private static class ClientHandler implements Runnable {
        private final Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String username;

        public ClientHandler(Socket socket) {
            this.socket=socket;
        }

        @Override
        public void run() {
            try {
                out=new PrintWriter(socket.getOutputStream(),true);
                in=new BufferedReader(new InputStreamReader(socket.getInputStream()));

                out.println("USERNAMEREQ");
                this.username = in.readLine();

                synchronized (UList) {
                    UList.add(username);
                }

                StringBuilder sb=new StringBuilder();
                synchronized (UList) {
                    for (int i = 0; i < UList.size(); i++) {
                        sb.append(UList.get(i));
                        if (i < UList.size() - 1) {
                            sb.append(", ");
                        }
                    }
                }

                out.println("SEND_USRLIST_" + sb.toString());
                out.println("SEND_ChatName_" + ChatName);

                broadcast(username + " has joined the chat.");

                String userinput;
                while ((userinput=in.readLine()) != null) {
                    if (userinput.equalsIgnoreCase("exit")) {
                        break;
                    }

                    String timestamp=calendar.get(calendar.HOUR_OF_DAY)+":"+calendar.get(calendar.MINUTE);
                    String fmsg="["+timestamp+"] ["+username+"]: "+userinput;

                    FileWriter logwriter=new FileWriter("chat.log", true);
                    PrintWriter logpwriter=new PrintWriter(logwriter);
                    logpwriter.println(fmsg);
                    logpwriter.close();

                    broadcast(fmsg);
                }
            } 
			catch (IOException e) {
                System.out.println("Connection error with "+username);
            } 
			finally {
                cleanup();
            }
        }

        public void sendMessage(String msg) {
            out.println(msg);
        }

        private void cleanup() {
            CHandlers.remove(this);
            if (username != null) {
                synchronized (UList) {
                    Iterator<String> it=UList.iterator();
                    while (it.hasNext()) {
                        String u = it.next();
                        if (u.startsWith(username)) {
                            it.remove();
                        }
                    }
                }
                broadcast(username+" has left the chat.");
            }
            try {
                socket.close();
            } 
			catch (IOException e) {
				System.out.println("ThinkChat Server has ran into an error. Here is the stack trace:");
                e.printStackTrace();
            }
        }
    }
}