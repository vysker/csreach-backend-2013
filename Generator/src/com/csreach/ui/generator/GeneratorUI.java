package com.csreach.ui.generator;

import java.awt.BorderLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextPane;

import com.csreach.formats.Constants;
import com.csreach.pool.connectivity.Sender;

public class GeneratorUI implements Runnable{
	private JFrame frame;
	private JButton connect;
	private JButton gOne;
	private JButton gTen;
	private JButton gHundred;
	private JButton gThousand;
	private JButton gTenThousand;
	private JButton simulate;
	private JButton reset;
	private JButton remove;
	private JPanel buttonPanel;
	private JTextPane jPendingCount;
	private JTextPane jAllocatedCount;
	private JTextPane jMatchedCount;
	private JPanel infoPanel;
	
	private Sender sender;
	public static long sentAmount;
	public static long pendingCount;
	public static long allocatedCount;
	public static long matchedCount;
	
	private static boolean simulating = false;
	
	public GeneratorUI(){
		sender = new Sender();
		frame = new JFrame();
		buttonPanel = new JPanel(new GridLayout(3, 1));
		infoPanel = new JPanel(new GridBagLayout());
		
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setTitle("Request Generator");
		frame.setSize(300, 250);
		
		frame.setLocationRelativeTo(null);
		
		connect = new JButton("Connect");
		gOne = new JButton("1");
		gTen = new JButton("10");
		gHundred = new JButton("100");
		gThousand = new JButton("1000");
		gTenThousand = new JButton("10.000");
		simulate = new JButton("Simulate");
		reset = new JButton("Reset");
		remove = new JButton("Remove");
		
		new Thread(sender).start();
		
		connect.addActionListener(new ActionListener(){
			@Override
			public void actionPerformed(ActionEvent e) {
				sender.connect();
			}
		});
		connect.setToolTipText("Establishes a connection with the database.");
		
		gOne.addActionListener(new ActionListener(){
			@Override
			public void actionPerformed(ActionEvent e) {
				sender.sendRequests(1);
			}
		});
		gOne.setToolTipText("Sends one request to the database.");

		gTen.addActionListener(new ActionListener(){
			@Override
			public void actionPerformed(ActionEvent e) {
				sender.sendRequests(10);
			}
		});
		gTen.setToolTipText("Sends 10 requests to the database as quickly as possible.");

		gHundred.addActionListener(new ActionListener(){
			@Override
			public void actionPerformed(ActionEvent e) {
				sender.sendRequests(100);
			}
		});
		gHundred.setToolTipText("Sends 100 requests to the database as quickly as possible.");
		
		gThousand.addActionListener(new ActionListener(){
			@Override
			public void actionPerformed(ActionEvent e) {
				sender.sendRequests(1000);
			}
		});
		gThousand.setToolTipText("Sends 1000 requests to the database as quickly as possible.");
		
		gTenThousand.addActionListener(new ActionListener(){
			@Override
			public void actionPerformed(ActionEvent e) {
				sender.sendRequests(10000);
			}
		});
		gTenThousand.setToolTipText("Sends 10.000 requests to the database as quickly as possible.");
		
		simulate.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				if(simulating == true){
					simulating = false;
					simulate.setText("Simulate [Off]");
					simulate.setToolTipText("Sends requests to the database at a random interval. Currently off.");
				}
				else{
					simulating = true;
					simulate.setText("Simulate [On]");
					simulate.setToolTipText("Sends requests to the database at a random interval. Currently running!");
				}
			}
		});
		simulate.setToolTipText("Sends requests to the database at a random interval.");
		
		reset.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				Constants.requestIdCounter = 0;
				Constants.steamIdCounter = 0;
				sender.clearDatabase();
			}
		});
		reset.setToolTipText("Clears the database. Also sets all values back to zero, so the given IDs will be generated from zero again.");
		
		remove.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				sender.removeAllocated();
			}
		});
		remove.setToolTipText("Simulates a cancel action from the user.");
		
		jPendingCount = new JTextPane();
		jPendingCount.setText("Requests\r" + pendingCount);
		jAllocatedCount = new JTextPane();
		jAllocatedCount.setText("Allocated\r" + allocatedCount);
		jMatchedCount = new JTextPane();
		jMatchedCount.setText("Matched\r" + matchedCount);
		
		infoPanel.add(jPendingCount);
		infoPanel.add(jAllocatedCount);
		infoPanel.add(jMatchedCount);
		
		buttonPanel.add(connect);
		buttonPanel.add(gOne);
		buttonPanel.add(gTen);
		buttonPanel.add(gHundred);
		buttonPanel.add(gThousand);
		buttonPanel.add(gTenThousand);
		buttonPanel.add(simulate);
		buttonPanel.add(reset);
		buttonPanel.add(remove);
		
		frame.add(infoPanel, BorderLayout.NORTH);
		frame.add(buttonPanel, BorderLayout.CENTER);
		
		frame.setVisible(true);
	}
	
	public static boolean getSimulatingFlag(){
		return simulating;
	}

	@Override
	public void run() {
		while(true){
			sender.updateCount();
			
			frame.setTitle("Request Generator [" + sentAmount + "]");
			jPendingCount.setText("Pending\r" + pendingCount);
			jAllocatedCount.setText("Allocated\r" + allocatedCount);
			jMatchedCount.setText("Matched\r" + matchedCount);
			
			try {
				Thread.sleep(100);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
	}
	
}
