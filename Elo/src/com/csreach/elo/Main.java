package com.csreach.elo;

public class Main {
	
	public static void main(String[] args){
		// Fill both teams with randomly generated players
		Player[] teamone = new Player[5];
		Player[] teamtwo = new Player[5];
		
		for(int i = 0; i < 5; i++){
			teamone[i] = PlayerGenerator.generateRandomPlayer(1600, 1700);
		}
		for(int i = 0; i < 5; i++){
			teamtwo[i] = PlayerGenerator.generateRandomPlayer(1600, 1700);
		}
		
		// Determine the averages of both teams
		float teamOneAvg = 0.0f;
		for(Player p : teamone){
			teamOneAvg += p.getRating();
		}
		teamOneAvg /= 5;
		
		float teamTwoAvg = 0.0f;
		for(Player p : teamtwo){
			teamTwoAvg += p.getRating();
		}
		teamTwoAvg /= 5;
		
		// Get the new rating based on each possible outcome
		System.out.println("Team one:");
		for(Player p : teamone){
			System.out.println("\t=========\r\t" + p.getRating() + " (" + teamTwoAvg + ")\r\t---------");
			System.out.println("Win:\t" + (Elo.getRatingAfterResult(p.getRating(), teamTwoAvg, 1f)) + " (" + (Elo.getRatingAfterResult(p.getRating(), teamTwoAvg, 1f) - p.getRating()) + ")");
			System.out.println("Draw:\t" + (Elo.getRatingAfterResult(p.getRating(), teamTwoAvg, 0.5f)) + " (" + (Elo.getRatingAfterResult(p.getRating(), teamTwoAvg, 0.5f) - p.getRating()) + ")");
			System.out.println("Loss:\t" + (Elo.getRatingAfterResult(p.getRating(), teamTwoAvg, 0f)) + " (" + (Elo.getRatingAfterResult(p.getRating(), teamTwoAvg, 0f) - p.getRating()) + ")");
		}
		System.out.println("======\rTeam two:");
		for(Player p : teamtwo){
			System.out.println("\t=========\r\t" + p.getRating() + " (" + teamOneAvg + ")\r\t---------");
			System.out.println("Win:\t" + (Elo.getRatingAfterResult(p.getRating(), teamOneAvg, 1f)) + " (" + (Elo.getRatingAfterResult(p.getRating(), teamOneAvg, 1f) - p.getRating()) + ")");
			System.out.println("Draw:\t" + (Elo.getRatingAfterResult(p.getRating(), teamOneAvg, 0.5f)) + " (" + (Elo.getRatingAfterResult(p.getRating(), teamOneAvg, 0.5f) - p.getRating()) + ")");
			System.out.println("Loss:\t" + (Elo.getRatingAfterResult(p.getRating(), teamOneAvg, 0f)) + " (" + (Elo.getRatingAfterResult(p.getRating(), teamOneAvg, 0f) - p.getRating()) + ")");
		}
	}

}
