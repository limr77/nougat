import javax.swing.*;
import java.awt.*;
import java.net.*;
import java.io.IOException;

public class MainWindow extends JFrame {
	private boolean dmactive=true;
	private JMenuBar menubar=new JMenuBar();
	private JMenu menu1=new JMenu("Connect");
	private JMenuItem m1_quit=new JMenuItem("Quit");
	private JMenuItem m1_conn=new JMenuItem("Connect...");
	private JMenu devmenu=new JMenu("Developer Menu");
	private JMenuItem dm_spawnchatwnd=new JMenuItem("Spawn New Chat Window");
	private JDesktopPane desktop=new JDesktopPane();
	private JDialog conndialog=new JDialog(this,"Connect to server",true);
	private JButton cdlg_ok=new JButton("OK");
	private Socket sock=null;
	
	public void connectSrv(InetAddress ip,int port,String username) {
		try {
			sock=new Socket(ip,port);
		}
		catch (IOException e) {
			JOptionPane.showMessageDialog(null, "ThinkChat ran into an error, specifically an IOException.", "ThinkChat ran into an error",JOptionPane.ERROR_MESSAGE);
		}
	}
	
	public void showConnDialog() {
		conndialog.setLocationRelativeTo(this);
		conndialog.setVisible(true);
	}
	
	public void spawnChatWindow(String chatname){
		JInternalFrame cwnd=new JInternalFrame("ThinkChat: "+chatname,true,true,true,true);
		JMenuBar cwmenubar=new JMenuBar();
		JMenu posmenu=new JMenu("Positioning"); 
		JMenu spltmenu=new JMenu ("Split...");
		JRadioButtonMenuItem splithrz=new JRadioButtonMenuItem ("Horizontally");
		JRadioButtonMenuItem splitvrt=new JRadioButtonMenuItem ("Vertically");
		ButtonGroup splrbmigrp=new ButtonGroup();
		JPanel chatpanel=new JPanel(new BorderLayout());
		JTable usertable=new JTable();
		JScrollPane userscroll=new JScrollPane(usertable);
		JTextArea chatlog=new JTextArea();
		JScrollPane chlogscroll=new JScrollPane(chatlog);
		JTextField chatinput=new JTextField();
		final JSplitPane split=new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,chatpanel,usertable);
		split.setDividerLocation(cwnd.getWidth()/2);
		desktop.add(cwnd);
		//splithrz
		splithrz.setSelected(true);
		splithrz.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent e) {
				split.setOrientation(JSplitPane.HORIZONTAL_SPLIT);
			}
		});
		splithrz.setToolTipText("Split chat window and user list horizontally.");
		//splitvrt
		splitvrt.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent e) {
				split.setOrientation(JSplitPane.VERTICAL_SPLIT);
			}
		});
		splitvrt.setToolTipText("Split chat window and user list vertically.");
		splrbmigrp.add(splithrz);
		splrbmigrp.add(splitvrt);
		spltmenu.add(splithrz);
		spltmenu.add(splitvrt);
		posmenu.add(spltmenu);
		cwmenubar.add(posmenu);
		cwnd.add(cwmenubar,BorderLayout.NORTH);
		
		chatlog.setEditable(false);
		chatpanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
		chatpanel.add(chlogscroll,BorderLayout.CENTER);
		chatpanel.add(chatinput,BorderLayout.SOUTH);
		cwnd.add(split);
		
		cwnd.setSize(300,300);
		cwnd.setVisible(true);
	}
	
	public MainWindow() {
		//configure jframe
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setTitle("ThinkChat");
		setSize(512,300);
		
		//configure menu1 and its items
		//connect
		menu1.add(m1_conn);
		m1_conn.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent e) {
				showConnDialog();
			}
		});
		m1_conn.setToolTipText("Connect to a server.");
		//separator
		menu1.addSeparator();
		//quit
		menu1.add(m1_quit);
		m1_quit.addActionListener(new java.awt.event.ActionListener() {
			public void actionPerformed(java.awt.event.ActionEvent e) {
				System.exit(0);
			}
		});
		m1_quit.setToolTipText("Quits ThinkChat.");
		menubar.add(menu1);
		//dev menu
		if(dmactive==true) {
			devmenu.add(dm_spawnchatwnd);
			dm_spawnchatwnd.setToolTipText("Spawns a new chat window for testing.");
			dm_spawnchatwnd.addActionListener(new java.awt.event.ActionListener() {
				public void actionPerformed(java.awt.event.ActionEvent e) {
					spawnChatWindow("Testing");
				}
			});
			menubar.add(devmenu);
		}
		add(desktop);
		setJMenuBar(menubar);
	}
	public static void main(String args[]) {
		new MainWindow().setVisible(true);
	}
}