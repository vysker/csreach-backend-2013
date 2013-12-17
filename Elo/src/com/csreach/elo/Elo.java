package com.csreach.elo;

public class Elo {
	/** F factor (rating disparity) = 400 : the higher is F, the easier it is to gain points (or to lose them) */
	public static final float F = 100f;
	
	/**
	 * Gives the rating of player A after the given match result.
	 * 
	 * @param playerA - rating of player A
	 * @param playerB - rating of player B (opponent)
	 * @param matchResult - 1 = win, 0.5 = draw, 0 = loss
	 * @return player A's rating after the given match result
	 */
	public static float getRatingAfterResult(float playerA, float playerB, float matchResult){
		// Determine the k-factor based on the rating of player A
		float k = 15;
		if(playerA < 1550)
			k = 25;
		else if(playerA < 1650)
			k = 17;
		else if(playerA < 1750)
			k = 13;
		else if(playerA < 1850)
			k = 10;
		
		return playerA + k * (matchResult - getWinChance(playerA, playerB));
	}
	
	/**
	 * Gives the chance of player A winning against player B (1.0 = 100%, 0.0 = 0%).
	 * 
	 * @param playerA - rating of player A
	 * @param playerB - rating of player B (opponent)
	 * @return Decimal number between 1 and 0.
	 */
	public static float getWinChance(float playerA, float playerB){
		return (float)(1 / (1 + Math.pow(10, ((playerB - playerA) / F))));
	}

}
