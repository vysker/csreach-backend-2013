package com.csreach.elo;

public class PlayerGenerator {
	
	public static Player generateRandomPlayer(int min, int max){
		return new Player((float)(min + (Math.random() * ((max - min) + 1))));
	}

}
