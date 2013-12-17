package com.csreach.servermanager.checker;

public class Main {
	
	public static void main(String[] args){
		new Thread(new Pinger()).start();
	}

}
