package com.csreach.formats;

/**
 * A class representation of a request. Implements several methods for getting
 * the desired information of this request.
 */
public class Request{
	private int requestId;
	private int rank;
	private int[] steamIds;
	private String[] maps;
	
	public Request(int requestId, int rank, int[] steamIds, String[] maps){
		this.requestId = requestId;
		this.rank = rank;
		this.steamIds = steamIds;
		this.maps = maps;
	}
	
	public int getRequestId(){
		return requestId;
	}

	public int getRank() {
		return rank;
	}

	public int[] getSteamIds() {
		return steamIds;
	}

	public String[] getMaps() {
		return maps;
	}
	
	public String toString(){
		String steamIdsString = "";
		for(int i = 0; i < steamIds.length; i++){
			if(i == steamIds.length - 1)
				steamIdsString += steamIds[i];
			else
				steamIdsString += steamIds[i] + ", ";
		}
		
		String mapsString = "";
		for(int i = 0; i < maps.length; i++){
			if(i == maps.length - 1)
				mapsString += maps[i];
			else
				mapsString += maps[i] + ", ";
		}
		
		return "Request ID: " + requestId + " | Rank: " + rank + " | Steam IDs: " + steamIdsString + " | Maps: " + mapsString;
	}

}
