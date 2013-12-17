package com.csreach.ui.matchmaking;

import java.awt.Component;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Rectangle;

import javax.swing.JFrame;
import javax.swing.JPanel;

public class MatchmakingUI{
	private static JFrame frame;
	private static JPanel panel;
	
	public MatchmakingUI(){
		Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
		
		frame = new JFrame();
		
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setTitle("Matchmaking");
		frame.setSize(500, (int)screen.getMaxY());
		
		frame.setLocation((int)screen.getMinX(), (int)screen.getMinY());
		
		panel = new JPanel(new GridLayout(5, 1));
		
		frame.add(panel);

		frame.setVisible(true);
	}
	
	public static void addComponent(Component comp){
		panel.add(comp);
	}
	
	public static void removeComponent(Component comp){
		panel.remove(comp);
	}
	
	public static void updateUI(){
		frame.revalidate();
		panel.updateUI();
	}

}
