package com.csreach.algorithm;

import com.csreach.connectivity.Distributor;
import com.csreach.ui.matchmaking.MatchmakingUI;

public class Main {
	
	public static void main(String[] args){
		new MatchmakingUI();
		
		new Thread(new Distributor()).start();
	}

}
