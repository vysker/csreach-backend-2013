package com.csreach.pool.resources;

import java.util.ArrayList;

import com.csreach.formats.Constants;
import com.csreach.formats.Request;

public class RequestGenerator {
	// Random implementation:
	// Min + (int)(Math.random() * ((Max - Min) + 1))
	
	/**
	 * Creates a random request. Utilizes simple random implementations to get a
	 * random map list, random rank and random steam ids.
	 * 
	 * @param groupSize
	 *            , amount of players in this request
	 * @param mapAmount
	 *            , amount of maps the players chose from the map list
	 * @return Request, an instance of the Request class with random values
	 */
	public static Request generateRandomRequest(int groupSize, int mapAmount){
		return new Request(Constants.requestIdCounter++, getRandomRank(), getRandomSteamIds(groupSize), getRandomMaps(mapAmount));
	}
	
	/**
	 * Creates a random request. Utilizes simple random implementations to get a
	 * random map list, random rank and random steam ids.
	 * 
	 * @param groupSize, amount of players in this request
	 * @param mapAmount, amount of maps the players chose from the map list
	 * @param minRank, minimum rank to be calculated
	 * @param maxRank, maximum rank to be calculated
	 * @return Request, an instance of the Request class with random values
	 */
	public static Request generateRandomRequest(int groupSize, int mapAmount, int minRank, int maxRank){
		return new Request(Constants.requestIdCounter++, getRandomRank(minRank, maxRank), getRandomSteamIds(groupSize), getRandomMaps(mapAmount));
	}
	
	/**
	 * Returns a random list of map choices. Size of the list is determined by the given amount.
	 * @param amount, amount of maps that will be in the list
	 * @return String[], looks like: { "dust", "office", "militia" }
	 */
	public static String[] getRandomMaps(int amount){
		String[] maps = new String[amount];
		ArrayList<String> temp = new ArrayList<String>();
		
		for(int i = 0; i < Constants.MAPLIST.length; i++){
			temp.add(Constants.MAPLIST[i]);
		}
		
		for(int i = 0; i < amount; i++){
			int random = 0 + (int)(Math.random() * ((temp.size() - 1) + 1));
			maps[i] = temp.get(random);
			temp.remove(random);
		}
		
		return maps;
	}
	
	/**
	 * Returns an int[] with random steam ids to represent players. Increments Constants.steamIdCounter with every steam id that is returned.
	 * 
	 * @param amount, amount of steam ids to return
	 * @return int[], looks like: { 10001, 10002, 10003 }
	 */
	public static int[] getRandomSteamIds(int amount){
		int[] steamIds = new int[amount];
		
		for(int i = 0; i < amount; i++){
			steamIds[i] = Constants.steamIdCounter++;
		}
		
		return steamIds;
	}
	
	/**
	 * Calls getRandomRank() with a minimum parameter set to 1 and maximum parameter set to 5
	 * 
	 * @return rank, int between 1 and 5
	 */
	public static int getRandomRank(){
		return getRandomRank(1, 5);
	}
	
	/**
	 * Returns a random number between the given minimum and maximum value
	 * 
	 * @param min, minimum rank
	 * @param max, maximum rank
	 * @return random integer between min and max value
	 */
	public static int getRandomRank(int min, int max){
		return min + (int)(Math.random() * ((max - min) + 1));
	}

}
